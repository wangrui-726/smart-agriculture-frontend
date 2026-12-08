package com.wangrui.agri.module.board.controller;

import com.wangrui.agri.common.BizException;
import com.wangrui.agri.common.Result;
import com.wangrui.agri.module.board.entity.PestWarning;
import com.wangrui.agri.module.board.service.BoardService;
import com.wangrui.agri.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/board")
@RequiredArgsConstructor
public class BoardController {

    private final BoardService boardService;

    @GetMapping("/overview")
    public Result<Map<String, Object>> overview(
            @RequestHeader(value = "tenantId", required = false) String headerTenantId) {
        return Result.ok(boardService.overview(tenantId(headerTenantId)));
    }

    @GetMapping("/home")
    public Result<Map<String, Object>> home(
            @RequestHeader(value = "tenantId", required = false) String headerTenantId) {
        return Result.ok(boardService.home(tenantId(headerTenantId)));
    }

    @GetMapping("/trend")
    public Result<Map<String, Object>> trend(
            @RequestHeader(value = "tenantId", required = false) String headerTenantId) {
        Map<String, Object> overview = boardService.overview(tenantId(headerTenantId));
        Map<String, Object> result = new java.util.LinkedHashMap<>();
        result.put("envTrend", overview.get("envTrend"));
        result.put("trend", overview.get("envTrend"));
        return Result.ok(result);
    }

    @GetMapping("/growth")
    public Result<Map<String, Object>> growth(
            @RequestHeader(value = "tenantId", required = false) String headerTenantId,
            @RequestParam(required = false) String plot,
            @RequestParam(required = false) String crop) {
        return Result.ok(boardService.growth(tenantId(headerTenantId), plot, crop));
    }

    @GetMapping("/pest")
    public Result<Map<String, Object>> pest(
            @RequestHeader(value = "tenantId", required = false) String headerTenantId,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String level,
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer pageSize) {
        return Result.ok(boardService.pest(tenantId(headerTenantId), keyword, type, level, page, pageSize));
    }

    @PutMapping("/pest/handle")
    public Result<PestWarning> handlePest(
            @RequestHeader(value = "tenantId", required = false) String headerTenantId,
            @RequestBody Map<String, Object> body) {
        return Result.ok(boardService.handlePest(tenantId(headerTenantId), body), "预警已标记为已处置");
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
