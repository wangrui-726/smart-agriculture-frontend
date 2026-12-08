package com.wangrui.agri.module.system.controller;

import com.wangrui.agri.common.Result;
import com.wangrui.agri.module.system.service.SystemLogService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/system/logs")
@RequiredArgsConstructor
public class SystemLogController {

    private final SystemLogService logService;

    @GetMapping
    public Result<Map<String, Object>> list(@RequestParam Map<String, String> query) {
        return Result.ok(logService.list(query));
    }
}
