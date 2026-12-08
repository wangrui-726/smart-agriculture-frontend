package com.wangrui.agri.module.iot.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.wangrui.agri.common.BizException;
import com.wangrui.agri.module.iot.entity.IotCommandLog;
import com.wangrui.agri.module.iot.entity.IotStrategy;
import com.wangrui.agri.module.iot.mapper.IotCommandLogMapper;
import com.wangrui.agri.module.iot.mapper.IotStrategyMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 物联网联动策略管理
 */
@Service
@RequiredArgsConstructor
public class IotStrategyService {

    private final IotStrategyMapper strategyMapper;
    private final IotCommandLogMapper commandLogMapper;

    private static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public Map<String, Object> list(String tenantId) {
        List<IotStrategy> list = strategyMapper.selectList(new LambdaQueryWrapper<IotStrategy>()
                .eq(IotStrategy::getTenantId, tenantId)
                .orderByDesc(IotStrategy::getId));
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("list", list);
        data.put("records", data.get("list"));
        return data;
    }

    /**
     * 新建策略：环境触发需传感器、比较方式与阈值；定时触发需触发时间
     */
    public IotStrategy create(String tenantId, Map<String, Object> body) {
        String name = text(body.get("name"));
        if (name.isEmpty()) {
            throw new BizException("请输入策略名称");
        }

        String triggerType = text(body.get("triggerType"));
        if (triggerType.isEmpty()) {
            triggerType = "env";
        }

        Object thresholdValue = body.get("threshold");
        double threshold = 0;
        if ("env".equals(triggerType)) {
            if (text(body.get("sensor")).isEmpty()
                    || text(body.get("operator")).isEmpty()
                    || text(thresholdValue).isEmpty()) {
                throw new BizException("环境触发策略需完整填写传感器、比较方式与阈值");
            }
            try {
                threshold = Double.parseDouble(text(thresholdValue));
            } catch (NumberFormatException exception) {
                throw new BizException("环境触发策略需完整填写传感器、比较方式与阈值");
            }
        } else if ("timer".equals(triggerType)) {
            if (text(body.get("scheduleTime")).isEmpty()) {
                throw new BizException("定时触发策略需选择触发时间");
            }
            if (!text(thresholdValue).isEmpty()) {
                try {
                    threshold = Double.parseDouble(text(thresholdValue));
                } catch (NumberFormatException ignored) {
                    threshold = 0;
                }
            }
        }
        if (text(body.get("targetDevice")).isEmpty() || text(body.get("action")).isEmpty()) {
            throw new BizException("请选择执行设备与执行动作");
        }

        Object enabledValue = body.get("enabled");
        boolean enabled = !(Boolean.FALSE.equals(enabledValue)
                || "false".equalsIgnoreCase(String.valueOf(enabledValue))
                || "0".equals(String.valueOf(enabledValue)));

        IotStrategy record = new IotStrategy();
        record.setTenantId(tenantId);
        record.setName(name);
        record.setTriggerType(triggerType);
        record.setSensor(text(body.get("sensor")).isEmpty() ? "temperature" : text(body.get("sensor")));
        record.setOperator(text(body.get("operator")).isEmpty() ? "gt" : text(body.get("operator")));
        record.setThreshold(threshold);
        record.setScheduleTime(text(body.get("scheduleTime")));
        record.setTargetDevice(text(body.get("targetDevice")));
        record.setAction(text(body.get("action")));
        record.setEnabled(enabled);
        strategyMapper.insert(record);
        return record;
    }

    public void remove(String tenantId, Long id) {
        IotStrategy record = require(tenantId, id);
        strategyMapper.deleteById(record.getId());
    }

    public IotStrategy detail(String tenantId, Long id) {
        return require(tenantId, id);
    }

    public IotStrategy update(String tenantId, Map<String, Object> body) {
        IotStrategy record = require(tenantId, parseId(body.get("id")));
        if (body.containsKey("name")) {
            String name = text(body.get("name"));
            if (name.isEmpty()) {
                throw new BizException("请输入策略名称");
            }
            record.setName(name);
        }
        if (body.containsKey("triggerType") && !text(body.get("triggerType")).isEmpty()) {
            String triggerType = text(body.get("triggerType"));
            if (!"env".equals(triggerType) && !"timer".equals(triggerType)) {
                throw new BizException("触发方式不合法");
            }
            record.setTriggerType(triggerType);
        }
        if (body.containsKey("sensor") && !text(body.get("sensor")).isEmpty()) {
            record.setSensor(text(body.get("sensor")));
        }
        if (body.containsKey("operator") && !text(body.get("operator")).isEmpty()) {
            record.setOperator(text(body.get("operator")));
        }
        if (body.containsKey("threshold")) {
            try {
                record.setThreshold(Double.parseDouble(text(body.get("threshold"))));
            } catch (NumberFormatException exception) {
                throw new BizException("阈值必须为数字");
            }
        }
        if (body.containsKey("scheduleTime")) {
            record.setScheduleTime(text(body.get("scheduleTime")));
        }
        if (body.containsKey("targetDevice") && !text(body.get("targetDevice")).isEmpty()) {
            record.setTargetDevice(text(body.get("targetDevice")));
        }
        if (body.containsKey("action") && !text(body.get("action")).isEmpty()) {
            record.setAction(text(body.get("action")));
        }
        if ("env".equals(record.getTriggerType())
                && (text(record.getSensor()).isEmpty() || text(record.getOperator()).isEmpty())) {
            throw new BizException("环境触发策略需完整填写传感器与比较方式");
        }
        if ("timer".equals(record.getTriggerType()) && text(record.getScheduleTime()).isEmpty()) {
            throw new BizException("定时触发策略需选择触发时间");
        }
        strategyMapper.updateById(record);
        return record;
    }

    public IotStrategy toggle(String tenantId, Map<String, Object> body, String operator) {
        IotStrategy record = require(tenantId, parseId(body.get("id")));
        Object enabledValue = body.get("enabled");
        boolean enabled = Boolean.TRUE.equals(enabledValue)
                || "true".equalsIgnoreCase(String.valueOf(enabledValue))
                || "1".equals(String.valueOf(enabledValue));
        record.setEnabled(enabled);
        strategyMapper.updateById(record);

        IotCommandLog log = new IotCommandLog();
        log.setTenantId(tenantId);
        log.setDevice(text(record.getTargetDevice()));
        log.setAction("策略启停[" + text(record.getName()) + "]：" + (enabled ? "启用" : "停用")
                + (operator == null || operator.isBlank() ? "" : "（操作人 " + operator + "）"));
        log.setTime(LocalDateTime.now().format(DATE_TIME));
        commandLogMapper.insert(log);
        return record;
    }

    private IotStrategy require(String tenantId, Long id) {
        if (id == null) {
            throw new BizException("参数不合法", 400);
        }
        IotStrategy record = strategyMapper.selectOne(new LambdaQueryWrapper<IotStrategy>()
                .eq(IotStrategy::getTenantId, tenantId)
                .eq(IotStrategy::getId, id)
                .last("limit 1"));
        if (record == null) {
            throw new BizException("策略不存在", 404);
        }
        return record;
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

    private String text(Object value) {
        return value == null ? "" : String.valueOf(value).trim();
    }
}
