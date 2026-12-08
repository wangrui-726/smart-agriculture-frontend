package com.wangrui.agri.module.trace;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.wangrui.agri.common.BizException;
import com.wangrui.agri.common.PageResult;
import com.wangrui.agri.module.trace.entity.TraceBatch;
import com.wangrui.agri.module.trace.entity.TraceReport;
import com.wangrui.agri.module.trace.entity.TraceReportItem;
import com.wangrui.agri.module.trace.mapper.TraceBatchMapper;
import com.wangrui.agri.module.trace.mapper.TraceReportItemMapper;
import com.wangrui.agri.module.trace.mapper.TraceReportMapper;
import com.wangrui.agri.security.LoginUser;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 溯源管理业务：批次建档与农残检测报告
 */
@Service
@RequiredArgsConstructor
public class TraceService {

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final DateTimeFormatter DATE_KEY = DateTimeFormatter.BASIC_ISO_DATE;
    private static final DateTimeFormatter NOW_MINUTE = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    private static final DateTimeFormatter NOW_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final TraceBatchMapper batchMapper;
    private final TraceReportMapper reportMapper;
    private final TraceReportItemMapper reportItemMapper;

    public PageResult<TraceBatch> listBatches(String keyword, String crop, String status, String startDate,
                                              String endDate, int page, int pageSize, String tenantId) {
        LambdaQueryWrapper<TraceBatch> wrapper = new LambdaQueryWrapper<TraceBatch>()
                .eq(TraceBatch::getTenantId, tenantId);
        String word = trim(keyword);
        if (!word.isEmpty()) {
            wrapper.and(w -> w.like(TraceBatch::getBatchNo, word).or().like(TraceBatch::getCrop, word));
        }
        String cropValue = trim(crop);
        if (!cropValue.isEmpty()) {
            wrapper.eq(TraceBatch::getCrop, cropValue);
        }
        String statusValue = trim(status);
        if (!statusValue.isEmpty()) {
            wrapper.eq(TraceBatch::getStatus, statusValue);
        }
        String start = trim(startDate);
        if (!start.isEmpty()) {
            wrapper.ge(TraceBatch::getHarvestDate, start);
        }
        String end = trim(endDate);
        if (!end.isEmpty()) {
            wrapper.le(TraceBatch::getHarvestDate, end);
        }
        wrapper.orderByDesc(TraceBatch::getId);
        return paginate(batchMapper.selectList(wrapper), page, pageSize);
    }

    @Transactional
    public TraceBatch createBatch(Map<String, Object> body, LoginUser user, String tenantId) {
        String batchNo = text(body, "batchNo");
        String crop = text(body, "crop");
        if (batchNo.isEmpty() || crop.isEmpty()) {
            throw new BizException("批次号与作物不能为空");
        }
        if (batchExists(tenantId, batchNo, null)) {
            throw new BizException("该批次号已存在");
        }
        TraceBatch batch = new TraceBatch();
        batch.setTenantId(tenantId);
        batch.setBatchNo(batchNo);
        batch.setCrop(crop);
        batch.setPlotName(text(body, "plotName"));
        String harvestDate = text(body, "harvestDate");
        batch.setHarvestDate(harvestDate.isEmpty() ? LocalDate.now().format(DATE_FORMAT) : harvestDate);
        Double quantity = toDouble(body == null ? null : body.get("quantity"));
        batch.setQuantity(quantity == null ? 0D : quantity);
        String unit = text(body, "unit");
        batch.setUnit(unit.isEmpty() ? "kg" : unit);
        Integer codeCount = toInteger(body == null ? null : body.get("traceCodeCount"));
        batch.setTraceCodeCount(codeCount == null ? 0 : codeCount);
        String status = text(body, "status");
        batch.setStatus(status.isEmpty() ? "pending" : status);
        batch.setOperator(operatorName(user));
        batch.setCreatedAt(LocalDateTime.now().format(NOW_MINUTE));
        batchMapper.insert(batch);
        return batch;
    }

    public TraceBatch batchDetail(Long id, String tenantId) {
        return findBatch(id, tenantId);
    }

    @Transactional
    public TraceBatch updateBatch(Map<String, Object> body, String tenantId) {
        TraceBatch batch = findBatch(toLong(body == null ? null : body.get("id")), tenantId);
        if (body.containsKey("batchNo") && body.get("batchNo") != null) {
            String batchNo = text(body, "batchNo");
            if (!batchNo.isEmpty() && !batchNo.equals(batch.getBatchNo())) {
                if (batchExists(tenantId, batchNo, batch.getId())) {
                    throw new BizException("该批次号已存在");
                }
                batch.setBatchNo(batchNo);
            }
        }
        if (body.containsKey("crop") && body.get("crop") != null) {
            batch.setCrop(text(body, "crop"));
        }
        if (body.containsKey("plotName") && body.get("plotName") != null) {
            batch.setPlotName(text(body, "plotName"));
        }
        if (body.containsKey("harvestDate") && body.get("harvestDate") != null) {
            batch.setHarvestDate(text(body, "harvestDate"));
        }
        if (body.containsKey("quantity")) {
            Double quantity = toDouble(body.get("quantity"));
            batch.setQuantity(quantity == null ? 0D : quantity);
        }
        if (body.containsKey("unit") && body.get("unit") != null) {
            batch.setUnit(text(body, "unit"));
        }
        if (body.containsKey("traceCodeCount")) {
            Integer codeCount = toInteger(body.get("traceCodeCount"));
            batch.setTraceCodeCount(codeCount == null ? 0 : codeCount);
        }
        if (body.containsKey("status") && body.get("status") != null) {
            batch.setStatus(text(body, "status"));
        }
        // 赋码完成时按采收量补足溯源码数量（每 5 kg 一个码）
        if ("active".equals(batch.getStatus())
                && (batch.getTraceCodeCount() == null || batch.getTraceCodeCount() == 0)) {
            double quantity = batch.getQuantity() == null ? 0D : batch.getQuantity();
            batch.setTraceCodeCount((int) Math.round(quantity / 5));
        }
        batchMapper.updateById(batch);
        return batch;
    }

    @Transactional
    public void deleteBatch(Long id, String tenantId) {
        TraceBatch batch = findBatch(id, tenantId);
        batchMapper.deleteById(batch.getId());
    }

    public PageResult<TraceReport> listReports(String keyword, String conclusion, int page, int pageSize,
                                               String tenantId) {
        LambdaQueryWrapper<TraceReport> wrapper = new LambdaQueryWrapper<TraceReport>()
                .eq(TraceReport::getTenantId, tenantId);
        String word = trim(keyword);
        if (!word.isEmpty()) {
            wrapper.and(w -> w.like(TraceReport::getReportNo, word)
                    .or().like(TraceReport::getBatchNo, word)
                    .or().like(TraceReport::getCrop, word));
        }
        String conclusionValue = trim(conclusion);
        if (!conclusionValue.isEmpty()) {
            wrapper.eq(TraceReport::getConclusion, conclusionValue);
        }
        wrapper.orderByDesc(TraceReport::getId);
        return paginate(reportMapper.selectList(wrapper), page, pageSize);
    }

    public TraceReport reportDetail(Long id, String tenantId) {
        TraceReport report = id == null ? null : reportMapper.selectOne(new LambdaQueryWrapper<TraceReport>()
                .eq(TraceReport::getId, id)
                .eq(TraceReport::getTenantId, tenantId));
        if (report == null) {
            throw new BizException("检测报告不存在", 404);
        }
        report.setItems(reportItemMapper.selectList(new LambdaQueryWrapper<TraceReportItem>()
                .eq(TraceReportItem::getTenantId, tenantId)
                .eq(TraceReportItem::getReportId, report.getId())
                .orderByAsc(TraceReportItem::getSortOrder)));
        return report;
    }

    @Transactional
    public TraceReport createReport(Map<String, Object> body, LoginUser user, String tenantId) {
        String batchNo = text(body, "batchNo");
        String institution = text(body, "institution");
        if (batchNo.isEmpty() || institution.isEmpty()) {
            throw new BizException("批次号与检测机构不能为空");
        }
        TraceBatch batch = batchMapper.selectOne(new LambdaQueryWrapper<TraceBatch>()
                .eq(TraceBatch::getTenantId, tenantId)
                .eq(TraceBatch::getBatchNo, batchNo));
        String reportDate = text(body, "reportDate");
        if (reportDate.isEmpty()) {
            reportDate = LocalDate.now().format(DATE_FORMAT);
        }
        TraceReport report = new TraceReport();
        report.setTenantId(tenantId);
        report.setReportNo(nextReportNo(tenantId, reportDate));
        report.setBatchNo(batchNo);
        String crop = batch == null ? text(body, "crop") : batch.getCrop();
        report.setCrop(crop == null || crop.isEmpty() ? "—" : crop);
        report.setInstitution(institution);
        String inspector = text(body, "inspector");
        report.setInspector(inspector.isEmpty() ? operatorName(user) : inspector);
        String conclusion = text(body, "conclusion");
        report.setConclusion(conclusion.isEmpty() ? "pending" : conclusion);
        report.setReportDate(reportDate);
        report.setCreatedAt(LocalDateTime.now().format(NOW_FORMAT));
        reportMapper.insert(report);

        List<TraceReportItem> items = buildItems(body);
        for (TraceReportItem item : items) {
            item.setTenantId(tenantId);
            item.setReportId(report.getId());
            reportItemMapper.insert(item);
        }
        report.setItems(items);
        return report;
    }

    @Transactional
    public TraceReport updateReport(Map<String, Object> body, String tenantId) {
        TraceReport report = reportDetail(toLong(body == null ? null : body.get("id")), tenantId);
        if (body.containsKey("institution") && !text(body, "institution").isEmpty()) {
            report.setInstitution(text(body, "institution"));
        }
        if (body.containsKey("inspector") && !text(body, "inspector").isEmpty()) {
            report.setInspector(text(body, "inspector"));
        }
        if (body.containsKey("conclusion") && !text(body, "conclusion").isEmpty()) {
            report.setConclusion(text(body, "conclusion"));
        }
        if (body.containsKey("reportDate") && !text(body, "reportDate").isEmpty()) {
            report.setReportDate(text(body, "reportDate"));
        }
        reportMapper.updateById(report);

        if (body.containsKey("items")) {
            List<TraceReportItem> items = buildItems(body);
            reportItemMapper.delete(new LambdaQueryWrapper<TraceReportItem>()
                    .eq(TraceReportItem::getTenantId, tenantId)
                    .eq(TraceReportItem::getReportId, report.getId()));
            for (TraceReportItem item : items) {
                item.setTenantId(tenantId);
                item.setReportId(report.getId());
                reportItemMapper.insert(item);
            }
            report.setItems(items);
        }
        return report;
    }

    @Transactional
    public void deleteReport(Long id, String tenantId) {
        TraceReport report = id == null ? null : reportMapper.selectOne(new LambdaQueryWrapper<TraceReport>()
                .eq(TraceReport::getId, id)
                .eq(TraceReport::getTenantId, tenantId));
        if (report == null) {
            throw new BizException("检测报告不存在", 404);
        }
        reportItemMapper.delete(new LambdaQueryWrapper<TraceReportItem>()
                .eq(TraceReportItem::getTenantId, tenantId)
                .eq(TraceReportItem::getReportId, report.getId()));
        reportMapper.deleteById(report.getId());
    }

    private TraceBatch findBatch(Long id, String tenantId) {
        TraceBatch batch = id == null ? null : batchMapper.selectOne(new LambdaQueryWrapper<TraceBatch>()
                .eq(TraceBatch::getId, id)
                .eq(TraceBatch::getTenantId, tenantId));
        if (batch == null) {
            throw new BizException("批次不存在", 404);
        }
        return batch;
    }

    private boolean batchExists(String tenantId, String batchNo, Long excludeId) {
        Long count = batchMapper.selectCount(new LambdaQueryWrapper<TraceBatch>()
                .eq(TraceBatch::getTenantId, tenantId)
                .eq(TraceBatch::getBatchNo, batchNo)
                .ne(excludeId != null, TraceBatch::getId, excludeId));
        return count != null && count > 0;
    }

    /** 默认检测项目：毒死蜱、克百威、铅（Pb）；优先使用提交的 items 明细 */
    private List<TraceReportItem> buildItems(Map<String, Object> body) {
        Object rawItems = body == null ? null : body.get("items");
        if (rawItems instanceof List<?> list && !list.isEmpty()) {
            List<TraceReportItem> submitted = new ArrayList<>();
            int sort = 1;
            for (Object raw : list) {
                if (!(raw instanceof Map<?, ?> row)) {
                    continue;
                }
                String name = value(row.get("name"));
                if (name.isEmpty()) {
                    continue;
                }
                String result = value(row.get("result"));
                String limit = value(row.get("limit"));
                if (limit.isEmpty()) {
                    limit = value(row.get("limitValue"));
                }
                String unit = value(row.get("unit"));
                submitted.add(item(sort++, name,
                        result.isEmpty() ? "0.010" : result,
                        limit.isEmpty() ? "≤ 0.05" : limit,
                        unit.isEmpty() ? "mg/kg" : unit));
            }
            if (!submitted.isEmpty()) {
                return submitted;
            }
        }
        String project = text(body, "project");
        String result = text(body, "result");
        String limit = text(body, "limit");
        if (limit.isEmpty()) {
            limit = text(body, "limitValue");
        }
        String unit = text(body, "unit");
        List<TraceReportItem> items = new ArrayList<>();
        items.add(item(1, project.isEmpty() ? "毒死蜱" : project,
                result.isEmpty() ? "0.010" : result,
                limit.isEmpty() ? "≤ 0.05" : limit,
                unit.isEmpty() ? "mg/kg" : unit));
        items.add(item(2, "克百威", "0.008", "≤ 0.02", "mg/kg"));
        items.add(item(3, "铅（Pb）", "0.021", "≤ 0.1", "mg/kg"));
        return items;
    }

    private static String value(Object raw) {
        return raw == null ? "" : String.valueOf(raw).trim();
    }

    private TraceReportItem item(int sort, String name, String result, String limit, String unit) {
        TraceReportItem item = new TraceReportItem();
        item.setName(name);
        item.setResult(result);
        item.setLimitValue(limit);
        item.setUnit(unit);
        item.setSortOrder(sort);
        return item;
    }

    private String nextReportNo(String tenantId, String reportDate) {
        String compact = reportDate.replace("-", "");
        String prefix = "R" + (compact.isEmpty() ? LocalDate.now().format(DATE_KEY) : compact);
        List<TraceReport> sameDay = reportMapper.selectList(new LambdaQueryWrapper<TraceReport>()
                .eq(TraceReport::getTenantId, tenantId)
                .likeRight(TraceReport::getReportNo, prefix));
        int max = 0;
        for (TraceReport report : sameDay) {
            String no = report.getReportNo();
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

    private static <T> PageResult<T> paginate(List<T> all, int page, int pageSize) {
        int current = Math.max(page, 1);
        int size = Math.max(pageSize, 1);
        long start = (long) (current - 1) * size;
        int from = (int) Math.min(start, all.size());
        int to = Math.min(from + size, all.size());
        return PageResult.of(all.subList(from, to), all.size(), current, size);
    }

    private static String operatorName(LoginUser user) {
        if (user == null) {
            return "";
        }
        String realName = user.getRealName();
        return realName == null || realName.isBlank() ? user.getUsername() : realName;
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

    private static Long toLong(Object value) {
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

    private static Double toDouble(Object value) {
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

    private static Integer toInteger(Object value) {
        Double number = toDouble(value);
        return number == null ? null : (int) Math.round(number);
    }
}
