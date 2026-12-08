package com.wangrui.agri.module.board.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * 统计快照（只读），用于承接复杂看板与报表聚合数据
 */
@Data
@TableName("stat_snapshot")
public class StatSnapshot {

    private String tenantId;
    private String snapshotKey;
    private String payload;
    private String updatedAt;
}
