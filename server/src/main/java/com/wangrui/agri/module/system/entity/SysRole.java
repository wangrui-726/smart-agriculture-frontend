package com.wangrui.agri.module.system.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("sys_role")
public class SysRole {

    @TableId
    private String roleKey;
    private String name;
    private String description;
    private Integer userCount;
}
