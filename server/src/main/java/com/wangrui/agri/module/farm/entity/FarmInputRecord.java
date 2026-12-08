package com.wangrui.agri.module.farm.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * 农资出入库与盘点流水
 */
@Data
@TableName("farm_input_record")
public class FarmInputRecord {

    @TableId(type = IdType.AUTO)
    private Long id;
    private String tenantId;
    private Long inputId;
    private String inputName;
    /** inbound/outbound/stocktake */
    private String recordType;
    private Double quantity;
    private Double beforeQuantity;
    private Double afterQuantity;
    private String operator;
    private String remark;
    private String createdAt;
}
