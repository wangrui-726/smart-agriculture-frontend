package com.wangrui.agri.module.h5.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * H5 溯源档案：产品档案与检测报告以 JSON 形式存储
 */
@Data
@TableName("h5_trace_record")
public class H5TraceRecord {

    @TableId(value = "code", type = IdType.INPUT)
    private String code;
    private String tenantId;
    private String batchNo;
    private String crop;
    private String verifyCode;
    private Integer scanCount;
    private String firstScanAt;
    private String lastScanAt;
    private String conclusion;
    private String conclusionText;
    private String detailJson;
    private String reportJson;
    private String verifyRecordsJson;
    private String updatedAt;
}
