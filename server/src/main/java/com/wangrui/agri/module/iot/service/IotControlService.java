package com.wangrui.agri.module.iot.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.wangrui.agri.common.BizException;
import com.wangrui.agri.module.iot.entity.IotCommandLog;
import com.wangrui.agri.module.iot.entity.IotControlDevice;
import com.wangrui.agri.module.iot.mapper.IotCommandLogMapper;
import com.wangrui.agri.module.iot.mapper.IotControlDeviceMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 设备远程控制与指令日志
 */
@Service
@RequiredArgsConstructor
public class IotControlService {

    private static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final IotControlDeviceMapper controlDeviceMapper;
    private final IotCommandLogMapper commandLogMapper;

    public Map<String, Object> overview(String tenantId) {
        List<IotControlDevice> list = controlDeviceMapper.selectList(new LambdaQueryWrapper<IotControlDevice>()
                .eq(IotControlDevice::getTenantId, tenantId)
                .orderByAsc(IotControlDevice::getSort)
                .orderByAsc(IotControlDevice::getId));
        List<IotCommandLog> logs = commandLogMapper.selectList(new LambdaQueryWrapper<IotCommandLog>()
                .eq(IotCommandLog::getTenantId, tenantId)
                .orderByDesc(IotCommandLog::getId)
                .last("limit 30"));
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("list", list);
        data.put("records", data.get("list"));
        data.put("logs", logs);
        return data;
    }

    /**
     * 单设备启停：离线设备拒绝下发指令
     */
    @Transactional
    public IotControlDevice switchDevice(String tenantId, Map<String, Object> body) {
        IotControlDevice device = require(tenantId, parseId(body.get("id")));
        if (!"online".equals(device.getStatus())) {
            throw new BizException("设备离线，无法下发控制指令");
        }
        apply(tenantId, device, toBoolean(body.get("running")));
        return device;
    }

    /**
     * 批量启停：逐台记录成功、跳过与失败结果，汇总数量与明细一致
     */
    @Transactional
    public Map<String, Object> batchSwitch(String tenantId, Map<String, Object> body) {
        List<IotControlDevice> devices = controlDeviceMapper.selectList(new LambdaQueryWrapper<IotControlDevice>()
                .eq(IotControlDevice::getTenantId, tenantId)
                .orderByAsc(IotControlDevice::getId));

        final Set<Long> filterIds;
        Object idsValue = body.get("ids");
        if (idsValue instanceof List<?> rawIds) {
            Set<Long> parsed = new HashSet<>();
            for (Object raw : rawIds) {
                Long id = parseId(raw);
                if (id != null) {
                    parsed.add(id);
                }
            }
            filterIds = parsed;
        } else {
            filterIds = null;
        }

        boolean running = toBoolean(body.get("running"));
        List<Map<String, Object>> results = new ArrayList<>();
        int success = 0;
        for (IotControlDevice device : devices) {
            if (filterIds != null && !filterIds.contains(device.getId())) {
                continue;
            }
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("id", device.getId());
            item.put("name", device.getName());
            if (!"online".equals(device.getStatus())) {
                item.put("success", false);
                item.put("message", "设备离线，已跳过");
                results.add(item);
                continue;
            }
            apply(tenantId, device, running);
            success += 1;
            item.put("success", true);
            item.put("message", running ? "已开启" : "已停止");
            results.add(item);
        }
        if (success == 0) {
            throw new BizException("当前没有可控制的在线设备");
        }
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("count", success);
        data.put("skipped", results.size() - success);
        data.put("results", results);
        return data;
    }

    private void apply(String tenantId, IotControlDevice device, boolean running) {
        String now = LocalDateTime.now().format(DATE_TIME);
        device.setRunning(running);
        device.setLastCommand(now + (running ? " 开启" : " 停止"));
        controlDeviceMapper.updateById(device);

        IotCommandLog log = new IotCommandLog();
        log.setTenantId(tenantId);
        log.setDeviceId(device.getId());
        log.setTime(now);
        log.setDevice(device.getName());
        log.setAction(running ? "开启" : "停止");
        commandLogMapper.insert(log);
    }

    private IotControlDevice require(String tenantId, Long id) {
        if (id == null) {
            throw new BizException("设备不存在", 404);
        }
        IotControlDevice device = controlDeviceMapper.selectOne(new LambdaQueryWrapper<IotControlDevice>()
                .eq(IotControlDevice::getTenantId, tenantId)
                .eq(IotControlDevice::getId, id)
                .last("limit 1"));
        if (device == null) {
            throw new BizException("设备不存在", 404);
        }
        return device;
    }

    private boolean toBoolean(Object value) {
        if (value instanceof Boolean bool) {
            return bool;
        }
        if (value == null) {
            return false;
        }
        String text = String.valueOf(value);
        return "true".equalsIgnoreCase(text) || "1".equals(text);
    }

    private Long parseId(Object value) {
        if (value == null) {
            return null;
        }
        try {
            return Long.valueOf(String.valueOf(value));
        } catch (NumberFormatException exception) {
            return null;
        }
    }
}
