package com.wangrui.agri.module.system.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("sys_tenant")
public class SysTenant {

    @TableId
    private String id;
    private String name;
    private String shortName;
    private String code;
    private String contact;
    private String phone;
    private String status;
    private String plan;
    private String createdAt;
}
