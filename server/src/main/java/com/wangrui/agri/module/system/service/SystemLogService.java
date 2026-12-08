package com.wangrui.agri.module.system.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.wangrui.agri.module.system.entity.SysLoginLog;
import com.wangrui.agri.module.system.entity.SysOperationLog;
import com.wangrui.agri.module.system.mapper.SysLoginLogMapper;
import com.wangrui.agri.module.system.mapper.SysOperationLogMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 日志审计业务：登录日志与操作日志查询
 */
@Service
@RequiredArgsConstructor
public class SystemLogService {

    private final SysLoginLogMapper loginLogMapper;
    private final SysOperationLogMapper operationLogMapper;

    public Map<String, Object> list(Map<String, String> query) {
        boolean operation = "operation".equals(text(query.get("type")));
        String type = operation ? "operation" : "login";
        String keyword = text(query.get("keyword")).toLowerCase(Locale.ROOT);
        String status = text(query.get("status"));

        Object list;
        if (operation) {
            List<SysOperationLog> logs = operationLogMapper.selectList(new LambdaQueryWrapper<SysOperationLog>()
                    .orderByDesc(SysOperationLog::getTime));
            list = logs.stream()
                    .filter(item -> matched(keyword, status, item.getUsername(), item.getName(),
                            item.getIp(), item.getStatus()))
                    .collect(Collectors.toList());
        } else {
            List<SysLoginLog> logs = loginLogMapper.selectList(new LambdaQueryWrapper<SysLoginLog>()
                    .orderByDesc(SysLoginLog::getTime));
            list = logs.stream()
                    .filter(item -> matched(keyword, status, item.getUsername(), item.getName(),
                            item.getIp(), item.getStatus()))
                    .collect(Collectors.toList());
        }

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("type", type);
        result.put("list", list);
        result.put("records", result.get("list"));
        return result;
    }

    private boolean matched(String keyword, String status, String username, String name, String ip,
                            String logStatus) {
        boolean keywordMatched = keyword.isEmpty()
                || lower(username).contains(keyword)
                || lower(name).contains(keyword)
                || lower(ip).contains(keyword);
        return keywordMatched && (status.isEmpty() || status.equals(logStatus));
    }

    private String lower(String value) {
        return value == null ? "" : value.toLowerCase(Locale.ROOT);
    }

    private String text(String value) {
        return value == null ? "" : value.trim();
    }
}
