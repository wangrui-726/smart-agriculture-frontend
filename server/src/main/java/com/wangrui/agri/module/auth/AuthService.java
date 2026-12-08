package com.wangrui.agri.module.auth;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.wangrui.agri.common.BizException;
import com.wangrui.agri.module.system.entity.SysRoleMenuConfig;
import com.wangrui.agri.module.system.entity.SysTenant;
import com.wangrui.agri.module.system.entity.SysUser;
import com.wangrui.agri.module.system.mapper.SysRoleMenuConfigMapper;
import com.wangrui.agri.module.system.mapper.SysTenantMapper;
import com.wangrui.agri.module.system.mapper.SysUserMapper;
import com.wangrui.agri.security.JwtUtil;
import com.wangrui.agri.security.LoginUser;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 认证、菜单与个人资料业务
 */
@Service
@RequiredArgsConstructor
public class AuthService {

    private final SysUserMapper userMapper;
    private final SysTenantMapper tenantMapper;
    private final SysRoleMenuConfigMapper roleMenuConfigMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final ObjectMapper objectMapper;

    @Transactional
    public Map<String, Object> login(String username, String password, String tenantId) {
        String tenant = (tenantId == null || tenantId.isBlank()) ? "tenant001" : tenantId;
        SysTenant tenantRecord = tenantMapper.selectById(tenant);
        if (tenantRecord == null) {
            throw new BizException("所选租户不存在", 404);
        }
        if (!"active".equals(tenantRecord.getStatus())) {
            throw new BizException("该租户已停用，请联系平台管理员", 403);
        }
        SysUser user = userMapper.selectOne(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getTenantId, tenant)
                .eq(SysUser::getUsername, username)
                .last("limit 1"));
        if (user == null || !matches(password, user.getPassword())) {
            throw new BizException("账号或密码错误", 401);
        }
        if (!tenant.equals(user.getTenantId())) {
            throw new BizException("该账号不属于所选租户，请切换租户", 403);
        }
        if ("disabled".equals(user.getStatus())) {
            throw new BizException("该账号已被停用", 403);
        }
        return loginResult(user);
    }

    public Map<String, Object> smsLogin(String phone, String code) {
        if (!"123456".equals(code)) {
            throw new BizException("验证码不正确");
        }
        SysUser user = userMapper.selectOne(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getPhone, phone)
                .last("limit 1"));
        if (user == null) {
            throw new BizException("该手机号未注册，请使用演示手机号 13800000055", 404);
        }
        SysTenant tenant = tenantMapper.selectById(user.getTenantId());
        if (tenant == null || !"active".equals(tenant.getStatus())) {
            throw new BizException("该租户已停用，请联系平台管理员", 403);
        }
        return loginResult(user);
    }

    public List<Map<String, Object>> menus(String roleKey) {
        SysRoleMenuConfig config = roleMenuConfigMapper.selectById(roleKey);
        if (config == null || config.getPayload() == null) {
            return new ArrayList<>();
        }
        try {
            return objectMapper.readValue(config.getPayload(), new TypeReference<List<Map<String, Object>>>() {
            });
        } catch (Exception exception) {
            throw new BizException("菜单配置解析失败");
        }
    }

    public List<SysTenant> tenants() {
        return tenantMapper.selectList(new LambdaQueryWrapper<SysTenant>()
                .orderByAsc(SysTenant::getId));
    }

    public Map<String, Object> profile(LoginUser loginUser) {
        SysUser user = userMapper.selectById(loginUser.getId());
        if (user == null) {
            throw new BizException("登录状态已失效，请重新登录", 401);
        }
        return publicUser(user);
    }

    @Transactional
    public Map<String, Object> updateProfile(LoginUser loginUser, Map<String, Object> body) {
        SysUser user = userMapper.selectById(loginUser.getId());
        if (user == null) {
            throw new BizException("登录状态已失效，请重新登录", 401);
        }
        if (body.get("realName") != null) {
            user.setRealName(String.valueOf(body.get("realName")));
        }
        if (body.get("phone") != null) {
            String phone = String.valueOf(body.get("phone")).trim();
            if (!phone.isEmpty() && !phone.equals(user.getPhone())) {
                Long duplicated = userMapper.selectCount(new LambdaQueryWrapper<SysUser>()
                        .eq(SysUser::getPhone, phone)
                        .ne(SysUser::getId, user.getId()));
                if (duplicated != null && duplicated > 0) {
                    throw new BizException("该手机号已被其他账号使用");
                }
                user.setPhone(phone);
            }
        }
        if (body.get("email") != null) {
            user.setEmail(String.valueOf(body.get("email")));
        }
        userMapper.updateById(user);
        return publicUser(user);
    }

    @Transactional
    public void changePassword(LoginUser loginUser, Map<String, Object> body) {
        SysUser user = userMapper.selectById(loginUser.getId());
        if (user == null) {
            throw new BizException("登录状态已失效，请重新登录", 401);
        }
        String oldPassword = String.valueOf(body.getOrDefault("oldPassword", ""));
        if (!matches(oldPassword, user.getPassword())) {
            throw new BizException("原密码不正确");
        }
        String newPassword = String.valueOf(body.getOrDefault("newPassword", ""));
        if (newPassword.length() < 6) {
            throw new BizException("新密码长度至少 6 位");
        }
        user.setPassword(passwordEncoder.encode(newPassword));
        userMapper.updateById(user);
    }

    private Map<String, Object> loginResult(SysUser user) {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("token", jwtUtil.createToken(user.getUsername(), user.getTenantId()));
        result.put("userInfo", publicUser(user));
        result.put("roles", List.of(user.getRoleKey()));
        result.put("permissions", permissions(user));
        return result;
    }

    private Map<String, Object> publicUser(SysUser user) {
        Map<String, Object> info = new LinkedHashMap<>();
        info.put("id", user.getId());
        info.put("username", user.getUsername());
        info.put("realName", user.getRealName());
        info.put("phone", user.getPhone());
        info.put("email", user.getEmail());
        info.put("roleKey", user.getRoleKey());
        info.put("roleName", user.getRoleName());
        info.put("tenantId", user.getTenantId());
        info.put("deptName", user.getDeptName());
        info.put("avatar", user.getAvatar() == null ? "" : user.getAvatar());
        info.put("permissions", permissions(user));
        return info;
    }

    private List<String> permissions(SysUser user) {
        if (user.getPermissions() == null || user.getPermissions().isBlank()) {
            return List.of();
        }
        return Arrays.stream(user.getPermissions().split(","))
                .map(String::trim)
                .filter(item -> !item.isEmpty())
                .toList();
    }

    private boolean matches(String raw, String stored) {
        if (raw == null || stored == null) {
            return false;
        }
        if (stored.startsWith("$2a$") || stored.startsWith("$2b$") || stored.startsWith("$2y$")) {
            return passwordEncoder.matches(raw, stored);
        }
        return raw.equals(stored);
    }

    public Map<String, Object> loginBody(Map<String, Object> body) {
        String username = String.valueOf(body.getOrDefault("username", "")).trim();
        String password = String.valueOf(body.getOrDefault("password", ""));
        String tenantId = body.get("tenantId") == null ? "tenant001" : String.valueOf(body.get("tenantId"));
        if (username.isEmpty()) {
            throw new BizException("请输入账号");
        }
        return login(username, password, tenantId);
    }

    public Map<String, Object> smsBody(Map<String, Object> body) {
        String phone = String.valueOf(body.getOrDefault("phone", "")).trim();
        String code = String.valueOf(body.getOrDefault("code", ""));
        return smsLogin(phone, code);
    }

    public String now() {
        return LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
    }
}
