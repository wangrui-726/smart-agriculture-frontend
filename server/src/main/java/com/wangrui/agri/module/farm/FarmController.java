package com.wangrui.agri.module.farm;

import com.wangrui.agri.common.Result;
import com.wangrui.agri.module.farm.entity.FarmHarvest;
import com.wangrui.agri.module.farm.entity.FarmInput;
import com.wangrui.agri.module.farm.entity.FarmPlan;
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

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 农事管理接口（PC 端）
 */
@RestController
@RequestMapping("/farm")
@RequiredArgsConstructor
public class FarmController {

    private final FarmService farmService;

    @GetMapping("/plans")
    public Result<Map<String, Object>> plans(@RequestParam(value = "keyword", required = false) String keyword,
                                             @RequestParam(value = "status", required = false) String status,
                                             @RequestHeader(value = "tenantId", required = false) String tenantHeader) {
        SecurityUtils.requireUser();
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("list", farmService.listPlans(keyword, status, tenant(tenantHeader)));
        data.put("records", data.get("list"));
        return Result.ok(data);
    }

    @PostMapping("/plans")
    public Result<FarmPlan> createPlan(@RequestBody Map<String, Object> body,
                                       @RequestHeader(value = "tenantId", required = false) String tenantHeader) {
        SecurityUtils.requireUser();
        return Result.ok(farmService.createPlan(body, tenant(tenantHeader)), "新建工单成功");
    }

    @PutMapping("/plans/dispatch")
    public Result<FarmPlan> dispatch(@RequestBody Map<String, Object> body,
                                     @RequestHeader(value = "tenantId", required = false) String tenantHeader) {
        LoginUser user = SecurityUtils.requireUser();
        FarmPlan plan = farmService.dispatch(body, tenant(tenantHeader), user.getRealName());
        return Result.ok(plan, "工单已派发给「" + plan.getOwner() + "」");
    }

    @GetMapping("/plans/detail/{id}")
    public Result<FarmPlan> planDetail(@PathVariable("id") Long id,
                                       @RequestHeader(value = "tenantId", required = false) String tenantHeader) {
        SecurityUtils.requireUser();
        return Result.ok(farmService.planDetail(id, tenant(tenantHeader)));
    }

    @PutMapping("/plans")
    public Result<FarmPlan> updatePlan(@RequestBody Map<String, Object> body,
                                       @RequestHeader(value = "tenantId", required = false) String tenantHeader) {
        SecurityUtils.requireUser();
        return Result.ok(farmService.updatePlan(body, tenant(tenantHeader)), "工单更新成功");
    }

    @DeleteMapping("/plans")
    public Result<Void> deletePlan(@RequestParam("id") Long id,
                                   @RequestHeader(value = "tenantId", required = false) String tenantHeader) {
        SecurityUtils.requireUser();
        farmService.deletePlan(id, tenant(tenantHeader));
        return Result.ok(null, "工单已删除");
    }

    @GetMapping("/plans/checkins")
    public Result<Map<String, Object>> checkins(@RequestParam("id") Long id,
                                                @RequestHeader(value = "tenantId", required = false) String tenantHeader) {
        SecurityUtils.requireUser();
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("list", farmService.listCheckins(id, tenant(tenantHeader)));
        data.put("records", data.get("list"));
        return Result.ok(data);
    }

    @GetMapping("/ledgers")
    public Result<Map<String, Object>> ledgers(@RequestParam(value = "type", required = false) String type,
                                               @RequestParam(value = "operator", required = false) String operator,
                                               @RequestParam(value = "startDate", required = false) String startDate,
                                               @RequestParam(value = "endDate", required = false) String endDate,
                                               @RequestHeader(value = "tenantId", required = false) String tenantHeader) {
        SecurityUtils.requireUser();
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("list", farmService.listLedgers(type, operator, startDate, endDate, tenant(tenantHeader)));
        data.put("records", data.get("list"));
        return Result.ok(data);
    }

    @GetMapping("/inputs")
    public Result<Map<String, Object>> inputs(
            @RequestHeader(value = "tenantId", required = false) String tenantHeader) {
        SecurityUtils.requireUser();
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("list", farmService.listInputs(tenant(tenantHeader)));
        data.put("records", data.get("list"));
        return Result.ok(data);
    }

    @GetMapping("/inputs/detail/{id}")
    public Result<FarmInput> inputDetail(@PathVariable("id") Long id,
                                         @RequestHeader(value = "tenantId", required = false) String tenantHeader) {
        SecurityUtils.requireUser();
        return Result.ok(farmService.inputDetail(id, tenant(tenantHeader)));
    }

    @PostMapping("/inputs")
    public Result<FarmInput> createInput(@RequestBody Map<String, Object> body,
                                         @RequestHeader(value = "tenantId", required = false) String tenantHeader) {
        SecurityUtils.requireUser();
        return Result.ok(farmService.createInput(body, tenant(tenantHeader)), "农资创建成功");
    }

    @PutMapping("/inputs")
    public Result<FarmInput> updateInput(@RequestBody Map<String, Object> body,
                                         @RequestHeader(value = "tenantId", required = false) String tenantHeader) {
        SecurityUtils.requireUser();
        return Result.ok(farmService.updateInput(body, tenant(tenantHeader)), "农资更新成功");
    }

    @DeleteMapping("/inputs")
    public Result<Void> deleteInput(@RequestParam("id") Long id,
                                    @RequestHeader(value = "tenantId", required = false) String tenantHeader) {
        SecurityUtils.requireUser();
        farmService.deleteInput(id, tenant(tenantHeader));
        return Result.ok(null, "农资已删除");
    }

    @PostMapping("/inputs/inbound")    public Result<FarmInput> inbound(@RequestBody Map<String, Object> body,
                                     @RequestHeader(value = "tenantId", required = false) String tenantHeader) {
        LoginUser user = SecurityUtils.requireUser();
        FarmInput record = farmService.inbound(body, tenant(tenantHeader), user.getRealName());
        String quantity = FarmService.formatQuantity(FarmService.toDouble(body.get("quantity")));
        return Result.ok(record, record.getName() + " 入库 " + quantity + " " + nullSafe(record.getUnit()));
    }

    @PostMapping("/inputs/outbound")
    public Result<FarmInput> outbound(@RequestBody Map<String, Object> body,
                                      @RequestHeader(value = "tenantId", required = false) String tenantHeader) {
        LoginUser user = SecurityUtils.requireUser();
        FarmInput record = farmService.outbound(body, tenant(tenantHeader), user.getRealName());
        String quantity = FarmService.formatQuantity(FarmService.toDouble(body.get("quantity")));
        return Result.ok(record, record.getName() + " 出库 " + quantity + " " + nullSafe(record.getUnit()));
    }

    @PostMapping("/inputs/stocktake")
    public Result<Map<String, Object>> stocktake(@RequestBody(required = false) Map<String, Object> body,
                                                 @RequestHeader(value = "tenantId", required = false) String tenantHeader) {
        LoginUser user = SecurityUtils.requireUser();
        Object rawRows = body == null ? null : body.get("rows");
        List<?> rows = List.of();
        if (rawRows instanceof List<?> list) {
            rows = list;
        }
        int changed = farmService.stocktake(rows, tenant(tenantHeader), user.getRealName());
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("changed", changed);
        String message = changed > 0 ? "盘点完成，已调整 " + changed + " 项农资库存" : "盘点完成，账实一致";
        return Result.ok(data, message);
    }

    @GetMapping("/harvests")
    public Result<Map<String, Object>> harvests(@RequestParam(value = "crop", required = false) String crop,
                                                @RequestParam(value = "plot", required = false) String plot,
                                                @RequestParam(value = "startDate", required = false) String startDate,
                                                @RequestParam(value = "endDate", required = false) String endDate,
                                                @RequestHeader(value = "tenantId", required = false) String tenantHeader) {
        SecurityUtils.requireUser();
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("list", farmService.listHarvests(crop, plot, startDate, endDate, tenant(tenantHeader)));
        data.put("records", data.get("list"));
        return Result.ok(data);
    }

    @PostMapping("/harvests")
    public Result<FarmHarvest> createHarvest(@RequestBody Map<String, Object> body,
                                             @RequestHeader(value = "tenantId", required = false) String tenantHeader) {
        SecurityUtils.requireUser();
        return Result.ok(farmService.createHarvest(body, tenant(tenantHeader)), "采收批次登记成功");
    }

    @GetMapping("/harvests/detail/{id}")
    public Result<FarmHarvest> harvestDetail(@PathVariable("id") Long id,
                                             @RequestHeader(value = "tenantId", required = false) String tenantHeader) {
        SecurityUtils.requireUser();
        return Result.ok(farmService.harvestDetail(id, tenant(tenantHeader)));
    }

    @PutMapping("/harvests")
    public Result<FarmHarvest> updateHarvest(@RequestBody Map<String, Object> body,
                                             @RequestHeader(value = "tenantId", required = false) String tenantHeader) {
        SecurityUtils.requireUser();
        return Result.ok(farmService.updateHarvest(body, tenant(tenantHeader)), "采收批次更新成功");
    }

    @DeleteMapping("/harvests")
    public Result<Void> deleteHarvest(@RequestParam("id") Long id,
                                      @RequestHeader(value = "tenantId", required = false) String tenantHeader) {
        SecurityUtils.requireUser();
        farmService.deleteHarvest(id, tenant(tenantHeader));
        return Result.ok(null, "采收批次已删除");
    }

    /** 优先使用请求头租户，其次回落到登录用户所属租户 */
    private static String tenant(String tenantHeader) {
        return SecurityUtils.currentTenantId(tenantHeader);
    }

    private static String nullSafe(String value) {
        return value == null ? "" : value;
    }
}
