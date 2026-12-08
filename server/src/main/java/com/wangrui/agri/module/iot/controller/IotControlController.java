package com.wangrui.agri.module.iot.controller;

import com.wangrui.agri.common.Result;
import com.wangrui.agri.module.iot.entity.IotControlDevice;
import com.wangrui.agri.module.iot.service.IotControlService;
import com.wangrui.agri.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * 物联网设备远程控制接口
 */
@RestController
@RequestMapping("/iot/control")
@RequiredArgsConstructor
public class IotControlController {

    private final IotControlService controlService;

    @GetMapping("/devices")
    public Result<Map<String, Object>> devices(
            @RequestHeader(value = "tenantId", required = false) String tenantHeader) {
        SecurityUtils.requireUser();
        return Result.ok(controlService.overview(SecurityUtils.currentTenantId(tenantHeader)));
    }

    @PutMapping("/switch")
    public Result<IotControlDevice> switchDevice(
            @RequestHeader(value = "tenantId", required = false) String tenantHeader,
            @RequestBody Map<String, Object> body) {
        SecurityUtils.requireUser();
        IotControlDevice device = controlService.switchDevice(SecurityUtils.currentTenantId(tenantHeader), body);
        String action = Boolean.TRUE.equals(device.getRunning()) ? "开启" : "停止";
        return Result.ok(device, "指令下发成功：" + device.getName() + " 已" + action);
    }

    @PutMapping("/batch")
    public Result<Map<String, Object>> batch(
            @RequestHeader(value = "tenantId", required = false) String tenantHeader,
            @RequestBody Map<String, Object> body) {
        SecurityUtils.requireUser();
        Map<String, Object> data = controlService.batchSwitch(SecurityUtils.currentTenantId(tenantHeader), body);
        int count = data.get("count") instanceof Number number ? number.intValue() : 0;
        return Result.ok(data, "已向 " + count + " 台在线设备下发指令");
    }
}
