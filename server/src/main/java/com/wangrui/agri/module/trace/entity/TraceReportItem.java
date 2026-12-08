package com.wangrui.agri.module.trace.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

/**
 * 检测报告项目明细
 */
@Data
@TableName("trace_report_item")
public class TraceReportItem {

    @TableId(type = IdType.AUTO)
    private Long id;
    private String tenantId;
    private Long reportId;
    private String name;
    private String result;
    /** limit 为 MySQL 关键字，落库字段使用 limit_value，对前端仍输出 limit */
    @JsonProperty("limit")
    @TableField("limit_value")
    private String limitValue;
    private String unit;
    private Integer sortOrder;
}
