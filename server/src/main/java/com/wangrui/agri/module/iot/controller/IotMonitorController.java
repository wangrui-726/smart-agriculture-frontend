package com.wangrui.agri.module.iot.controller;

import com.wangrui.agri.common.Result;
import com.wangrui.agri.module.iot.service.IotMonitorService;
import com.wangrui.agri.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * 物联网监测接口：传感器数据与视频监控
 */
@RestController
@RequestMapping("/iot")
@RequiredArgsConstructor
public class IotMonitorController {

    private final IotMonitorService monitorService;

    @GetMapping("/sensors")
    public Result<Map<String, Object>> sensors(
            @RequestHeader(value = "tenantId", required = false) String tenantHeader) {
        SecurityUtils.requireUser();
        return Result.ok(monitorService.sensorOverview(SecurityUtils.currentTenantId(tenantHeader)));
    }

    @GetMapping("/videos")
    public Result<Map<String, Object>> videos(
            @RequestHeader(value = "tenantId", required = false) String tenantHeader,
            @RequestParam(value = "keyword", required = false) String keyword,
            @RequestParam(value = "status", required = false) String status,
            @RequestParam(value = "scene", required = false) String scene) {
        SecurityUtils.requireUser();
        return Result.ok(monitorService.videos(
                SecurityUtils.currentTenantId(tenantHeader), keyword, status, scene));
    }
}
