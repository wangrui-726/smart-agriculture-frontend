package com.wangrui.agri.module.trace.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * 溯源批次
 */
@Data
@TableName("trace_batch")
public class TraceBatch {

    @TableId(type = IdType.AUTO)
    private Long id;
    private String tenantId;
    private String batchNo;
    private String crop;
    private String plotName;
    private String harvestDate;
    private Double quantity;
    private String unit;
    private Integer traceCodeCount;
    private String status;
    private String operator;
    private String createdAt;
}
