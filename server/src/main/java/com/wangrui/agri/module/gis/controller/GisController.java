package com.wangrui.agri.module.gis.controller;

import com.wangrui.agri.common.BizException;
import com.wangrui.agri.common.PageResult;
import com.wangrui.agri.common.Result;
import com.wangrui.agri.module.gis.entity.GisLayer;
import com.wangrui.agri.module.gis.service.GisService;
import com.wangrui.agri.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/gis")
@RequiredArgsConstructor
public class GisController {

    private final GisService gisService;

    @GetMapping("/overview")
    public Result<Map<String, Object>> overview(
            @RequestHeader(value = "tenantId", required = false) String headerTenantId) {
        return Result.ok(gisService.overview(tenantId(headerTenantId)));
    }

    @GetMapping("/plots")
    public Result<PageResult<Map<String, Object>>> plots(
            @RequestHeader(value = "tenantId", required = false) String headerTenantId,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String crop,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer pageSize) {
        return Result.ok(gisService.plots(tenantId(headerTenantId), keyword, crop, status, page, pageSize));
    }

    @PostMapping("/plots")
    public Result<Map<String, Object>> createPlot(
            @RequestHeader(value = "tenantId", required = false) String headerTenantId,
            @RequestBody Map<String, Object> body) {
        return Result.ok(gisService.createPlot(tenantId(headerTenantId), body), "地块档案创建成功");
    }

    @PutMapping("/plots")
    public Result<Map<String, Object>> updatePlot(
            @RequestHeader(value = "tenantId", required = false) String headerTenantId,
            @RequestBody Map<String, Object> body) {
        return Result.ok(gisService.updatePlot(tenantId(headerTenantId), body), "地块档案更新成功");
    }

    @DeleteMapping("/plots")
    public Result<Void> deletePlot(
            @RequestHeader(value = "tenantId", required = false) String headerTenantId,
            @RequestParam String id) {
        gisService.deletePlot(tenantId(headerTenantId), id);
        return Result.ok(null, "地块档案已删除");
    }

    @GetMapping("/layers")
    public Result<List<GisLayer>> layers(
            @RequestHeader(value = "tenantId", required = false) String headerTenantId) {
        return Result.ok(gisService.layers(tenantId(headerTenantId)));
    }

    @PutMapping("/layers")
    public Result<List<GisLayer>> updateLayers(
            @RequestHeader(value = "tenantId", required = false) String headerTenantId,
            @RequestBody Map<String, Object> body) {
        return Result.ok(gisService.updateLayers(tenantId(headerTenantId), body), "图层配置已保存");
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
