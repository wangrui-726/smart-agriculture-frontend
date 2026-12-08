package com.wangrui.agri.module.system.controller;

import com.wangrui.agri.common.PageResult;
import com.wangrui.agri.common.Result;
import com.wangrui.agri.module.system.entity.SysStaff;
import com.wangrui.agri.module.system.service.SystemStaffService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/system/staff")
@RequiredArgsConstructor
public class SystemStaffController {

    private final SystemStaffService staffService;

    @GetMapping("/list")
    public Result<PageResult<SysStaff>> list(@RequestParam Map<String, String> query,
                                             @RequestHeader(value = "tenantId", required = false) String tenantId) {
        return Result.ok(staffService.list(tenantId, query));
    }

    @PostMapping
    public Result<SysStaff> create(@RequestBody Map<String, Object> body,
                                   @RequestHeader(value = "tenantId", required = false) String tenantId) {
        return Result.ok(staffService.create(tenantId, body), "人员创建成功");
    }

    @PutMapping
    public Result<SysStaff> update(@RequestBody Map<String, Object> body,
                                   @RequestHeader(value = "tenantId", required = false) String tenantId) {
        return Result.ok(staffService.update(tenantId, body), "人员信息已更新");
    }

    @GetMapping("/worktime")
    public Result<Map<String, Object>> worktime(
            @RequestHeader(value = "tenantId", required = false) String tenantId) {
        return Result.ok(staffService.worktime(tenantId));
    }
}
