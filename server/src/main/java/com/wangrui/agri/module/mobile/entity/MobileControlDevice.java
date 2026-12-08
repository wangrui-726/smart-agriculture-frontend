package com.wangrui.agri.module.mobile.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * 移动端远程控制设备
 */
@Data
@TableName("mobile_control_device")
public class MobileControlDevice {

    @TableId(type = IdType.AUTO)
    private Long id;
    private String tenantId;
    private String name;
    private String location;
    private String status;
    private Boolean running;
    private String updatedAt;
}
