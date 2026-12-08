package com.wangrui.agri.module.iot.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

/**
 * 物联网监测指标
 */
@Data
@TableName("iot_metric")
public class IotMetric {

    @TableId(value = "metric_key", type = IdType.INPUT)
    @JsonProperty("key")
    private String metricKey;
    private String name;
    private String unit;
    private String color;
    @TableField("min_value")
    private Double min;
    @TableField("max_value")
    private Double max;
    private Double amplitude;
    private Integer sort;
}
