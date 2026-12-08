package com.wangrui.agri.module.iot.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * 设备通信日志
 */
@Data
@TableName("iot_device_comm_log")
public class IotDeviceCommLog {

    @TableId(type = IdType.AUTO)
    private Long id;
    private String tenantId;
    private Long deviceId;
    private String time;
    private String type;
    private String content;
    private String result;
    private String cost;
}
