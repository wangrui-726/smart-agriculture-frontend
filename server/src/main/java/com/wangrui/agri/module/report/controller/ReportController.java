package com.wangrui.agri.module.report.controller;

import com.wangrui.agri.common.BizException;
import com.wangrui.agri.common.Result;
import com.wangrui.agri.module.report.entity.ReportRecord;
import com.wangrui.agri.module.report.service.ReportService;
import com.wangrui.agri.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.Map;

@RestController
@RequestMapping("/report")
@RequiredArgsConstructor
public class ReportController {

    private final ReportService reportService;

    @GetMapping("/center")
    public Result<Map<String, Object>> center(
            @RequestHeader(value = "tenantId", required = false) String headerTenantId,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String typeKey,
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer pageSize) {
        return Result.ok(reportService.center(tenantId(headerTenantId), keyword, typeKey, page, pageSize));
    }

    @PostMapping("/center/generate")
    public Result<ReportRecord> generate(
            @RequestHeader(value = "tenantId", required = false) String headerTenantId,
            @RequestBody Map<String, Object> body) {
        return Result.ok(reportService.generate(tenantId(headerTenantId), body), "报表生成成功");
    }

    @GetMapping("/export")
    public ResponseEntity<byte[]> export(
            @RequestHeader(value = "tenantId", required = false) String headerTenantId,
            @RequestParam(required = false) String typeKey,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        String tenantId = tenantId(headerTenantId);
        byte[] bytes = reportService.exportXlsx(tenantId, typeKey, startDate, endDate);
        String filename = "智慧农业报表_" + LocalDate.now() + ".xlsx";
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.attachment()
                                .filename(filename, StandardCharsets.UTF_8)
                                .build()
                                .toString())
                .contentType(MediaType.parseMediaType(
                        "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .body(bytes);
    }

    @GetMapping("/alarm")
    public Result<Map<String, Object>> alarm(
            @RequestHeader(value = "tenantId", required = false) String headerTenantId,
            @RequestParam(required = false) String level,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer pageSize) {
        return Result.ok(reportService.alarm(tenantId(headerTenantId), level, status, type, page, pageSize));
    }

    @GetMapping("/trace")
    public Result<Map<String, Object>> trace(
            @RequestHeader(value = "tenantId", required = false) String headerTenantId,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String channel,
            @RequestParam(required = false) String result,
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer pageSize) {
        return Result.ok(reportService.trace(tenantId(headerTenantId), keyword, channel, result, page, pageSize));
    }

    private String tenantId(String headerTenantId) {
        SecurityUtils.requireUser();
        String tenantId = SecurityUtils.currentTenantId(headerTenantId);
        if (tenantId == null || tenantId.isBlank()) {
            throw new BizException("登录状态已失效，请重新登录", 401);
        }
        return tenantId;
    }
}
