package com.wangrui.agri.module.mobile.controller;

import com.wangrui.agri.common.Result;
import com.wangrui.agri.module.farm.entity.FarmPlan;
import com.wangrui.agri.module.farm.FarmService;
import com.wangrui.agri.module.mobile.entity.MobileControlDevice;
import com.wangrui.agri.module.mobile.service.MobileService;
import com.wangrui.agri.module.mobile.service.MobileUploadService;
import com.wangrui.agri.security.LoginUser;
import com.wangrui.agri.security.SecurityUtils;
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
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

/**
 * 农户移动端接口，需登录并按当前用户与租户隔离
 */
@RestController
@RequestMapping("/mobile")
@RequiredArgsConstructor
public class MobileController {

    private final MobileService mobileService;
    private final MobileUploadService uploadService;
    private final FarmService farmService;

    @GetMapping("/dashboard")
    public Result<Map<String, Object>> dashboard() {
        LoginUser user = SecurityUtils.requireUser();
        return Result.ok(mobileService.dashboard(user.getTenantId()));
    }

    @GetMapping("/env")
    public Result<Map<String, Object>> env() {
        LoginUser user = SecurityUtils.requireUser();
        return Result.ok(mobileService.env(user.getTenantId()));
    }

    @PostMapping("/env/refresh")
    public Result<Map<String, Object>> refreshEnv() {
        LoginUser user = SecurityUtils.requireUser();
        return Result.ok(mobileService.refreshEnv(user.getTenantId()), "环境数据已刷新");
    }

    @GetMapping("/videos")
    public Result<Map<String, Object>> videos() {
        LoginUser user = SecurityUtils.requireUser();
        return Result.ok(mobileService.videos(user.getTenantId()));
    }

    @GetMapping("/task")
    public Result<Map<String, Object>> task() {
        LoginUser user = SecurityUtils.requireUser();
        return Result.ok(mobileService.task(user.getTenantId(), user.getId()));
    }

    @GetMapping("/tasks")
    public Result<Map<String, Object>> taskList() {
        LoginUser user = SecurityUtils.requireUser();
        return Result.ok(mobileService.taskList(user.getTenantId()));
    }

    @GetMapping("/tasks/detail/{id}")
    public Result<FarmPlan> taskDetail(@PathVariable("id") Long id) {
        LoginUser user = SecurityUtils.requireUser();
        return Result.ok(mobileService.taskDetail(user.getTenantId(), id));
    }

    @PostMapping("/tasks")
    public Result<FarmPlan> createTask(@RequestBody Map<String, Object> body) {
        LoginUser user = SecurityUtils.requireUser();
        return Result.ok(farmService.createPlan(body, user.getTenantId()), "移动工单创建成功");
    }

    @PutMapping("/tasks")
    public Result<FarmPlan> updateTask(@RequestBody Map<String, Object> body) {
        LoginUser user = SecurityUtils.requireUser();
        return Result.ok(farmService.updatePlan(body, user.getTenantId()), "移动工单更新成功");
    }

    @DeleteMapping("/tasks")
    public Result<Void> deleteTask(@RequestParam("id") Long id) {
        LoginUser user = SecurityUtils.requireUser();
        farmService.deletePlan(id, user.getTenantId());
        return Result.ok(null, "移动工单已删除");
    }

    @GetMapping("/task/punches")
    public Result<Map<String, Object>> punches(@RequestParam(value = "planId", required = false) Long planId) {
        LoginUser user = SecurityUtils.requireUser();
        String owner = user.getRealName() == null || user.getRealName().isBlank()
                ? user.getUsername() : user.getRealName();
        return Result.ok(mobileService.punches(user.getTenantId(), owner, planId));
    }

    @GetMapping("/task/worklogs")
    public Result<Map<String, Object>> workLogs(@RequestParam(value = "page", required = false) Integer page,
                                                @RequestParam(value = "pageSize", required = false) Integer pageSize) {
        LoginUser user = SecurityUtils.requireUser();
        return Result.ok(mobileService.workLogs(user.getTenantId(), user.getId(), page, pageSize));
    }

    @GetMapping("/task/worklogs/detail/{id}")
    public Result<Map<String, Object>> workLogDetail(@PathVariable("id") Long id) {
        LoginUser user = SecurityUtils.requireUser();
        return Result.ok(mobileService.workLogDetail(user.getTenantId(), id));
    }

    @PutMapping("/task/worklogs")
    public Result<Map<String, Object>> updateWorkLog(@RequestBody Map<String, Object> body) {
        LoginUser user = SecurityUtils.requireUser();
        return Result.ok(mobileService.updateWorkLog(user.getTenantId(), body), "工时记录已更新");
    }

    @DeleteMapping("/task/worklogs")
    public Result<Void> deleteWorkLog(@RequestParam("id") Long id) {
        LoginUser user = SecurityUtils.requireUser();
        mobileService.deleteWorkLog(user.getTenantId(), id);
        return Result.ok(null, "工时记录已删除");
    }

    @PostMapping("/task/worklog")
    public Result<Map<String, Object>> addWorkLog(@RequestBody Map<String, Object> body) {
        LoginUser user = SecurityUtils.requireUser();
        return Result.ok(mobileService.addWorkLog(user.getTenantId(), user.getId(), body), "工时记录已保存");
    }

    @PostMapping("/task/punch")
    public Result<Map<String, Object>> punch(@RequestBody Map<String, Object> body) {
        LoginUser user = SecurityUtils.requireUser();
        return Result.ok(mobileService.punch(user.getTenantId(), user, body), "打卡成功，照片已上传");
    }

    @GetMapping("/parcels")
    public Result<Map<String, Object>> parcels() {
        LoginUser user = SecurityUtils.requireUser();
        return Result.ok(mobileService.parcels(user.getTenantId()));
    }

    @GetMapping("/control/devices")
    public Result<Map<String, Object>> controlDevices() {
        LoginUser user = SecurityUtils.requireUser();
        return Result.ok(mobileService.controlDevices(user.getTenantId()));
    }

    @PutMapping("/control/switch")
    public Result<MobileControlDevice> switchDevice(@RequestBody Map<String, Object> body) {
        LoginUser user = SecurityUtils.requireUser();
        MobileControlDevice device = mobileService.switchDevice(user.getTenantId(), body);
        String message = device.getName() + " 已" + (Boolean.TRUE.equals(device.getRunning()) ? "开启" : "停止");
        return Result.ok(device, message);
    }

    @PutMapping("/control/batch")
    public Result<Map<String, Object>> batchControl(@RequestBody Map<String, Object> body) {
        LoginUser user = SecurityUtils.requireUser();
        boolean running = Boolean.parseBoolean(String.valueOf(body.get("running")));
        return Result.ok(mobileService.batchControl(user.getTenantId(), body), running ? "已批量开启" : "已批量停止");
    }

    @PostMapping("/harvests")
    public Result<Map<String, Object>> createHarvest(@RequestBody Map<String, Object> body) {
        LoginUser user = SecurityUtils.requireUser();
        return Result.ok(mobileService.createHarvest(user.getTenantId(), user.getId(), body), "采收登记已提交");
    }

    @GetMapping("/harvests")
    public Result<Map<String, Object>> harvests(@RequestParam(value = "page", required = false) Integer page,
                                                @RequestParam(value = "pageSize", required = false) Integer pageSize) {
        LoginUser user = SecurityUtils.requireUser();
        return Result.ok(mobileService.harvests(user.getTenantId(), user.getId(), page, pageSize));
    }

    @GetMapping("/harvests/detail/{id}")
    public Result<Map<String, Object>> harvestDetail(@PathVariable("id") Long id) {
        LoginUser user = SecurityUtils.requireUser();
        return Result.ok(mobileService.harvestDetail(user.getTenantId(), id));
    }

    @PutMapping("/harvests")
    public Result<Map<String, Object>> updateHarvest(@RequestBody Map<String, Object> body) {
        LoginUser user = SecurityUtils.requireUser();
        return Result.ok(mobileService.updateHarvest(user.getTenantId(), body), "采收记录已更新");
    }

    @DeleteMapping("/harvests")
    public Result<Void> deleteHarvest(@RequestParam("id") Long id) {
        LoginUser user = SecurityUtils.requireUser();
        mobileService.deleteHarvest(user.getTenantId(), id);
        return Result.ok(null, "采收记录已删除");
    }

    @PostMapping("/upload")
    public Result<Map<String, Object>> upload(@RequestParam("file") MultipartFile file) {
        SecurityUtils.requireUser();
        return Result.ok(uploadService.save(file), "图片上传成功");
    }

    @GetMapping("/alerts")
    public Result<Map<String, Object>> alerts() {
        LoginUser user = SecurityUtils.requireUser();
        return Result.ok(mobileService.alerts(user.getTenantId()));
    }

    @PutMapping("/alerts/handle")
    public Result<Map<String, Object>> handleAlert(@RequestBody Map<String, Object> body) {
        LoginUser user = SecurityUtils.requireUser();
        return Result.ok(mobileService.handleAlert(user.getTenantId(), body), "告警已标记为已处理");
    }

    @GetMapping("/profile/summary")
    public Result<Map<String, Object>> profileSummary() {
        LoginUser user = SecurityUtils.requireUser();
        return Result.ok(mobileService.profileSummary(user.getTenantId()));
    }
}
