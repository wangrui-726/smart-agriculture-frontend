package com.wangrui.agri.module.system.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.wangrui.agri.common.BizException;
import com.wangrui.agri.module.system.entity.SysMenu;
import com.wangrui.agri.module.system.mapper.SysMenuMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 菜单权限管理业务：菜单树构建、菜单增删改
 */
@Service
@RequiredArgsConstructor
public class SystemMenuService {

    private final SysMenuMapper menuMapper;

    public List<Map<String, Object>> tree(Map<String, String> query) {
        String keyword = text(query.get("keyword"));
        String type = text(query.get("type"));
        String status = text(query.get("status"));
        List<SysMenu> menus = menuMapper.selectList(new LambdaQueryWrapper<SysMenu>()
                .orderByAsc(SysMenu::getSort));
        return filterTree(buildTree(menus, null), keyword, type, status);
    }

    public Map<String, Object> detail(String id) {
        if (id == null || id.isBlank()) {
            throw new BizException("菜单不存在", 404);
        }
        SysMenu menu = menuMapper.selectById(id);
        if (menu == null) {
            throw new BizException("菜单不存在", 404);
        }
        return toMap(menu);
    }

    @Transactional
    public Map<String, Object> create(Map<String, Object> body) {
        String name = text(body.get("name"));
        String type = text(body.get("type"));
        if (name.isEmpty()) {
            throw new BizException("菜单名称不能为空");
        }
        if (type.isEmpty()) {
            type = "menu";
        }
        String path = text(body.get("path"));
        String component = text(body.get("component"));
        if (!"button".equals(type) && path.isEmpty()) {
            throw new BizException("路由路径不能为空");
        }
        if ("menu".equals(type) && component.isEmpty()) {
            throw new BizException("组件路径不能为空");
        }
        if (!"button".equals(type) && pathDuplicated(path, null)) {
            throw new BizException("该路由路径已存在");
        }

        SysMenu menu = new SysMenu();
        menu.setId("M" + System.currentTimeMillis());
        menu.setParentId(parentValue(body.get("parentId")));
        menu.setName(name);
        menu.setType(type);
        menu.setPath(path);
        menu.setComponent(component);
        menu.setPermission(text(body.get("permission")));
        menu.setIcon(text(body.get("icon")));
        menu.setSort(intValue(body.get("sort"), 0));
        menu.setStatus(statusOrDefault(body.get("status")));
        menuMapper.insert(menu);
        return toMap(menu);
    }

    @Transactional
    public Map<String, Object> update(Map<String, Object> body) {
        String id = text(body.get("id"));
        SysMenu menu = menuMapper.selectById(id);
        if (menu == null) {
            throw new BizException("菜单不存在", 404);
        }
        if (body.containsKey("parentId") && id.equals(parentValue(body.get("parentId")))) {
            throw new BizException("上级菜单不能选择自身");
        }
        if (body.containsKey("parentId")) {
            menu.setParentId(parentValue(body.get("parentId")));
        }
        if (body.containsKey("name")) {
            menu.setName(text(body.get("name")));
        }
        if (body.containsKey("type")) {
            menu.setType(text(body.get("type")));
        }
        if (body.containsKey("path")) {
            menu.setPath(text(body.get("path")));
        }
        if (body.containsKey("component")) {
            menu.setComponent(text(body.get("component")));
        }
        if (body.containsKey("permission")) {
            menu.setPermission(text(body.get("permission")));
        }
        if (body.containsKey("icon")) {
            menu.setIcon(text(body.get("icon")));
        }
        if (body.containsKey("sort")) {
            menu.setSort(intValue(body.get("sort"), 0));
        }
        if (body.containsKey("status")) {
            menu.setStatus(text(body.get("status")));
        }
        menuMapper.updateById(menu);
        return toMap(menu);
    }

    @Transactional
    public void delete(String id) {
        SysMenu menu = menuMapper.selectById(id);
        if (menu == null) {
            throw new BizException("菜单不存在", 404);
        }
        Long children = menuMapper.selectCount(new LambdaQueryWrapper<SysMenu>()
                .eq(SysMenu::getParentId, id));
        if (children != null && children > 0) {
            throw new BizException("该菜单存在子节点，请先删除子菜单");
        }
        menuMapper.deleteById(id);
    }

    private boolean pathDuplicated(String path, String excludeId) {
        LambdaQueryWrapper<SysMenu> wrapper = new LambdaQueryWrapper<SysMenu>()
                .ne(SysMenu::getType, "button")
                .eq(SysMenu::getPath, path);
        if (excludeId != null) {
            wrapper.ne(SysMenu::getId, excludeId);
        }
        Long count = menuMapper.selectCount(wrapper);
        return count != null && count > 0;
    }

    private List<Map<String, Object>> buildTree(List<SysMenu> menus, String parentId) {
        List<Map<String, Object>> nodes = new ArrayList<>();
        menus.stream()
                .filter(item -> sameParent(item.getParentId(), parentId))
                .sorted(Comparator.comparingInt(item -> item.getSort() == null ? 0 : item.getSort()))
                .forEach(item -> {
                    Map<String, Object> node = toMap(item);
                    node.put("children", buildTree(menus, item.getId()));
                    nodes.add(node);
                });
        return nodes;
    }

    private List<Map<String, Object>> filterTree(List<Map<String, Object>> nodes, String keyword,
                                                 String type, String status) {
        List<Map<String, Object>> result = new ArrayList<>();
        for (Map<String, Object> node : nodes) {
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> children = (List<Map<String, Object>>) node.get("children");
            List<Map<String, Object>> filteredChildren = filterTree(children, keyword, type, status);
            boolean keywordMatched = keyword.isEmpty()
                    || contains(node.get("name"), keyword)
                    || contains(node.get("path"), keyword)
                    || contains(node.get("permission"), keyword);
            boolean matched = keywordMatched
                    && (type.isEmpty() || type.equals(node.get("type")))
                    && (status.isEmpty() || status.equals(node.get("status")));
            if (matched || !filteredChildren.isEmpty()) {
                Map<String, Object> copy = new LinkedHashMap<>(node);
                copy.put("children", filteredChildren);
                result.add(copy);
            }
        }
        return result;
    }

    private Map<String, Object> toMap(SysMenu menu) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", menu.getId());
        map.put("parentId", menu.getParentId());
        map.put("name", menu.getName());
        map.put("type", menu.getType());
        map.put("path", nullToEmpty(menu.getPath()));
        map.put("component", nullToEmpty(menu.getComponent()));
        map.put("permission", nullToEmpty(menu.getPermission()));
        map.put("icon", nullToEmpty(menu.getIcon()));
        map.put("sort", menu.getSort() == null ? 0 : menu.getSort());
        map.put("status", menu.getStatus());
        return map;
    }

    private boolean sameParent(String actual, String expected) {
        String value = actual == null || actual.isBlank() ? null : actual;
        return expected == null ? value == null : expected.equals(value);
    }

    private boolean contains(Object value, String keyword) {
        return value != null && String.valueOf(value).contains(keyword);
    }

    private String parentValue(Object value) {
        String result = text(value);
        return result.isEmpty() ? null : result;
    }

    private String statusOrDefault(Object value) {
        String status = text(value);
        return status.isEmpty() ? "active" : status;
    }

    private String text(Object value) {
        return value == null ? "" : String.valueOf(value).trim();
    }

    private String nullToEmpty(String value) {
        return value == null ? "" : value;
    }

    private int intValue(Object value, int defaultValue) {
        if (value instanceof Number number) {
            return number.intValue();
        }
        if (value != null) {
            try {
                return (int) Double.parseDouble(String.valueOf(value));
            } catch (NumberFormatException ignored) {
                // 非数字按默认值处理
            }
        }
        return defaultValue;
    }
}
