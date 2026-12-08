package com.wangrui.agri.module.system.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("sys_operation_log")
public class SysOperationLog {

    @TableId
    private String id;
    private String time;
    private String username;
    private String name;
    private String module;
    private String action;
    private String detail;
    private String ip;
    private String status;
}
