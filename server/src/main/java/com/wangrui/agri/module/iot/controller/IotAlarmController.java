package com.wangrui.agri.module.iot.controller;

import com.wangrui.agri.common.Result;
import com.wangrui.agri.module.iot.entity.IotAlarm;
import com.wangrui.agri.module.iot.service.IotAlarmService;
import com.wangrui.agri.security.LoginUser;
import com.wangrui.agri.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * 物联网告警接口
 */
@RestController
@RequestMapping("/iot")
@RequiredArgsConstructor
public class IotAlarmController {

    private final IotAlarmService alarmService;

    @GetMapping("/alarms")
    public Result<Map<String, Object>> alarms(
            @RequestHeader(value = "tenantId", required = false) String tenantHeader,
            @RequestParam(value = "keyword", required = false) String keyword,
            @RequestParam(value = "level", required = false) String level,
            @RequestParam(value = "status", required = false) String status,
            @RequestParam(value = "type", required = false) String type,
            @RequestParam(value = "page", defaultValue = "1") int page,
            @RequestParam(value = "pageSize", defaultValue = "10") int pageSize) {
        SecurityUtils.requireUser();
        return Result.ok(alarmService.page(SecurityUtils.currentTenantId(tenantHeader),
                keyword, level, status, type, page, pageSize));
    }

    @PutMapping("/alarms/status")
    public Result<IotAlarm> updateStatus(
            @RequestHeader(value = "tenantId", required = false) String tenantHeader,
            @RequestBody Map<String, Object> body) {
        LoginUser user = SecurityUtils.requireUser();
        IotAlarm alarm = alarmService.updateStatus(SecurityUtils.currentTenantId(tenantHeader), user, body);
        String message = "handled".equals(alarm.getStatus()) ? "告警已标记为已处理" : "告警已开始处理";
        return Result.ok(alarm, message);
    }

    @GetMapping("/alarms/detail/{id}")
    public Result<IotAlarm> detail(
            @RequestHeader(value = "tenantId", required = false) String tenantHeader,
            @PathVariable("id") String id) {
        SecurityUtils.requireUser();
        return Result.ok(alarmService.detail(SecurityUtils.currentTenantId(tenantHeader), id));
    }

    @DeleteMapping("/alarms")
    public Result<Void> delete(
            @RequestHeader(value = "tenantId", required = false) String tenantHeader,
            @RequestParam("id") String id) {
        SecurityUtils.requireUser();
        alarmService.delete(SecurityUtils.currentTenantId(tenantHeader), id);
        return Result.ok(null, "告警记录已删除");
    }
}
