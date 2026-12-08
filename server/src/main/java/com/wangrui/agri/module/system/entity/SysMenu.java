package com.wangrui.agri.module.system.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("sys_menu")
public class SysMenu {

    @TableId
    private String id;
    private String parentId;
    private String name;
    private String type;
    private String path;
    private String component;
    private String permission;
    private String icon;
    private Integer sort;
    private String status;
}
