package com.wangrui.agri.module.system.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("sys_login_log")
public class SysLoginLog {

    @TableId
    private String id;
    private String time;
    private String username;
    private String name;
    private String ip;
    private String location;
    private String client;
    private String status;
}
