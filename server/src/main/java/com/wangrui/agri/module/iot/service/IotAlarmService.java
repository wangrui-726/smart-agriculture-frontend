package com.wangrui.agri.module.iot.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.wangrui.agri.common.BizException;
import com.wangrui.agri.module.iot.entity.IotAlarm;
import com.wangrui.agri.module.iot.mapper.IotAlarmMapper;
import com.wangrui.agri.security.LoginUser;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * 物联网告警查询与处理状态流转
 */
@Service
@RequiredArgsConstructor
public class IotAlarmService {

    private static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    private static final DateTimeFormatter DATE_TIME_SECONDS = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final IotAlarmMapper alarmMapper;

    /**
     * 告警分页查询（内存分页），统计基于租户全量告警
     */
    public Map<String, Object> page(String tenantId, String keyword, String level, String status, String type,
                                    int page, int pageSize) {
        int currentPage = Math.max(page, 1);
        int currentSize = Math.max(pageSize, 1);
        List<IotAlarm> alarms = alarmMapper.selectList(new LambdaQueryWrapper<IotAlarm>()
                .eq(IotAlarm::getTenantId, tenantId)
                .orderByDesc(IotAlarm::getCreatedAt));

        String kw = keyword == null ? "" : keyword.trim();
        List<IotAlarm> filtered = alarms.stream()
                .filter(item -> contains(item.getTitle(), kw)
                        || contains(item.getDevice(), kw)
                        || contains(item.getPlot(), kw))
                .filter(item -> matches(level, item.getLevel()))
                .filter(item -> matches(status, item.getStatus()))
                .filter(item -> matches(type, item.getType()))
                .toList();

        int from = (int) Math.min((long) (currentPage - 1) * currentSize, filtered.size());
        int to = Math.min(from + currentSize, filtered.size());
        List<IotAlarm> pageList = new ArrayList<>(filtered.subList(from, to));

        int handled = (int) alarms.stream().filter(item -> "handled".equals(item.getStatus())).count();
        Map<String, Object> stats = new LinkedHashMap<>();
        stats.put("total", alarms.size());
        stats.put("pending", (int) alarms.stream().filter(item -> "pending".equals(item.getStatus())).count());
        stats.put("processing", (int) alarms.stream().filter(item -> "processing".equals(item.getStatus())).count());
        stats.put("handled", handled);
        stats.put("critical", (int) alarms.stream().filter(item -> "critical".equals(item.getLevel())).count());
        stats.put("handledRate", alarms.isEmpty() ? 0 : Math.round(handled * 100f / alarms.size()));

        List<String> types = alarms.stream()
                .map(IotAlarm::getType)
                .filter(Objects::nonNull)
                .distinct()
                .toList();

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("stats", stats);
        data.put("types", types);
        data.put("list", pageList);
        data.put("records", data.get("list"));
        data.put("total", filtered.size());
        data.put("page", currentPage);
        data.put("pageSize", currentSize);
        return data;
    }

    /**
     * 告警状态流转：严格按 待处理 → 处理中 → 已处理，禁止跳级
     */
    public IotAlarm updateStatus(String tenantId, LoginUser user, Map<String, Object> body) {
        String id = text(body.get("id"));
        if (id.isEmpty()) {
            throw new BizException("告警记录不存在", 404);
        }
        IotAlarm alarm = alarmMapper.selectOne(new LambdaQueryWrapper<IotAlarm>()
                .eq(IotAlarm::getTenantId, tenantId)
                .eq(IotAlarm::getId, id)
                .last("limit 1"));
        if (alarm == null) {
            throw new BizException("告警记录不存在", 404);
        }

        String target = text(body.get("status"));
        if (!"pending".equals(target) && !"processing".equals(target) && !"handled".equals(target)) {
            throw new BizException("目标状态不合法");
        }
        if (target.equals(alarm.getStatus())) {
            throw new BizException("当前告警已处于该状态");
        }
        boolean allowed = ("pending".equals(alarm.getStatus()) && "processing".equals(target))
                || ("processing".equals(alarm.getStatus()) && "handled".equals(target));
        if (!allowed) {
            throw new BizException("不允许从「" + alarm.getStatus() + "」流转到「" + target + "」");
        }

        String note = text(body.get("note"));
        if ("handled".equals(target)) {
            if (note.isEmpty()) {
                throw new BizException("标记已处理时必须填写处理说明");
            }
            if (note.length() > 80) {
                throw new BizException("处理说明不能超过 80 个字符");
            }
            alarm.setStatus("handled");
            alarm.setHandler(handlerName(user));
            alarm.setHandledAt(LocalDateTime.now().format(DATE_TIME));
            alarm.setNote(note);
            alarm.setDuration(calcDuration(alarm.getCreatedAt()));
        } else {
            alarm.setStatus("processing");
            alarm.setHandler(handlerName(user));
            alarm.setHandledAt("");
        }
        alarmMapper.updateById(alarm);
        return alarm;
    }

    public IotAlarm detail(String tenantId, String id) {
        if (id == null || id.isBlank()) {
            throw new BizException("告警记录不存在", 404);
        }
        IotAlarm alarm = alarmMapper.selectOne(new LambdaQueryWrapper<IotAlarm>()
                .eq(IotAlarm::getTenantId, tenantId)
                .eq(IotAlarm::getId, id)
                .last("limit 1"));
        if (alarm == null) {
            throw new BizException("告警记录不存在", 404);
        }
        return alarm;
    }

    public void delete(String tenantId, String id) {
        alarmMapper.deleteById(detail(tenantId, id).getId());
    }

    private boolean contains(String value, String keyword) {
        return keyword.isEmpty() || (value != null && value.contains(keyword));
    }

    private boolean matches(String filter, String value) {
        return filter == null || filter.isBlank() || filter.equals(value);
    }

    private String handlerName(LoginUser user) {
        if (user == null) {
            return "";
        }
        if (user.getRealName() != null && !user.getRealName().isBlank()) {
            return user.getRealName();
        }
        return user.getUsername() == null ? "" : user.getUsername();
    }

    /**
     * 按触发时间计算处理耗时（小时），保留 1 位小数
     */
    private double calcDuration(String createdAt) {
        if (createdAt == null || createdAt.isBlank()) {
            return 1.2;
        }
        LocalDateTime start;
        try {
            start = LocalDateTime.parse(createdAt.trim(), DATE_TIME);
        } catch (DateTimeParseException exception) {
            try {
                start = LocalDateTime.parse(createdAt.trim(), DATE_TIME_SECONDS);
            } catch (DateTimeParseException ignored) {
                return 1.2;
            }
        }
        double hours = ChronoUnit.MINUTES.between(start, LocalDateTime.now()) / 60.0;
        if (hours <= 0) {
            return 1.2;
        }
        return Math.round(hours * 10) / 10.0;
    }

    private String text(Object value) {
        return value == null ? "" : String.valueOf(value).trim();
    }
}
