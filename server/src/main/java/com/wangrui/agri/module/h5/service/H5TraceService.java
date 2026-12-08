package com.wangrui.agri.module.h5.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.wangrui.agri.common.BizException;
import com.wangrui.agri.module.h5.entity.H5ScanRecord;
import com.wangrui.agri.module.h5.entity.H5TraceRecord;
import com.wangrui.agri.module.h5.mapper.H5ScanRecordMapper;
import com.wangrui.agri.module.h5.mapper.H5TraceRecordMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * 消费者溯源 H5 服务：免登录查询产品档案、检测报告与防伪校验
 */
@Service
@RequiredArgsConstructor
public class H5TraceService {

    private static final String DEFAULT_TENANT_ID = "tenant001";
    private static final DateTimeFormatter MINUTE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    private static final DateTimeFormatter SECOND_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final H5TraceRecordMapper traceRecordMapper;
    private final H5ScanRecordMapper scanRecordMapper;
    private final JdbcTemplate jdbcTemplate;
    private final ObjectMapper objectMapper;

    /**
     * 溯源首页聚合数据，读取 tenant001 的 h5:start 快照
     */
    public Map<String, Object> start() {
        List<String> payloads = jdbcTemplate.query(
                "SELECT payload FROM stat_snapshot WHERE tenant_id = ? AND snapshot_key = ?",
                (resultSet, rowNum) -> resultSet.getString(1),
                DEFAULT_TENANT_ID, "h5:start");
        if (payloads.isEmpty() || payloads.get(0) == null || payloads.get(0).isBlank()) {
            return new LinkedHashMap<>();
        }
        try {
            return objectMapper.readValue(payloads.get(0), new TypeReference<LinkedHashMap<String, Object>>() {
            });
        } catch (Exception exception) {
            throw new BizException("溯源首页快照数据解析失败");
        }
    }

    public Map<String, Object> detail(String code) {
        H5TraceRecord record = findByCode(code);
        if (record == null || isBlank(record.getDetailJson())) {
            throw new BizException("未查询到该溯源码对应的产品档案，请核对后重试", 404);
        }
        try {
            Map<String, Object> detail = objectMapper.readValue(record.getDetailJson(),
                    new TypeReference<LinkedHashMap<String, Object>>() {
                    });
            // 匿名访问不返回任何层级的正确防伪码
            stripVerifyCode(detail);
            return detail;
        } catch (Exception exception) {
            throw new BizException("产品档案数据解析失败");
        }
    }

    public Map<String, Object> report(String code) {
        H5TraceRecord record = findByCode(code);
        if (record == null || isBlank(record.getReportJson())) {
            throw new BizException("未查询到该溯源码对应的检测报告", 404);
        }
        try {
            Map<String, Object> report = objectMapper.readValue(record.getReportJson(),
                    new TypeReference<LinkedHashMap<String, Object>>() {
                    });
            stripVerifyCode(report);
            return report;
        } catch (Exception exception) {
            throw new BizException("检测报告数据解析失败");
        }
    }

    public Map<String, Object> verify(String code) {
        H5TraceRecord record = findByCode(code);
        if (record == null) {
            throw new BizException("未查询到该溯源码的防伪信息", 404);
        }
        return verifyView(record);
    }

    /**
     * 防伪码校验：不匹配时仍返回 code=200 的 valid=false 提示；匹配时累计扫码次数并记录
     */
    @Transactional
    public Map<String, Object> submitVerify(Map<String, Object> body) {
        H5TraceRecord record = findByCode(text(body.get("code")));
        if (record == null) {
            throw new BizException("未查询到该溯源码的防伪信息", 404);
        }
        String inputCode = normalize(text(body.get("verifyCode")));
        if (inputCode.isEmpty()) {
            throw new BizException("请输入包装上的防伪码");
        }

        boolean valid = inputCode.equals(normalize(record.getVerifyCode()));
        int scanCount = record.getScanCount() == null ? 0 : record.getScanCount();
        List<Map<String, Object>> records = readRecordList(record.getVerifyRecordsJson());
        String message;
        if (valid) {
            scanCount += 1;
            String now = LocalDateTime.now().format(MINUTE_FORMATTER);
            Map<String, Object> scan = new LinkedHashMap<>();
            scan.put("time", now);
            scan.put("city", "本机查询");
            scan.put("channel", "防伪码校验");
            scan.put("result", "valid");
            records.add(0, scan);

            record.setScanCount(scanCount);
            if (isBlank(record.getFirstScanAt())) {
                record.setFirstScanAt(now);
            }
            record.setLastScanAt(now);
            record.setVerifyRecordsJson(writeJson(records));
            record.setUpdatedAt(now);
            traceRecordMapper.updateById(record);

            H5ScanRecord scanRecord = new H5ScanRecord();
            scanRecord.setTenantId(isBlank(record.getTenantId()) ? DEFAULT_TENANT_ID : record.getTenantId());
            scanRecord.setTraceCode(record.getCode());
            scanRecord.setVerifyCode(inputCode);
            scanRecord.setScanTime(now);
            scanRecord.setCity("本机查询");
            scanRecord.setChannel("防伪码校验");
            scanRecord.setResult("valid");
            scanRecord.setCreatedAt(LocalDateTime.now().format(SECOND_FORMATTER));
            scanRecordMapper.insert(scanRecord);

            message = "该产品为正品，防伪码校验通过";
        } else {
            message = "防伪码与产品档案不匹配，请核对包装后重试";
        }

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("valid", valid);
        result.put("message", message);
        result.put("code", record.getCode());
        result.put("batchNo", record.getBatchNo());
        result.put("crop", record.getCrop());
        result.put("scanCount", scanCount);
        result.put("firstScanAt", record.getFirstScanAt());
        result.put("lastScanAt", record.getLastScanAt());
        result.put("records", records);
        return result;
    }

    @SuppressWarnings("unchecked")
    private void stripVerifyCode(Object node) {
        if (node instanceof Map<?, ?> rawMap) {
            Map<String, Object> map = (Map<String, Object>) rawMap;
            map.remove("verifyCode");
            for (Object child : map.values()) {
                stripVerifyCode(child);
            }
        } else if (node instanceof List<?> list) {
            for (Object child : list) {
                stripVerifyCode(child);
            }
        }
    }

    private Map<String, Object> verifyView(H5TraceRecord record) {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("code", record.getCode());
        result.put("batchNo", record.getBatchNo());
        result.put("crop", record.getCrop());
        result.put("scanCount", record.getScanCount() == null ? 0 : record.getScanCount());
        result.put("firstScanAt", record.getFirstScanAt());
        result.put("lastScanAt", record.getLastScanAt());
        result.put("records", readRecordList(record.getVerifyRecordsJson()));
        result.put("conclusion", record.getConclusion());
        result.put("conclusionText", record.getConclusionText());
        return result;
    }

    private H5TraceRecord findByCode(String code) {
        String normalized = normalize(code);
        if (normalized.isEmpty()) {
            return null;
        }
        return traceRecordMapper.selectById(normalized);
    }

    private List<Map<String, Object>> readRecordList(String json) {
        if (isBlank(json)) {
            return new ArrayList<>();
        }
        try {
            return objectMapper.readValue(json, new TypeReference<List<Map<String, Object>>>() {
            });
        } catch (Exception exception) {
            return new ArrayList<>();
        }
    }

    private String writeJson(Object value) {
        try {
            return objectMapper.writeValueAsString(value);
        } catch (Exception exception) {
            throw new BizException("防伪校验记录保存失败");
        }
    }

    private String normalize(String value) {
        return value == null ? "" : value.trim().toUpperCase(Locale.ROOT);
    }

    private String text(Object value) {
        return value == null ? "" : String.valueOf(value).trim();
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
