package com.wangrui.agri.module.h5.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * H5 防伪码扫码记录
 */
@Data
@TableName("h5_scan_record")
public class H5ScanRecord {

    @TableId(type = IdType.AUTO)
    private Long id;
    private String tenantId;
    private String traceCode;
    private String verifyCode;
    private String scanTime;
    private String city;
    private String channel;
    private String result;
    private String createdAt;
}
