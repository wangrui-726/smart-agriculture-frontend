package com.wangrui.agri.module.iot.controller;

import com.wangrui.agri.common.Result;
import com.wangrui.agri.module.iot.entity.IotStrategy;
import com.wangrui.agri.module.iot.service.IotStrategyService;
import com.wangrui.agri.security.LoginUser;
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
 * 物联网联动策略接口
 */
@RestController
@RequestMapping("/iot/strategies")
@RequiredArgsConstructor
public class IotStrategyController {

    private final IotStrategyService strategyService;

    @GetMapping
    public Result<Map<String, Object>> list(
            @RequestHeader(value = "tenantId", required = false) String tenantHeader) {
        SecurityUtils.requireUser();
        return Result.ok(strategyService.list(SecurityUtils.currentTenantId(tenantHeader)));
    }

    @PostMapping
    public Result<IotStrategy> create(
            @RequestHeader(value = "tenantId", required = false) String tenantHeader,
            @RequestBody Map<String, Object> body) {
        SecurityUtils.requireUser();
        IotStrategy record = strategyService.create(SecurityUtils.currentTenantId(tenantHeader), body);
        return Result.ok(record, "策略保存成功");
    }

    @DeleteMapping
    public Result<Void> delete(
            @RequestHeader(value = "tenantId", required = false) String tenantHeader,
            @RequestParam(value = "id", required = false) Long id) {
        SecurityUtils.requireUser();
        strategyService.remove(SecurityUtils.currentTenantId(tenantHeader), id);
        return Result.ok(null, "策略已删除");
    }

    @GetMapping("/detail/{id}")
    public Result<IotStrategy> detail(
            @RequestHeader(value = "tenantId", required = false) String tenantHeader,
            @PathVariable("id") Long id) {
        SecurityUtils.requireUser();
        return Result.ok(strategyService.detail(SecurityUtils.currentTenantId(tenantHeader), id));
    }

    @PutMapping
    public Result<IotStrategy> update(
            @RequestHeader(value = "tenantId", required = false) String tenantHeader,
            @RequestBody Map<String, Object> body) {
        SecurityUtils.requireUser();
        return Result.ok(strategyService.update(SecurityUtils.currentTenantId(tenantHeader), body), "策略更新成功");
    }

    @PutMapping("/status")
    public Result<IotStrategy> updateStatus(
            @RequestHeader(value = "tenantId", required = false) String tenantHeader,
            @RequestBody Map<String, Object> body) {
        LoginUser user = SecurityUtils.requireUser();
        String operator = user.getRealName() == null || user.getRealName().isBlank()
                ? user.getUsername() : user.getRealName();
        IotStrategy record = strategyService.toggle(
                SecurityUtils.currentTenantId(tenantHeader), body, operator);
        return Result.ok(record, Boolean.TRUE.equals(record.getEnabled()) ? "策略已启用" : "策略已停用");
    }
}
