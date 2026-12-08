package com.wangrui.agri.module.iot.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * 控制指令日志
 */
@Data
@TableName("iot_command_log")
public class IotCommandLog {

    @TableId(type = IdType.AUTO)
    private Long id;
    private String tenantId;
    private Long deviceId;
    private String time;
    private String device;
    private String action;
}
