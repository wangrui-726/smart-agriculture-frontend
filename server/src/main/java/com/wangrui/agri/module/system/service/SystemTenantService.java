package com.wangrui.agri.module.system.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.wangrui.agri.common.BizException;
import com.wangrui.agri.common.PageResult;
import com.wangrui.agri.module.system.entity.SysTenant;
import com.wangrui.agri.module.system.entity.SysUser;
import com.wangrui.agri.module.system.mapper.SysTenantMapper;
import com.wangrui.agri.module.system.mapper.SysUserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 租户管理业务
 */
@Service
@RequiredArgsConstructor
public class SystemTenantService {

    private final SysTenantMapper tenantMapper;
    private final SysUserMapper userMapper;

    public SysTenant detail(String id) {
        if (id == null || id.isBlank()) {
            throw new BizException("租户不存在", 404);
        }
        SysTenant tenant = tenantMapper.selectById(id);
        if (tenant == null) {
            throw new BizException("租户不存在", 404);
        }
        return tenant;
    }

    @Transactional
    public void delete(String id) {
        SysTenant tenant = detail(id);
        Long users = userMapper.selectCount(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getTenantId, tenant.getId()));
        if (users != null && users > 0) {
            throw new BizException("该租户仍存在用户账号，请先迁移或删除账号");
        }
        tenantMapper.deleteById(tenant.getId());
    }

    public PageResult<SysTenant> list(Map<String, String> query) {
        String keyword = text(query.get("keyword"));
        String status = text(query.get("status"));
        String plan = text(query.get("plan"));
        List<SysTenant> all = tenantMapper.selectList(new LambdaQueryWrapper<SysTenant>()
                .orderByAsc(SysTenant::getId));
        List<SysTenant> filtered = all.stream()
                .filter(item -> keyword.isEmpty()
                        || contains(item.getName(), keyword)
                        || contains(item.getCode(), keyword))
                .filter(item -> status.isEmpty() || status.equals(item.getStatus()))
                .filter(item -> plan.isEmpty() || plan.equals(item.getPlan()))
                .collect(Collectors.toList());
        return page(filtered, query);
    }

    @Transactional
    public SysTenant create(Map<String, Object> body) {
        String name = text(body.get("name"));
        String code = text(body.get("code"));
        if (name.isEmpty() || code.isEmpty()) {
            throw new BizException("租户名称与编码不能为空");
        }
        if (codeExists(code, null)) {
            throw new BizException("租户编码已存在");
        }
        SysTenant tenant = new SysTenant();
        tenant.setId(nextId());
        tenant.setName(name);
        tenant.setShortName(defaultText(body.get("shortName"), name));
        tenant.setCode(code);
        tenant.setContact(text(body.get("contact")));
        tenant.setPhone(text(body.get("phone")));
        tenant.setStatus(defaultText(body.get("status"), "active"));
        tenant.setPlan(defaultText(body.get("plan"), "基础版"));
        tenant.setCreatedAt(LocalDate.now().toString());
        tenantMapper.insert(tenant);
        return tenant;
    }

    @Transactional
    public SysTenant update(Map<String, Object> body) {
        String id = text(body.get("id"));
        SysTenant tenant = tenantMapper.selectById(id);
        if (tenant == null) {
            throw new BizException("租户不存在", 404);
        }
        if (body.containsKey("code")) {
            String code = text(body.get("code"));
            if (!code.isEmpty() && codeExists(code, id)) {
                throw new BizException("租户编码已存在");
            }
            tenant.setCode(code);
        }
        if (body.containsKey("name")) {
            tenant.setName(text(body.get("name")));
        }
        if (body.containsKey("shortName")) {
            tenant.setShortName(text(body.get("shortName")));
        }
        if (body.containsKey("contact")) {
            tenant.setContact(text(body.get("contact")));
        }
        if (body.containsKey("phone")) {
            tenant.setPhone(text(body.get("phone")));
        }
        if (body.containsKey("status")) {
            tenant.setStatus(text(body.get("status")));
        }
        if (body.containsKey("plan")) {
            tenant.setPlan(text(body.get("plan")));
        }
        tenantMapper.updateById(tenant);
        return tenant;
    }

    @Transactional
    public SysTenant toggleStatus(Map<String, Object> body) {
        String id = text(body.get("id"));
        SysTenant tenant = tenantMapper.selectById(id);
        if (tenant == null) {
            throw new BizException("租户不存在", 404);
        }
        tenant.setStatus("active".equals(text(body.get("status"))) ? "active" : "disabled");
        tenantMapper.updateById(tenant);
        return tenant;
    }

    private boolean codeExists(String code, String excludeId) {
        LambdaQueryWrapper<SysTenant> wrapper = new LambdaQueryWrapper<SysTenant>()
                .eq(SysTenant::getCode, code);
        if (excludeId != null) {
            wrapper.ne(SysTenant::getId, excludeId);
        }
        Long count = tenantMapper.selectCount(wrapper);
        return count != null && count > 0;
    }

    private String nextId() {
        List<SysTenant> tenants = tenantMapper.selectList(new LambdaQueryWrapper<SysTenant>()
                .select(SysTenant::getId));
        int max = 0;
        for (SysTenant tenant : tenants) {
            String id = tenant.getId();
            if (id != null && id.startsWith("tenant")) {
                try {
                    max = Math.max(max, Integer.parseInt(id.substring("tenant".length())));
                } catch (NumberFormatException ignored) {
                    // 非数字后缀忽略
                }
            }
        }
        return "tenant" + String.format("%03d", max + 1);
    }

    private <T> PageResult<T> page(List<T> list, Map<String, String> query) {
        int page = Math.max(intValue(query.get("page"), 1), 1);
        int pageSize = Math.max(intValue(query.get("pageSize"), 10), 1);
        int start = Math.min((page - 1) * pageSize, list.size());
        int end = Math.min(start + pageSize, list.size());
        return PageResult.of(new ArrayList<>(list.subList(start, end)), list.size(), page, pageSize);
    }

    private boolean contains(String value, String keyword) {
        return value != null && value.contains(keyword);
    }

    private String text(Object value) {
        return value == null ? "" : String.valueOf(value).trim();
    }

    private String defaultText(Object value, String defaultValue) {
        String result = text(value);
        return result.isEmpty() ? defaultValue : result;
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
}
