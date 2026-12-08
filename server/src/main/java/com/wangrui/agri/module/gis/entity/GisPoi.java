package com.wangrui.agri.module.gis.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * GIS 设施 POI，type 为 sensor 时表示传感器点位
 */
@Data
@TableName("gis_poi")
public class GisPoi {

    @TableId(type = IdType.INPUT)
    private String id;
    private String tenantId;
    private String name;
    private String type;
    private Double x;
    private Double y;
    private String icon;
    private Boolean online;
}
