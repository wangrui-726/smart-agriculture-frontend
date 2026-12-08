package com.wangrui.agri.module.farm.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * 工单现场打卡记录
 */
@Data
@TableName("farm_plan_checkin")
public class FarmPlanCheckin {

    @TableId(type = IdType.AUTO)
    private Long id;
    private String tenantId;
    private Long planId;
    /** 字段名与前端 mock 的 time 保持一致 */
    @TableField("checkin_time")
    private String time;
    private String owner;
    private String location;
    private String note;
    private String photo;
    private String photosJson;
    private String createdAt;
}
