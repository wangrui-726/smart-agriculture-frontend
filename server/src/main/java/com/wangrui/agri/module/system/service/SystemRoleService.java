package com.wangrui.agri.module.system.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.wangrui.agri.common.BizException;
import com.wangrui.agri.module.system.entity.SysPermission;
import com.wangrui.agri.module.system.entity.SysRole;
import com.wangrui.agri.module.system.entity.SysRolePermission;
import com.wangrui.agri.module.system.mapper.SysPermissionMapper;
import com.wangrui.agri.module.system.mapper.SysRoleMapper;
import com.wangrui.agri.module.system.mapper.SysRolePermissionMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 角色权限管理业务
 */
@Service
@RequiredArgsConstructor
public class SystemRoleService {

    private final SysRoleMapper roleMapper;
    private final SysPermissionMapper permissionMapper;
    private final SysRolePermissionMapper rolePermissionMapper;

    public Map<String, Object> list() {
        List<SysRole> roleList = roleMapper.selectList(new LambdaQueryWrapper<SysRole>()
                .orderByAsc(SysRole::getRoleKey));
        List<Map<String, Object>> roles = new ArrayList<>();
        for (SysRole role : roleList) {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("key", role.getRoleKey());
            row.put("name", nullToEmpty(role.getName()));
            row.put("desc", nullToEmpty(role.getDescription()));
            row.put("userCount", role.getUserCount() == null ? 0 : role.getUserCount());
            roles.add(row);
        }

        List<SysPermission> permissions = permissionMapper.selectList(new LambdaQueryWrapper<SysPermission>()
                .orderByAsc(SysPermission::getSort));
        List<Map<String, Object>> permissionTree = buildPermissionTree(permissions, null);

        Map<String, List<String>> rolePermissions = new LinkedHashMap<>();
        for (SysRole role : roleList) {
            rolePermissions.put(role.getRoleKey(), new ArrayList<>());
        }
        List<SysRolePermission> relations = rolePermissionMapper.selectList(null);
        for (SysRolePermission relation : relations) {
            rolePermissions.computeIfAbsent(relation.getRoleKey(), key -> new ArrayList<>())
                    .add(relation.getPermissionKey());
        }

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("roles", roles);
        result.put("permissionTree", permissionTree);
        result.put("permissions", rolePermissions);
        return result;
    }

    @Transactional
    public Map<String, Object> create(Map<String, Object> body) {
        String name = text(body.get("name"));
        String desc = text(body.get("desc"));
        if (name.isEmpty() || desc.isEmpty()) {
            throw new BizException("角色名称与描述不能为空");
        }
        Long duplicated = roleMapper.selectCount(new LambdaQueryWrapper<SysRole>()
                .eq(SysRole::getName, name));
        if (duplicated != null && duplicated > 0) {
            throw new BizException("该角色名称已存在");
        }

        SysRole role = new SysRole();
        role.setRoleKey("role_" + System.currentTimeMillis());
        role.setName(name);
        role.setDescription(desc);
        role.setUserCount(0);
        roleMapper.insert(role);
        rolePermissionMapper.insert(new SysRolePermission(role.getRoleKey(), "dashboard"));

        Map<String, Object> record = new LinkedHashMap<>();
        record.put("key", role.getRoleKey());
        record.put("name", role.getName());
        record.put("desc", role.getDescription());
        record.put("userCount", role.getUserCount());
        return record;
    }

    public Map<String, Object> detail(String roleKey) {
        SysRole role = requireRole(roleKey);
        List<String> checkedKeys = rolePermissionMapper.selectList(new LambdaQueryWrapper<SysRolePermission>()
                        .eq(SysRolePermission::getRoleKey, roleKey))
                .stream()
                .map(SysRolePermission::getPermissionKey)
                .toList();
        Map<String, Object> record = new LinkedHashMap<>();
        record.put("key", role.getRoleKey());
        record.put("name", nullToEmpty(role.getName()));
        record.put("desc", nullToEmpty(role.getDescription()));
        record.put("userCount", role.getUserCount() == null ? 0 : role.getUserCount());
        record.put("checkedKeys", checkedKeys);
        return record;
    }

    @Transactional
    public Map<String, Object> update(Map<String, Object> body) {
        String roleKey = text(body.get("key"));
        SysRole role = requireRole(roleKey);
        if (body.containsKey("name")) {
            String name = text(body.get("name"));
            if (!name.isEmpty() && !name.equals(role.getName())) {
                Long duplicated = roleMapper.selectCount(new LambdaQueryWrapper<SysRole>()
                        .eq(SysRole::getName, name));
                if (duplicated != null && duplicated > 0) {
                    throw new BizException("该角色名称已存在");
                }
                role.setName(name);
            }
        }
        if (body.containsKey("desc")) {
            role.setDescription(text(body.get("desc")));
        }
        roleMapper.updateById(role);
        return detail(roleKey);
    }

    @Transactional
    public void delete(String roleKey) {
        SysRole role = requireRole(roleKey);
        if (role.getUserCount() != null && role.getUserCount() > 0) {
            throw new BizException("该角色仍有用户关联，请先调整用户角色");
        }
        rolePermissionMapper.delete(new LambdaQueryWrapper<SysRolePermission>()
                .eq(SysRolePermission::getRoleKey, roleKey));
        roleMapper.deleteById(role.getRoleKey());
    }

    private SysRole requireRole(String roleKey) {
        if (roleKey == null || roleKey.isBlank()) {
            throw new BizException("角色不存在", 404);
        }
        SysRole role = roleMapper.selectById(roleKey);
        if (role == null) {
            throw new BizException("角色不存在", 404);
        }
        return role;
    }

    @Transactional
    public Map<String, Object> savePermissions(Map<String, Object> body) {
        String roleKey = text(body.get("roleKey"));
        if (roleKey.isEmpty() || roleMapper.selectById(roleKey) == null) {
            throw new BizException("角色不存在", 404);
        }
        List<String> checkedKeys = new ArrayList<>();
        Object rawKeys = body.get("checkedKeys");
        if (rawKeys instanceof List<?> list) {
            for (Object item : list) {
                if (item != null) {
                    checkedKeys.add(String.valueOf(item));
                }
            }
        }

        rolePermissionMapper.delete(new LambdaQueryWrapper<SysRolePermission>()
                .eq(SysRolePermission::getRoleKey, roleKey));
        for (String permissionKey : checkedKeys) {
            rolePermissionMapper.insert(new SysRolePermission(roleKey, permissionKey));
        }

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("key", roleKey);
        result.put("checkedKeys", checkedKeys);
        return result;
    }

    private List<Map<String, Object>> buildPermissionTree(List<SysPermission> permissions, String parentId) {
        List<Map<String, Object>> nodes = new ArrayList<>();
        permissions.stream()
                .filter(item -> sameParent(item.getParentId(), parentId))
                .sorted(Comparator.comparingInt(item -> item.getSort() == null ? 0 : item.getSort()))
                .forEach(item -> {
                    Map<String, Object> node = new LinkedHashMap<>();
                    node.put("id", item.getId());
                    node.put("label", item.getLabel());
                    List<Map<String, Object>> children = buildPermissionTree(permissions, item.getId());
                    if (!children.isEmpty()) {
                        node.put("children", children);
                    }
                    nodes.add(node);
                });
        return nodes;
    }

    private boolean sameParent(String actual, String expected) {
        String value = actual == null || actual.isBlank() ? null : actual;
        return expected == null ? value == null : expected.equals(value);
    }

    private String nullToEmpty(String value) {
        return value == null ? "" : value;
    }

    private String text(Object value) {
        return value == null ? "" : String.valueOf(value).trim();
    }
}
