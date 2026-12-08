package com.wangrui.agri.module.gis.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * GIS 图层配置
 */
@Data
@TableName("gis_layer")
public class GisLayer {

    @TableId(type = IdType.INPUT)
    private String id;
    private String tenantId;
    private String name;
    private String type;
    private String color;
    private Double opacity;
    private Boolean visible;
    private Integer sort;
}
