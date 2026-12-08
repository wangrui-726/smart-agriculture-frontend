package com.wangrui.agri.module.trace.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.List;

/**
 * 农残检测报告
 */
@Data
@TableName("trace_report")
public class TraceReport {

    @TableId(type = IdType.AUTO)
    private Long id;
    private String tenantId;
    private String reportNo;
    private String batchNo;
    private String crop;
    private String institution;
    private String inspector;
    private String conclusion;
    private String reportDate;
    private String createdAt;
    /** 检测项目明细，随详情一起返回 */
    @TableField(exist = false)
    private List<TraceReportItem> items;
}
