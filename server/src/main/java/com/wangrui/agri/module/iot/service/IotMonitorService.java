package com.wangrui.agri.module.iot.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.wangrui.agri.common.BizException;
import com.wangrui.agri.module.iot.entity.IotCamera;
import com.wangrui.agri.module.iot.entity.IotMetric;
import com.wangrui.agri.module.iot.entity.IotPlot;
import com.wangrui.agri.module.iot.entity.IotSensor;
import com.wangrui.agri.module.iot.entity.IotSensorSeries;
import com.wangrui.agri.module.iot.mapper.IotCameraMapper;
import com.wangrui.agri.module.iot.mapper.IotMetricMapper;
import com.wangrui.agri.module.iot.mapper.IotPlotMapper;
import com.wangrui.agri.module.iot.mapper.IotSensorMapper;
import com.wangrui.agri.module.iot.mapper.IotSensorSeriesMapper;
import com.wangrui.agri.module.system.entity.SysTenant;
import com.wangrui.agri.module.system.mapper.SysTenantMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * 物联网监测：传感器概览与视频监控
 */
@Service
@RequiredArgsConstructor
public class IotMonitorService {

    private static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    private static final Map<String, String> SCENE_LABELS = new LinkedHashMap<>();

    static {
        SCENE_LABELS.put("greenhouse", "温室大棚");
        SCENE_LABELS.put("seedling", "育苗棚");
        SCENE_LABELS.put("field", "大田");
        SCENE_LABELS.put("storage", "仓储区");
        SCENE_LABELS.put("gate", "园区大门");
    }

    private final SysTenantMapper tenantMapper;
    private final IotMetricMapper metricMapper;
    private final IotPlotMapper plotMapper;
    private final IotSensorMapper sensorMapper;
    private final IotSensorSeriesMapper seriesMapper;
    private final IotCameraMapper cameraMapper;
    private final ObjectMapper objectMapper;

    /**
     * 传感器数据监测页：地块、指标、传感器、曲线与统计
     */
    public Map<String, Object> sensorOverview(String tenantId) {
        SysTenant tenant = tenantMapper.selectById(tenantId);
        List<IotPlot> plots = plotMapper.selectList(new LambdaQueryWrapper<IotPlot>()
                .eq(IotPlot::getTenantId, tenantId)
                .orderByAsc(IotPlot::getSort)
                .orderByAsc(IotPlot::getId));
        List<IotMetric> metrics = metricMapper.selectList(new LambdaQueryWrapper<IotMetric>()
                .orderByAsc(IotMetric::getSort));
        List<IotSensor> sensors = sensorMapper.selectList(new LambdaQueryWrapper<IotSensor>()
                .eq(IotSensor::getTenantId, tenantId)
                .orderByAsc(IotSensor::getSort)
                .orderByAsc(IotSensor::getId));

        int online = (int) sensors.stream().filter(item -> "online".equals(item.getStatus())).count();

        Map<String, Object> stats = new LinkedHashMap<>();
        stats.put("total", sensors.size());
        stats.put("online", online);
        stats.put("offline", sensors.size() - online);
        stats.put("plotCount", plots.size());
        stats.put("updatedAt", latestUpdatedAt(sensors));

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("tenantId", tenantId);
        data.put("farmName", tenant == null || tenant.getName() == null ? "" : tenant.getName());
        data.put("plots", plots);
        data.put("metrics", metrics);
        data.put("sensors", sensors);
        data.put("series", buildSeries(tenantId, metrics));
        data.put("stats", stats);
        return data;
    }

    /**
     * 视频监控列表，支持名称/地块关键词、状态与场景筛选
     */
    public Map<String, Object> videos(String tenantId, String keyword, String status, String scene) {
        List<IotCamera> cameras = cameraMapper.selectList(new LambdaQueryWrapper<IotCamera>()
                .eq(IotCamera::getTenantId, tenantId)
                .orderByAsc(IotCamera::getSort)
                .orderByAsc(IotCamera::getId));

        String kw = keyword == null ? "" : keyword.trim();
        List<IotCamera> list = cameras.stream()
                .filter(item -> {
                    boolean keywordMatched = kw.isEmpty()
                            || (item.getName() != null && item.getName().contains(kw))
                            || (item.getPlotName() != null && item.getPlotName().contains(kw));
                    boolean statusMatched = status == null || status.isBlank() || status.equals(item.getStatus());
                    boolean sceneMatched = scene == null || scene.isBlank() || scene.equals(item.getScene());
                    return keywordMatched && statusMatched && sceneMatched;
                })
                .toList();

        int online = (int) cameras.stream().filter(item -> "online".equals(item.getStatus())).count();
        int storageDays = cameras.stream()
                .map(IotCamera::getStorageDays)
                .filter(Objects::nonNull)
                .max(Integer::compareTo)
                .orElse(0);

        Map<String, Object> stats = new LinkedHashMap<>();
        stats.put("total", cameras.size());
        stats.put("online", online);
        stats.put("offline", cameras.size() - online);
        stats.put("storageDays", storageDays);

        List<Map<String, String>> scenes = SCENE_LABELS.entrySet().stream()
                .map(entry -> {
                    Map<String, String> item = new LinkedHashMap<>();
                    item.put("value", entry.getKey());
                    item.put("label", entry.getValue());
                    return item;
                })
                .toList();

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("list", list);
        data.put("records", data.get("list"));
        data.put("stats", stats);
        data.put("scenes", scenes);
        return data;
    }

    /**
     * 按指标聚合曲线：同一指标下按地块拆分为多条曲线
     */
    private Map<String, Object> buildSeries(String tenantId, List<IotMetric> metrics) {
        List<IotSensorSeries> rows = seriesMapper.selectList(new LambdaQueryWrapper<IotSensorSeries>()
                .eq(IotSensorSeries::getTenantId, tenantId)
                .orderByAsc(IotSensorSeries::getSort)
                .orderByAsc(IotSensorSeries::getId));
        Map<String, List<IotSensorSeries>> grouped = new LinkedHashMap<>();
        for (IotSensorSeries row : rows) {
            grouped.computeIfAbsent(row.getMetric(), key -> new ArrayList<>()).add(row);
        }

        Map<String, Object> result = new LinkedHashMap<>();
        for (IotMetric metric : metrics) {
            List<IotSensorSeries> group = grouped.getOrDefault(metric.getMetricKey(), List.of());
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("name", metric.getName());
            item.put("unit", metric.getUnit());
            item.put("color", metric.getColor());
            item.put("times", group.isEmpty() ? List.of() : parseList(group.get(0).getTimes()));

            List<Map<String, Object>> series = new ArrayList<>();
            for (IotSensorSeries row : group) {
                Map<String, Object> point = new LinkedHashMap<>();
                point.put("plotId", row.getPlotId());
                point.put("plotName", row.getPlotName());
                point.put("data", parseList(row.getData()));
                series.add(point);
            }
            item.put("series", series);
            result.put(metric.getMetricKey(), item);
        }
        return result;
    }

    private List<Object> parseList(String json) {
        if (json == null || json.isBlank()) {
            return new ArrayList<>();
        }
        try {
            return objectMapper.readValue(json, new TypeReference<List<Object>>() {
            });
        } catch (Exception exception) {
            throw new BizException("监测曲线数据解析失败");
        }
    }

    private String latestUpdatedAt(List<IotSensor> sensors) {
        return sensors.stream()
                .map(IotSensor::getUpdatedAt)
                .filter(value -> value != null && !value.isBlank())
                .max(String::compareTo)
                .orElseGet(() -> LocalDateTime.now().format(DATE_TIME));
    }
}
