package com.wangrui.agri.module.iot.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * 物联网地块
 */
@Data
@TableName("iot_plot")
public class IotPlot {

    @TableId(type = IdType.INPUT)
    private String id;
    private String tenantId;
    private String name;
    private String crop;
    private Integer sort;
}
