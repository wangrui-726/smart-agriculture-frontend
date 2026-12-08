-- 智慧农业综合管理平台 农事管理 + 溯源管理 建表脚本
-- 字符集：utf8mb4，引擎：InnoDB
-- 说明：农事计划、打卡、台账、农资、采收，以及溯源批次、检测报告

USE smart_agriculture;

-- ----------------------------
-- 农事计划工单
-- ----------------------------
CREATE TABLE IF NOT EXISTS farm_plan (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    tenant_id   VARCHAR(32)  NOT NULL COMMENT '租户ID',
    order_no    VARCHAR(40)  NOT NULL COMMENT '工单号 WO+yyyyMMdd+3位序号',
    plot        VARCHAR(100) NOT NULL COMMENT '作业地块',
    content     VARCHAR(255) NOT NULL COMMENT '工单内容',
    owner       VARCHAR(50)  NOT NULL COMMENT '负责人',
    deadline    VARCHAR(20)  NOT NULL COMMENT '完成期限',
    priority    VARCHAR(10)  NOT NULL DEFAULT '中' COMMENT '优先级 高/中/低',
    status      VARCHAR(20)  NOT NULL DEFAULT '待派发' COMMENT '状态 待派发/进行中/已完成/已逾期',
    created_at  VARCHAR(20)  DEFAULT NULL COMMENT '创建时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_farm_plan_order (tenant_id, order_no),
    KEY idx_farm_plan_status (tenant_id, status)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '农事计划工单表';

-- ----------------------------
-- 工单现场打卡记录
-- ----------------------------
CREATE TABLE IF NOT EXISTS farm_plan_checkin (
    id           BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    tenant_id    VARCHAR(32)  NOT NULL COMMENT '租户ID',
    plan_id      BIGINT       NOT NULL COMMENT '工单ID',
    checkin_time VARCHAR(20)  DEFAULT NULL COMMENT '打卡时间',
    owner        VARCHAR(50)  DEFAULT NULL COMMENT '打卡人员',
    location     VARCHAR(100) DEFAULT NULL COMMENT '打卡地点',
    note         VARCHAR(255) DEFAULT NULL COMMENT '打卡说明',
    photo        VARCHAR(255) DEFAULT NULL COMMENT '打卡照片',
    photos_json  LONGTEXT     COMMENT '打卡照片 JSON 数组',
    created_at   VARCHAR(20)  DEFAULT NULL COMMENT '创建时间',
    PRIMARY KEY (id),
    KEY idx_checkin_plan (tenant_id, plan_id, checkin_time)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '工单现场打卡记录表';

-- ----------------------------
-- 农事生产台账
-- ----------------------------
CREATE TABLE IF NOT EXISTS farm_ledger (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    tenant_id   VARCHAR(32)  NOT NULL COMMENT '租户ID',
    ledger_time VARCHAR(20)  DEFAULT NULL COMMENT '操作时间',
    type        VARCHAR(20)  DEFAULT NULL COMMENT '农事类型',
    content     VARCHAR(255) DEFAULT NULL COMMENT '农事内容',
    operator    VARCHAR(50)  DEFAULT NULL COMMENT '执行人',
    plot        VARCHAR(100) DEFAULT NULL COMMENT '地块',
    created_at  VARCHAR(20)  DEFAULT NULL COMMENT '创建时间',
    PRIMARY KEY (id),
    KEY idx_farm_ledger_time (tenant_id, ledger_time)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '农事生产台账表';

-- ----------------------------
-- 农资库存
-- ----------------------------
CREATE TABLE IF NOT EXISTS farm_input (
    id         BIGINT        NOT NULL AUTO_INCREMENT COMMENT '主键',
    tenant_id  VARCHAR(32)   NOT NULL COMMENT '租户ID',
    name       VARCHAR(100)  NOT NULL COMMENT '农资名称',
    category   VARCHAR(50)   DEFAULT NULL COMMENT '类别',
    unit       VARCHAR(20)   DEFAULT NULL COMMENT '单位',
    quantity   DECIMAL(12,2) NOT NULL DEFAULT 0 COMMENT '当前库存',
    warning    DECIMAL(12,2) NOT NULL DEFAULT 0 COMMENT '预警阈值',
    supplier   VARCHAR(100)  DEFAULT NULL COMMENT '供应商',
    created_at VARCHAR(20)   DEFAULT NULL COMMENT '创建时间',
    PRIMARY KEY (id),
    KEY idx_farm_input_tenant (tenant_id, category)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '农资库存表';

-- ----------------------------
-- 农资出入库/盘点流水
-- ----------------------------
CREATE TABLE IF NOT EXISTS farm_input_record (
    id              BIGINT        NOT NULL AUTO_INCREMENT COMMENT '主键',
    tenant_id       VARCHAR(32)   NOT NULL COMMENT '租户ID',
    input_id        BIGINT        NOT NULL COMMENT '农资ID',
    input_name      VARCHAR(100)  DEFAULT NULL COMMENT '农资名称快照',
    record_type     VARCHAR(20)   NOT NULL COMMENT '流水类型 inbound/outbound/stocktake',
    quantity        DECIMAL(12,2) DEFAULT NULL COMMENT '变动数量',
    before_quantity DECIMAL(12,2) DEFAULT NULL COMMENT '变动前库存',
    after_quantity  DECIMAL(12,2) DEFAULT NULL COMMENT '变动后库存',
    operator        VARCHAR(50)   DEFAULT NULL COMMENT '经办人',
    remark          VARCHAR(255)  DEFAULT NULL COMMENT '备注',
    created_at      VARCHAR(20)   DEFAULT NULL COMMENT '创建时间',
    PRIMARY KEY (id),
    KEY idx_input_record (tenant_id, input_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '农资出入库流水表';

-- ----------------------------
-- 采收批次
-- ----------------------------
CREATE TABLE IF NOT EXISTS farm_harvest (
    id           BIGINT        NOT NULL AUTO_INCREMENT COMMENT '主键',
    tenant_id    VARCHAR(32)   NOT NULL COMMENT '租户ID',
    batch_no     VARCHAR(40)   NOT NULL COMMENT '采收批次号',
    crop         VARCHAR(50)   NOT NULL COMMENT '作物',
    plot         VARCHAR(100)  DEFAULT NULL COMMENT '地块',
    weight       DECIMAL(12,2) NOT NULL DEFAULT 0 COMMENT '采收重量(kg)',
    grade        VARCHAR(10)   DEFAULT NULL COMMENT '品级',
    operator     VARCHAR(50)   DEFAULT NULL COMMENT '采收人',
    harvest_time VARCHAR(20)   DEFAULT NULL COMMENT '采收时间',
    created_at   VARCHAR(20)   DEFAULT NULL COMMENT '创建时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_harvest_batch (tenant_id, batch_no),
    KEY idx_harvest_crop (tenant_id, crop)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '采收批次表';

-- ----------------------------
-- 溯源批次
-- ----------------------------
CREATE TABLE IF NOT EXISTS trace_batch (
    id               BIGINT        NOT NULL AUTO_INCREMENT COMMENT '主键',
    tenant_id        VARCHAR(32)   NOT NULL COMMENT '租户ID',
    batch_no         VARCHAR(40)   NOT NULL COMMENT '溯源批次号',
    crop             VARCHAR(50)   NOT NULL COMMENT '作物',
    plot_name        VARCHAR(100)  DEFAULT NULL COMMENT '地块',
    harvest_date     VARCHAR(20)   DEFAULT NULL COMMENT '采收日期',
    quantity         DECIMAL(12,2) NOT NULL DEFAULT 0 COMMENT '采收数量',
    unit             VARCHAR(10)   NOT NULL DEFAULT 'kg' COMMENT '单位',
    trace_code_count INT           NOT NULL DEFAULT 0 COMMENT '溯源码数量',
    status           VARCHAR(20)   NOT NULL DEFAULT 'pending' COMMENT '状态 pending/active/closed',
    operator         VARCHAR(50)   DEFAULT NULL COMMENT '操作人',
    created_at       VARCHAR(20)   DEFAULT NULL COMMENT '创建时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_trace_batch_no (tenant_id, batch_no),
    KEY idx_trace_batch_status (tenant_id, status),
    KEY idx_trace_batch_harvest (tenant_id, harvest_date)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '溯源批次表';

-- ----------------------------
-- 农残检测报告
-- ----------------------------
CREATE TABLE IF NOT EXISTS trace_report (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    tenant_id   VARCHAR(32)  NOT NULL COMMENT '租户ID',
    report_no   VARCHAR(40)  NOT NULL COMMENT '报告编号 R+yyyyMMdd+3位序号',
    batch_no    VARCHAR(40)  DEFAULT NULL COMMENT '关联批次号',
    crop        VARCHAR(50)  DEFAULT NULL COMMENT '作物',
    institution VARCHAR(100) DEFAULT NULL COMMENT '检测机构',
    inspector   VARCHAR(50)  DEFAULT NULL COMMENT '检测人',
    conclusion  VARCHAR(20)  NOT NULL DEFAULT 'pending' COMMENT '结论 qualified/unqualified/pending',
    report_date VARCHAR(20)  DEFAULT NULL COMMENT '检测日期',
    created_at  VARCHAR(20)  DEFAULT NULL COMMENT '创建时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_trace_report_no (tenant_id, report_no),
    KEY idx_trace_report_batch (tenant_id, batch_no)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '农残检测报告表';

-- ----------------------------
-- 检测报告项目明细
-- ----------------------------
CREATE TABLE IF NOT EXISTS trace_report_item (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    tenant_id   VARCHAR(32)  NOT NULL COMMENT '租户ID',
    report_id   BIGINT       NOT NULL COMMENT '报告ID',
    name        VARCHAR(50)  DEFAULT NULL COMMENT '检测项目',
    result      VARCHAR(20)  DEFAULT NULL COMMENT '检测结果',
    limit_value VARCHAR(20)  DEFAULT NULL COMMENT '标准限值',
    unit        VARCHAR(20)  DEFAULT NULL COMMENT '单位',
    sort_order  INT          NOT NULL DEFAULT 0 COMMENT '排序',
    PRIMARY KEY (id),
    KEY idx_trace_report_item (tenant_id, report_id, sort_order)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '检测报告项目明细表';
