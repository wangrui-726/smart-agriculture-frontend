package com.wangrui.agri.module.trace;

import com.wangrui.agri.common.PageResult;
import com.wangrui.agri.common.Result;
import com.wangrui.agri.module.trace.entity.TraceBatch;
import com.wangrui.agri.module.trace.entity.TraceReport;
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
 * 溯源管理接口（PC 端）
 */
@RestController
@RequestMapping("/trace")
@RequiredArgsConstructor
public class TraceController {

    private final TraceService traceService;

    @GetMapping("/batch/list")
    public Result<PageResult<TraceBatch>> batchList(
            @RequestParam(value = "keyword", required = false) String keyword,
            @RequestParam(value = "crop", required = false) String crop,
            @RequestParam(value = "status", required = false) String status,
            @RequestParam(value = "startDate", required = false) String startDate,
            @RequestParam(value = "endDate", required = false) String endDate,
            @RequestParam(value = "page", defaultValue = "1") int page,
            @RequestParam(value = "pageSize", defaultValue = "10") int pageSize,
            @RequestHeader(value = "tenantId", required = false) String tenantHeader) {
        SecurityUtils.requireUser();
        return Result.ok(traceService.listBatches(keyword, crop, status, startDate, endDate,
                page, pageSize, tenant(tenantHeader)));
    }

    @PostMapping("/batch")
    public Result<TraceBatch> createBatch(@RequestBody Map<String, Object> body,
                                          @RequestHeader(value = "tenantId", required = false) String tenantHeader) {
        LoginUser user = SecurityUtils.requireUser();
        return Result.ok(traceService.createBatch(body, user, tenant(tenantHeader)), "批次创建成功");
    }

    @GetMapping("/batch/detail/{id}")
    public Result<TraceBatch> batchDetail(@PathVariable("id") Long id,
                                          @RequestHeader(value = "tenantId", required = false) String tenantHeader) {
        SecurityUtils.requireUser();
        return Result.ok(traceService.batchDetail(id, tenant(tenantHeader)));
    }

    @PutMapping("/batch")
    public Result<TraceBatch> updateBatch(@RequestBody Map<String, Object> body,
                                          @RequestHeader(value = "tenantId", required = false) String tenantHeader) {
        SecurityUtils.requireUser();
        return Result.ok(traceService.updateBatch(body, tenant(tenantHeader)), "批次更新成功");
    }

    @DeleteMapping("/batch")
    public Result<Void> deleteBatch(@RequestParam("id") Long id,
                                    @RequestHeader(value = "tenantId", required = false) String tenantHeader) {
        SecurityUtils.requireUser();
        traceService.deleteBatch(id, tenant(tenantHeader));
        return Result.ok(null, "批次已删除");
    }

    @GetMapping("/report/list")
    public Result<PageResult<TraceReport>> reportList(
            @RequestParam(value = "keyword", required = false) String keyword,
            @RequestParam(value = "conclusion", required = false) String conclusion,
            @RequestParam(value = "page", defaultValue = "1") int page,
            @RequestParam(value = "pageSize", defaultValue = "10") int pageSize,
            @RequestHeader(value = "tenantId", required = false) String tenantHeader) {
        SecurityUtils.requireUser();
        return Result.ok(traceService.listReports(keyword, conclusion, page, pageSize, tenant(tenantHeader)));
    }

    @GetMapping("/report/detail/{id}")
    public Result<TraceReport> reportDetail(@PathVariable("id") Long id,
                                            @RequestHeader(value = "tenantId", required = false) String tenantHeader) {
        SecurityUtils.requireUser();
        return Result.ok(traceService.reportDetail(id, tenant(tenantHeader)));
    }

    @PostMapping("/report")
    public Result<TraceReport> createReport(@RequestBody Map<String, Object> body,
                                            @RequestHeader(value = "tenantId", required = false) String tenantHeader) {
        LoginUser user = SecurityUtils.requireUser();
        return Result.ok(traceService.createReport(body, user, tenant(tenantHeader)), "检测报告创建成功");
    }

    @PutMapping("/report")
    public Result<TraceReport> updateReport(@RequestBody Map<String, Object> body,
                                            @RequestHeader(value = "tenantId", required = false) String tenantHeader) {
        SecurityUtils.requireUser();
        return Result.ok(traceService.updateReport(body, tenant(tenantHeader)), "检测报告更新成功");
    }

    @DeleteMapping("/report")
    public Result<Void> deleteReport(@RequestParam("id") Long id,
                                     @RequestHeader(value = "tenantId", required = false) String tenantHeader) {
        SecurityUtils.requireUser();
        traceService.deleteReport(id, tenant(tenantHeader));
        return Result.ok(null, "检测报告已删除");
    }

    /** 优先使用请求头租户，其次回落到登录用户所属租户 */
    private static String tenant(String tenantHeader) {
        return SecurityUtils.currentTenantId(tenantHeader);
    }
}
