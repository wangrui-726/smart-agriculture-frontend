package com.wangrui.agri.module.report.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

/**
 * 报表生成记录
 */
@Data
@TableName("report_record")
public class ReportRecord {

    @TableId(type = IdType.INPUT)
    private String id;
    private String tenantId;
    private String name;
    private String type;
    private String typeKey;
    @TableField("date_range")
    @JsonProperty("range")
    private String dateRange;
    @TableField("file_format")
    private String format;
    private String creator;
    private String status;
    private String generatedAt;
}
