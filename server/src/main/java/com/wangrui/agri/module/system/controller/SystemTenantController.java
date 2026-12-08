package com.wangrui.agri.module.system.controller;

import com.wangrui.agri.common.PageResult;
import com.wangrui.agri.common.Result;
import com.wangrui.agri.module.system.entity.SysTenant;
import com.wangrui.agri.module.system.service.SystemTenantService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/system/tenant")
@RequiredArgsConstructor
public class SystemTenantController {

    private final SystemTenantService tenantService;

    @GetMapping("/list")
    public Result<PageResult<SysTenant>> list(@RequestParam Map<String, String> query) {
        return Result.ok(tenantService.list(query));
    }

    @GetMapping("/detail/{id}")
    public Result<SysTenant> detail(@PathVariable("id") String id) {
        return Result.ok(tenantService.detail(id));
    }

    @DeleteMapping
    public Result<Void> delete(@RequestParam("id") String id) {
        tenantService.delete(id);
        return Result.ok(null, "租户已删除");
    }

    @PostMapping
    public Result<SysTenant> create(@RequestBody Map<String, Object> body) {
        return Result.ok(tenantService.create(body), "租户创建成功");
    }

    @PutMapping
    public Result<SysTenant> update(@RequestBody Map<String, Object> body) {
        return Result.ok(tenantService.update(body), "租户更新成功");
    }

    @PutMapping("/status")
    public Result<SysTenant> toggleStatus(@RequestBody Map<String, Object> body) {
        SysTenant tenant = tenantService.toggleStatus(body);
        return Result.ok(tenant, "active".equals(tenant.getStatus()) ? "租户已启用" : "租户已停用");
    }
}
