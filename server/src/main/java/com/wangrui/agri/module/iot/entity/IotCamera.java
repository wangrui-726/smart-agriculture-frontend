package com.wangrui.agri.module.iot.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * 视频摄像头
 */
@Data
@TableName("iot_camera")
public class IotCamera {

    @TableId(type = IdType.INPUT)
    private String id;
    private String tenantId;
    private String name;
    private String scene;
    private String plotName;
    private String status;
    private String resolution;
    private Integer fps;
    private String onlineAt;
    private Integer storageDays;
    private Integer sort;
}
