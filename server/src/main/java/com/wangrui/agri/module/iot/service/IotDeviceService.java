package com.wangrui.agri.module.iot.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.wangrui.agri.common.BizException;
import com.wangrui.agri.module.iot.entity.IotDevice;
import com.wangrui.agri.module.iot.entity.IotDeviceCommLog;
import com.wangrui.agri.module.iot.mapper.IotDeviceCommLogMapper;
import com.wangrui.agri.module.iot.mapper.IotDeviceMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 物联网设备台账与详情
 */
@Service
@RequiredArgsConstructor
public class IotDeviceService {

    /** 设备详情页演示用 24 小时温度基准曲线 */
    private static final double[] TEMPERATURE_CURVE = {
            18.2, 17.6, 17.1, 16.8, 16.5, 17.4, 19.2, 21.6,
            24.3, 26.8, 28.5, 30.1, 31.4, 32.0, 31.2, 29.6,
            27.4, 25.1, 23.2, 21.8, 20.6, 19.8, 19.1, 18.6
    };

    private final IotDeviceMapper deviceMapper;
    private final IotDeviceCommLogMapper commLogMapper;

    /**
     * 设备列表，支持名称/安装位置关键词、类型与状态筛选
     */
    public Map<String, Object> list(String tenantId, String keyword, String type, String status) {
        List<IotDevice> devices = deviceMapper.selectList(new LambdaQueryWrapper<IotDevice>()
                .eq(IotDevice::getTenantId, tenantId)
                .orderByAsc(IotDevice::getSort)
                .orderByAsc(IotDevice::getId));
        String kw = keyword == null ? "" : keyword.trim();
        List<IotDevice> list = devices.stream()
                .filter(item -> {
                    boolean keywordMatched = kw.isEmpty()
                            || (item.getName() != null && item.getName().contains(kw))
                            || (item.getLocation() != null && item.getLocation().contains(kw));
                    boolean typeMatched = type == null || type.isBlank() || type.equals(item.getType());
                    boolean statusMatched = status == null || status.isBlank() || status.equals(item.getStatus());
                    return keywordMatched && typeMatched && statusMatched;
                })
                .toList();

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("list", list);
        data.put("records", data.get("list"));
        return data;
    }

    /**
     * 设备详情：指定设备不存在或跨租户时返回 404，不回退到其他设备
     */
    public Map<String, Object> detail(String tenantId, Long id) {
        IotDevice device = require(tenantId, id);

        List<IotDeviceCommLog> commLogs = commLogMapper.selectList(new LambdaQueryWrapper<IotDeviceCommLog>()
                .eq(IotDeviceCommLog::getTenantId, tenantId)
                .eq(IotDeviceCommLog::getDeviceId, device.getId())
                .orderByDesc(IotDeviceCommLog::getTime)
                .orderByDesc(IotDeviceCommLog::getId));

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("device", device);
        data.put("hours", buildHours());
        data.put("temperature", buildTemperature(device.getId()));
        data.put("commLogs", commLogs);
        return data;
    }

    public IotDevice create(String tenantId, Map<String, Object> body) {
        String name = text(body.get("name"));
        String code = text(body.get("code"));
        if (name.isEmpty() || code.isEmpty()) {
            throw new BizException("设备名称与编号不能为空");
        }
        Long duplicated = deviceMapper.selectCount(new LambdaQueryWrapper<IotDevice>()
                .eq(IotDevice::getTenantId, tenantId)
                .eq(IotDevice::getCode, code));
        if (duplicated != null && duplicated > 0) {
            throw new BizException("设备编号已存在");
        }
        IotDevice device = new IotDevice();
        device.setTenantId(tenantId);
        device.setName(name);
        device.setCode(code);
        device.setMac(text(body.get("mac")));
        device.setType(text(body.get("type")).isEmpty() ? "sensor" : text(body.get("type")));
        device.setStatus(text(body.get("status")).isEmpty() ? "normal" : text(body.get("status")));
        device.setLocation(text(body.get("location")));
        device.setIp(text(body.get("ip")));
        device.setFirmware(text(body.get("firmware")));
        device.setSort(sortValue(body.get("sort")));
        device.setLastUpdate(java.time.LocalDateTime.now()
                .format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        deviceMapper.insert(device);
        return device;
    }

    public IotDevice update(String tenantId, Map<String, Object> body) {
        IotDevice device = require(tenantId, longValue(body.get("id")));
        if (body.containsKey("code")) {
            String code = text(body.get("code"));
            if (code.isEmpty()) {
                throw new BizException("设备编号不能为空");
            }
            if (!code.equals(device.getCode())) {
                Long duplicated = deviceMapper.selectCount(new LambdaQueryWrapper<IotDevice>()
                        .eq(IotDevice::getTenantId, tenantId)
                        .eq(IotDevice::getCode, code)
                        .ne(IotDevice::getId, device.getId()));
                if (duplicated != null && duplicated > 0) {
                    throw new BizException("设备编号已存在");
                }
                device.setCode(code);
            }
        }
        if (body.containsKey("name") && !text(body.get("name")).isEmpty()) {
            device.setName(text(body.get("name")));
        }
        if (body.containsKey("mac")) {
            device.setMac(text(body.get("mac")));
        }
        if (body.containsKey("type") && !text(body.get("type")).isEmpty()) {
            device.setType(text(body.get("type")));
        }
        if (body.containsKey("status") && !text(body.get("status")).isEmpty()) {
            device.setStatus(text(body.get("status")));
        }
        if (body.containsKey("location")) {
            device.setLocation(text(body.get("location")));
        }
        if (body.containsKey("ip")) {
            device.setIp(text(body.get("ip")));
        }
        if (body.containsKey("firmware")) {
            device.setFirmware(text(body.get("firmware")));
        }
        if (body.containsKey("sort")) {
            device.setSort(sortValue(body.get("sort")));
        }
        deviceMapper.updateById(device);
        return device;
    }

    public void delete(String tenantId, Long id) {
        deviceMapper.deleteById(require(tenantId, id).getId());
    }

    private IotDevice require(String tenantId, Long id) {
        IotDevice device = id == null ? null : deviceMapper.selectOne(new LambdaQueryWrapper<IotDevice>()
                .eq(IotDevice::getTenantId, tenantId)
                .eq(IotDevice::getId, id)
                .last("limit 1"));
        if (device == null) {
            throw new BizException("设备不存在", 404);
        }
        return device;
    }

    private Integer sortValue(Object value) {
        if (value instanceof Number number) {
            return number.intValue();
        }
        try {
            return value == null ? 0 : Integer.parseInt(String.valueOf(value).trim());
        } catch (NumberFormatException exception) {
            return 0;
        }
    }

    private Long longValue(Object value) {
        if (value instanceof Number number) {
            return number.longValue();
        }
        try {
            return value == null ? null : Long.parseLong(String.valueOf(value).trim());
        } catch (NumberFormatException exception) {
            return null;
        }
    }

    private String text(Object value) {
        return value == null ? "" : String.valueOf(value).trim();
    }

    private List<String> buildHours() {
        List<String> hours = new ArrayList<>();
        for (int index = 0; index < 24; index += 1) {
            hours.add(String.format("%02d:00", (index + 1) % 24));
        }
        return hours;
    }

    private List<Double> buildTemperature(Long deviceId) {
        double offset = deviceId == null ? 0 : ((deviceId % 5) - 2) * 0.3;
        List<Double> temperature = new ArrayList<>();
        for (double value : TEMPERATURE_CURVE) {
            temperature.add(Math.round((value + offset) * 10) / 10.0);
        }
        return temperature;
    }
}
