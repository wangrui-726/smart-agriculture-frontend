package com.wangrui.agri.module.gis.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * GIS 地块档案
 */
@Data
@TableName("gis_plot")
public class GisPlot {

    @TableId(type = IdType.INPUT)
    private String id;
    private String tenantId;
    private String name;
    private String crop;
    private String cropColor;
    private String status;
    private String soil;
    private String owner;
    private String plantedAt;
    private Double yieldValue;
    /** 归一化坐标点集合 JSON，如 [[12,15],[30,12]] */
    private String pointsJson;
    private Double area;
    private String updatedAt;
}
