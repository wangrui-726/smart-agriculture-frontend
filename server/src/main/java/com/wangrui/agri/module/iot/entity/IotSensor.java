package com.wangrui.agri.module.iot.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * 传感器实时数据
 */
@Data
@TableName("iot_sensor")
public class IotSensor {

    @TableId(type = IdType.INPUT)
    private String id;
    private String tenantId;
    private String plotId;
    private String plotName;
    private String metric;
    private String metricName;
    private String unit;
    @TableField("metric_value")
    private Double value;
    private String status;
    private String updatedAt;
    private Integer sort;
}
