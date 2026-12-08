package com.wangrui.agri.module.mobile.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * 移动端告警消息
 */
@Data
@TableName("mobile_alert")
public class MobileAlert {

    @TableId(type = IdType.AUTO)
    private Long id;
    private String tenantId;
    private String title;
    private String device;
    private String plot;
    private String content;
    private String level;
    private String type;
    private String alertTime;
    private String status;
    private String handledAt;
}
