package com.wangrui.agri.security;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

/**
 * 当前登录用户与租户上下文工具
 */
public final class SecurityUtils {

    private SecurityUtils() {
    }

    public static LoginUser currentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof LoginUser loginUser) {
            return loginUser;
        }
        return null;
    }

    /**
     * 受保护接口统一以 Token 中的租户为准；请求头只能与 Token 一致，不能覆盖租户身份。
     */
    public static String currentTenantId(String headerTenantId) {
        LoginUser user = currentUser();
        if (user == null || user.getTenantId() == null || user.getTenantId().isBlank()) {
            throw new com.wangrui.agri.common.BizException("登录状态已失效，请重新登录", 401);
        }
        String tokenTenantId = user.getTenantId();
        if (headerTenantId != null && !headerTenantId.isBlank()
                && !headerTenantId.equals(tokenTenantId)) {
            throw new com.wangrui.agri.common.BizException("无权访问其他租户数据", 403);
        }
        return tokenTenantId;
    }

    /**
     * 从当前请求读取 tenantId 请求头，与 Token 租户做一致性校验
     */
    public static String currentTenantId() {
        return currentTenantId(headerTenantId());
    }

    private static String headerTenantId() {
        RequestAttributes attributes = RequestContextHolder.getRequestAttributes();
        if (attributes instanceof ServletRequestAttributes servletAttributes) {
            return servletAttributes.getRequest().getHeader("tenantId");
        }
        return null;
    }

    public static LoginUser requireUser() {
        LoginUser user = currentUser();
        if (user == null) {
            throw new com.wangrui.agri.common.BizException("登录状态已失效，请重新登录", 401);
        }
        return user;
    }
}
