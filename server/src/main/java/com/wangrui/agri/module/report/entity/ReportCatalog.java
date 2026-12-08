package com.wangrui.agri.module.report.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * 报表目录，按租户保存可生成的报表类型
 */
@Data
@TableName("report_catalog")
public class ReportCatalog {

    @TableId(type = IdType.INPUT)
    private String id;
    private String tenantId;
    private String typeKey;
    private String name;
    private String description;
    private String icon;
    private String color;
    private String lastGenerated;
    private Integer total;
}
