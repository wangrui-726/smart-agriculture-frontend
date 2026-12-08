package com.wangrui.agri.module.mobile.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.wangrui.agri.common.BizException;
import com.wangrui.agri.module.farm.entity.FarmPlan;
import com.wangrui.agri.module.farm.entity.FarmPlanCheckin;
import com.wangrui.agri.module.farm.mapper.FarmPlanCheckinMapper;
import com.wangrui.agri.module.farm.mapper.FarmPlanMapper;
import com.wangrui.agri.module.mobile.entity.MobileAlert;
import com.wangrui.agri.module.mobile.entity.MobileControlDevice;
import com.wangrui.agri.module.mobile.entity.MobileHarvest;
import com.wangrui.agri.module.mobile.entity.MobileWorkLog;
import com.wangrui.agri.module.mobile.mapper.MobileAlertMapper;
import com.wangrui.agri.module.mobile.mapper.MobileControlDeviceMapper;
import com.wangrui.agri.module.mobile.mapper.MobileHarvestMapper;
import com.wangrui.agri.module.mobile.mapper.MobileWorkLogMapper;
import com.wangrui.agri.module.trace.entity.TraceBatch;
import com.wangrui.agri.module.trace.mapper.TraceBatchMapper;
import com.wangrui.agri.security.LoginUser;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Pattern;

/**
 * 移动端业务：工作台、环境、工单、地块、设备控制、采收与告警
 */
@Service
@RequiredArgsConstructor
public class MobileService {

    private static final DateTimeFormatter MINUTE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    private static final DateTimeFormatter SECOND_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final DateTimeFormatter BATCH_KEY = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
    private static final Pattern TIME_PATTERN = Pattern.compile("^\\d{2}:\\d{2}$");
    private static final int MAX_PHOTOS = 3;
    /** 约 2MB 图片 Base64 后的字符长度上限 */
    private static final int MAX_PHOTO_CHARS = 2 * 1024 * 1024 * 4 / 3 + 64;

    private final MobileWorkLogMapper workLogMapper;
    private final MobileControlDeviceMapper deviceMapper;
    private final MobileHarvestMapper harvestMapper;
    private final MobileAlertMapper alertMapper;
    private final FarmPlanMapper planMapper;
    private final FarmPlanCheckinMapper checkinMapper;
    private final TraceBatchMapper traceBatchMapper;
    private final JdbcTemplate jdbcTemplate;
    private final ObjectMapper objectMapper;

    /**
     * 移动端工作台，优先读取快照；无快照时按告警与采收数据实时汇总
     */
    public Map<String, Object> dashboard(String tenantId) {
        Map<String, Object> snapshot = readSnapshot(tenantId, "mobile:dashboard");
        if (!snapshot.isEmpty()) {
            snapshot.putIfAbsent("stats", new ArrayList<>());
            snapshot.putIfAbsent("todos", new ArrayList<>());
            snapshot.putIfAbsent("alerts", new ArrayList<>());
            snapshot.putIfAbsent("todayAlertCount", 0);
            return snapshot;
        }

        String today = LocalDate.now().format(DATE_FORMATTER);
        List<MobileAlert> alerts = alertList(tenantId);
        long todayAlertCount = alerts.stream()
                .filter(item -> item.getAlertTime() != null && item.getAlertTime().startsWith(today))
                .count();
        long pendingAlertCount = alerts.stream()
                .filter(item -> !"已处理".equals(item.getStatus()))
                .count();
        Long onlineDevices = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM mobile_control_device WHERE tenant_id = ? AND status = 'online'",
                Long.class, tenantId);
        BigDecimal harvestSum = jdbcTemplate.queryForObject(
                "SELECT COALESCE(SUM(yield_amount), 0) FROM mobile_harvest WHERE tenant_id = ? AND harvest_date = ?",
                BigDecimal.class, tenantId, today);

        List<Map<String, Object>> stats = new ArrayList<>();
        stats.add(stat("在线设备", (onlineDevices == null ? 0 : onlineDevices) + " 台"));
        stats.add(stat("待处理告警", pendingAlertCount + " 条"));
        stats.add(stat("今日告警", todayAlertCount + " 条"));
        stats.add(stat("今日采收", (harvestSum == null ? BigDecimal.ZERO : harvestSum) + " kg"));

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("stats", stats);
        result.put("todos", new ArrayList<>());
        result.put("alerts", alerts.stream().limit(5).map(this::alertView).toList());
        result.put("todayAlertCount", todayAlertCount);
        return result;
    }

    public Map<String, Object> env(String tenantId) {
        Map<String, Object> snapshot = readSnapshot(tenantId, "mobile:env");
        if (snapshot.isEmpty()) {
            return defaultEnv();
        }
        snapshot.putIfAbsent("updateTime", LocalDateTime.now().format(MINUTE_FORMATTER));
        snapshot.putIfAbsent("metrics", defaultMetrics());
        return snapshot;
    }

    /**
     * 刷新环境数据：各指标在当前值基础上做 ±2% 抖动，并回写快照
     */
    @Transactional
    public Map<String, Object> refreshEnv(String tenantId) {
        Map<String, Object> snapshot = readSnapshot(tenantId, "mobile:env");
        if (snapshot.isEmpty()) {
            snapshot = defaultEnv();
        }
        List<Map<String, Object>> nextMetrics = new ArrayList<>();
        for (Map<String, Object> metric : metricsOf(snapshot)) {
            Map<String, Object> next = new LinkedHashMap<>(metric);
            double current = numberValue(next.get("value"), 0D);
            int precision = (int) numberValue(next.get("precision"), 1D);
            double amplitude = Math.max(Math.abs(current) * 0.02, 0.1);
            double jitter = current + (Math.random() * 2 - 1) * amplitude;
            double minimum = Math.pow(10, -precision);
            next.put("value", Math.max(minimum, round(jitter, precision)));
            nextMetrics.add(next);
        }
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("updateTime", LocalDateTime.now().format(SECOND_FORMATTER));
        result.put("metrics", nextMetrics);
        writeSnapshot(tenantId, "mobile:env", result);
        return result;
    }

    public Map<String, Object> videos(String tenantId) {
        Map<String, Object> snapshot = readSnapshot(tenantId, "mobile:videos");
        snapshot.putIfAbsent("cameras", new ArrayList<>());
        snapshot.putIfAbsent("snapshotImage", "");
        return snapshot;
    }

    /**
     * 打卡记录查询：按租户、任务与当前用户回查已持久化的打卡数据
     */
    public Map<String, Object> punches(String tenantId, String owner, Long planId) {
        List<FarmPlanCheckin> records = checkinMapper.selectList(new LambdaQueryWrapper<FarmPlanCheckin>()
                .eq(FarmPlanCheckin::getTenantId, tenantId)
                .eq(planId != null, FarmPlanCheckin::getPlanId, planId)
                .eq(owner != null && !owner.isBlank(), FarmPlanCheckin::getOwner, owner)
                .orderByDesc(FarmPlanCheckin::getId));
        List<Map<String, Object>> rows = new ArrayList<>();
        for (FarmPlanCheckin record : records) {
            Map<String, Object> view = new LinkedHashMap<>();
            view.put("id", record.getId());
            view.put("planId", record.getPlanId());
            view.put("punchTime", record.getTime());
            view.put("owner", record.getOwner());
            view.put("location", record.getLocation());
            view.put("note", record.getNote());
            view.put("photo", record.getPhoto());
            view.put("photos", record.getPhotosJson());
            rows.add(view);
        }
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("list", rows);
        result.put("records", rows);
        result.put("total", rows.size());
        return result;
    }

    /** 移动端工单列表，按当前租户返回真实农事计划 */
    public Map<String, Object> taskList(String tenantId) {
        List<FarmPlan> plans = planMapper.selectList(new LambdaQueryWrapper<FarmPlan>()
                .eq(FarmPlan::getTenantId, tenantId)
                .orderByDesc(FarmPlan::getId));
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("list", plans);
        result.put("records", result.get("list"));
        result.put("total", plans.size());
        return result;
    }

    public FarmPlan taskDetail(String tenantId, Long id) {
        return findPlan(tenantId, id);
    }

    /**
     * 工单详情，workLogs 合并数据库最新工时记录与快照记录
     */
    public Map<String, Object> task(String tenantId, Long userId) {
        Map<String, Object> snapshot = readSnapshot(tenantId, "mobile:task");
        snapshot.putIfAbsent("task", new LinkedHashMap<String, Object>());
        snapshot.putIfAbsent("steps", new ArrayList<>());

        List<MobileWorkLog> logs = workLogMapper.selectList(new LambdaQueryWrapper<MobileWorkLog>()
                .eq(MobileWorkLog::getTenantId, tenantId)
                .eq(userId != null, MobileWorkLog::getUserId, userId)
                .orderByDesc(MobileWorkLog::getId)
                .last("limit 10"));
        List<Map<String, Object>> dbLogs = logs.stream().map(this::workLogView).toList();
        snapshot.put("workLogs", mergeWorkLogs(dbLogs, snapshot.get("workLogs")));
        return snapshot;
    }

    /**
     * 工时登记：按 taskNo + 租户定位真实工单，结束时间必须晚于开始时间，工时由服务端计算
     */
    @Transactional
    public Map<String, Object> addWorkLog(String tenantId, Long userId, Map<String, Object> body) {
        FarmPlan plan = findPlanByNo(tenantId, text(body.get("taskNo")));
        String start = text(body.get("start"));
        String end = text(body.get("end"));
        if (!TIME_PATTERN.matcher(start).matches() || !TIME_PATTERN.matcher(end).matches()) {
            throw new BizException("请输入 HH:mm 格式的时间");
        }
        int startMinutes = minutesOf(start);
        int endMinutes = minutesOf(end);
        if (endMinutes <= startMinutes) {
            throw new BizException("结束时间需晚于开始时间");
        }
        BigDecimal hours = BigDecimal.valueOf(endMinutes - startMinutes)
                .divide(BigDecimal.valueOf(60), 2, RoundingMode.HALF_UP);

        MobileWorkLog record = new MobileWorkLog();
        record.setTenantId(tenantId);
        record.setUserId(userId);
        record.setPlanId(plan.getId());
        record.setWorkDate(LocalDate.now().format(DATE_FORMATTER));
        record.setStartTime(start);
        record.setEndTime(end);
        record.setHours(hours);
        record.setCreatedAt(LocalDateTime.now().format(SECOND_FORMATTER));
        workLogMapper.insert(record);
        return workLogView(record);
    }

    public Map<String, Object> workLogs(String tenantId, Long userId, Integer page, Integer pageSize) {
        List<MobileWorkLog> logs = workLogMapper.selectList(new LambdaQueryWrapper<MobileWorkLog>()
                .eq(MobileWorkLog::getTenantId, tenantId)
                .eq(userId != null, MobileWorkLog::getUserId, userId)
                .orderByDesc(MobileWorkLog::getId));
        int current = page == null || page < 1 ? 1 : page;
        int size = pageSize == null || pageSize < 1 ? 10 : pageSize;
        int from = Math.min((current - 1) * size, logs.size());
        int to = Math.min(from + size, logs.size());
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("list", logs.subList(from, to).stream().map(this::workLogView).toList());
        result.put("records", result.get("list"));
        result.put("total", logs.size());
        result.put("page", current);
        result.put("pageSize", size);
        return result;
    }

    public Map<String, Object> workLogDetail(String tenantId, Long id) {
        return workLogView(requireWorkLog(tenantId, id));
    }

    @Transactional
    public Map<String, Object> updateWorkLog(String tenantId, Map<String, Object> body) {
        MobileWorkLog record = requireWorkLog(tenantId, longValue(body.get("id")));
        String start = text(body.containsKey("start") ? body.get("start") : record.getStartTime());
        String end = text(body.containsKey("end") ? body.get("end") : record.getEndTime());
        if (!TIME_PATTERN.matcher(start).matches() || !TIME_PATTERN.matcher(end).matches()) {
            throw new BizException("请输入 HH:mm 格式的时间");
        }
        int startMinutes = minutesOf(start);
        int endMinutes = minutesOf(end);
        if (endMinutes <= startMinutes) {
            throw new BizException("结束时间需晚于开始时间");
        }
        record.setStartTime(start);
        record.setEndTime(end);
        record.setHours(BigDecimal.valueOf(endMinutes - startMinutes)
                .divide(BigDecimal.valueOf(60), 2, RoundingMode.HALF_UP));
        workLogMapper.updateById(record);
        return workLogView(record);
    }

    @Transactional
    public void deleteWorkLog(String tenantId, Long id) {
        workLogMapper.deleteById(requireWorkLog(tenantId, id).getId());
    }

    /**
     * 现场打卡：校验任务与照片后写入 farm_plan_checkin，保留计划、人员、时间与照片
     */
    @Transactional
    public Map<String, Object> punch(String tenantId, LoginUser user, Map<String, Object> body) {
        FarmPlan plan = findPlanByNo(tenantId, text(body.get("taskNo")));
        List<String> photos = photoList(body.get("photos"));
        if (photos.isEmpty()) {
            throw new BizException("请先拍照上传执行照片");
        }
        String now = LocalDateTime.now().format(SECOND_FORMATTER);
        String owner = user.getRealName() == null || user.getRealName().isBlank()
                ? user.getUsername() : user.getRealName();

        FarmPlanCheckin checkin = new FarmPlanCheckin();
        checkin.setTenantId(tenantId);
        checkin.setPlanId(plan.getId());
        checkin.setTime(now);
        checkin.setOwner(owner);
        checkin.setLocation(text(body.get("location")));
        checkin.setNote(text(body.get("note")));
        checkin.setPhoto(photos.get(0));
        checkin.setPhotosJson(writeJson(photos));
        checkin.setCreatedAt(now);
        checkinMapper.insert(checkin);

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("id", checkin.getId());
        result.put("taskNo", plan.getOrderNo());
        result.put("planId", plan.getId());
        result.put("punchTime", now);
        result.put("owner", owner);
        result.put("photos", photos);
        return result;
    }

    public Map<String, Object> parcels(String tenantId) {
        Map<String, Object> snapshot = readSnapshot(tenantId, "mobile:parcels");
        snapshot.putIfAbsent("list", new ArrayList<>());
        snapshot.putIfAbsent("envByParcel", new LinkedHashMap<String, Object>());
        return snapshot;
    }

    public Map<String, Object> controlDevices(String tenantId) {
        List<MobileControlDevice> devices = deviceMapper.selectList(new LambdaQueryWrapper<MobileControlDevice>()
                .eq(MobileControlDevice::getTenantId, tenantId)
                .orderByAsc(MobileControlDevice::getId));
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("list", devices);
        result.put("records", result.get("list"));
        return result;
    }

    @Transactional
    public MobileControlDevice switchDevice(String tenantId, Map<String, Object> body) {
        Long id = longValue(body.get("id"));
        MobileControlDevice device = id == null ? null : deviceMapper.selectById(id);
        if (device == null || !tenantId.equals(device.getTenantId())) {
            throw new BizException("设备不存在", 404);
        }
        if (!"online".equalsIgnoreCase(device.getStatus())) {
            throw new BizException(device.getName() + " 已离线");
        }
        device.setRunning(booleanValue(body.get("running")));
        device.setUpdatedAt(LocalDateTime.now().format(SECOND_FORMATTER));
        deviceMapper.updateById(device);
        return device;
    }

    /**
     * 批量控制在线设备，离线设备自动跳过
     */
    @Transactional
    public Map<String, Object> batchControl(String tenantId, Map<String, Object> body) {
        boolean running = booleanValue(body.get("running"));
        List<MobileControlDevice> targets = deviceMapper.selectList(new LambdaQueryWrapper<MobileControlDevice>()
                .eq(MobileControlDevice::getTenantId, tenantId)
                .eq(MobileControlDevice::getStatus, "online"));
        if (targets.isEmpty()) {
            throw new BizException("当前没有在线设备");
        }
        String now = LocalDateTime.now().format(SECOND_FORMATTER);
        for (MobileControlDevice device : targets) {
            device.setRunning(running);
            device.setUpdatedAt(now);
            deviceMapper.updateById(device);
        }
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("count", targets.size());
        return result;
    }

    @Transactional
    public Map<String, Object> createHarvest(String tenantId, Long userId, Map<String, Object> body) {
        String crop = text(body.get("crop"));
        String parcel = text(body.get("parcel"));
        String date = text(body.get("date"));
        BigDecimal yieldAmount = decimalValue(body.get("yield"));
        String grade = text(body.get("grade")).toUpperCase(Locale.ROOT);
        if (crop.isEmpty() || parcel.isEmpty() || date.isEmpty()) {
            throw new BizException("采收登记信息不完整");
        }
        if (yieldAmount == null || yieldAmount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BizException("请输入正确的产量");
        }
        if (!List.of("A", "B", "C").contains(grade)) {
            throw new BizException("品级不合法");
        }

        Object photos = body.get("photos");
        MobileHarvest record = new MobileHarvest();
        record.setTenantId(tenantId);
        record.setUserId(userId);
        record.setCrop(crop);
        record.setParcel(parcel);
        record.setHarvestDate(date);
        record.setYieldAmount(yieldAmount);
        record.setGrade(grade);
        record.setRemark(text(body.get("remark")));
        record.setPhotosJson(writeJson(photos instanceof List<?> ? photos : List.of()));
        record.setCreatedAt(LocalDateTime.now().format(SECOND_FORMATTER));
        harvestMapper.insert(record);

        // 采收成功后在同一事务内生成溯源批次，避免出现无档案的采收记录
        String batchNo = "MH" + LocalDateTime.now().format(BATCH_KEY)
                + String.format("%03d", System.currentTimeMillis() % 1000);
        TraceBatch batch = new TraceBatch();
        batch.setTenantId(tenantId);
        batch.setBatchNo(batchNo);
        batch.setCrop(crop);
        batch.setPlotName(parcel);
        batch.setHarvestDate(date);
        batch.setQuantity(yieldAmount.doubleValue());
        batch.setUnit("kg");
        batch.setTraceCodeCount(Math.max(1, yieldAmount.divide(BigDecimal.valueOf(5), 0, RoundingMode.HALF_UP).intValue()));
        batch.setStatus("pending");
        batch.setOperator("移动端登记");
        batch.setCreatedAt(LocalDateTime.now().format(SECOND_FORMATTER));
        traceBatchMapper.insert(batch);

        record.setBatchNo(batchNo);
        harvestMapper.updateById(record);
        return harvestView(record);
    }

    public Map<String, Object> harvests(String tenantId, Long userId, Integer page, Integer pageSize) {
        List<MobileHarvest> records = harvestMapper.selectList(new LambdaQueryWrapper<MobileHarvest>()
                .eq(MobileHarvest::getTenantId, tenantId)
                .eq(userId != null, MobileHarvest::getUserId, userId)
                .orderByDesc(MobileHarvest::getId));
        int current = page == null || page < 1 ? 1 : page;
        int size = pageSize == null || pageSize < 1 ? 10 : pageSize;
        int from = Math.min((current - 1) * size, records.size());
        int to = Math.min(from + size, records.size());
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("list", records.subList(from, to).stream().map(this::harvestView).toList());
        result.put("records", result.get("list"));
        result.put("total", records.size());
        result.put("page", current);
        result.put("pageSize", size);
        return result;
    }

    public Map<String, Object> harvestDetail(String tenantId, Long id) {
        return harvestView(requireHarvest(tenantId, id));
    }

    @Transactional
    public Map<String, Object> updateHarvest(String tenantId, Map<String, Object> body) {
        MobileHarvest record = requireHarvest(tenantId, longValue(body.get("id")));
        if (body.containsKey("crop") && !text(body.get("crop")).isEmpty()) {
            record.setCrop(text(body.get("crop")));
        }
        if (body.containsKey("parcel") && !text(body.get("parcel")).isEmpty()) {
            record.setParcel(text(body.get("parcel")));
        }
        if (body.containsKey("date") && !text(body.get("date")).isEmpty()) {
            record.setHarvestDate(text(body.get("date")));
        }
        if (body.containsKey("yield")) {
            BigDecimal yieldAmount = decimalValue(body.get("yield"));
            if (yieldAmount == null || yieldAmount.compareTo(BigDecimal.ZERO) <= 0) {
                throw new BizException("请输入正确的产量");
            }
            record.setYieldAmount(yieldAmount);
        }
        if (body.containsKey("grade")) {
            String grade = text(body.get("grade")).toUpperCase(Locale.ROOT);
            if (!List.of("A", "B", "C").contains(grade)) {
                throw new BizException("品级不合法");
            }
            record.setGrade(grade);
        }
        if (body.containsKey("remark")) {
            record.setRemark(text(body.get("remark")));
        }
        if (body.containsKey("photos")) {
            Object photos = body.get("photos");
            record.setPhotosJson(writeJson(photos instanceof List<?> ? photos : List.of()));
        }
        harvestMapper.updateById(record);
        return harvestView(record);
    }

    @Transactional
    public void deleteHarvest(String tenantId, Long id) {
        harvestMapper.deleteById(requireHarvest(tenantId, id).getId());
    }

    public Map<String, Object> alerts(String tenantId) {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("list", alertList(tenantId).stream().map(this::alertView).toList());
        result.put("records", result.get("list"));
        return result;
    }

    @Transactional
    public Map<String, Object> handleAlert(String tenantId, Map<String, Object> body) {
        Long id = longValue(body.get("id"));
        MobileAlert alert = id == null ? null : alertMapper.selectById(id);
        if (alert == null || !tenantId.equals(alert.getTenantId())) {
            throw new BizException("告警不存在", 404);
        }
        alert.setStatus("已处理");
        alert.setHandledAt(LocalDateTime.now().format(SECOND_FORMATTER));
        alertMapper.updateById(alert);
        return alertView(alert);
    }

    public Map<String, Object> profileSummary(String tenantId) {
        Map<String, Object> snapshot = readSnapshot(tenantId, "mobile:profile");
        return snapshot.isEmpty() ? new LinkedHashMap<>() : snapshot;
    }

    private List<MobileAlert> alertList(String tenantId) {
        return alertMapper.selectList(new LambdaQueryWrapper<MobileAlert>()
                .eq(MobileAlert::getTenantId, tenantId)
                .orderByDesc(MobileAlert::getAlertTime)
                .orderByDesc(MobileAlert::getId));
    }

    private Map<String, Object> alertView(MobileAlert alert) {
        Map<String, Object> view = new LinkedHashMap<>();
        view.put("id", alert.getId());
        view.put("title", alert.getTitle());
        view.put("time", alert.getAlertTime());
        view.put("device", alert.getDevice());
        view.put("plot", alert.getPlot());
        view.put("content", alert.getContent());
        view.put("level", alert.getLevel());
        view.put("type", alert.getType());
        view.put("status", alert.getStatus());
        return view;
    }

    private Map<String, Object> workLogView(MobileWorkLog log) {
        Map<String, Object> view = new LinkedHashMap<>();
        view.put("id", log.getId());
        view.put("planId", log.getPlanId());
        view.put("date", log.getWorkDate());
        view.put("start", log.getStartTime());
        view.put("end", log.getEndTime());
        view.put("hours", log.getHours());
        return view;
    }

    private Map<String, Object> harvestView(MobileHarvest harvest) {
        Map<String, Object> view = new LinkedHashMap<>();
        view.put("id", harvest.getId());
        view.put("batchNo", harvest.getBatchNo());
        view.put("crop", harvest.getCrop());
        view.put("parcel", harvest.getParcel());
        view.put("date", harvest.getHarvestDate());
        view.put("yield", harvest.getYieldAmount());
        view.put("grade", harvest.getGrade());
        view.put("remark", harvest.getRemark());
        view.put("photos", readJsonList(harvest.getPhotosJson()));
        view.put("createdAt", harvest.getCreatedAt());
        return view;
    }

    /**
     * 按日期、起止时间与工时去重，避免快照记录与数据库记录重复展示
     */
    private List<Object> mergeWorkLogs(List<Map<String, Object>> dbLogs, Object snapshotLogs) {
        Map<String, Object> merged = new LinkedHashMap<>();
        for (Map<String, Object> log : dbLogs) {
            merged.putIfAbsent(workLogKey(log), log);
        }
        if (snapshotLogs instanceof List<?> list) {
            for (Object item : list) {
                if (item instanceof Map<?, ?> raw) {
                    Map<String, Object> log = new LinkedHashMap<>();
                    raw.forEach((key, value) -> log.put(String.valueOf(key), value));
                    merged.putIfAbsent(workLogKey(log), log);
                }
            }
        }
        return new ArrayList<>(merged.values());
    }

    private String workLogKey(Map<String, Object> log) {
        return log.get("date") + "|" + log.get("start") + "|" + log.get("end") + "|" + log.get("hours");
    }

    private Map<String, Object> defaultEnv() {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("updateTime", LocalDateTime.now().format(MINUTE_FORMATTER));
        result.put("metrics", defaultMetrics());
        return result;
    }

    private List<Map<String, Object>> defaultMetrics() {
        List<Map<String, Object>> metrics = new ArrayList<>();
        metrics.add(metric("空气温度", 24.6, 1, "℃", "正常", "success"));
        metrics.add(metric("空气湿度", 61.8, 1, "%RH", "正常", "success"));
        metrics.add(metric("土壤温度", 19.8, 1, "℃", "正常", "success"));
        metrics.add(metric("土壤湿度", 42.5, 1, "%", "偏低", "warning"));
        metrics.add(metric("光照强度", 38.6, 1, "klux", "正常", "success"));
        metrics.add(metric("CO₂ 浓度", 986, 0, "ppm", "偏高", "danger"));
        metrics.add(metric("大气压力", 101.3, 1, "kPa", "正常", "success"));
        metrics.add(metric("风速", 2.4, 1, "m/s", "正常", "success"));
        metrics.add(metric("水体温度", 20.4, 1, "℃", "正常", "success"));
        metrics.add(metric("水体 pH", 6.8, 1, "", "正常", "success"));
        metrics.add(metric("水体 EC", 1.62, 2, "mS/cm", "正常", "success"));
        return metrics;
    }

    private Map<String, Object> metric(String name, double value, int precision, String unit,
                                       String status, String type) {
        Map<String, Object> metric = new LinkedHashMap<>();
        metric.put("name", name);
        metric.put("value", value);
        metric.put("precision", precision);
        metric.put("unit", unit);
        metric.put("status", status);
        metric.put("type", type);
        return metric;
    }

    @SuppressWarnings("unchecked")
    private List<Map<String, Object>> metricsOf(Map<String, Object> data) {
        Object metrics = data.get("metrics");
        if (!(metrics instanceof List<?> list)) {
            return defaultMetrics();
        }
        List<Map<String, Object>> result = new ArrayList<>();
        for (Object item : list) {
            if (item instanceof Map<?, ?> raw) {
                Map<String, Object> copy = new LinkedHashMap<>();
                raw.forEach((key, value) -> copy.put(String.valueOf(key), value));
                result.add(copy);
            }
        }
        return result.isEmpty() ? defaultMetrics() : result;
    }

    private Map<String, Object> stat(String label, String value) {
        Map<String, Object> stat = new LinkedHashMap<>();
        stat.put("label", label);
        stat.put("value", value);
        return stat;
    }

    private double numberValue(Object value, double fallback) {
        return value instanceof Number number ? number.doubleValue() : parseDouble(value, fallback);
    }

    private double parseDouble(Object value, double fallback) {
        if (value == null) {
            return fallback;
        }
        try {
            return Double.parseDouble(String.valueOf(value).trim());
        } catch (NumberFormatException exception) {
            return fallback;
        }
    }

    private double round(double value, int precision) {
        double factor = Math.pow(10, precision);
        return Math.round(value * factor) / factor;
    }

    private BigDecimal decimalValue(Object value) {
        if (value == null) {
            return null;
        }
        try {
            return new BigDecimal(String.valueOf(value).trim());
        } catch (NumberFormatException exception) {
            return null;
        }
    }

    private Long longValue(Object value) {
        if (value instanceof Number number) {
            return number.longValue();
        }
        if (value == null) {
            return null;
        }
        try {
            return Long.parseLong(String.valueOf(value).trim());
        } catch (NumberFormatException exception) {
            return null;
        }
    }

    private boolean booleanValue(Object value) {
        if (value instanceof Boolean bool) {
            return bool;
        }
        return value != null && Boolean.parseBoolean(String.valueOf(value));
    }

    private FarmPlan findPlan(String tenantId, Long id) {
        FarmPlan plan = id == null ? null : planMapper.selectOne(new LambdaQueryWrapper<FarmPlan>()
                .eq(FarmPlan::getId, id)
                .eq(FarmPlan::getTenantId, tenantId));
        if (plan == null) {
            throw new BizException("任务不存在", 404);
        }
        return plan;
    }

    private FarmPlan findPlanByNo(String tenantId, String taskNo) {
        if (taskNo == null || taskNo.isBlank()) {
            throw new BizException("缺少任务编号");
        }
        FarmPlan plan = planMapper.selectOne(new LambdaQueryWrapper<FarmPlan>()
                .eq(FarmPlan::getOrderNo, taskNo)
                .eq(FarmPlan::getTenantId, tenantId));
        if (plan == null) {
            throw new BizException("任务不存在", 404);
        }
        return plan;
    }

    private MobileWorkLog requireWorkLog(String tenantId, Long id) {
        MobileWorkLog record = id == null ? null : workLogMapper.selectOne(new LambdaQueryWrapper<MobileWorkLog>()
                .eq(MobileWorkLog::getId, id)
                .eq(MobileWorkLog::getTenantId, tenantId));
        if (record == null) {
            throw new BizException("工时记录不存在", 404);
        }
        return record;
    }

    private MobileHarvest requireHarvest(String tenantId, Long id) {
        MobileHarvest record = id == null ? null : harvestMapper.selectOne(new LambdaQueryWrapper<MobileHarvest>()
                .eq(MobileHarvest::getId, id)
                .eq(MobileHarvest::getTenantId, tenantId));
        if (record == null) {
            throw new BizException("采收记录不存在", 404);
        }
        return record;
    }

    private List<String> photoList(Object raw) {
        List<String> photos = new ArrayList<>();
        if (!(raw instanceof List<?> list)) {
            return photos;
        }
        for (Object item : list) {
            String value = text(item);
            if (!value.isEmpty()) {
                photos.add(value);
            }
        }
        if (photos.size() > MAX_PHOTOS) {
            throw new BizException("最多上传 " + MAX_PHOTOS + " 张照片");
        }
        for (String photo : photos) {
            if (photo.startsWith("data:") && photo.length() > MAX_PHOTO_CHARS) {
                throw new BizException("单张照片不能超过 2MB");
            }
        }
        return photos;
    }

    private int minutesOf(String time) {
        return Integer.parseInt(time.substring(0, 2)) * 60 + Integer.parseInt(time.substring(3, 5));
    }

    private String text(Object value) {
        return value == null ? "" : String.valueOf(value).trim();
    }

    private Map<String, Object> readSnapshot(String tenantId, String snapshotKey) {
        List<String> payloads = jdbcTemplate.query(
                "SELECT payload FROM stat_snapshot WHERE tenant_id = ? AND snapshot_key = ?",
                (resultSet, rowNum) -> resultSet.getString(1),
                tenantId, snapshotKey);
        if (payloads.isEmpty() || payloads.get(0) == null || payloads.get(0).isBlank()) {
            return new LinkedHashMap<>();
        }
        try {
            return objectMapper.readValue(payloads.get(0), new TypeReference<LinkedHashMap<String, Object>>() {
            });
        } catch (Exception exception) {
            throw new BizException("移动端快照数据解析失败");
        }
    }

    private void writeSnapshot(String tenantId, String snapshotKey, Map<String, Object> payload) {
        try {
            String json = objectMapper.writeValueAsString(payload);
            jdbcTemplate.update(
                    "INSERT INTO stat_snapshot (tenant_id, snapshot_key, payload, updated_at) VALUES (?, ?, ?, ?) "
                            + "ON DUPLICATE KEY UPDATE payload = VALUES(payload), updated_at = VALUES(updated_at)",
                    tenantId, snapshotKey, json, LocalDateTime.now().format(SECOND_FORMATTER));
        } catch (Exception exception) {
            throw new BizException("移动端快照保存失败");
        }
    }

    private String writeJson(Object value) {
        try {
            return objectMapper.writeValueAsString(value);
        } catch (Exception exception) {
            throw new BizException("图片数据序列化失败");
        }
    }

    private List<Object> readJsonList(String json) {
        if (json == null || json.isBlank()) {
            return new ArrayList<>();
        }
        try {
            return objectMapper.readValue(json, new TypeReference<List<Object>>() {
            });
        } catch (Exception exception) {
            return new ArrayList<>();
        }
    }
}
