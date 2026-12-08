package com.wangrui.agri.module.farm.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * 采收批次
 */
@Data
@TableName("farm_harvest")
public class FarmHarvest {

    @TableId(type = IdType.AUTO)
    private Long id;
    private String tenantId;
    private String batchNo;
    private String crop;
    private String plot;
    private Double weight;
    private String grade;
    private String operator;
    /** 字段名与前端 mock 的 time 保持一致 */
    @TableField("harvest_time")
    private String time;
    private String createdAt;
}
