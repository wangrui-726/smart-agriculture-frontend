package com.wangrui.agri.module.system.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * 角色动态路由菜单配置，保存前端可直接注册的菜单树 JSON
 */
@Data
@TableName("sys_role_menu_config")
public class SysRoleMenuConfig {

    @TableId
    private String roleKey;
    private String payload;
}
