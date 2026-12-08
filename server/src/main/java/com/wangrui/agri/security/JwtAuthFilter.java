package com.wangrui.agri.security;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.wangrui.agri.module.system.entity.SysRolePermission;
import com.wangrui.agri.module.system.entity.SysUser;
import com.wangrui.agri.module.system.mapper.SysRolePermissionMapper;
import com.wangrui.agri.module.system.mapper.SysUserMapper;
import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * 解析 Bearer Token 并写入 Spring Security 上下文
 */
@Slf4j
@Component
public class JwtAuthFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;
    private final SysUserMapper userMapper;
    private final SysRolePermissionMapper rolePermissionMapper;

    public JwtAuthFilter(JwtUtil jwtUtil, SysUserMapper userMapper,
                         SysRolePermissionMapper rolePermissionMapper) {
        this.jwtUtil = jwtUtil;
        this.userMapper = userMapper;
        this.rolePermissionMapper = rolePermissionMapper;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        String header = request.getHeader("Authorization");
        if (header == null || !header.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }
        try {
            Claims claims = jwtUtil.parse(header.substring(7));
            String username = claims.getSubject();
            String tenantId = claims.get("tenantId", String.class);
            SysUser user = userMapper.selectOne(new LambdaQueryWrapper<SysUser>()
                    .eq(SysUser::getUsername, username)
                    .eq(SysUser::getTenantId, tenantId)
                    .last("limit 1"));
            if (user != null && !"disabled".equals(user.getStatus())) {
                List<String> permissions = new ArrayList<>();
                if (user.getPermissions() != null && !user.getPermissions().isBlank()) {
                    permissions.addAll(Arrays.asList(user.getPermissions().split(",")));
                }
                rolePermissionMapper.selectList(new LambdaQueryWrapper<SysRolePermission>()
                                .eq(SysRolePermission::getRoleKey, user.getRoleKey()))
                        .forEach(item -> permissions.add(item.getPermissionKey()));
                LoginUser loginUser = new LoginUser(user.getId(), user.getUsername(), user.getRealName(),
                        user.getTenantId(), user.getRoleKey(), user.getRoleName(), permissions);
                List<SimpleGrantedAuthority> authorities = permissions.stream()
                        .map(SimpleGrantedAuthority::new)
                        .toList();
                UsernamePasswordAuthenticationToken authentication =
                        new UsernamePasswordAuthenticationToken(loginUser, null, authorities);
                authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                SecurityContextHolder.getContext().setAuthentication(authentication);
            }
        } catch (Exception exception) {
            log.debug("令牌解析失败：{}", exception.getMessage());
            SecurityContextHolder.clearContext();
        }
        filterChain.doFilter(request, response);
    }
}
