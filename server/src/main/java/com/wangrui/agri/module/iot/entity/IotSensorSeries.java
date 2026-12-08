package com.wangrui.agri.module.iot.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * 传感器历史曲线，times/data 以 JSON 字符串存储
 */
@Data
@TableName("iot_sensor_series")
public class IotSensorSeries {

    @TableId(type = IdType.AUTO)
    private Long id;
    private String tenantId;
    private String metric;
    private String metricName;
    private String unit;
    private String color;
    private String plotId;
    private String plotName;
    private String times;
    private String data;
    private Integer sort;
}
