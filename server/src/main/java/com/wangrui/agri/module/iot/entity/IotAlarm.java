package com.wangrui.agri.module.iot.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * 物联网告警记录
 */
@Data
@TableName("iot_alarm")
public class IotAlarm {

    @TableId(type = IdType.INPUT)
    private String id;
    private String tenantId;
    private String title;
    private String type;
    private String level;
    private String device;
    private String plot;
    private String status;
    private String description;
    private String createdAt;
    private String handler;
    private String handledAt;
    private Double duration;
    private String note;
}
