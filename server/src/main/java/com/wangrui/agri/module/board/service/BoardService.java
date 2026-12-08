package com.wangrui.agri.module.board.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.wangrui.agri.common.BizException;
import com.wangrui.agri.module.board.entity.PestWarning;
import com.wangrui.agri.module.board.entity.StatSnapshot;
import com.wangrui.agri.module.board.mapper.BoardSnapshotMapper;
import com.wangrui.agri.module.board.mapper.PestWarningMapper;
import com.wangrui.agri.module.gis.entity.GisPoi;
import com.wangrui.agri.module.gis.service.GisService;
import com.wangrui.agri.module.system.entity.SysTenant;
import com.wangrui.agri.module.system.mapper.SysTenantMapper;
import com.wangrui.agri.security.LoginUser;
import com.wangrui.agri.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 数据分析看板业务：优先读取 stat_snapshot，缺失时由 GIS / 病虫害数据组装
 */
@Service
@RequiredArgsConstructor
public class BoardService {

    private static final List<String> HOURS = List.of(
            "00:00", "02:00", "04:00", "06:00", "08:00", "10:00",
            "12:00", "14:00", "16:00", "18:00", "20:00", "22:00");

    private final GisService gisService;
    private final PestWarningMapper pestWarningMapper;
    private final SysTenantMapper tenantMapper;
    private final BoardSnapshotMapper snapshotMapper;
    private final ObjectMapper objectMapper;

    /**
     * 数据分析总览
     */
    public Map<String, Object> overview(String tenantId) {
        SysTenant tenant = tenantMapper.selectById(tenantId);
        if (tenant == null) {
            throw new BizException("租户不存在", 404);
        }
        Map<String, Object> result = new LinkedHashMap<>();
        Map<String, Object> tenantInfo = new LinkedHashMap<>();
        tenantInfo.put("id", tenant.getId());
        tenantInfo.put("name", tenant.getName());
        tenantInfo.put("code", tenant.getCode());
        result.put("tenant", tenantInfo);

        Map<String, Object> snapshot = readSnapshot(tenantId, "board:overview");
        if (snapshot != null) {
            result.putAll(snapshot);
            return result;
        }
        result.putAll(buildOverview(tenantId));
        return result;
    }

    /**
     * 工作台首页
     */
    public Map<String, Object> home(String tenantId) {
        Map<String, Object> snapshot = readSnapshot(tenantId, "board:home");
        if (snapshot != null) {
            return snapshot;
        }
        Map<String, Object> gis = gisService.overview(tenantId);
        List<PestWarning> warnings = pestWarnings(tenantId);
        List<Map<String, Object>> todos = new ArrayList<>();
        List<Map<String, Object>> alerts = new ArrayList<>();
        warnings.stream().filter(item -> "pending".equals(item.getStatus())).limit(5).forEach(item -> {
            Map<String, Object> todo = new LinkedHashMap<>();
            todo.put("id", item.getId());
            todo.put("title", item.getPestName() + " · " + item.getPlotName() + " 处置");
            todo.put("time", item.getTime());
            todo.put("owner", item.getHandler() == null || item.getHandler().isBlank()
                    ? "待分派" : item.getHandler());
            todo.put("level", "high".equals(item.getLevel()) ? "紧急" : "普通");
            todos.add(todo);
        });
        warnings.stream().limit(5).forEach(item -> {
            Map<String, Object> alarm = new LinkedHashMap<>();
            alarm.put("id", item.getId());
            alarm.put("time", item.getTime());
            alarm.put("device", item.getPlotName());
            alarm.put("content", item.getPestName() + "：" + item.getAdvice());
            alarm.put("level", levelText(item.getLevel()));
            alarm.put("status", "handled".equals(item.getStatus()) ? "已处理" : "未处理");
            alarm.put("type", item.getType());
            alerts.add(alarm);
        });

        String today = LocalDate.now().toString();
        long todayAlerts = warnings.stream()
                .filter(item -> item.getTime() != null && item.getTime().startsWith(today))
                .count();
        List<Map<String, Object>> plots = mapList(gis.get("plots"));
        double harvest = plots.stream()
                .mapToDouble(item -> {
                    Double value = toDouble(item.get("yield"));
                    return value == null ? 0 : value;
                })
                .sum();

        Map<String, Object> stats = new LinkedHashMap<>();
        stats.put("onlineDevices", sensorOnline(gis));
        stats.put("todayAlerts", (int) todayAlerts);
        stats.put("todoCount", todos.size());
        stats.put("todayHarvest", String.format("%.1f", harvest));

        Map<String, Object> trend = new LinkedHashMap<>();
        trend.put("categories", List.of("00:00", "04:00", "08:00", "12:00", "16:00", "20:00", "24:00"));
        trend.put("temperature", List.of(18.5, 17.8, 21.6, 28.4, 33.2, 24.8, 20.6));
        trend.put("humidity", List.of(72, 76, 68, 55, 48, 60, 70));

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("stats", stats);
        result.put("todos", todos);
        result.put("alerts", alerts);
        result.put("trend", trend);
        result.put("alertTypes", alertTypes(warnings));
        return result;
    }

    /**
     * 作物长势分析
     */
    public Map<String, Object> growth(String tenantId, String plot, String crop) {
        Map<String, Object> snapshot = readSnapshot(tenantId, "board:growth");
        Map<String, Object> data = snapshot == null ? buildGrowth(tenantId) : snapshot;
        if ((plot != null && !plot.isBlank()) || (crop != null && !crop.isBlank())) {
            applyGrowthScale(data, plot, crop);
        }
        return data;
    }

    /**
     * 病虫害预警分析
     */
    public Map<String, Object> pest(String tenantId, String keyword, String type, String level,
                                    Integer page, Integer pageSize) {
        String search = keyword == null ? "" : keyword.trim();
        String typeFilter = type == null ? "" : type.trim();
        String levelFilter = level == null ? "" : level.trim();
        List<PestWarning> all = pestWarnings(tenantId);
        List<PestWarning> filtered = all.stream()
                .filter(item -> search.isEmpty()
                        || contains(item.getPestName(), search)
                        || contains(item.getPlotName(), search))
                .filter(item -> typeFilter.isEmpty() || typeFilter.equals(item.getType()))
                .filter(item -> levelFilter.isEmpty() || levelFilter.equals(item.getLevel()))
                .toList();

        Map<String, Object> stats = new LinkedHashMap<>();
        stats.put("total", filtered.size());
        stats.put("high", filtered.stream().filter(item -> "high".equals(item.getLevel())).count());
        stats.put("pending", filtered.stream().filter(item -> "pending".equals(item.getStatus())).count());
        long handled = filtered.stream().filter(item -> "handled".equals(item.getStatus())).count();
        stats.put("handledRate", filtered.isEmpty() ? 0 : Math.round(handled * 100.0 / filtered.size()));

        Map<String, Integer> counts = new LinkedHashMap<>();
        for (PestWarning item : filtered) {
            counts.merge(item.getPestName(), 1, Integer::sum);
        }
        List<Map<String, Object>> distribution = new ArrayList<>();
        counts.forEach((name, value) -> {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("name", name);
            item.put("value", value);
            distribution.add(item);
        });

        Map<String, Object> trend = new LinkedHashMap<>();
        List<String> dates = new ArrayList<>();
        List<Long> values = new ArrayList<>();
        for (int index = 6; index >= 0; index--) {
            String date = LocalDate.now().minusDays(index).toString();
            dates.add(date);
            values.add(all.stream()
                    .filter(item -> item.getTime() != null && item.getTime().startsWith(date))
                    .count());
        }
        trend.put("dates", dates);
        trend.put("data", values);

        int current = page == null || page < 1 ? 1 : page;
        int size = pageSize == null || pageSize < 1 ? 10 : pageSize;
        int from = Math.min((current - 1) * size, filtered.size());
        int to = Math.min(from + size, filtered.size());

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("stats", stats);
        result.put("trend", trend);
        result.put("distribution", distribution);
        result.put("list", new ArrayList<>(filtered.subList(from, to)));
        result.put("records", result.get("list"));
        result.put("total", filtered.size());
        result.put("page", current);
        result.put("pageSize", size);
        return result;
    }

    /**
     * 处置病虫害预警
     */
    @Transactional
    public PestWarning handlePest(String tenantId, Map<String, Object> body) {
        if (body == null || body.get("id") == null) {
            throw new BizException("缺少预警ID");
        }
        PestWarning record = pestWarningMapper.selectOne(new LambdaQueryWrapper<PestWarning>()
                .eq(PestWarning::getId, String.valueOf(body.get("id")))
                .eq(PestWarning::getTenantId, tenantId));
        if (record == null) {
            throw new BizException("预警记录不存在", 404);
        }
        LoginUser user = SecurityUtils.requireUser();
        String handler = user.getRealName() == null || user.getRealName().isBlank()
                ? user.getUsername()
                : user.getRealName();
        record.setStatus("handled");
        record.setHandler(handler);
        pestWarningMapper.updateById(record);
        return record;
    }

    private Map<String, Object> buildOverview(String tenantId) {
        Map<String, Object> gis = gisService.overview(tenantId);
        List<Map<String, Object>> plots = mapList(gis.get("plots"));
        Map<String, Object> gisStats = mapOf(gis.get("stats"));
        double area = gisStats == null ? 0 : number(gisStats.get("area"));
        int sensorOnline = sensorOnline(gis);
        List<PestWarning> warnings = pestWarnings(tenantId);
        long pending = warnings.stream().filter(item -> "pending".equals(item.getStatus())).count();

        List<Map<String, Object>> kpis = new ArrayList<>();
        kpis.add(kpi("area", "园区总面积", round1(area), "亩", "MapLocation", 4.2, "blue"));
        kpis.add(kpi("device", "在线设备", sensorOnline, "台", "Cpu", 2.8, "green"));
        kpis.add(kpi("workorder", "待办工单", pending, "单", "Tickets", -6.5, "orange"));
        kpis.add(kpi("trace", "溯源批次", Math.max(6, plots.size() * 4), "批", "Postcard", 12.5, "purple"));

        Map<String, Object> envTrend = new LinkedHashMap<>();
        envTrend.put("times", HOURS);
        envTrend.put("temperature", wave(23.6, 3.2, 1));
        envTrend.put("humidity", wave(68, 6.5, 3));
        envTrend.put("soil", wave(32.4, 2.4, 5));

        List<Map<String, Object>> devicePie = List.of(
                pie("环境监测", Math.max(1, sensorOnline)),
                pie("智能灌溉", Math.max(2, plots.size() * 2)),
                pie("卷膜控制", Math.max(1, plots.size())),
                pie("视频监控", Math.max(1, plots.size() / 2 + 2)),
                pie("其他设备", 3)
        );

        Map<String, Object> resourceUse = new LinkedHashMap<>();
        List<String> dates = new ArrayList<>();
        for (int index = 6; index >= 0; index--) {
            dates.add(LocalDate.now().minusDays(index).format(DateTimeFormatter.ofPattern("MM-dd")));
        }
        resourceUse.put("dates", dates);
        resourceUse.put("water", List.of(126, 134, 121, 139, 130, 118, 132));
        resourceUse.put("fertilizer", List.of(42, 48, 39, 51, 46, 38, 45));
        resourceUse.put("todayWater", 132);
        resourceUse.put("todayFertilizer", 45);
        resourceUse.put("waterTrend", -3.6);
        resourceUse.put("fertilizerTrend", 4.8);

        Map<String, Object> weather = new LinkedHashMap<>();
        weather.put("text", "多云转晴");
        weather.put("temp", 23.6);
        weather.put("humidity", 68);
        weather.put("wind", "东南风 2 级");
        weather.put("quality", "优");

        List<Map<String, Object>> todos = new ArrayList<>();
        warnings.stream().filter(item -> "pending".equals(item.getStatus())).limit(4).forEach(item -> {
            Map<String, Object> todo = new LinkedHashMap<>();
            todo.put("id", item.getId());
            todo.put("title", item.getPestName() + " · " + item.getPlotName());
            todo.put("tag", "告警");
            todo.put("level", "high".equals(item.getLevel()) ? "danger" : "warning");
            todo.put("time", item.getTime());
            todos.add(todo);
        });

        List<Map<String, Object>> alarms = new ArrayList<>();
        warnings.stream().limit(3).forEach(item -> {
            Map<String, Object> alarm = new LinkedHashMap<>();
            alarm.put("id", item.getId());
            alarm.put("level", switchLevel(item.getLevel()));
            alarm.put("title", item.getPestName() + " · " + item.getPlotName());
            alarm.put("device", item.getPlotName());
            alarm.put("time", item.getTime());
            alarms.add(alarm);
        });

        List<Map<String, Object>> devices = new ArrayList<>();
        if (gis.get("sensors") instanceof List<?> sensors) {
            for (Object item : sensors) {
                if (!(item instanceof GisPoi sensor)) {
                    continue;
                }
                Map<String, Object> device = new LinkedHashMap<>();
                device.put("id", sensor.getId());
                device.put("name", sensor.getName());
                device.put("code", sensor.getId());
                device.put("plotName", sensor.getName());
                device.put("status", Boolean.TRUE.equals(sensor.getOnline()) ? "online" : "offline");
                device.put("value", Boolean.TRUE.equals(sensor.getOnline()) ? "在线正常" : "离线待检修");
                device.put("lastReportTime", "刚刚");
                devices.add(device);
            }
        }

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("kpis", kpis);
        result.put("envTrend", envTrend);
        result.put("devicePie", devicePie);
        result.put("resourceUse", resourceUse);
        result.put("weather", weather);
        result.put("todos", todos);
        result.put("alarms", alarms);
        result.put("devices", devices);
        return result;
    }

    private Map<String, Object> buildGrowth(String tenantId) {
        Map<String, Object> gis = gisService.overview(tenantId);
        List<Map<String, Object>> plotRows = mapList(gis.get("plots"));
        List<Map<String, Object>> cropRows = mapList(gis.get("crops"));
        List<String> plots = new ArrayList<>();
        plotRows.forEach(item -> plots.add(String.valueOf(item.get("name"))));
        List<String> crops = new ArrayList<>();
        cropRows.forEach(item -> crops.add(String.valueOf(item.get("name"))));

        List<String> weeks = List.of("第1周", "第2周", "第3周", "第4周", "第5周", "第6周", "第7周", "第8周");
        List<String> weekDates = new ArrayList<>();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MM-dd");
        for (int index = 0; index < weeks.size(); index++) {
            LocalDate end = LocalDate.now().minusWeeks(weeks.size() - 1L - index);
            LocalDate start = end.minusDays(6);
            weekDates.add(start.format(formatter) + " ~ " + end.format(formatter));
        }

        Map<String, Object> trend = new LinkedHashMap<>();
        trend.put("weeks", weeks);
        trend.put("weekDates", weekDates);
        trend.put("series", List.of(
                series("株高 (cm)", List.of(12, 19, 27, 38, 49, 62, 74, 85)),
                series("叶绿素 (SPAD)", List.of(31, 34, 37, 39, 41, 43, 44, 45)),
                series("长势指数", List.of(62, 66, 70, 74, 79, 83, 86, 89))
        ));

        List<Map<String, Object>> metrics = new ArrayList<>();
        metrics.add(metric("平均株高", 85, "cm", 6.8, "TrendCharts", "#1f6feb"));
        metrics.add(metric("叶绿素均值", 45, "SPAD", 3.1, "Sunny", "#16a75c"));
        metrics.add(metric("长势指数", 89, "", 4.2, "DataLine", "#17b8c9"));
        metrics.add(metric("覆盖地块", plots.size(), "个", 0, "MapLocation", "#f59e0b"));

        int yieldPerMu = 3850;
        Map<String, Object> forecast = new LinkedHashMap<>();
        forecast.put("maturityDate", LocalDate.now().plusDays(13).toString());
        forecast.put("daysLeft", 13);
        forecast.put("stage", "膨果期");
        forecast.put("yieldPerMu", yieldPerMu);
        forecast.put("totalYield", Math.round(yieldPerMu * Math.max(plots.size(), 1) * 1.6));
        forecast.put("confidence", 87);
        forecast.put("advices", List.of(
                "未来一周昼夜温差加大，建议夜间保温并控制氮肥用量",
                "膨果期需水量上升，建议将灌溉频次调整为每日 2 次",
                "预计 11 月中旬进入采收窗口，请提前安排采收与分拣人力"
        ));

        List<Map<String, Object>> images = List.of(
                image("幼苗期", LocalDate.now().minusDays(21).toString(),
                        "定植后 10 天，株型紧凑，叶片浓绿", "/images/growth/seedling.jpg"),
                image("生长期", LocalDate.now().minusDays(11).toString(),
                        "植株快速拔高，叶面积显著增加", "/images/growth/growing.jpg"),
                image("成熟期", LocalDate.now().minusDays(1).toString(),
                        "果穗饱满，长势指数达到本周期峰值", "/images/growth/mature.jpg")
        );

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("farmName", gis.get("farmName"));
        result.put("plots", plots);
        result.put("crops", crops);
        result.put("metrics", metrics);
        result.put("trend", trend);
        result.put("forecast", forecast);
        result.put("images", images);
        return result;
    }

    @SuppressWarnings("unchecked")
    private void applyGrowthScale(Map<String, Object> data, String plot, String crop) {
        String key = (plot == null ? "" : plot) + "|" + (crop == null ? "" : crop);
        int hash = 0;
        for (int index = 0; index < key.length(); index++) {
            hash = (hash * 31 + key.charAt(index)) % 9973;
        }
        double factor = 0.9 + (hash % 17) / 100.0;
        if (data.get("metrics") instanceof List<?> metrics) {
            for (Object item : metrics) {
                if (item instanceof Map<?, ?> raw) {
                    Map<String, Object> metric = (Map<String, Object>) raw;
                    if ("个".equals(metric.get("unit"))) {
                        continue;
                    }
                    Double value = toDouble(metric.get("value"));
                    if (value != null) {
                        metric.put("value", round1(value * factor));
                    }
                }
            }
        }
        if (data.get("trend") instanceof Map<?, ?> rawTrend) {
            Map<String, Object> trend = (Map<String, Object>) rawTrend;
            if (trend.get("series") instanceof List<?> seriesRows) {
                for (Object item : seriesRows) {
                    if (!(item instanceof Map<?, ?> rawSeries)) {
                        continue;
                    }
                    Map<String, Object> series = (Map<String, Object>) rawSeries;
                    if (!(series.get("data") instanceof List<?> values)) {
                        continue;
                    }
                    List<Double> scaled = new ArrayList<>();
                    for (Object value : values) {
                        Double number = toDouble(value);
                        scaled.add(number == null ? 0 : round1(number * factor));
                    }
                    series.put("data", scaled);
                }
            }
        }
    }

    private List<PestWarning> pestWarnings(String tenantId) {
        return pestWarningMapper.selectList(new LambdaQueryWrapper<PestWarning>()
                .eq(PestWarning::getTenantId, tenantId)
                .orderByDesc(PestWarning::getTime));
    }

    private Map<String, Object> readSnapshot(String tenantId, String key) {
        StatSnapshot snapshot = snapshotMapper.selectOne(new LambdaQueryWrapper<StatSnapshot>()
                .eq(StatSnapshot::getTenantId, tenantId)
                .eq(StatSnapshot::getSnapshotKey, key)
                .last("limit 1"));
        if (snapshot == null || snapshot.getPayload() == null || snapshot.getPayload().isBlank()) {
            return null;
        }
        try {
            return objectMapper.readValue(snapshot.getPayload(),
                    new TypeReference<Map<String, Object>>() {
                    });
        } catch (Exception exception) {
            return null;
        }
    }

    private List<Map<String, Object>> alertTypes(List<PestWarning> warnings) {
        Map<String, Integer> counts = new LinkedHashMap<>();
        for (PestWarning item : warnings) {
            if (item.getPestName() != null) {
                counts.merge(item.getPestName(), 1, Integer::sum);
            }
        }
        List<Map<String, Object>> result = new ArrayList<>();
        counts.forEach((name, value) -> {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("name", name);
            item.put("value", value);
            result.add(item);
        });
        return result;
    }

    private int sensorOnline(Map<String, Object> gis) {
        Map<String, Object> stats = mapOf(gis.get("stats"));
        return stats == null ? 0 : (int) number(stats.get("sensorOnline"));
    }

    private List<Map<String, Object>> mapList(Object value) {
        List<Map<String, Object>> result = new ArrayList<>();
        if (value instanceof List<?> rows) {
            for (Object item : rows) {
                Map<String, Object> row = mapOf(item);
                if (row != null) {
                    result.add(row);
                }
            }
        }
        return result;
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> mapOf(Object value) {
        return value instanceof Map<?, ?> ? (Map<String, Object>) value : null;
    }

    private Map<String, Object> kpi(String key, String label, Object value, String unit,
                                    String icon, double trend, String color) {
        Map<String, Object> item = new LinkedHashMap<>();
        item.put("key", key);
        item.put("label", label);
        item.put("value", value);
        item.put("unit", unit);
        item.put("icon", icon);
        item.put("trend", trend);
        item.put("color", color);
        return item;
    }

    private Map<String, Object> pie(String name, int value) {
        Map<String, Object> item = new LinkedHashMap<>();
        item.put("name", name);
        item.put("value", value);
        return item;
    }

    private Map<String, Object> series(String name, List<?> data) {
        Map<String, Object> item = new LinkedHashMap<>();
        item.put("name", name);
        item.put("data", data);
        return item;
    }

    private Map<String, Object> metric(String label, Object value, String unit, double trend,
                                       String icon, String color) {
        Map<String, Object> item = new LinkedHashMap<>();
        item.put("label", label);
        item.put("value", value);
        item.put("unit", unit);
        item.put("trend", trend);
        item.put("icon", icon);
        item.put("color", color);
        return item;
    }

    private Map<String, Object> image(String stage, String date, String desc, String url) {
        Map<String, Object> item = new LinkedHashMap<>();
        item.put("stage", stage);
        item.put("date", date);
        item.put("desc", desc);
        item.put("url", url);
        return item;
    }

    private List<Double> wave(double base, double amplitude, double phase) {
        List<Double> values = new ArrayList<>();
        for (int index = 0; index < HOURS.size(); index++) {
            values.add(round1(base + Math.sin((index + phase) / 1.7) * amplitude));
        }
        return values;
    }

    private String levelText(String level) {
        return switch (level == null ? "" : level) {
            case "high" -> "严重";
            case "mid" -> "警告";
            default -> "提示";
        };
    }

    private String switchLevel(String level) {
        return switch (level == null ? "" : level) {
            case "high" -> "high";
            case "mid" -> "medium";
            default -> "low";
        };
    }

    private boolean contains(String source, String keyword) {
        return source != null && source.contains(keyword);
    }

    private Double toDouble(Object value) {
        if (value instanceof Number number) {
            return number.doubleValue();
        }
        if (value instanceof String text && !text.isBlank()) {
            try {
                return Double.parseDouble(text);
            } catch (NumberFormatException ignored) {
                return null;
            }
        }
        return null;
    }

    private double number(Object value) {
        Double parsed = toDouble(value);
        return parsed == null ? 0 : parsed;
    }

    private double round1(double value) {
        return Math.round(value * 10) / 10.0;
    }
}
