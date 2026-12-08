package com.wangrui.agri.module.gis.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * GIS 灌溉分区
 */
@Data
@TableName("gis_irrigation_zone")
public class GisIrrigationZone {

    @TableId(type = IdType.INPUT)
    private String id;
    private String tenantId;
    private String name;
    private Double x;
    private Double y;
    private Double width;
    private Double height;
}
