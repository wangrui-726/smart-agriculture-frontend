package com.wangrui.agri.module.report.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.wangrui.agri.common.BizException;
import com.wangrui.agri.module.board.entity.PestWarning;
import com.wangrui.agri.module.board.entity.StatSnapshot;
import com.wangrui.agri.module.board.mapper.BoardSnapshotMapper;
import com.wangrui.agri.module.board.mapper.PestWarningMapper;
import com.wangrui.agri.module.report.entity.ReportCatalog;
import com.wangrui.agri.module.report.entity.ReportRecord;
import com.wangrui.agri.module.report.mapper.ReportCatalogMapper;
import com.wangrui.agri.module.report.mapper.ReportRecordMapper;
import com.wangrui.agri.security.LoginUser;
import com.wangrui.agri.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 综合报表中心、告警统计与溯源查询统计业务
 */
@Service
@RequiredArgsConstructor
public class ReportService {

    private static final List<ReportType> TYPES = List.of(
            new ReportType("env", "环境监测日报", "温湿度、光照、土壤墒情按日汇总", "DataLine", "#1f6feb"),
            new ReportType("growth", "作物长势周报", "株高、叶绿素与长势指数周度对比", "TrendCharts", "#16a75c"),
            new ReportType("pest", "病虫害预警月报", "预警等级、处置率与高发区域", "WarningFilled", "#f59e0b"),
            new ReportType("trace", "农残检测汇总", "检测批次、合格率与不合格明细", "DocumentChecked", "#17b8c9"),
            new ReportType("device", "设备运行报表", "在线率、离线时长与故障分布", "Monitor", "#8a6cf5"),
            new ReportType("query", "溯源查询分析", "扫码量、地区分布与查询渠道", "Share", "#e5484d"),
            new ReportType("water-fert", "水肥利用报表", "灌溉用水、用肥量与水肥利用效率", "Pouring", "#0ea5b7"),
            new ReportType("farm", "农事作业报表", "工单完成量、工时投入与作业类型分布", "Tools", "#b7791f"),
            new ReportType("harvest", "采收统计报表", "采收批次、产量与商品果率趋势", "Grape", "#7cb305")
    );

    private final ReportRecordMapper recordMapper;
    private final ReportCatalogMapper catalogMapper;
    private final PestWarningMapper pestWarningMapper;
    private final BoardSnapshotMapper snapshotMapper;
    private final ObjectMapper objectMapper;

    /**
     * 报表中心：目录、可选类型与历史报表
     */
    @Transactional
    public Map<String, Object> center(String tenantId, String keyword, String typeKey,
                                      Integer page, Integer pageSize) {
        List<ReportCatalog> catalogs = ensureCatalog(tenantId);
        String search = keyword == null ? "" : keyword.trim();
        String typeFilter = typeKey == null ? "" : typeKey.trim();
        List<ReportRecord> records = recordMapper.selectList(new LambdaQueryWrapper<ReportRecord>()
                .eq(ReportRecord::getTenantId, tenantId)
                .orderByDesc(ReportRecord::getGeneratedAt)
                .orderByDesc(ReportRecord::getId));
        List<ReportRecord> filtered = records.stream()
                .filter(item -> search.isEmpty()
                        || contains(item.getName(), search)
                        || contains(item.getCreator(), search))
                .filter(item -> typeFilter.isEmpty() || typeFilter.equals(item.getTypeKey()))
                .toList();

        int current = normalizePage(page);
        int size = normalizeSize(pageSize);
        int from = Math.min((current - 1) * size, filtered.size());
        int to = Math.min(from + size, filtered.size());

        List<Map<String, Object>> catalogViews = new ArrayList<>();
        for (ReportCatalog row : catalogs) {
            catalogViews.add(catalogView(row));
        }
        List<Map<String, Object>> types = new ArrayList<>();
        for (ReportType type : TYPES) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("label", type.name());
            item.put("value", type.key());
            types.add(item);
        }

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("catalog", catalogViews);
        result.put("types", types);
        result.put("list", new ArrayList<>(filtered.subList(from, to)));
        result.put("records", result.get("list"));
        result.put("total", filtered.size());
        result.put("page", current);
        result.put("pageSize", size);
        return result;
    }

    /**
     * 导出报表清单为 XLSX，文件名由调用方按日期拼接
     */
    public byte[] exportXlsx(String tenantId, String typeKey, String startDate, String endDate) {
        List<ReportRecord> records = recordMapper.selectList(new LambdaQueryWrapper<ReportRecord>()
                .eq(ReportRecord::getTenantId, tenantId)
                .eq(typeKey != null && !typeKey.isBlank(), ReportRecord::getTypeKey, typeKey)
                .orderByDesc(ReportRecord::getGeneratedAt));
        try (XSSFWorkbook workbook = new XSSFWorkbook();
             ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            Sheet sheet = workbook.createSheet("报表清单");
            CellStyle headerStyle = workbook.createCellStyle();
            Font font = workbook.createFont();
            font.setBold(true);
            headerStyle.setFont(font);

            String[] headers = {"报表名称", "报表类型", "统计区间", "导出格式", "生成人", "生成时间", "状态"};
            Row header = sheet.createRow(0);
            for (int index = 0; index < headers.length; index += 1) {
                Cell cell = header.createCell(index);
                cell.setCellValue(headers[index]);
                cell.setCellStyle(headerStyle);
            }

            int rowIndex = 1;
            String from = startDate == null ? "" : startDate.trim();
            String to = endDate == null ? "" : endDate.trim();
            for (ReportRecord record : records) {
                if (!from.isEmpty() && record.getGeneratedAt() != null
                        && record.getGeneratedAt().compareTo(from) < 0) {
                    continue;
                }
                if (!to.isEmpty() && record.getGeneratedAt() != null
                        && record.getGeneratedAt().compareTo(to + " 23:59:59") > 0) {
                    continue;
                }
                Row row = sheet.createRow(rowIndex++);
                row.createCell(0).setCellValue(optionalString(record.getName(), ""));
                row.createCell(1).setCellValue(optionalString(record.getType(), ""));
                row.createCell(2).setCellValue(optionalString(record.getDateRange(), ""));
                row.createCell(3).setCellValue(optionalString(record.getFormat(), ""));
                row.createCell(4).setCellValue(optionalString(record.getCreator(), ""));
                row.createCell(5).setCellValue(optionalString(record.getGeneratedAt(), ""));
                row.createCell(6).setCellValue("done".equals(record.getStatus()) ? "已生成" : "处理中");
            }
            for (int index = 0; index < headers.length; index += 1) {
                sheet.autoSizeColumn(index);
            }
            workbook.write(output);
            return output.toByteArray();
        } catch (IOException exception) {
            throw new BizException("报表导出失败");
        }
    }

    /**
     * 生成报表并同步更新目录统计
     */
    @Transactional
    public ReportRecord generate(String tenantId, Map<String, Object> body) {
        if (body == null) {
            throw new BizException("缺少报表参数");
        }
        String typeKey = optionalString(body.get("typeKey"), "");
        ReportType type = findType(typeKey);
        if (type == null) {
            throw new BizException("报表类型不存在");
        }
        String endDate = optionalString(body.get("endDate"), LocalDate.now().toString());
        String startDate = optionalString(body.get("startDate"), LocalDate.now().minusDays(6).toString());
        String format = optionalString(body.get("format"), "PDF").toUpperCase();
        if (!"PDF".equals(format) && !"XLSX".equals(format)) {
            throw new BizException("导出格式不合法");
        }
        LoginUser user = SecurityUtils.requireUser();
        String creator = user.getRealName() == null || user.getRealName().isBlank()
                ? user.getUsername()
                : user.getRealName();

        ensureCatalog(tenantId);
        ReportRecord record = new ReportRecord();
        record.setId("RC-" + tenantId + "-" + System.currentTimeMillis());
        record.setTenantId(tenantId);
        record.setName(type.name() + "（" + shortDate(startDate) + " 至 " + shortDate(endDate) + "）");
        record.setType(type.name());
        record.setTypeKey(type.key());
        record.setDateRange(startDate + " ~ " + endDate);
        record.setFormat(format);
        record.setCreator(creator);
        record.setStatus("done");
        record.setGeneratedAt(now());
        recordMapper.insert(record);

        ReportCatalog catalog = catalogMapper.selectOne(new LambdaQueryWrapper<ReportCatalog>()
                .eq(ReportCatalog::getTenantId, tenantId)
                .eq(ReportCatalog::getTypeKey, type.key())
                .last("limit 1"));
        if (catalog != null) {
            catalog.setLastGenerated(endDate);
            catalog.setTotal((catalog.getTotal() == null ? 0 : catalog.getTotal()) + 1);
            catalogMapper.updateById(catalog);
        }
        return record;
    }

    /**
     * 告警统计分析，优先读取快照并对其明细做过滤分页
     */
    public Map<String, Object> alarm(String tenantId, String level, String status, String type,
                                     Integer page, Integer pageSize) {
        Map<String, Object> snapshot = readSnapshot(tenantId, "report:alarm");
        Map<String, Object> data = snapshot == null ? buildAlarmFallback(tenantId) : snapshot;
        String levelFilter = level == null ? "" : level.trim();
        String statusFilter = status == null ? "" : status.trim();
        String typeFilter = type == null ? "" : type.trim();
        List<Map<String, Object>> all = mapList(data.get("list"));
        List<Map<String, Object>> filtered = all.stream()
                .filter(item -> levelFilter.isEmpty() || levelFilter.equals(item.get("level")))
                .filter(item -> statusFilter.isEmpty() || statusFilter.equals(item.get("status")))
                .filter(item -> typeFilter.isEmpty() || typeFilter.equals(item.get("type")))
                .toList();
        int current = normalizePage(page);
        int size = normalizeSize(pageSize);

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("kpis", data.getOrDefault("kpis", new LinkedHashMap<>()));
        result.put("trend", data.getOrDefault("trend", new LinkedHashMap<>()));
        result.put("types", data.getOrDefault("types", new ArrayList<>()));
        result.put("duration", data.getOrDefault("duration", new ArrayList<>()));
        result.put("list", slice(filtered, current, size));
        result.put("records", result.get("list"));
        result.put("total", filtered.size());
        result.put("page", current);
        result.put("pageSize", size);
        return result;
    }

    /**
     * 溯源查询统计，优先读取快照并对其明细做过滤分页
     */
    public Map<String, Object> trace(String tenantId, String keyword, String channel, String result,
                                     Integer page, Integer pageSize) {
        Map<String, Object> snapshot = readSnapshot(tenantId, "report:trace");
        Map<String, Object> data = snapshot == null ? emptyTrace() : snapshot;
        String search = keyword == null ? "" : keyword.trim();
        String channelFilter = channel == null ? "" : channel.trim();
        String resultFilter = result == null ? "" : result.trim();
        List<Map<String, Object>> all = mapList(data.get("list"));
        List<Map<String, Object>> filtered = all.stream()
                .filter(item -> search.isEmpty()
                        || contains(stringOf(item.get("code")), search)
                        || contains(stringOf(item.get("product")), search)
                        || contains(stringOf(item.get("batchNo")), search))
                .filter(item -> channelFilter.isEmpty() || channelFilter.equals(item.get("channel")))
                .filter(item -> resultFilter.isEmpty() || resultFilter.equals(item.get("result")))
                .toList();
        int current = normalizePage(page);
        int size = normalizeSize(pageSize);

        Map<String, Object> output = new LinkedHashMap<>();
        output.put("kpis", data.getOrDefault("kpis", new LinkedHashMap<>()));
        output.put("trend", data.getOrDefault("trend", new LinkedHashMap<>()));
        output.put("regions", data.getOrDefault("regions", new ArrayList<>()));
        output.put("channels", data.getOrDefault("channels", new ArrayList<>()));
        output.put("list", slice(filtered, current, size));
        output.put("records", output.get("list"));
        output.put("total", filtered.size());
        output.put("page", current);
        output.put("pageSize", size);
        return output;
    }

    /**
     * 首次访问时按租户补齐默认报表目录
     */
    private List<ReportCatalog> ensureCatalog(String tenantId) {
        List<ReportCatalog> existing = catalogMapper.selectList(new LambdaQueryWrapper<ReportCatalog>()
                .eq(ReportCatalog::getTenantId, tenantId));
        Map<String, ReportCatalog> byKey = new LinkedHashMap<>();
        existing.forEach(item -> byKey.put(item.getTypeKey(), item));
        for (ReportType type : TYPES) {
            if (byKey.containsKey(type.key())) {
                continue;
            }
            ReportCatalog catalog = new ReportCatalog();
            catalog.setId("cat-" + tenantId + "-" + type.key());
            catalog.setTenantId(tenantId);
            catalog.setTypeKey(type.key());
            catalog.setName(type.name());
            catalog.setDescription(type.desc());
            catalog.setIcon(type.icon());
            catalog.setColor(type.color());
            catalog.setLastGenerated(LocalDate.now().toString());
            catalog.setTotal(0);
            catalogMapper.insert(catalog);
            byKey.put(type.key(), catalog);
        }
        List<ReportCatalog> ordered = new ArrayList<>();
        for (ReportType type : TYPES) {
            ReportCatalog row = byKey.get(type.key());
            if (row != null) {
                ordered.add(row);
            }
        }
        return ordered;
    }

    private Map<String, Object> buildAlarmFallback(String tenantId) {
        List<PestWarning> warnings = pestWarningMapper.selectList(new LambdaQueryWrapper<PestWarning>()
                .eq(PestWarning::getTenantId, tenantId)
                .orderByDesc(PestWarning::getTime));
        long handled = warnings.stream().filter(item -> "handled".equals(item.getStatus())).count();

        Map<String, Object> kpis = new LinkedHashMap<>();
        kpis.put("total", warnings.size());
        kpis.put("critical", warnings.stream().filter(item -> "high".equals(item.getLevel())).count());
        kpis.put("handledRate", warnings.isEmpty() ? 0 : round1(handled * 100.0 / warnings.size()));
        kpis.put("avgDuration", 3.4);

        Map<String, Object> trend = new LinkedHashMap<>();
        List<String> dates = new ArrayList<>();
        List<Long> totalValues = new ArrayList<>();
        List<Long> criticalValues = new ArrayList<>();
        for (int index = 6; index >= 0; index--) {
            String date = LocalDate.now().minusDays(index).toString();
            dates.add(date);
            totalValues.add(warnings.stream()
                    .filter(item -> item.getTime() != null && item.getTime().startsWith(date))
                    .count());
            criticalValues.add(warnings.stream()
                    .filter(item -> item.getTime() != null && item.getTime().startsWith(date)
                            && "high".equals(item.getLevel()))
                    .count());
        }
        trend.put("dates", dates);
        trend.put("total", totalValues);
        trend.put("critical", criticalValues);

        Map<String, Integer> counts = new LinkedHashMap<>();
        for (PestWarning item : warnings) {
            if (item.getPestName() != null) {
                counts.merge(item.getPestName(), 1, Integer::sum);
            }
        }
        List<Map<String, Object>> types = new ArrayList<>();
        counts.forEach((name, value) -> {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("name", name);
            item.put("value", value);
            types.add(item);
        });

        List<Map<String, Object>> duration = List.of(
                durationItem("0-1 小时", 32),
                durationItem("1-2 小时", 26),
                durationItem("2-4 小时", 18),
                durationItem("4-8 小时", 9),
                durationItem(">8 小时", 4)
        );

        List<Map<String, Object>> list = new ArrayList<>();
        for (int index = 0; index < warnings.size(); index++) {
            PestWarning warning = warnings.get(index);
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("id", warning.getId());
            item.put("level", switchAlarmLevel(warning.getLevel()));
            item.put("type", warning.getType());
            item.put("title", warning.getPestName() + " · " + warning.getPlotName());
            item.put("plotName", warning.getPlotName());
            item.put("status", warning.getStatus());
            item.put("duration", 0.5 + (index * 3 % 9) * 0.5);
            item.put("handler", warning.getHandler());
            item.put("time", warning.getTime());
            list.add(item);
        }

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("kpis", kpis);
        result.put("trend", trend);
        result.put("types", types);
        result.put("duration", duration);
        result.put("list", list);
        result.put("records", result.get("list"));
        return result;
    }

    private Map<String, Object> emptyTrace() {
        Map<String, Object> kpis = new LinkedHashMap<>();
        kpis.put("scans", 0);
        kpis.put("validRate", 0);
        kpis.put("invalid", 0);
        kpis.put("coverage", 0);
        Map<String, Object> trend = new LinkedHashMap<>();
        trend.put("dates", new ArrayList<>());
        trend.put("scans", new ArrayList<>());
        trend.put("valid", new ArrayList<>());
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("kpis", kpis);
        result.put("trend", trend);
        result.put("regions", new ArrayList<>());
        result.put("channels", new ArrayList<>());
        result.put("list", new ArrayList<>());
        result.put("records", result.get("list"));
        return result;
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

    private Map<String, Object> catalogView(ReportCatalog row) {
        Map<String, Object> item = new LinkedHashMap<>();
        item.put("key", row.getTypeKey());
        item.put("name", row.getName());
        item.put("desc", row.getDescription());
        item.put("icon", row.getIcon());
        item.put("color", row.getColor());
        item.put("lastGenerated", row.getLastGenerated());
        item.put("total", row.getTotal() == null ? 0 : row.getTotal());
        return item;
    }

    private ReportType findType(String key) {
        for (ReportType type : TYPES) {
            if (type.key().equals(key)) {
                return type;
            }
        }
        return null;
    }

    private List<Map<String, Object>> slice(List<Map<String, Object>> all, int page, int size) {
        int from = Math.min((page - 1) * size, all.size());
        int to = Math.min(from + size, all.size());
        return new ArrayList<>(all.subList(from, to));
    }

    private int normalizePage(Integer page) {
        return page == null || page < 1 ? 1 : page;
    }

    private int normalizeSize(Integer pageSize) {
        return pageSize == null || pageSize < 1 ? 10 : pageSize;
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

    private Map<String, Object> durationItem(String name, int value) {
        Map<String, Object> item = new LinkedHashMap<>();
        item.put("name", name);
        item.put("value", value);
        return item;
    }

    private String switchAlarmLevel(String level) {
        return switch (level == null ? "" : level) {
            case "high" -> "critical";
            case "mid" -> "warning";
            default -> "info";
        };
    }

    private String shortDate(String date) {
        return date.length() >= 10 ? date.substring(5) : date;
    }

    private boolean contains(String source, String keyword) {
        return source != null && source.contains(keyword);
    }

    private String stringOf(Object value) {
        return value == null ? "" : String.valueOf(value);
    }

    private String optionalString(Object value, String fallback) {
        if (value == null) {
            return fallback;
        }
        String text = String.valueOf(value).trim();
        return text.isEmpty() ? fallback : text;
    }

    private String now() {
        return LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
    }

    private double round1(double value) {
        return Math.round(value * 10) / 10.0;
    }

    private record ReportType(String key, String name, String desc, String icon, String color) {
    }
}
