package com.wangrui.agri.module.mobile.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 移动端采收登记
 */
@Data
@TableName("mobile_harvest")
public class MobileHarvest {

    @TableId(type = IdType.AUTO)
    private Long id;
    private String tenantId;
    private Long userId;
    private String batchNo;
    private String crop;
    private String parcel;
    private String harvestDate;
    private BigDecimal yieldAmount;
    private String grade;
    private String remark;
    private String photosJson;
    private String createdAt;
}
