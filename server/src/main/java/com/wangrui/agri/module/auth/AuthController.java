package com.wangrui.agri.module.auth;

import com.wangrui.agri.common.Result;
import com.wangrui.agri.security.LoginUser;
import com.wangrui.agri.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    public Result<Map<String, Object>> login(@RequestBody Map<String, Object> body) {
        return Result.ok(authService.loginBody(body), "登录成功");
    }

    @PostMapping("/sms-login")
    public Result<Map<String, Object>> smsLogin(@RequestBody Map<String, Object> body) {
        return Result.ok(authService.smsBody(body), "登录成功");
    }

    @PostMapping("/logout")
    public Result<Void> logout() {
        return Result.ok(null, "已退出登录");
    }

    @GetMapping("/menus")
    public Result<List<Map<String, Object>>> menus() {
        LoginUser user = SecurityUtils.requireUser();
        return Result.ok(authService.menus(user.getRoleKey()));
    }

    @GetMapping("/tenants")
    public Result<?> tenants() {
        return Result.ok(authService.tenants());
    }

    @GetMapping("/profile")
    public Result<Map<String, Object>> profile() {
        return Result.ok(authService.profile(SecurityUtils.requireUser()));
    }

    @PutMapping("/profile")
    public Result<Map<String, Object>> updateProfile(@RequestBody Map<String, Object> body) {
        return Result.ok(authService.updateProfile(SecurityUtils.requireUser(), body), "个人资料已更新");
    }

    @PutMapping("/password")
    public Result<Void> changePassword(@RequestBody Map<String, Object> body) {
        authService.changePassword(SecurityUtils.requireUser(), body);
        return Result.ok(null, "密码修改成功");
    }
}
