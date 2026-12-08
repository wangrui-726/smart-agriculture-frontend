package com.wangrui.agri.module.system.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.wangrui.agri.common.BizException;
import com.wangrui.agri.common.PageResult;
import com.wangrui.agri.module.system.entity.SysStaff;
import com.wangrui.agri.module.system.mapper.SysStaffMapper;
import com.wangrui.agri.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 人员管理业务：当前租户下的员工档案与工时统计
 */
@Service
@RequiredArgsConstructor
public class SystemStaffService {

    private final SysStaffMapper staffMapper;

    public PageResult<SysStaff> list(String headerTenantId, Map<String, String> query) {
        String tenantId = resolveTenantId(headerTenantId);
        String keyword = text(query.get("keyword"));
        String role = text(query.get("role"));
        String status = text(query.get("status"));
        List<SysStaff> all = staffMapper.selectList(new LambdaQueryWrapper<SysStaff>()
                .eq(SysStaff::getTenantId, tenantId)
                .orderByAsc(SysStaff::getId));
        List<SysStaff> filtered = all.stream()
                .filter(item -> keyword.isEmpty()
                        || contains(item.getName(), keyword)
                        || contains(item.getStaffNo(), keyword))
                .filter(item -> role.isEmpty() || role.equals(item.getRole()))
                .filter(item -> status.isEmpty() || status.equals(item.getStatus()))
                .collect(Collectors.toList());
        return page(filtered, query);
    }

    @Transactional
    public SysStaff create(String headerTenantId, Map<String, Object> body) {
        String tenantId = resolveTenantId(headerTenantId);
        String name = text(body.get("name"));
        String staffNo = text(body.get("staffNo"));
        if (name.isEmpty() || staffNo.isEmpty()) {
            throw new BizException("姓名与工号不能为空");
        }
        if (staffNoExists(tenantId, staffNo, null)) {
            throw new BizException("该工号已存在");
        }
        SysStaff staff = new SysStaff();
        staff.setId("S-" + System.currentTimeMillis());
        staff.setTenantId(tenantId);
        staff.setName(name);
        staff.setStaffNo(staffNo);
        staff.setRole(defaultText(body.get("role"), "种植农户"));
        staff.setPlotName(text(body.get("plotName")));
        staff.setPhone(text(body.get("phone")));
        staff.setHireDate(defaultText(body.get("hireDate"), LocalDate.now().toString()));
        staff.setMonthHours(intValue(body.get("monthHours"), 0));
        staff.setStatus(defaultText(body.get("status"), "active"));
        int attendanceRate = intValue(body.get("attendanceRate"), 96);
        staff.setAttendanceRate(attendanceRate == 0 ? 96 : attendanceRate);
        staffMapper.insert(staff);
        return staff;
    }

    @Transactional
    public SysStaff update(String headerTenantId, Map<String, Object> body) {
        String tenantId = resolveTenantId(headerTenantId);
        String id = text(body.get("id"));
        SysStaff staff = staffMapper.selectOne(new LambdaQueryWrapper<SysStaff>()
                .eq(SysStaff::getId, id)
                .eq(SysStaff::getTenantId, tenantId)
                .last("limit 1"));
        if (staff == null) {
            throw new BizException("人员不存在", 404);
        }
        if (body.containsKey("staffNo")) {
            String staffNo = text(body.get("staffNo"));
            if (!staffNo.isEmpty() && staffNoExists(tenantId, staffNo, id)) {
                throw new BizException("该工号已存在");
            }
            staff.setStaffNo(staffNo);
        }
        if (body.containsKey("name")) {
            staff.setName(text(body.get("name")));
        }
        if (body.containsKey("role")) {
            staff.setRole(text(body.get("role")));
        }
        if (body.containsKey("plotName")) {
            staff.setPlotName(text(body.get("plotName")));
        }
        if (body.containsKey("phone")) {
            staff.setPhone(text(body.get("phone")));
        }
        if (body.containsKey("hireDate")) {
            staff.setHireDate(text(body.get("hireDate")));
        }
        if (body.containsKey("monthHours")) {
            staff.setMonthHours(intValue(body.get("monthHours"), 0));
        }
        if (body.containsKey("status")) {
            staff.setStatus(text(body.get("status")));
        }
        staffMapper.updateById(staff);
        return staff;
    }

    public Map<String, Object> worktime(String headerTenantId) {
        String tenantId = resolveTenantId(headerTenantId);
        List<SysStaff> list = staffMapper.selectList(new LambdaQueryWrapper<SysStaff>()
                .eq(SysStaff::getTenantId, tenantId));

        List<Map<String, Object>> staffHours = list.stream()
                .sorted(Comparator.comparingInt((SysStaff item) -> hours(item)).reversed())
                .map(item -> {
                    Map<String, Object> row = new LinkedHashMap<>();
                    row.put("name", item.getName());
                    row.put("hours", hours(item));
                    return row;
                })
                .collect(Collectors.toList());

        Map<String, Integer> roleMap = new LinkedHashMap<>();
        list.forEach(item -> roleMap.merge(defaultText(item.getRole(), "未分类"), 1, Integer::sum));
        List<Map<String, Object>> roles = roleMap.entrySet().stream()
                .map(entry -> {
                    Map<String, Object> row = new LinkedHashMap<>();
                    row.put("name", entry.getKey());
                    row.put("value", entry.getValue());
                    return row;
                })
                .collect(Collectors.toList());

        Map<String, Integer> plotMap = new LinkedHashMap<>();
        list.forEach(item -> plotMap.merge(defaultText(item.getPlotName(), "未分配地块"), hours(item), Integer::sum));
        List<Map<String, Object>> plotWorkload = plotMap.entrySet().stream()
                .sorted((left, right) -> right.getValue() - left.getValue())
                .limit(6)
                .map(entry -> {
                    Map<String, Object> row = new LinkedHashMap<>();
                    row.put("name", entry.getKey());
                    row.put("hours", entry.getValue());
                    return row;
                })
                .collect(Collectors.toList());

        int total = list.stream().mapToInt(this::hours).sum();
        double avgHours = list.isEmpty() ? 0D : Math.round(total * 10.0 / list.size()) / 10.0;

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("staffHours", staffHours);
        result.put("roles", roles);
        result.put("plotWorkload", plotWorkload);
        result.put("avgHours", avgHours);
        return result;
    }

    private int hours(SysStaff staff) {
        return staff.getMonthHours() == null ? 0 : staff.getMonthHours();
    }

    private boolean staffNoExists(String tenantId, String staffNo, String excludeId) {
        LambdaQueryWrapper<SysStaff> wrapper = new LambdaQueryWrapper<SysStaff>()
                .eq(SysStaff::getTenantId, tenantId)
                .eq(SysStaff::getStaffNo, staffNo);
        if (excludeId != null) {
            wrapper.ne(SysStaff::getId, excludeId);
        }
        Long count = staffMapper.selectCount(wrapper);
        return count != null && count > 0;
    }

    private String resolveTenantId(String headerTenantId) {
        if (headerTenantId != null && !headerTenantId.isBlank()) {
            return headerTenantId;
        }
        return SecurityUtils.requireUser().getTenantId();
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
