package com.wangrui.agri.module.farm.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * 农事生产台账
 */
@Data
@TableName("farm_ledger")
public class FarmLedger {

    @TableId(type = IdType.AUTO)
    private Long id;
    private String tenantId;
    /** 字段名与前端 mock 的 time 保持一致 */
    @TableField("ledger_time")
    private String time;
    private String type;
    private String content;
    private String operator;
    private String plot;
    private String createdAt;
}
