package com.wangrui.agri.module.screen.controller;

import com.wangrui.agri.common.Result;
import com.wangrui.agri.module.screen.service.ScreenService;
import com.wangrui.agri.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * 可视化大屏接口，需登录并按租户隔离
 */
@RestController
@RequestMapping("/screen")
@RequiredArgsConstructor
public class ScreenController {

    private final ScreenService screenService;

    @GetMapping("/overview")
    public Result<Map<String, Object>> overview(
            @RequestHeader(value = "tenantId", required = false) String headerTenantId) {
        SecurityUtils.requireUser();
        return Result.ok(screenService.overview(SecurityUtils.currentTenantId(headerTenantId)));
    }

    @GetMapping("/environment")
    public Result<Map<String, Object>> environment(
            @RequestHeader(value = "tenantId", required = false) String headerTenantId) {
        SecurityUtils.requireUser();
        return Result.ok(screenService.environment(SecurityUtils.currentTenantId(headerTenantId)));
    }

    @GetMapping("/farm")
    public Result<Map<String, Object>> farm(
            @RequestHeader(value = "tenantId", required = false) String headerTenantId) {
        SecurityUtils.requireUser();
        return Result.ok(screenService.farm(SecurityUtils.currentTenantId(headerTenantId)));
    }

    @GetMapping("/device")
    public Result<Map<String, Object>> device(
            @RequestHeader(value = "tenantId", required = false) String headerTenantId) {
        SecurityUtils.requireUser();
        return Result.ok(screenService.device(SecurityUtils.currentTenantId(headerTenantId)));
    }
}
