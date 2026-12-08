package com.wangrui.agri.module.iot.controller;

import com.wangrui.agri.common.Result;
import com.wangrui.agri.module.iot.entity.IotDevice;
import com.wangrui.agri.module.iot.service.IotDeviceService;
import com.wangrui.agri.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * 物联网设备台账接口
 */
@RestController
@RequestMapping("/iot")
@RequiredArgsConstructor
public class IotDeviceController {

    private final IotDeviceService deviceService;

    @GetMapping("/devices")
    public Result<Map<String, Object>> devices(
            @RequestHeader(value = "tenantId", required = false) String tenantHeader,
            @RequestParam(value = "keyword", required = false) String keyword,
            @RequestParam(value = "type", required = false) String type,
            @RequestParam(value = "status", required = false) String status) {
        SecurityUtils.requireUser();
        return Result.ok(deviceService.list(SecurityUtils.currentTenantId(tenantHeader), keyword, type, status));
    }

    @GetMapping("/devices/detail/{id}")
    public Result<Map<String, Object>> detail(
            @RequestHeader(value = "tenantId", required = false) String tenantHeader,
            @PathVariable("id") Long id) {
        SecurityUtils.requireUser();
        return Result.ok(deviceService.detail(SecurityUtils.currentTenantId(tenantHeader), id));
    }

    @PostMapping("/devices")
    public Result<IotDevice> create(
            @RequestHeader(value = "tenantId", required = false) String tenantHeader,
            @RequestBody Map<String, Object> body) {
        SecurityUtils.requireUser();
        return Result.ok(deviceService.create(SecurityUtils.currentTenantId(tenantHeader), body), "设备新增成功");
    }

    @PutMapping("/devices")
    public Result<IotDevice> update(
            @RequestHeader(value = "tenantId", required = false) String tenantHeader,
            @RequestBody Map<String, Object> body) {
        SecurityUtils.requireUser();
        return Result.ok(deviceService.update(SecurityUtils.currentTenantId(tenantHeader), body), "设备更新成功");
    }

    @DeleteMapping("/devices")
    public Result<Void> delete(
            @RequestHeader(value = "tenantId", required = false) String tenantHeader,
            @RequestParam("id") Long id) {
        SecurityUtils.requireUser();
        deviceService.delete(SecurityUtils.currentTenantId(tenantHeader), id);
        return Result.ok(null, "设备已删除");
    }
}
