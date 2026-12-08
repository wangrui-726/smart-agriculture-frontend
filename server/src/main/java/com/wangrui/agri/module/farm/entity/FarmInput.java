package com.wangrui.agri.module.farm.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * 农资库存
 */
@Data
@TableName("farm_input")
public class FarmInput {

    @TableId(type = IdType.AUTO)
    private Long id;
    private String tenantId;
    private String name;
    private String category;
    private String unit;
    private Double quantity;
    private Double warning;
    private String supplier;
    private String createdAt;
}
