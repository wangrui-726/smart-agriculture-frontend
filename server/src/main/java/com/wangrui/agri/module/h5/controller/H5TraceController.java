package com.wangrui.agri.module.h5.controller;

import com.wangrui.agri.common.Result;
import com.wangrui.agri.module.h5.service.H5TraceService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * 消费者溯源 H5 接口，免登录访问
 */
@RestController
@RequestMapping("/h5/trace")
@RequiredArgsConstructor
public class H5TraceController {

    private final H5TraceService h5TraceService;

    @GetMapping("/start")
    public Result<Map<String, Object>> start() {
        return Result.ok(h5TraceService.start());
    }

    @GetMapping("/detail")
    public Result<Map<String, Object>> detail(@RequestParam("code") String code) {
        return Result.ok(h5TraceService.detail(code));
    }

    @GetMapping("/report")
    public Result<Map<String, Object>> report(@RequestParam("code") String code) {
        return Result.ok(h5TraceService.report(code));
    }

    @GetMapping("/verify")
    public Result<Map<String, Object>> verify(@RequestParam("code") String code) {
        return Result.ok(h5TraceService.verify(code));
    }

    @PostMapping("/verify")
    public Result<Map<String, Object>> submitVerify(@RequestBody Map<String, Object> body) {
        Map<String, Object> data = h5TraceService.submitVerify(body);
        return Result.ok(data, String.valueOf(data.get("message")));
    }
}
