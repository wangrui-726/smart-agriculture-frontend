package com.wangrui.agri.module.board.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * 病虫害预警记录
 */
@Data
@TableName("pest_warning")
public class PestWarning {

    @TableId(type = IdType.INPUT)
    private String id;
    private String tenantId;
    private String pestName;
    private String type;
    private String level;
    private String crop;
    private String plotName;
    private String status;
    private String handler;
    @TableField("warn_time")
    private String time;
    private String advice;
}
