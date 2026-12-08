package com.wangrui.agri.module.screen.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.wangrui.agri.common.BizException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 可视化大屏服务：大屏展示的聚合数据统一从 stat_snapshot 快照表读取
 */
@Service
public class ScreenService {

    private static final String KEY_OVERVIEW = "screen:overview";
    private static final String KEY_ENVIRONMENT = "screen:environment";
    private static final String KEY_FARM = "screen:farm";
    private static final String KEY_DEVICE = "screen:device";

    private final JdbcTemplate jdbcTemplate;
    private final ObjectMapper objectMapper;

    public ScreenService(JdbcTemplate jdbcTemplate, ObjectMapper objectMapper) {
        this.jdbcTemplate = jdbcTemplate;
        this.objectMapper = objectMapper;
    }

    public Map<String, Object> overview(String tenantId) {
        return loadSnapshot(tenantId, KEY_OVERVIEW);
    }

    public Map<String, Object> environment(String tenantId) {
        return loadSnapshot(tenantId, KEY_ENVIRONMENT);
    }

    public Map<String, Object> farm(String tenantId) {
        return loadSnapshot(tenantId, KEY_FARM);
    }

    public Map<String, Object> device(String tenantId) {
        return loadSnapshot(tenantId, KEY_DEVICE);
    }

    /**
     * 读取租户快照，payload 直接反序列化为返回数据；无数据时返回空 Map
     */
    private Map<String, Object> loadSnapshot(String tenantId, String snapshotKey) {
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
            throw new BizException("大屏快照数据解析失败");
        }
    }
}
