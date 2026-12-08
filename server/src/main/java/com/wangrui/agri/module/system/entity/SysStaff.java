package com.wangrui.agri.module.system.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("sys_staff")
public class SysStaff {

    @TableId
    private String id;
    private String tenantId;
    private String name;
    private String staffNo;
    private String role;
    private String plotName;
    private String phone;
    private String hireDate;
    private Integer monthHours;
    private String status;
    private Integer attendanceRate;
}
