package com.wangrui.agri.module.gis.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * GIS 道路网络
 */
@Data
@TableName("gis_road")
public class GisRoad {

    @TableId(type = IdType.INPUT)
    private String id;
    private String tenantId;
    private Double x1;
    private Double y1;
    private Double x2;
    private Double y2;
}
