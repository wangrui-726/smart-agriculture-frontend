package com.wangrui.agri.module.iot.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * 物联网联动策略
 */
@Data
@TableName("iot_strategy")
public class IotStrategy {

    @TableId(type = IdType.AUTO)
    private Long id;
    private String tenantId;
    private String name;
    private String triggerType;
    private String sensor;
    @TableField("compare_operator")
    private String operator;
    private Double threshold;
    private String scheduleTime;
    private String targetDevice;
    private String action;
    private Boolean enabled;
}
