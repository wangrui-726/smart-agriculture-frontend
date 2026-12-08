package com.wangrui.agri.module.system.controller;

import com.wangrui.agri.common.Result;
import com.wangrui.agri.module.system.service.SystemMenuService;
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
@RequestMapping("/system/menu")
@RequiredArgsConstructor
public class SystemMenuController {

    private final SystemMenuService menuService;

    @GetMapping("/tree")
    public Result<List<Map<String, Object>>> tree(@RequestParam Map<String, String> query) {
        return Result.ok(menuService.tree(query));
    }

    @GetMapping("/detail/{id}")
    public Result<Map<String, Object>> detail(@PathVariable("id") String id) {
        return Result.ok(menuService.detail(id));
    }

    @PostMapping
    public Result<Map<String, Object>> create(@RequestBody Map<String, Object> body) {
        return Result.ok(menuService.create(body), "菜单创建成功");
    }

    @PutMapping
    public Result<Map<String, Object>> update(@RequestBody Map<String, Object> body) {
        return Result.ok(menuService.update(body), "菜单更新成功");
    }

    @DeleteMapping
    public Result<Void> delete(@RequestParam Map<String, String> query) {
        menuService.delete(query.get("id"));
        return Result.ok(null, "菜单已删除");
    }
}
