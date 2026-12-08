-- 智慧农业综合管理平台 可视化大屏 / 农户移动端 / 消费者溯源 H5 业务表
-- 字符集：utf8mb4，引擎：InnoDB
-- 说明：快照数据仍存储在 01_core.sql 的 stat_snapshot 表中，本脚本不重复创建

USE smart_agriculture;

-- ----------------------------
-- 移动端工时记录
-- ----------------------------
CREATE TABLE IF NOT EXISTS mobile_work_log (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    tenant_id   VARCHAR(32)  NOT NULL COMMENT '租户ID',
    user_id     BIGINT       DEFAULT NULL COMMENT '员工用户ID',
    plan_id     BIGINT       DEFAULT NULL COMMENT '关联工单ID',
    work_date   VARCHAR(20)  NOT NULL COMMENT '工作日期 yyyy-MM-dd',
    start_time  VARCHAR(5)   NOT NULL COMMENT '开始时间 HH:mm',
    end_time    VARCHAR(5)   NOT NULL COMMENT '结束时间 HH:mm',
    hours       DECIMAL(5,2) NOT NULL COMMENT '本次工时',
    created_at  VARCHAR(20)  DEFAULT NULL COMMENT '创建时间',
    PRIMARY KEY (id),
    KEY idx_work_log_user (tenant_id, user_id),
    KEY idx_work_log_date (tenant_id, work_date),
    KEY idx_work_log_plan (tenant_id, plan_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '移动端工时记录';

-- ----------------------------
-- 移动端远程控制设备
-- ----------------------------
CREATE TABLE IF NOT EXISTS mobile_control_device (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    tenant_id   VARCHAR(32)  NOT NULL COMMENT '租户ID',
    name        VARCHAR(100) NOT NULL COMMENT '设备名称',
    location    VARCHAR(100) DEFAULT NULL COMMENT '安装位置',
    status      VARCHAR(20)  NOT NULL DEFAULT 'online' COMMENT '在线状态 online/offline',
    running     TINYINT(1)   NOT NULL DEFAULT 0 COMMENT '运行状态 1运行 0停止',
    updated_at  VARCHAR(20)  DEFAULT NULL COMMENT '更新时间',
    PRIMARY KEY (id),
    KEY idx_control_device_tenant (tenant_id, status)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '移动端远程控制设备';

-- ----------------------------
-- 移动端采收登记
-- ----------------------------
CREATE TABLE IF NOT EXISTS mobile_harvest (
    id            BIGINT        NOT NULL AUTO_INCREMENT COMMENT '主键',
    tenant_id     VARCHAR(32)   NOT NULL COMMENT '租户ID',
    user_id       BIGINT        DEFAULT NULL COMMENT '登记用户ID',
    batch_no      VARCHAR(40)   DEFAULT NULL COMMENT '生成的溯源批次号',
    crop          VARCHAR(50)   NOT NULL COMMENT '作物',
    parcel        VARCHAR(50)   NOT NULL COMMENT '地块',
    harvest_date  VARCHAR(20)   NOT NULL COMMENT '采收日期 yyyy-MM-dd',
    yield_amount  DECIMAL(10,2) NOT NULL COMMENT '产量 kg',
    grade         VARCHAR(2)    NOT NULL COMMENT '品级 A/B/C',
    remark        VARCHAR(255)  DEFAULT NULL COMMENT '备注',
    photos_json   LONGTEXT      COMMENT '采收照片 JSON 数组',
    created_at    VARCHAR(20)   DEFAULT NULL COMMENT '创建时间',
    PRIMARY KEY (id),
    KEY idx_harvest_tenant_date (tenant_id, harvest_date),
    UNIQUE KEY uk_harvest_batch (tenant_id, batch_no)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '移动端采收登记';

-- ----------------------------
-- 移动端告警消息
-- ----------------------------
CREATE TABLE IF NOT EXISTS mobile_alert (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    tenant_id   VARCHAR(32)  NOT NULL COMMENT '租户ID',
    title       VARCHAR(100) DEFAULT NULL COMMENT '告警标题',
    device      VARCHAR(100) DEFAULT NULL COMMENT '来源设备',
    plot        VARCHAR(100) DEFAULT NULL COMMENT '所属地块',
    content     VARCHAR(255) DEFAULT NULL COMMENT '告警内容',
    level       VARCHAR(20)  DEFAULT NULL COMMENT '告警级别',
    type        VARCHAR(50)  DEFAULT NULL COMMENT '告警类型',
    alert_time  VARCHAR(20)  DEFAULT NULL COMMENT '发生时间',
    status      VARCHAR(20)  NOT NULL DEFAULT '未处理' COMMENT '处理状态',
    handled_at  VARCHAR(20)  DEFAULT NULL COMMENT '处理时间',
    PRIMARY KEY (id),
    KEY idx_alert_tenant_time (tenant_id, alert_time),
    KEY idx_alert_tenant_status (tenant_id, status)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '移动端告警消息';

-- ----------------------------
-- H5 溯源档案
-- ----------------------------
CREATE TABLE IF NOT EXISTS h5_trace_record (
    code                 VARCHAR(64)  NOT NULL COMMENT '溯源码',
    tenant_id            VARCHAR(32)  NOT NULL COMMENT '租户ID',
    batch_no             VARCHAR(50)  DEFAULT NULL COMMENT '批次号',
    crop                 VARCHAR(50)  DEFAULT NULL COMMENT '作物',
    verify_code          VARCHAR(32)  DEFAULT NULL COMMENT '防伪码',
    scan_count           INT          NOT NULL DEFAULT 0 COMMENT '累计扫码次数',
    first_scan_at        VARCHAR(20)  DEFAULT NULL COMMENT '首次查询时间',
    last_scan_at         VARCHAR(20)  DEFAULT NULL COMMENT '最近查询时间',
    conclusion           VARCHAR(20)  DEFAULT NULL COMMENT '检测结论 qualified/unqualified/pending',
    conclusion_text      VARCHAR(50)  DEFAULT NULL COMMENT '检测结论名称',
    detail_json          LONGTEXT     COMMENT '产品档案 JSON',
    report_json          LONGTEXT     COMMENT '检测报告 JSON',
    verify_records_json  LONGTEXT     COMMENT '查询记录 JSON 数组',
    updated_at           VARCHAR(20)  DEFAULT NULL COMMENT '更新时间',
    PRIMARY KEY (code),
    KEY idx_trace_tenant_batch (tenant_id, batch_no)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = 'H5 溯源档案';

-- ----------------------------
-- H5 防伪码扫码记录
-- ----------------------------
CREATE TABLE IF NOT EXISTS h5_scan_record (
    id          BIGINT      NOT NULL AUTO_INCREMENT COMMENT '主键',
    tenant_id   VARCHAR(32) NOT NULL COMMENT '租户ID',
    trace_code  VARCHAR(64) NOT NULL COMMENT '溯源码',
    verify_code VARCHAR(32) DEFAULT NULL COMMENT '校验的防伪码',
    scan_time   VARCHAR(20) DEFAULT NULL COMMENT '扫码时间',
    city        VARCHAR(50) DEFAULT NULL COMMENT '扫码城市',
    channel     VARCHAR(50) DEFAULT NULL COMMENT '扫码渠道',
    result      VARCHAR(20) DEFAULT NULL COMMENT '校验结果 valid/invalid',
    created_at  VARCHAR(20) DEFAULT NULL COMMENT '创建时间',
    PRIMARY KEY (id),
    KEY idx_scan_trace_time (trace_code, scan_time)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = 'H5 防伪码扫码记录';
