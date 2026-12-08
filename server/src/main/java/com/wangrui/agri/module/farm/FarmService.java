package com.wangrui.agri.module.farm;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.wangrui.agri.common.BizException;
import com.wangrui.agri.module.farm.entity.FarmHarvest;
import com.wangrui.agri.module.farm.entity.FarmInput;
import com.wangrui.agri.module.farm.entity.FarmInputRecord;
import com.wangrui.agri.module.farm.entity.FarmLedger;
import com.wangrui.agri.module.farm.entity.FarmPlan;
import com.wangrui.agri.module.farm.entity.FarmPlanCheckin;
import com.wangrui.agri.module.farm.mapper.FarmHarvestMapper;
import com.wangrui.agri.module.farm.mapper.FarmInputMapper;
import com.wangrui.agri.module.farm.mapper.FarmInputRecordMapper;
import com.wangrui.agri.module.farm.mapper.FarmLedgerMapper;
import com.wangrui.agri.module.farm.mapper.FarmPlanCheckinMapper;
import com.wangrui.agri.module.farm.mapper.FarmPlanMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

/**
 * 农事管理业务：计划工单、打卡、台账、农资库存与采收
 */
@Service
@RequiredArgsConstructor
public class FarmService {

    private static final DateTimeFormatter DATE_KEY = DateTimeFormatter.BASIC_ISO_DATE;
    private static final DateTimeFormatter NOW_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final FarmPlanMapper planMapper;
    private final FarmPlanCheckinMapper checkinMapper;
    private final FarmLedgerMapper ledgerMapper;
    private final FarmInputMapper inputMapper;
    private final FarmInputRecordMapper inputRecordMapper;
    private final FarmHarvestMapper harvestMapper;

    public List<FarmPlan> listPlans(String keyword, String status, String tenantId) {
        LambdaQueryWrapper<FarmPlan> wrapper = new LambdaQueryWrapper<FarmPlan>()
                .eq(FarmPlan::getTenantId, tenantId);
        String word = trim(keyword);
        if (!word.isEmpty()) {
            wrapper.and(w -> w.like(FarmPlan::getOrderNo, word)
                    .or().like(FarmPlan::getContent, word)
                    .or().like(FarmPlan::getOwner, word)
                    .or().like(FarmPlan::getPlot, word));
        }
        String statusValue = trim(status);
        if (!statusValue.isEmpty()) {
            wrapper.eq(FarmPlan::getStatus, statusValue);
        }
        wrapper.orderByDesc(FarmPlan::getId);
        return planMapper.selectList(wrapper);
    }

    @Transactional
    public FarmPlan createPlan(Map<String, Object> body, String tenantId) {
        String plot = text(body, "plot");
        String content = text(body, "content");
        String owner = text(body, "owner");
        String deadline = text(body, "deadline");
        if (plot.isEmpty() || content.isEmpty() || owner.isEmpty() || deadline.isEmpty()) {
            throw new BizException("作业地块、工单内容、负责人与完成期限均不能为空");
        }
        FarmPlan plan = new FarmPlan();
        plan.setTenantId(tenantId);
        plan.setOrderNo(nextOrderNo(tenantId));
        plan.setPlot(plot);
        plan.setContent(content);
        plan.setOwner(owner);
        plan.setDeadline(deadline);
        String priority = text(body, "priority");
        plan.setPriority(priority.isEmpty() ? "中" : priority);
        plan.setStatus("待派发");
        plan.setCreatedAt(now());
        planMapper.insert(plan);
        return plan;
    }

    @Transactional
    public FarmPlan dispatch(Map<String, Object> body, String tenantId, String fallbackOperator) {
        Long id = toLong(body == null ? null : body.get("id"));
        if (id == null) {
            throw new BizException("工单不存在", 404);
        }
        FarmPlan plan = findPlan(id, tenantId);
        String owner = text(body, "owner");
        if (owner.isEmpty()) {
            throw new BizException("请选择负责人");
        }
        plan.setOwner(owner);
        plan.setStatus("进行中");
        planMapper.updateById(plan);

        FarmLedger ledger = new FarmLedger();
        ledger.setTenantId(tenantId);
        ledger.setTime(now());
        ledger.setType("dispatch");
        ledger.setContent("工单 " + safe(plan.getOrderNo()) + " 派单至 " + owner);
        ledger.setOperator(operator(body, fallbackOperator));
        ledger.setPlot(plan.getPlot());
        ledger.setCreatedAt(now());
        ledgerMapper.insert(ledger);
        return plan;
    }

    public FarmPlan planDetail(Long id, String tenantId) {
        return findPlan(id, tenantId);
    }

    @Transactional
    public FarmPlan updatePlan(Map<String, Object> body, String tenantId) {
        FarmPlan plan = findPlan(toLong(body.get("id")), tenantId);
        if (body.containsKey("plot")) {
            String plot = text(body, "plot");
            if (plot.isEmpty()) {
                throw new BizException("作业地块不能为空");
            }
            plan.setPlot(plot);
        }
        if (body.containsKey("content")) {
            String content = text(body, "content");
            if (content.isEmpty()) {
                throw new BizException("工单内容不能为空");
            }
            plan.setContent(content);
        }
        if (body.containsKey("owner")) {
            String owner = text(body, "owner");
            if (owner.isEmpty()) {
                throw new BizException("负责人不能为空");
            }
            plan.setOwner(owner);
        }
        if (body.containsKey("deadline")) {
            String deadline = text(body, "deadline");
            if (deadline.isEmpty()) {
                throw new BizException("完成期限不能为空");
            }
            plan.setDeadline(deadline);
        }
        if (body.containsKey("priority") && !text(body, "priority").isEmpty()) {
            plan.setPriority(text(body, "priority"));
        }
        if (body.containsKey("status") && !text(body, "status").isEmpty()) {
            plan.setStatus(text(body, "status"));
        }
        planMapper.updateById(plan);
        return plan;
    }

    @Transactional
    public void deletePlan(Long id, String tenantId) {
        FarmPlan plan = findPlan(id, tenantId);
        Long checkins = checkinMapper.selectCount(new LambdaQueryWrapper<FarmPlanCheckin>()
                .eq(FarmPlanCheckin::getTenantId, tenantId)
                .eq(FarmPlanCheckin::getPlanId, plan.getId()));
        if (checkins != null && checkins > 0) {
            throw new BizException("该工单已有打卡记录，不能删除");
        }
        planMapper.deleteById(plan.getId());
    }

    public List<FarmPlanCheckin> listCheckins(Long id, String tenantId) {
        if (id == null) {
            throw new BizException("工单不存在", 404);
        }
        findPlan(id, tenantId);
        return checkinMapper.selectList(new LambdaQueryWrapper<FarmPlanCheckin>()
                .eq(FarmPlanCheckin::getTenantId, tenantId)
                .eq(FarmPlanCheckin::getPlanId, id)
                .orderByAsc(FarmPlanCheckin::getTime));
    }

    public List<FarmLedger> listLedgers(String type, String operator, String startDate, String endDate,
                                        String tenantId) {
        LambdaQueryWrapper<FarmLedger> wrapper = new LambdaQueryWrapper<FarmLedger>()
                .eq(FarmLedger::getTenantId, tenantId);
        String typeValue = trim(type);
        if (!typeValue.isEmpty()) {
            wrapper.eq(FarmLedger::getType, typeValue);
        }
        String operatorValue = trim(operator);
        if (!operatorValue.isEmpty()) {
            wrapper.like(FarmLedger::getOperator, operatorValue);
        }
        String start = trim(startDate);
        if (!start.isEmpty()) {
            wrapper.apply("LEFT(ledger_time, 10) >= {0}", start);
        }
        String end = trim(endDate);
        if (!end.isEmpty()) {
            wrapper.apply("LEFT(ledger_time, 10) <= {0}", end);
        }
        wrapper.orderByDesc(FarmLedger::getTime).orderByDesc(FarmLedger::getId);
        return ledgerMapper.selectList(wrapper);
    }

    public List<FarmInput> listInputs(String tenantId) {
        return inputMapper.selectList(new LambdaQueryWrapper<FarmInput>()
                .eq(FarmInput::getTenantId, tenantId)
                .orderByAsc(FarmInput::getId));
    }

    public FarmInput inputDetail(Long id, String tenantId) {
        return findInput(id, tenantId);
    }

    @Transactional
    public FarmInput createInput(Map<String, Object> body, String tenantId) {
        String name = text(body, "name");
        if (name.isEmpty()) {
            throw new BizException("农资名称不能为空");
        }
        Long duplicated = inputMapper.selectCount(new LambdaQueryWrapper<FarmInput>()
                .eq(FarmInput::getTenantId, tenantId)
                .eq(FarmInput::getName, name));
        if (duplicated != null && duplicated > 0) {
            throw new BizException("该农资名称已存在");
        }
        FarmInput input = new FarmInput();
        input.setTenantId(tenantId);
        input.setName(name);
        input.setCategory(text(body, "category"));
        String unit = text(body, "unit");
        input.setUnit(unit.isEmpty() ? "kg" : unit);
        Double quantity = toDouble(body == null ? null : body.get("quantity"));
        input.setQuantity(quantity == null ? 0D : Math.max(quantity, 0D));
        Double warning = toDouble(body == null ? null : body.get("warning"));
        input.setWarning(warning == null ? 0D : Math.max(warning, 0D));
        input.setSupplier(text(body, "supplier"));
        input.setCreatedAt(now());
        inputMapper.insert(input);
        return input;
    }

    @Transactional
    public FarmInput updateInput(Map<String, Object> body, String tenantId) {
        FarmInput input = findInput(toLong(body == null ? null : body.get("id")), tenantId);
        if (body.containsKey("name")) {
            String name = text(body, "name");
            if (name.isEmpty()) {
                throw new BizException("农资名称不能为空");
            }
            Long duplicated = inputMapper.selectCount(new LambdaQueryWrapper<FarmInput>()
                    .eq(FarmInput::getTenantId, tenantId)
                    .eq(FarmInput::getName, name)
                    .ne(FarmInput::getId, input.getId()));
            if (duplicated != null && duplicated > 0) {
                throw new BizException("该农资名称已存在");
            }
            input.setName(name);
        }
        if (body.containsKey("category")) {
            input.setCategory(text(body, "category"));
        }
        if (body.containsKey("unit") && !text(body, "unit").isEmpty()) {
            input.setUnit(text(body, "unit"));
        }
        if (body.containsKey("warning")) {
            Double warning = toDouble(body.get("warning"));
            input.setWarning(warning == null ? 0D : Math.max(warning, 0D));
        }
        if (body.containsKey("supplier")) {
            input.setSupplier(text(body, "supplier"));
        }
        inputMapper.updateById(input);
        return input;
    }

    @Transactional
    public void deleteInput(Long id, String tenantId) {
        FarmInput input = findInput(id, tenantId);
        Long records = inputRecordMapper.selectCount(new LambdaQueryWrapper<FarmInputRecord>()
                .eq(FarmInputRecord::getTenantId, tenantId)
                .eq(FarmInputRecord::getInputId, input.getId()));
        if (records != null && records > 0) {
            throw new BizException("该农资已有出入库记录，不能删除");
        }
        inputMapper.deleteById(input.getId());
    }

    @Transactional
    public FarmInput inbound(Map<String, Object> body, String tenantId, String fallbackOperator) {
        FarmInput input = findInput(toLong(body == null ? null : body.get("id")), tenantId);
        Double quantity = toDouble(body == null ? null : body.get("quantity"));
        if (quantity == null || quantity <= 0) {
            throw new BizException("入库数量必须大于 0");
        }
        double before = input.getQuantity() == null ? 0D : input.getQuantity();
        double after = before + quantity;
        input.setQuantity(after);
        inputMapper.updateById(input);
        saveRecord(input, "inbound", quantity, before, after,
                operator(body, fallbackOperator), text(body, "remark"), tenantId);
        return input;
    }

    @Transactional
    public FarmInput outbound(Map<String, Object> body, String tenantId, String fallbackOperator) {
        FarmInput input = findInput(toLong(body == null ? null : body.get("id")), tenantId);
        Double quantity = toDouble(body == null ? null : body.get("quantity"));
        if (quantity == null || quantity <= 0) {
            throw new BizException("出库数量必须大于 0");
        }
        double before = input.getQuantity() == null ? 0D : input.getQuantity();
        if (quantity > before) {
            throw new BizException("出库数量不能超过当前库存 " + formatQuantity(before) + " " + safe(input.getUnit()));
        }
        double after = before - quantity;
        input.setQuantity(after);
        inputMapper.updateById(input);
        saveRecord(input, "outbound", quantity, before, after,
                operator(body, fallbackOperator), text(body, "remark"), tenantId);
        return input;
    }

    @Transactional
    public int stocktake(List<?> rows, String tenantId, String fallbackOperator) {
        if (rows == null || rows.isEmpty()) {
            throw new BizException("盘点数据不能为空");
        }
        int changed = 0;
        for (Object item : rows) {
            if (!(item instanceof Map<?, ?> row)) {
                continue;
            }
            Long id = toLong(row.get("id"));
            Double actual = toDouble(row.get("actualQuantity"));
            if (id == null || actual == null || actual < 0) {
                continue;
            }
            FarmInput input = inputMapper.selectOne(new LambdaQueryWrapper<FarmInput>()
                    .eq(FarmInput::getId, id)
                    .eq(FarmInput::getTenantId, tenantId));
            if (input == null) {
                continue;
            }
            double before = input.getQuantity() == null ? 0D : input.getQuantity();
            if (Double.compare(actual, before) != 0) {
                input.setQuantity(actual);
                inputMapper.updateById(input);
                saveRecord(input, "stocktake", actual - before, before, actual,
                        fallbackOperator, "库存盘点调整", tenantId);
                changed++;
            }
        }
        return changed;
    }

    public List<FarmHarvest> listHarvests(String crop, String plot, String startDate, String endDate,
                                          String tenantId) {
        LambdaQueryWrapper<FarmHarvest> wrapper = new LambdaQueryWrapper<FarmHarvest>()
                .eq(FarmHarvest::getTenantId, tenantId);
        String cropValue = trim(crop);
        if (!cropValue.isEmpty()) {
            wrapper.like(FarmHarvest::getCrop, cropValue);
        }
        String plotValue = trim(plot);
        if (!plotValue.isEmpty()) {
            wrapper.like(FarmHarvest::getPlot, plotValue);
        }
        String start = trim(startDate);
        if (!start.isEmpty()) {
            wrapper.apply("LEFT(harvest_time, 10) >= {0}", start);
        }
        String end = trim(endDate);
        if (!end.isEmpty()) {
            wrapper.apply("LEFT(harvest_time, 10) <= {0}", end);
        }
        wrapper.orderByDesc(FarmHarvest::getId);
        return harvestMapper.selectList(wrapper);
    }

    @Transactional
    public FarmHarvest createHarvest(Map<String, Object> body, String tenantId) {
        String batchNo = text(body, "batchNo");
        String crop = text(body, "crop");
        String plot = text(body, "plot");
        String operator = text(body, "operator");
        String time = text(body, "time");
        if (batchNo.isEmpty() || crop.isEmpty() || plot.isEmpty() || operator.isEmpty() || time.isEmpty()) {
            throw new BizException("采收批次信息不完整");
        }
        Double weight = toDouble(body == null ? null : body.get("weight"));
        if (weight == null || weight <= 0) {
            throw new BizException("采收重量必须大于 0");
        }
        Long exists = harvestMapper.selectCount(new LambdaQueryWrapper<FarmHarvest>()
                .eq(FarmHarvest::getTenantId, tenantId)
                .eq(FarmHarvest::getBatchNo, batchNo));
        if (exists != null && exists > 0) {
            throw new BizException("该批次号已存在");
        }
        FarmHarvest harvest = new FarmHarvest();
        harvest.setTenantId(tenantId);
        harvest.setBatchNo(batchNo);
        harvest.setCrop(crop);
        harvest.setPlot(plot);
        harvest.setWeight(weight);
        String grade = text(body, "grade");
        harvest.setGrade(grade.isEmpty() ? "A" : grade);
        harvest.setOperator(operator);
        harvest.setTime(time);
        harvest.setCreatedAt(now());
        harvestMapper.insert(harvest);
        return harvest;
    }

    public FarmHarvest harvestDetail(Long id, String tenantId) {
        return findHarvest(id, tenantId);
    }

    @Transactional
    public FarmHarvest updateHarvest(Map<String, Object> body, String tenantId) {
        FarmHarvest harvest = findHarvest(toLong(body == null ? null : body.get("id")), tenantId);
        if (body.containsKey("batchNo")) {
            String batchNo = text(body, "batchNo");
            if (batchNo.isEmpty()) {
                throw new BizException("批次号不能为空");
            }
            if (!batchNo.equals(harvest.getBatchNo())) {
                Long exists = harvestMapper.selectCount(new LambdaQueryWrapper<FarmHarvest>()
                        .eq(FarmHarvest::getTenantId, tenantId)
                        .eq(FarmHarvest::getBatchNo, batchNo)
                        .ne(FarmHarvest::getId, harvest.getId()));
                if (exists != null && exists > 0) {
                    throw new BizException("该批次号已存在");
                }
                harvest.setBatchNo(batchNo);
            }
        }
        if (body.containsKey("crop") && !text(body, "crop").isEmpty()) {
            harvest.setCrop(text(body, "crop"));
        }
        if (body.containsKey("plot") && !text(body, "plot").isEmpty()) {
            harvest.setPlot(text(body, "plot"));
        }
        if (body.containsKey("weight")) {
            Double weight = toDouble(body.get("weight"));
            if (weight == null || weight <= 0) {
                throw new BizException("采收重量必须大于 0");
            }
            harvest.setWeight(weight);
        }
        if (body.containsKey("grade") && !text(body, "grade").isEmpty()) {
            String grade = text(body, "grade");
            if (!List.of("A", "B", "C").contains(grade)) {
                throw new BizException("品级不合法");
            }
            harvest.setGrade(grade);
        }
        if (body.containsKey("operator") && !text(body, "operator").isEmpty()) {
            harvest.setOperator(text(body, "operator"));
        }
        if (body.containsKey("time") && !text(body, "time").isEmpty()) {
            harvest.setTime(text(body, "time"));
        }
        harvestMapper.updateById(harvest);
        return harvest;
    }

    @Transactional
    public void deleteHarvest(Long id, String tenantId) {
        FarmHarvest harvest = findHarvest(id, tenantId);
        harvestMapper.deleteById(harvest.getId());
    }

    private FarmPlan findPlan(Long id, String tenantId) {
        FarmPlan plan = planMapper.selectOne(new LambdaQueryWrapper<FarmPlan>()
                .eq(FarmPlan::getId, id)
                .eq(FarmPlan::getTenantId, tenantId));
        if (plan == null) {
            throw new BizException("工单不存在", 404);
        }
        return plan;
    }

    private FarmInput findInput(Long id, String tenantId) {
        FarmInput input = id == null ? null : inputMapper.selectOne(new LambdaQueryWrapper<FarmInput>()
                .eq(FarmInput::getId, id)
                .eq(FarmInput::getTenantId, tenantId));
        if (input == null) {
            throw new BizException("农资不存在", 404);
        }
        return input;
    }

    private FarmHarvest findHarvest(Long id, String tenantId) {
        FarmHarvest harvest = id == null ? null : harvestMapper.selectOne(new LambdaQueryWrapper<FarmHarvest>()
                .eq(FarmHarvest::getId, id)
                .eq(FarmHarvest::getTenantId, tenantId));
        if (harvest == null) {
            throw new BizException("采收批次不存在", 404);
        }
        return harvest;
    }

    private void saveRecord(FarmInput input, String type, Double quantity, double before, double after,
                            String operator, String remark, String tenantId) {
        FarmInputRecord record = new FarmInputRecord();
        record.setTenantId(tenantId);
        record.setInputId(input.getId());
        record.setInputName(input.getName());
        record.setRecordType(type);
        record.setQuantity(quantity);
        record.setBeforeQuantity(before);
        record.setAfterQuantity(after);
        record.setOperator(operator);
        record.setRemark(remark);
        record.setCreatedAt(now());
        inputRecordMapper.insert(record);
    }

    private String nextOrderNo(String tenantId) {
        String prefix = "WO" + LocalDate.now().format(DATE_KEY);
        List<FarmPlan> today = planMapper.selectList(new LambdaQueryWrapper<FarmPlan>()
                .eq(FarmPlan::getTenantId, tenantId)
                .likeRight(FarmPlan::getOrderNo, prefix));
        int max = 0;
        for (FarmPlan plan : today) {
            String no = plan.getOrderNo();
            if (no == null || no.length() <= prefix.length()) {
                continue;
            }
            try {
                max = Math.max(max, Integer.parseInt(no.substring(prefix.length())));
            } catch (NumberFormatException ignored) {
                // 忽略非标准序号
            }
        }
        return prefix + String.format("%03d", max + 1);
    }

    private static String operator(Map<String, Object> body, String fallback) {
        String value = text(body, "operator");
        return value.isEmpty() ? safe(fallback) : value;
    }

    private static String now() {
        return LocalDateTime.now().format(NOW_FORMAT);
    }

    private static String trim(String value) {
        return value == null ? "" : value.trim();
    }

    private static String text(Map<String, Object> body, String key) {
        if (body == null) {
            return "";
        }
        Object value = body.get(key);
        return value == null ? "" : String.valueOf(value).trim();
    }

    private static String safe(String value) {
        return value == null ? "" : value;
    }

    public static Long toLong(Object value) {
        if (value == null) {
            return null;
        }
        if (value instanceof Number number) {
            return number.longValue();
        }
        String text = String.valueOf(value).trim();
        if (text.isEmpty()) {
            return null;
        }
        try {
            return Long.parseLong(text);
        } catch (NumberFormatException exception) {
            return null;
        }
    }

    public static Double toDouble(Object value) {
        if (value == null) {
            return null;
        }
        if (value instanceof Number number) {
            return number.doubleValue();
        }
        String text = String.valueOf(value).trim();
        if (text.isEmpty()) {
            return null;
        }
        try {
            return Double.parseDouble(text);
        } catch (NumberFormatException exception) {
            return null;
        }
    }

    /** 与前端 mock 的数字展示保持一致：整数不带小数位 */
    public static String formatQuantity(Double value) {
        if (value == null) {
            return "0";
        }
        if (value == Math.rint(value) && !Double.isInfinite(value)) {
            return String.valueOf(value.longValue());
        }
        return String.valueOf(value);
    }
}
