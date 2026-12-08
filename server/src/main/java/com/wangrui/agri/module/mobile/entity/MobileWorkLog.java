package com.wangrui.agri.module.mobile.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 移动端工时记录
 */
@Data
@TableName("mobile_work_log")
public class MobileWorkLog {

    @TableId(type = IdType.AUTO)
    private Long id;
    private String tenantId;
    private Long userId;
    private Long planId;
    private String workDate;
    private String startTime;
    private String endTime;
    private BigDecimal hours;
    private String createdAt;
}
