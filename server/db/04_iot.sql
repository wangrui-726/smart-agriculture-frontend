-- 智慧农业综合管理平台 物联网模块建表脚本
-- 字符集：utf8mb4，引擎：InnoDB

USE smart_agriculture;

-- ----------------------------
-- 监测指标（全局字典数据）
-- ----------------------------
CREATE TABLE IF NOT EXISTS iot_metric (
    metric_key VARCHAR(32)   NOT NULL COMMENT '指标标识',
    name       VARCHAR(50)   NOT NULL COMMENT '指标名称',
    unit       VARCHAR(20)   DEFAULT NULL COMMENT '单位',
    color      VARCHAR(20)   DEFAULT NULL COMMENT '图表颜色',
    min_value  DECIMAL(10,2) NOT NULL DEFAULT 0 COMMENT '量程下限',
    max_value  DECIMAL(10,2) NOT NULL DEFAULT 0 COMMENT '量程上限',
    amplitude  DECIMAL(10,2) NOT NULL DEFAULT 0 COMMENT '波动幅度',
    sort       INT           NOT NULL DEFAULT 0 COMMENT '排序',
    PRIMARY KEY (metric_key)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '物联网监测指标';

-- ----------------------------
-- 地块
-- ----------------------------
CREATE TABLE IF NOT EXISTS iot_plot (
    id        VARCHAR(64) NOT NULL COMMENT '地块ID',
    tenant_id VARCHAR(32) NOT NULL COMMENT '租户ID',
    name      VARCHAR(100) NOT NULL COMMENT '地块名称',
    crop      VARCHAR(50)  DEFAULT NULL COMMENT '种植作物',
    sort      INT          NOT NULL DEFAULT 0 COMMENT '排序',
    PRIMARY KEY (id),
    KEY idx_plot_tenant (tenant_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '物联网地块';

-- ----------------------------
-- 传感器实时数据
-- ----------------------------
CREATE TABLE IF NOT EXISTS iot_sensor (
    id          VARCHAR(64)   NOT NULL COMMENT '传感器ID',
    tenant_id   VARCHAR(32)   NOT NULL COMMENT '租户ID',
    plot_id     VARCHAR(64)   DEFAULT NULL COMMENT '地块ID',
    plot_name   VARCHAR(100)  DEFAULT NULL COMMENT '地块名称',
    metric      VARCHAR(32)   NOT NULL COMMENT '指标标识',
    metric_name VARCHAR(50)   DEFAULT NULL COMMENT '指标名称',
    unit        VARCHAR(20)   DEFAULT NULL COMMENT '单位',
    metric_value DECIMAL(10,2) DEFAULT NULL COMMENT '当前值',
    status      VARCHAR(20)   NOT NULL DEFAULT 'online' COMMENT '状态 online/offline',
    updated_at  VARCHAR(20)   DEFAULT NULL COMMENT '更新时间',
    sort        INT           NOT NULL DEFAULT 0 COMMENT '排序',
    PRIMARY KEY (id),
    KEY idx_sensor_tenant_plot (tenant_id, plot_id),
    KEY idx_sensor_tenant_metric (tenant_id, metric)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '物联网传感器';

-- ----------------------------
-- 传感器历史曲线（times/data 为 JSON 字符串）
-- ----------------------------
CREATE TABLE IF NOT EXISTS iot_sensor_series (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    tenant_id   VARCHAR(32)  NOT NULL COMMENT '租户ID',
    metric      VARCHAR(32)  NOT NULL COMMENT '指标标识',
    metric_name VARCHAR(50)  DEFAULT NULL COMMENT '指标名称',
    unit        VARCHAR(20)  DEFAULT NULL COMMENT '单位',
    color       VARCHAR(20)  DEFAULT NULL COMMENT '图表颜色',
    plot_id     VARCHAR(64)  DEFAULT NULL COMMENT '地块ID',
    plot_name   VARCHAR(100) DEFAULT NULL COMMENT '地块名称',
    times       LONGTEXT     DEFAULT NULL COMMENT '时间点 JSON 数组',
    data        LONGTEXT     DEFAULT NULL COMMENT '数值 JSON 数组',
    sort        INT          NOT NULL DEFAULT 0 COMMENT '排序',
    PRIMARY KEY (id),
    KEY idx_series_tenant_metric (tenant_id, metric)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '物联网传感器曲线';

-- ----------------------------
-- 视频摄像头
-- ----------------------------
CREATE TABLE IF NOT EXISTS iot_camera (
    id           VARCHAR(64)  NOT NULL COMMENT '摄像头ID',
    tenant_id    VARCHAR(32)  NOT NULL COMMENT '租户ID',
    name         VARCHAR(100) NOT NULL COMMENT '摄像头名称',
    scene        VARCHAR(20)  NOT NULL DEFAULT 'greenhouse' COMMENT '场景 greenhouse/seedling/field/storage/gate',
    plot_name    VARCHAR(100) DEFAULT NULL COMMENT '所属地块',
    status       VARCHAR(20)  NOT NULL DEFAULT 'online' COMMENT '状态 online/offline',
    resolution   VARCHAR(20)  DEFAULT NULL COMMENT '分辨率',
    fps          INT          NOT NULL DEFAULT 25 COMMENT '帧率',
    online_at    VARCHAR(20)  DEFAULT NULL COMMENT '上线时间',
    storage_days INT          NOT NULL DEFAULT 0 COMMENT '录像存储天数',
    sort         INT          NOT NULL DEFAULT 0 COMMENT '排序',
    PRIMARY KEY (id),
    KEY idx_camera_tenant_scene (tenant_id, scene)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '物联网摄像头';

-- ----------------------------
-- 告警记录
-- ----------------------------
CREATE TABLE IF NOT EXISTS iot_alarm (
    id          VARCHAR(64)  NOT NULL COMMENT '告警ID',
    tenant_id   VARCHAR(32)  NOT NULL COMMENT '租户ID',
    title       VARCHAR(255) NOT NULL COMMENT '告警标题',
    type        VARCHAR(50)  DEFAULT NULL COMMENT '告警类型',
    level       VARCHAR(20)  NOT NULL DEFAULT 'info' COMMENT '等级 critical/warning/info',
    device      VARCHAR(100) DEFAULT NULL COMMENT '关联设备',
    plot        VARCHAR(100) DEFAULT NULL COMMENT '所属地块',
    status      VARCHAR(20)  NOT NULL DEFAULT 'pending' COMMENT '状态 pending/processing/handled',
    description VARCHAR(500) DEFAULT NULL COMMENT '告警描述',
    created_at  VARCHAR(20)  DEFAULT NULL COMMENT '触发时间',
    handler     VARCHAR(50)  DEFAULT NULL COMMENT '处理人',
    handled_at  VARCHAR(20)  DEFAULT NULL COMMENT '处理完成时间',
    duration    DECIMAL(6,1) NOT NULL DEFAULT 0 COMMENT '处理耗时（小时）',
    note        VARCHAR(200) DEFAULT NULL COMMENT '处理说明',
    PRIMARY KEY (id),
    KEY idx_alarm_tenant_created (tenant_id, created_at)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '物联网告警';

-- ----------------------------
-- 设备台账
-- ----------------------------
CREATE TABLE IF NOT EXISTS iot_device (
    id          BIGINT        NOT NULL AUTO_INCREMENT COMMENT '主键',
    tenant_id   VARCHAR(32)   NOT NULL COMMENT '租户ID',
    name        VARCHAR(100)  NOT NULL COMMENT '设备名称',
    code        VARCHAR(64)   DEFAULT NULL COMMENT '设备编号',
    mac         VARCHAR(64)   DEFAULT NULL COMMENT 'MAC 地址',
    type        VARCHAR(50)   DEFAULT NULL COMMENT '设备类型',
    status      VARCHAR(20)   NOT NULL DEFAULT 'online' COMMENT '状态 online/offline',
    location    VARCHAR(100)  DEFAULT NULL COMMENT '安装位置',
    ip          VARCHAR(50)   DEFAULT NULL COMMENT 'IP 地址',
    firmware    VARCHAR(50)   DEFAULT NULL COMMENT '固件版本',
    temperature DECIMAL(10,2) NOT NULL DEFAULT 0 COMMENT '温度',
    humidity    DECIMAL(10,2) NOT NULL DEFAULT 0 COMMENT '湿度',
    power       VARCHAR(20)   DEFAULT NULL COMMENT '供电状态',
    last_update VARCHAR(20)   DEFAULT NULL COMMENT '最近上报时间',
    sort        INT           NOT NULL DEFAULT 0 COMMENT '排序',
    PRIMARY KEY (id),
    KEY idx_device_tenant_status (tenant_id, status)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '物联网设备台账';

-- ----------------------------
-- 设备通信日志
-- ----------------------------
CREATE TABLE IF NOT EXISTS iot_device_comm_log (
    id        BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    tenant_id VARCHAR(32)  NOT NULL COMMENT '租户ID',
    device_id BIGINT       DEFAULT NULL COMMENT '设备ID',
    time      VARCHAR(20)  DEFAULT NULL COMMENT '通信时间',
    type      VARCHAR(50)  DEFAULT NULL COMMENT '通信类型',
    content   VARCHAR(255) DEFAULT NULL COMMENT '通信内容',
    result    VARCHAR(20)  DEFAULT NULL COMMENT '执行结果',
    cost      VARCHAR(20)  DEFAULT NULL COMMENT '响应耗时',
    PRIMARY KEY (id),
    KEY idx_comm_tenant_device (tenant_id, device_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '设备通信日志';

-- ----------------------------
-- 联动策略
-- ----------------------------
CREATE TABLE IF NOT EXISTS iot_strategy (
    id              BIGINT        NOT NULL AUTO_INCREMENT COMMENT '主键',
    tenant_id       VARCHAR(32)   NOT NULL COMMENT '租户ID',
    name            VARCHAR(100)  NOT NULL COMMENT '策略名称',
    trigger_type    VARCHAR(20)   NOT NULL DEFAULT 'env' COMMENT '触发类型 env/timer',
    sensor          VARCHAR(32)   DEFAULT NULL COMMENT '触发传感器',
    compare_operator VARCHAR(20)  DEFAULT NULL COMMENT '比较方式 gt/lt',
    threshold       DECIMAL(10,2) NOT NULL DEFAULT 0 COMMENT '触发阈值',
    schedule_time   VARCHAR(20)   DEFAULT NULL COMMENT '定时触发时间',
    target_device   VARCHAR(32)   DEFAULT NULL COMMENT '执行设备',
    action          VARCHAR(20)   DEFAULT NULL COMMENT '执行动作 on/off',
    enabled         TINYINT(1)    NOT NULL DEFAULT 1 COMMENT '是否启用',
    PRIMARY KEY (id),
    KEY idx_strategy_tenant (tenant_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '物联网联动策略';

-- ----------------------------
-- 远程控制设备
-- ----------------------------
CREATE TABLE IF NOT EXISTS iot_control_device (
    id           BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    tenant_id    VARCHAR(32)  NOT NULL COMMENT '租户ID',
    name         VARCHAR(100) NOT NULL COMMENT '设备名称',
    code         VARCHAR(64)  DEFAULT NULL COMMENT '设备编号',
    type         VARCHAR(50)  DEFAULT NULL COMMENT '设备类型',
    location     VARCHAR(100) DEFAULT NULL COMMENT '安装位置',
    status       VARCHAR(20)  NOT NULL DEFAULT 'online' COMMENT '连接状态 online/offline',
    running      TINYINT(1)   NOT NULL DEFAULT 0 COMMENT '运行状态',
    last_command VARCHAR(100) DEFAULT NULL COMMENT '最近指令',
    sort         INT          NOT NULL DEFAULT 0 COMMENT '排序',
    PRIMARY KEY (id),
    KEY idx_control_tenant_status (tenant_id, status)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '远程控制设备';

-- ----------------------------
-- 控制指令日志
-- ----------------------------
CREATE TABLE IF NOT EXISTS iot_command_log (
    id        BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    tenant_id VARCHAR(32)  NOT NULL COMMENT '租户ID',
    device_id BIGINT       DEFAULT NULL COMMENT '设备ID',
    time      VARCHAR(20)  DEFAULT NULL COMMENT '操作时间',
    device    VARCHAR(100) DEFAULT NULL COMMENT '设备名称',
    action    VARCHAR(100) DEFAULT NULL COMMENT '执行动作',
    PRIMARY KEY (id),
    KEY idx_command_tenant (tenant_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '控制指令日志';
