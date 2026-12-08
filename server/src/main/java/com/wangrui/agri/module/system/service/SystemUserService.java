package com.wangrui.agri.module.system.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.wangrui.agri.common.BizException;
import com.wangrui.agri.module.system.entity.SysUser;
import com.wangrui.agri.module.system.mapper.SysUserMapper;
import com.wangrui.agri.security.LoginUser;
import com.wangrui.agri.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 系统用户管理业务
 */
@Service
@RequiredArgsConstructor
public class SystemUserService {

    private static final List<String> ROLE_OPTIONS =
            List.of("系统超级管理员", "园区管理员", "运维人员", "农户", "监管人员");

    private static final Map<String, String> ROLE_KEYS = Map.of(
            "系统超级管理员", "admin",
            "园区管理员", "manager",
            "运维人员", "operator",
            "农户", "worker",
            "监管人员", "regulator");

    private final SysUserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    public Map<String, Object> list(Map<String, String> query) {
        String keyword = text(query.get("keyword"));
        String role = text(query.get("role"));
        String status = text(query.get("status"));
        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getTenantId, currentTenantId())
                .orderByAsc(SysUser::getId);
        if (!keyword.isEmpty()) {
            wrapper.and(w -> w.like(SysUser::getUsername, keyword)
                    .or().like(SysUser::getRealName, keyword)
                    .or().like(SysUser::getPhone, keyword));
        }
        if (!role.isEmpty()) {
            wrapper.eq(SysUser::getRoleName, role);
        }
        if (!status.isEmpty()) {
            wrapper.eq(SysUser::getStatus, status);
        }
        List<Map<String, Object>> all = userMapper.selectList(wrapper).stream()
                .map(this::toView)
                .collect(Collectors.toList());

        int page = Math.max(intValue(query.get("page"), 1), 1);
        int pageSize = Math.max(intValue(query.get("pageSize"), 100), 1);
        int from = Math.min((page - 1) * pageSize, all.size());
        int to = Math.min(from + pageSize, all.size());
        List<Map<String, Object>> rows = new ArrayList<>(all.subList(from, to));

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("list", rows);
        result.put("records", rows);
        result.put("total", all.size());
        result.put("page", page);
        result.put("pageSize", pageSize);
        result.put("roles", ROLE_OPTIONS);
        return result;
    }

    public Map<String, Object> detail(String id) {
        return toView(findUser(id));
    }

    @Transactional
    public Map<String, Object> create(Map<String, Object> body) {
        String username = text(body.get("username"));
        String name = text(body.get("name"));
        String phone = text(body.get("phone"));
        String email = text(body.get("email"));
        String department = text(body.get("department"));
        String role = text(body.get("role"));
        if (username.isEmpty() || name.isEmpty() || phone.isEmpty()
                || email.isEmpty() || department.isEmpty() || role.isEmpty()) {
            throw new BizException("用户信息不完整");
        }
        if (usernameExists(username, null)) {
            throw new BizException("该账号已存在");
        }
        if (phoneExists(phone, null)) {
            throw new BizException("该手机号已存在");
        }
        if (!ROLE_OPTIONS.contains(role)) {
            throw new BizException("角色不合法");
        }

        SysUser user = new SysUser();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode("123456"));
        user.setRealName(name);
        user.setPhone(phone);
        user.setEmail(email);
        user.setRoleName(role);
        user.setRoleKey(ROLE_KEYS.get(role));
        user.setDepartment(department);
        user.setDeptName(department);
        user.setBase("-");
        user.setStatus("启用");
        user.setLastLogin("-");
        user.setTenantId(currentTenantId());
        user.setCreatedAt(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        userMapper.insert(user);
        return toView(user);
    }

    @Transactional
    public Map<String, Object> update(Map<String, Object> body) {
        SysUser user = findUser(body.get("id"));
        if (body.containsKey("role")) {
            String role = text(body.get("role"));
            if (!role.isEmpty() && !ROLE_OPTIONS.contains(role)) {
                throw new BizException("角色不合法");
            }
            if (!role.isEmpty()) {
                user.setRoleName(role);
                user.setRoleKey(ROLE_KEYS.get(role));
            }
        }
        if (body.containsKey("username")) {
            String username = text(body.get("username"));
            if (!username.isEmpty() && !username.equals(user.getUsername())) {
                if (usernameExists(username, user.getId())) {
                    throw new BizException("该账号已存在");
                }
                user.setUsername(username);
            }
        }
        if (body.containsKey("name")) {
            user.setRealName(text(body.get("name")));
        }
        if (body.containsKey("phone")) {
            String phone = text(body.get("phone"));
            if (!phone.isEmpty() && !phone.equals(user.getPhone())) {
                if (phoneExists(phone, user.getId())) {
                    throw new BizException("该手机号已存在");
                }
                user.setPhone(phone);
            }
        }
        if (body.containsKey("email")) {
            user.setEmail(text(body.get("email")));
        }
        if (body.containsKey("department")) {
            String department = text(body.get("department"));
            user.setDepartment(department);
            user.setDeptName(department);
        }
        userMapper.updateById(user);
        return toView(user);
    }

    @Transactional
    public void delete(String id) {
        Long userId = parseLong(id);
        if (userId == null) {
            throw new BizException("用户不存在", 404);
        }
        int deleted = userMapper.delete(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getId, userId)
                .eq(SysUser::getTenantId, currentTenantId()));
        if (deleted == 0) {
            throw new BizException("用户不存在", 404);
        }
    }

    @Transactional
    public Map<String, Object> assignRole(Map<String, Object> body) {
        SysUser user = findUser(body.get("id"));
        String role = text(body.get("role"));
        if (!ROLE_OPTIONS.contains(role)) {
            throw new BizException("角色不合法");
        }
        user.setRoleName(role);
        user.setRoleKey(ROLE_KEYS.get(role));
        userMapper.updateById(user);
        return toView(user);
    }

    private SysUser findUser(Object id) {
        Long userId = parseLong(id);
        if (userId == null) {
            throw new BizException("用户不存在", 404);
        }
        SysUser user = userMapper.selectOne(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getId, userId)
                .eq(SysUser::getTenantId, currentTenantId()));
        if (user == null) {
            throw new BizException("用户不存在", 404);
        }
        return user;
    }

    private boolean usernameExists(String username, Long excludeId) {
        Long count = userMapper.selectCount(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getUsername, username)
                .eq(SysUser::getTenantId, currentTenantId())
                .ne(excludeId != null, SysUser::getId, excludeId));
        return count != null && count > 0;
    }

    /** 手机号全局唯一，作为短信登录的账号依据 */
    private boolean phoneExists(String phone, Long excludeId) {
        Long count = userMapper.selectCount(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getPhone, phone)
                .ne(excludeId != null, SysUser::getId, excludeId));
        return count != null && count > 0;
    }

    private int intValue(String value, int defaultValue) {
        if (value == null || value.isBlank()) {
            return defaultValue;
        }
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException ignored) {
            return defaultValue;
        }
    }

    private Map<String, Object> toView(SysUser user) {
        Map<String, Object> view = new LinkedHashMap<>();
        view.put("id", user.getId());
        view.put("tenantId", user.getTenantId());
        view.put("username", nullToEmpty(user.getUsername()));
        view.put("name", nullToEmpty(user.getRealName()));
        view.put("role", nullToEmpty(user.getRoleName()));
        view.put("phone", nullToEmpty(user.getPhone()));
        view.put("email", nullToEmpty(user.getEmail()));
        view.put("department", nullToEmpty(user.getDepartment()));
        view.put("base", nullToEmpty(user.getBase()));
        view.put("status", nullToEmpty(user.getStatus()));
        view.put("lastLogin", nullToEmpty(user.getLastLogin()));
        return view;
    }

    private String currentTenantId() {
        return SecurityUtils.currentTenantId();
    }

    private Long parseLong(Object value) {
        if (value instanceof Number number) {
            return number.longValue();
        }
        if (value != null) {
            try {
                return Long.parseLong(String.valueOf(value).trim());
            } catch (NumberFormatException ignored) {
                // 忽略非法数字
            }
        }
        return null;
    }

    private String nullToEmpty(String value) {
        return value == null ? "" : value;
    }

    private String text(Object value) {
        return value == null ? "" : String.valueOf(value).trim();
    }
}
