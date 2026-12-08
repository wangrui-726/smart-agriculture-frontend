package com.wangrui.agri.module.iot.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * 物联网设备台账
 */
@Data
@TableName("iot_device")
public class IotDevice {

    @TableId(type = IdType.AUTO)
    private Long id;
    private String tenantId;
    private String name;
    private String code;
    private String mac;
    private String type;
    private String status;
    private String location;
    private String ip;
    private String firmware;
    private Double temperature;
    private Double humidity;
    private String power;
    private String lastUpdate;
    private Integer sort;
}
