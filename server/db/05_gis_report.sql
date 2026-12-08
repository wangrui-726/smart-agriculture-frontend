-- 智慧农业综合管理平台 GIS、看板与报表模块建表脚本
-- 字符集：utf8mb4，引擎：InnoDB

USE smart_agriculture;

-- ----------------------------
-- GIS 地块档案
-- ----------------------------
CREATE TABLE IF NOT EXISTS gis_plot (
    id           VARCHAR(50)  NOT NULL COMMENT '地块ID',
    tenant_id    VARCHAR(32)  NOT NULL COMMENT '租户ID',
    name         VARCHAR(30)  NOT NULL COMMENT '地块名称',
    crop         VARCHAR(20)  DEFAULT NULL COMMENT '作物',
    crop_color   VARCHAR(10)  DEFAULT NULL COMMENT '作物配色',
    status       VARCHAR(20)  NOT NULL DEFAULT 'normal' COMMENT '状态 normal/warning/fallow',
    soil         VARCHAR(20)  DEFAULT NULL COMMENT '土壤类型',
    owner        VARCHAR(50)  DEFAULT NULL COMMENT '负责人',
    planted_at   VARCHAR(20)  DEFAULT NULL COMMENT '定植日期',
    yield_value  DECIMAL(10,1) NOT NULL DEFAULT 0 COMMENT '预计产量(吨)',
    points_json  LONGTEXT     NOT NULL COMMENT '边界坐标 JSON，0-100 归一化',
    area         DECIMAL(10,1) NOT NULL DEFAULT 0 COMMENT '面积(亩)',
    updated_at   VARCHAR(20)  DEFAULT NULL COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_gis_plot_name (tenant_id, name),
    KEY idx_gis_plot_crop (tenant_id, crop),
    KEY idx_gis_plot_status (tenant_id, status)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = 'GIS 地块档案表';

-- ----------------------------
-- GIS 图层配置
-- ----------------------------
CREATE TABLE IF NOT EXISTS gis_layer (
    id         VARCHAR(50)  NOT NULL COMMENT '图层ID',
    tenant_id  VARCHAR(32)  NOT NULL COMMENT '租户ID',
    name       VARCHAR(50)  NOT NULL COMMENT '图层名称',
    type       VARCHAR(20)  DEFAULT NULL COMMENT '图层分类',
    color      VARCHAR(10)  DEFAULT '#1f6feb' COMMENT '图层配色',
    opacity    DECIMAL(4,2) NOT NULL DEFAULT 1.00 COMMENT '透明度 0-1',
    visible    TINYINT(1)   NOT NULL DEFAULT 1 COMMENT '是否显示',
    sort       INT          NOT NULL DEFAULT 0 COMMENT '排序',
    PRIMARY KEY (id),
    KEY idx_gis_layer_sort (tenant_id, sort)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = 'GIS 图层配置表';

-- ----------------------------
-- GIS 设施 POI 与传感器点位（type=sensor 时表示传感器）
-- ----------------------------
CREATE TABLE IF NOT EXISTS gis_poi (
    id        VARCHAR(50) NOT NULL COMMENT '点位ID',
    tenant_id VARCHAR(32) NOT NULL COMMENT '租户ID',
    name      VARCHAR(50) NOT NULL COMMENT '点位名称',
    type      VARCHAR(20) DEFAULT NULL COMMENT '类型 facility/gate/sensor',
    x         DECIMAL(6,2) NOT NULL DEFAULT 0 COMMENT 'X 坐标',
    y         DECIMAL(6,2) NOT NULL DEFAULT 0 COMMENT 'Y 坐标',
    icon      VARCHAR(20) DEFAULT NULL COMMENT '图标文字',
    online    TINYINT(1)  NOT NULL DEFAULT 1 COMMENT '是否在线（传感器）',
    PRIMARY KEY (id),
    KEY idx_gis_poi_type (tenant_id, type)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = 'GIS 设施与传感器点位表';

-- ----------------------------
-- GIS 灌溉分区
-- ----------------------------
CREATE TABLE IF NOT EXISTS gis_irrigation_zone (
    id        VARCHAR(50) NOT NULL COMMENT '分区ID',
    tenant_id VARCHAR(32) NOT NULL COMMENT '租户ID',
    name      VARCHAR(50) NOT NULL COMMENT '分区名称',
    x         DECIMAL(6,2) NOT NULL DEFAULT 0 COMMENT '起点 X',
    y         DECIMAL(6,2) NOT NULL DEFAULT 0 COMMENT '起点 Y',
    width     DECIMAL(6,2) NOT NULL DEFAULT 0 COMMENT '宽度',
    height    DECIMAL(6,2) NOT NULL DEFAULT 0 COMMENT '高度',
    PRIMARY KEY (id),
    KEY idx_gis_zone_tenant (tenant_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = 'GIS 灌溉分区表';

-- ----------------------------
-- GIS 道路网络
-- ----------------------------
CREATE TABLE IF NOT EXISTS gis_road (
    id        VARCHAR(50) NOT NULL COMMENT '道路ID',
    tenant_id VARCHAR(32) NOT NULL COMMENT '租户ID',
    x1        DECIMAL(6,2) NOT NULL DEFAULT 0 COMMENT '起点 X',
    y1        DECIMAL(6,2) NOT NULL DEFAULT 0 COMMENT '起点 Y',
    x2        DECIMAL(6,2) NOT NULL DEFAULT 0 COMMENT '终点 X',
    y2        DECIMAL(6,2) NOT NULL DEFAULT 0 COMMENT '终点 Y',
    PRIMARY KEY (id),
    KEY idx_gis_road_tenant (tenant_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = 'GIS 道路网络表';

-- ----------------------------
-- 病虫害预警
-- ----------------------------
CREATE TABLE IF NOT EXISTS pest_warning (
    id         VARCHAR(50)  NOT NULL COMMENT '预警ID',
    tenant_id  VARCHAR(32)  NOT NULL COMMENT '租户ID',
    pest_name  VARCHAR(50)  NOT NULL COMMENT '病虫害名称',
    type       VARCHAR(20)  DEFAULT NULL COMMENT '类型 虫害/病害',
    level      VARCHAR(10)  NOT NULL DEFAULT 'low' COMMENT '等级 high/mid/low',
    crop       VARCHAR(20)  DEFAULT NULL COMMENT '作物',
    plot_name  VARCHAR(100) DEFAULT NULL COMMENT '地块名称',
    status     VARCHAR(20)  NOT NULL DEFAULT 'pending' COMMENT '状态 pending/handled',
    handler    VARCHAR(50)  DEFAULT NULL COMMENT '处置人',
    warn_time  VARCHAR(20)  DEFAULT NULL COMMENT '预警时间',
    advice     VARCHAR(255) DEFAULT NULL COMMENT '处置建议',
    PRIMARY KEY (id),
    KEY idx_pest_warning_level (tenant_id, level),
    KEY idx_pest_warning_status (tenant_id, status),
    KEY idx_pest_warning_time (tenant_id, warn_time)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '病虫害预警表';

-- ----------------------------
-- 报表目录
-- ----------------------------
CREATE TABLE IF NOT EXISTS report_catalog (
    id             VARCHAR(64) NOT NULL COMMENT '目录ID',
    tenant_id      VARCHAR(32) NOT NULL COMMENT '租户ID',
    type_key       VARCHAR(32) NOT NULL COMMENT '报表类型标识',
    name           VARCHAR(50) NOT NULL COMMENT '报表名称',
    description    VARCHAR(200) DEFAULT NULL COMMENT '报表说明',
    icon           VARCHAR(50) DEFAULT NULL COMMENT '图标',
    color          VARCHAR(10) DEFAULT NULL COMMENT '主题色',
    last_generated VARCHAR(20) DEFAULT NULL COMMENT '最近生成日期',
    total          INT          NOT NULL DEFAULT 0 COMMENT '累计生成份数',
    PRIMARY KEY (id),
    UNIQUE KEY uk_report_catalog_type (tenant_id, type_key)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '报表目录表';

-- ----------------------------
-- 报表生成记录
-- ----------------------------
CREATE TABLE IF NOT EXISTS report_record (
    id           VARCHAR(50) NOT NULL COMMENT '报表记录ID',
    tenant_id    VARCHAR(32) NOT NULL COMMENT '租户ID',
    name         VARCHAR(120) NOT NULL COMMENT '报表名称',
    type         VARCHAR(50)  DEFAULT NULL COMMENT '报表类型名称',
    type_key     VARCHAR(32)  DEFAULT NULL COMMENT '报表类型标识',
    date_range   VARCHAR(50)  DEFAULT NULL COMMENT '统计区间',
    file_format  VARCHAR(10)  NOT NULL DEFAULT 'PDF' COMMENT '导出格式 PDF/XLSX',
    creator      VARCHAR(50)  DEFAULT NULL COMMENT '创建人',
    status       VARCHAR(20)  NOT NULL DEFAULT 'done' COMMENT '状态 generating/done',
    generated_at VARCHAR(20)  DEFAULT NULL COMMENT '生成时间',
    PRIMARY KEY (id),
    KEY idx_report_record_type (tenant_id, type_key),
    KEY idx_report_record_time (tenant_id, generated_at)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '报表生成记录表';
