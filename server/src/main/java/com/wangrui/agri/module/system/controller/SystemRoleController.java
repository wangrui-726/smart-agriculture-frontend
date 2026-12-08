package com.wangrui.agri.module.system.controller;

import com.wangrui.agri.common.Result;
import com.wangrui.agri.module.system.service.SystemRoleService;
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

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/system/roles")
@RequiredArgsConstructor
public class SystemRoleController {

    private final SystemRoleService roleService;

    @GetMapping
    public Result<Map<String, Object>> list() {
        return Result.ok(roleService.list());
    }

    @PostMapping
    public Result<Map<String, Object>> create(@RequestBody Map<String, Object> body) {
        Map<String, Object> record = roleService.create(body);
        return Result.ok(record, "新增角色「" + record.get("name") + "」成功");
    }

    @GetMapping("/detail/{key}")
    public Result<Map<String, Object>> detail(@PathVariable("key") String key) {
        return Result.ok(roleService.detail(key));
    }

    @PutMapping
    public Result<Map<String, Object>> update(@RequestBody Map<String, Object> body) {
        return Result.ok(roleService.update(body), "角色更新成功");
    }

    @DeleteMapping
    public Result<Void> delete(@RequestParam("key") String key) {
        roleService.delete(key);
        return Result.ok(null, "角色已删除");
    }

    @PutMapping("/permissions")
    public Result<Map<String, Object>> savePermissions(@RequestBody Map<String, Object> body) {
        Map<String, Object> result = roleService.savePermissions(body);
        List<?> checkedKeys = (List<?>) result.get("checkedKeys");
        return Result.ok(result, "已保存权限，共 " + checkedKeys.size() + " 项");
    }
}
