package com.wangrui.agri.module.farm.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * 农事计划工单
 */
@Data
@TableName("farm_plan")
public class FarmPlan {

    @TableId(type = IdType.AUTO)
    private Long id;
    private String tenantId;
    private String orderNo;
    private String plot;
    private String content;
    private String owner;
    private String deadline;
    private String priority;
    private String status;
    private String createdAt;
}
