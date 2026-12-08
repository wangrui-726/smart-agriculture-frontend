package com.wangrui.agri.module.iot.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * 远程控制设备
 */
@Data
@TableName("iot_control_device")
public class IotControlDevice {

    @TableId(type = IdType.AUTO)
    private Long id;
    private String tenantId;
    private String name;
    private String code;
    private String type;
    private String location;
    private String status;
    private Boolean running;
    private String lastCommand;
    private Integer sort;
}
