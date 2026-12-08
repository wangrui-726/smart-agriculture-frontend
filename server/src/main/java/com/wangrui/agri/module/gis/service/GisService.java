package com.wangrui.agri.module.gis.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.wangrui.agri.common.BizException;
import com.wangrui.agri.common.PageResult;
import com.wangrui.agri.module.gis.entity.GisIrrigationZone;
import com.wangrui.agri.module.gis.entity.GisLayer;
import com.wangrui.agri.module.gis.entity.GisPlot;
import com.wangrui.agri.module.gis.entity.GisPoi;
import com.wangrui.agri.module.gis.entity.GisRoad;
import com.wangrui.agri.module.gis.mapper.GisIrrigationZoneMapper;
import com.wangrui.agri.module.gis.mapper.GisLayerMapper;
import com.wangrui.agri.module.gis.mapper.GisPlotMapper;
import com.wangrui.agri.module.gis.mapper.GisPoiMapper;
import com.wangrui.agri.module.gis.mapper.GisRoadMapper;
import com.wangrui.agri.module.system.entity.SysTenant;
import com.wangrui.agri.module.system.mapper.SysTenantMapper;
import com.wangrui.agri.security.LoginUser;
import com.wangrui.agri.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * GIS 园区地图与地块档案业务
 */
@Service
@RequiredArgsConstructor
public class GisService {

    private static final int MAP_SIZE = 200;
    private static final List<String> CROPS = List.of("番茄", "黄瓜", "草莓", "生菜", "辣椒", "水稻", "小麦", "菠菜");
    private static final List<String> PLOT_STATUS = List.of("normal", "warning", "fallow");
    private static final Map<String, String> CROP_COLORS = Map.of(
            "番茄", "#e5484d",
            "黄瓜", "#16a75c",
            "草莓", "#f06292",
            "生菜", "#84cc16",
            "辣椒", "#f59e0b",
            "水稻", "#17b8c9",
            "小麦", "#ca8a04",
            "菠菜", "#0f8a4c"
    );

    private final GisPlotMapper plotMapper;
    private final GisLayerMapper layerMapper;
    private final GisPoiMapper poiMapper;
    private final GisIrrigationZoneMapper irrigationZoneMapper;
    private final GisRoadMapper roadMapper;
    private final SysTenantMapper tenantMapper;
    private final ObjectMapper objectMapper;

    /**
     * 园区地图总览，聚合地块、POI、传感器、图层与设施
     */
    public Map<String, Object> overview(String tenantId) {
        List<GisPlot> plotRows = plotMapper.selectList(new LambdaQueryWrapper<GisPlot>()
                .eq(GisPlot::getTenantId, tenantId)
                .orderByAsc(GisPlot::getId));
        List<GisPoi> poiRows = poiMapper.selectList(new LambdaQueryWrapper<GisPoi>()
                .eq(GisPoi::getTenantId, tenantId)
                .orderByAsc(GisPoi::getId));
        List<GisPoi> pois = poiRows.stream()
                .filter(item -> !"sensor".equalsIgnoreCase(item.getType()))
                .toList();
        List<GisPoi> sensors = poiRows.stream()
                .filter(item -> "sensor".equalsIgnoreCase(item.getType()))
                .toList();
        List<GisLayer> layers = layers(tenantId);
        List<GisIrrigationZone> irrigationZones = irrigationZoneMapper.selectList(
                new LambdaQueryWrapper<GisIrrigationZone>()
                        .eq(GisIrrigationZone::getTenantId, tenantId)
                        .orderByAsc(GisIrrigationZone::getId));
        List<GisRoad> roads = roadMapper.selectList(new LambdaQueryWrapper<GisRoad>()
                .eq(GisRoad::getTenantId, tenantId)
                .orderByAsc(GisRoad::getId));

        List<Map<String, Object>> plots = plotRows.stream().map(this::plotView).toList();
        List<Map<String, Object>> crops = buildCrops(plotRows);
        double area = plotRows.stream()
                .mapToDouble(item -> item.getArea() == null ? 0 : item.getArea())
                .sum();
        long sensorOnline = sensors.stream()
                .filter(item -> Boolean.TRUE.equals(item.getOnline()))
                .count();

        SysTenant tenant = tenantMapper.selectById(tenantId);
        String farmName = tenant == null || tenant.getName() == null
                ? "智慧农业示范园"
                : tenant.getName();

        Map<String, Object> stats = new LinkedHashMap<>();
        stats.put("area", round1(area));
        stats.put("plotCount", plots.size());
        stats.put("cropCount", crops.size());
        stats.put("sensorOnline", (int) sensorOnline);

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("tenantId", tenantId);
        result.put("farmName", farmName);
        result.put("mapSize", MAP_SIZE);
        result.put("plots", plots);
        result.put("pois", pois);
        result.put("sensors", sensors);
        result.put("layers", layers);
        result.put("irrigationZones", irrigationZones);
        result.put("roads", roads);
        result.put("crops", crops);
        result.put("stats", stats);
        return result;
    }

    /**
     * 地块分页查询，支持名称/负责人关键词与作物、状态筛选
     */
    public PageResult<Map<String, Object>> plots(String tenantId, String keyword, String crop,
                                                 String status, Integer page, Integer pageSize) {
        String search = keyword == null ? "" : keyword.trim();
        String cropFilter = crop == null ? "" : crop.trim();
        String statusFilter = status == null ? "" : status.trim();
        List<GisPlot> rows = plotMapper.selectList(new LambdaQueryWrapper<GisPlot>()
                .eq(GisPlot::getTenantId, tenantId)
                .orderByDesc(GisPlot::getUpdatedAt)
                .orderByDesc(GisPlot::getId));
        List<GisPlot> filtered = rows.stream()
                .filter(item -> search.isEmpty()
                        || contains(item.getName(), search)
                        || contains(item.getOwner(), search))
                .filter(item -> cropFilter.isEmpty() || cropFilter.equals(item.getCrop()))
                .filter(item -> statusFilter.isEmpty() || statusFilter.equals(item.getStatus()))
                .toList();
        List<Map<String, Object>> views = filtered.stream().map(this::plotView).toList();
        return paginate(views, page, pageSize);
    }

    /**
     * 新增地块档案
     */
    @Transactional
    public Map<String, Object> createPlot(String tenantId, Map<String, Object> body) {
        if (body == null) {
            throw new BizException("缺少地块参数");
        }
        String name = requireName(body.get("name"));
        String crop = optionalString(body.get("crop"), "番茄");
        if (!CROPS.contains(crop)) {
            throw new BizException("作物类型不合法");
        }
        String status = optionalString(body.get("status"), "normal");
        if (!PLOT_STATUS.contains(status)) {
            throw new BizException("地块状态不合法");
        }
        List<List<Double>> points = normalizePoints(body.get("points"));
        ensureNameUnique(tenantId, name, null);

        GisPlot plot = new GisPlot();
        plot.setId("G-" + tenantId + "-" + System.currentTimeMillis());
        plot.setTenantId(tenantId);
        plot.setName(name);
        plot.setCrop(crop);
        plot.setCropColor(CROP_COLORS.getOrDefault(crop, "#1f6feb"));
        plot.setStatus(status);
        plot.setSoil(optionalString(body.get("soil"), "壤土"));
        plot.setOwner(optionalString(body.get("owner"), currentUserName()));
        plot.setPlantedAt(optionalString(body.get("plantedAt"), ""));
        plot.setYieldValue(toDouble(body.get("yield")) == null ? 0D : toDouble(body.get("yield")));
        plot.setPointsJson(writePoints(points));
        plot.setArea(areaInMu(points));
        plot.setUpdatedAt(now());
        plotMapper.insert(plot);
        return plotView(plot);
    }

    /**
     * 更新地块档案
     */
    @Transactional
    public Map<String, Object> updatePlot(String tenantId, Map<String, Object> body) {
        if (body == null) {
            throw new BizException("缺少地块参数");
        }
        String id = optionalString(body.get("id"), "");
        if (id.isEmpty()) {
            throw new BizException("缺少地块ID");
        }
        GisPlot plot = plotMapper.selectOne(new LambdaQueryWrapper<GisPlot>()
                .eq(GisPlot::getId, id)
                .eq(GisPlot::getTenantId, tenantId));
        if (plot == null) {
            throw new BizException("地块档案不存在", 404);
        }
        String name = requireName(body.get("name"));
        String crop = body.get("crop") == null ? plot.getCrop() : optionalString(body.get("crop"), plot.getCrop());
        if (!CROPS.contains(crop)) {
            throw new BizException("作物类型不合法");
        }
        String status = body.get("status") == null
                ? plot.getStatus()
                : optionalString(body.get("status"), plot.getStatus());
        if (!PLOT_STATUS.contains(status)) {
            throw new BizException("地块状态不合法");
        }
        List<List<Double>> points = normalizePoints(body.get("points"));
        ensureNameUnique(tenantId, name, plot.getId());

        plot.setName(name);
        plot.setCrop(crop);
        plot.setCropColor(CROP_COLORS.getOrDefault(crop, "#1f6feb"));
        plot.setStatus(status);
        if (body.get("soil") != null) {
            plot.setSoil(optionalString(body.get("soil"), plot.getSoil()));
        }
        if (body.get("owner") != null) {
            plot.setOwner(optionalString(body.get("owner"), plot.getOwner()));
        }
        if (body.get("plantedAt") != null) {
            plot.setPlantedAt(optionalString(body.get("plantedAt"), plot.getPlantedAt()));
        }
        if (body.get("yield") != null) {
            Double yield = toDouble(body.get("yield"));
            plot.setYieldValue(yield == null ? 0D : yield);
        }
        plot.setPointsJson(writePoints(points));
        plot.setArea(areaInMu(points));
        plot.setUpdatedAt(now());
        plotMapper.updateById(plot);
        return plotView(plot);
    }

    /**
     * 删除地块档案
     */
    @Transactional
    public void deletePlot(String tenantId, String id) {
        if (id == null || id.isBlank()) {
            throw new BizException("缺少地块ID");
        }
        int deleted = plotMapper.delete(new LambdaQueryWrapper<GisPlot>()
                .eq(GisPlot::getId, id)
                .eq(GisPlot::getTenantId, tenantId));
        if (deleted == 0) {
            throw new BizException("地块档案不存在", 404);
        }
    }

    public List<GisLayer> layers(String tenantId) {
        return layerMapper.selectList(new LambdaQueryWrapper<GisLayer>()
                .eq(GisLayer::getTenantId, tenantId)
                .orderByAsc(GisLayer::getSort)
                .orderByAsc(GisLayer::getId));
    }

    /**
     * 批量更新图层显示、配色、透明度与排序
     */
    @Transactional
    public List<GisLayer> updateLayers(String tenantId, Map<String, Object> body) {
        Object raw = body == null ? null : body.get("layers");
        if (!(raw instanceof List<?> rows) || rows.isEmpty()) {
            throw new BizException("缺少图层配置");
        }
        for (Object row : rows) {
            if (!(row instanceof Map<?, ?> item) || item.get("id") == null) {
                continue;
            }
            GisLayer layer = layerMapper.selectOne(new LambdaQueryWrapper<GisLayer>()
                    .eq(GisLayer::getId, String.valueOf(item.get("id")))
                    .eq(GisLayer::getTenantId, tenantId));
            if (layer == null) {
                continue;
            }
            if (item.get("visible") instanceof Boolean visible) {
                layer.setVisible(visible);
            }
            if (item.get("color") instanceof String color
                    && color.matches("^#[0-9a-fA-F]{6}$")) {
                layer.setColor(color);
            }
            Double opacity = toDouble(item.get("opacity"));
            if (opacity != null) {
                layer.setOpacity(Math.min(Math.max(opacity, 0), 1));
            }
            Double sort = toDouble(item.get("sort"));
            if (sort != null) {
                layer.setSort(sort.intValue());
            }
            layerMapper.updateById(layer);
        }
        return layers(tenantId);
    }

    private List<Map<String, Object>> buildCrops(List<GisPlot> plots) {
        Map<String, Integer> counts = new LinkedHashMap<>();
        for (GisPlot plot : plots) {
            if (plot.getCrop() != null) {
                counts.merge(plot.getCrop(), 1, Integer::sum);
            }
        }
        List<Map<String, Object>> crops = new ArrayList<>();
        counts.forEach((name, value) -> {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("name", name);
            item.put("color", CROP_COLORS.getOrDefault(name, "#1f6feb"));
            item.put("value", value);
            crops.add(item);
        });
        return crops;
    }

    private Map<String, Object> plotView(GisPlot plot) {
        Map<String, Object> view = new LinkedHashMap<>();
        view.put("id", plot.getId());
        view.put("tenantId", plot.getTenantId());
        view.put("name", plot.getName());
        view.put("crop", plot.getCrop());
        view.put("cropColor", plot.getCropColor());
        view.put("status", plot.getStatus());
        view.put("soil", plot.getSoil());
        view.put("owner", plot.getOwner());
        view.put("plantedAt", plot.getPlantedAt());
        view.put("yield", plot.getYieldValue());
        view.put("points", readPoints(plot.getPointsJson()));
        view.put("area", plot.getArea());
        view.put("updatedAt", plot.getUpdatedAt());
        return view;
    }

    private void ensureNameUnique(String tenantId, String name, String excludeId) {
        LambdaQueryWrapper<GisPlot> wrapper = new LambdaQueryWrapper<GisPlot>()
                .eq(GisPlot::getTenantId, tenantId)
                .eq(GisPlot::getName, name);
        if (excludeId != null) {
            wrapper.ne(GisPlot::getId, excludeId);
        }
        if (plotMapper.selectCount(wrapper) > 0) {
            throw new BizException("当前租户下已存在同名地块");
        }
    }

    private String requireName(Object value) {
        if (value == null) {
            throw new BizException("请输入地块名称");
        }
        String name = String.valueOf(value).trim();
        if (name.isEmpty()) {
            throw new BizException("请输入地块名称");
        }
        if (name.length() > 30) {
            throw new BizException("地块名称不能超过 30 个字符");
        }
        return name;
    }

    private List<List<Double>> normalizePoints(Object raw) {
        if (!(raw instanceof List<?> rawList) || rawList.size() < 3) {
            throw new BizException("请至少绘制 3 个边界顶点，且坐标需在园区范围内");
        }
        List<List<Double>> points = new ArrayList<>();
        for (Object item : rawList) {
            if (!(item instanceof List<?> pair) || pair.size() < 2) {
                throw new BizException("请至少绘制 3 个边界顶点，且坐标需在园区范围内");
            }
            Double x = toDouble(pair.get(0));
            Double y = toDouble(pair.get(1));
            if (x == null || y == null || x < 0 || x > 100 || y < 0 || y > 100) {
                throw new BizException("请至少绘制 3 个边界顶点，且坐标需在园区范围内");
            }
            points.add(List.of(round1(x), round1(y)));
        }
        return points;
    }

    private List<List<Double>> readPoints(String json) {
        if (json == null || json.isBlank()) {
            return List.of();
        }
        try {
            return objectMapper.readValue(json, new TypeReference<List<List<Double>>>() {
            });
        } catch (Exception exception) {
            return List.of();
        }
    }

    private String writePoints(List<List<Double>> points) {
        try {
            return objectMapper.writeValueAsString(points);
        } catch (JsonProcessingException exception) {
            throw new BizException("地块边界数据格式不正确");
        }
    }

    /**
     * 按 200m × 200m 园区范围计算多边形面积（亩）
     */
    private double areaInMu(List<List<Double>> points) {
        if (points.size() < 3) {
            return 0;
        }
        double total = 0;
        for (int index = 0; index < points.size(); index++) {
            List<Double> current = points.get(index);
            List<Double> next = points.get((index + 1) % points.size());
            total += current.get(0) * next.get(1) - next.get(0) * current.get(1);
        }
        double squareMeters = Math.abs(total) / 2 * (MAP_SIZE * MAP_SIZE) / (100.0 * 100.0);
        return round1(squareMeters / 666.67);
    }

    private <T> PageResult<T> paginate(List<T> all, Integer page, Integer pageSize) {
        int current = page == null || page < 1 ? 1 : page;
        int size = pageSize == null || pageSize < 1 ? 10 : pageSize;
        int from = Math.min((current - 1) * size, all.size());
        int to = Math.min(from + size, all.size());
        return PageResult.of(new ArrayList<>(all.subList(from, to)), all.size(), current, size);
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

    private String optionalString(Object value, String fallback) {
        if (value == null) {
            return fallback;
        }
        String text = String.valueOf(value).trim();
        return text.isEmpty() ? fallback : text;
    }

    private String currentUserName() {
        LoginUser user = SecurityUtils.requireUser();
        return user.getRealName() == null || user.getRealName().isBlank()
                ? user.getUsername()
                : user.getRealName();
    }

    private String now() {
        return LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
    }

    private double round1(double value) {
        return Math.round(value * 10) / 10.0;
    }
}
