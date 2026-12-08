package com.wangrui.agri.module.system.controller;

import com.wangrui.agri.common.Result;
import com.wangrui.agri.module.system.service.SystemUserService;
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
@RequestMapping("/system/users")
@RequiredArgsConstructor
public class SystemUserController {

    private final SystemUserService userService;

    @GetMapping
    public Result<Map<String, Object>> list(@RequestParam Map<String, String> query) {
        return Result.ok(userService.list(query));
    }

    @GetMapping("/detail/{id}")
    public Result<Map<String, Object>> detail(@PathVariable("id") String id) {
        return Result.ok(userService.detail(id));
    }

    @PostMapping
    public Result<Map<String, Object>> create(@RequestBody Map<String, Object> body) {
        return Result.ok(userService.create(body), "新增用户成功");
    }

    @PutMapping
    public Result<Map<String, Object>> update(@RequestBody Map<String, Object> body) {
        return Result.ok(userService.update(body), "编辑用户成功");
    }

    @DeleteMapping
    public Result<Void> delete(@RequestParam Map<String, String> query) {
        userService.delete(query.get("id"));
        return Result.ok(null, "用户已删除");
    }

    @PutMapping("/role")
    public Result<Map<String, Object>> assignRole(@RequestBody Map<String, Object> body) {
        Map<String, Object> record = userService.assignRole(body);
        return Result.ok(record, "已将「" + record.get("name") + "」的角色调整为「" + record.get("role") + "」");
    }
}
