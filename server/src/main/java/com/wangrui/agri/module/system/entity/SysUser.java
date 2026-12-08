package com.wangrui.agri.module.system.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("sys_user")
public class SysUser {

    @TableId(type = IdType.AUTO)
    private Long id;
    private String username;
    private String password;
    private String realName;
    private String phone;
    private String email;
    private String roleKey;
    private String roleName;
    private String tenantId;
    private String deptName;
    private String avatar;
    private String department;
    private String base;
    private String status;
    private String lastLogin;
    private String createdAt;
    /** 逗号分隔的权限标识，*:*:* 表示全部 */
    private String permissions;
}
