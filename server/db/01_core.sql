-- 智慧农业综合管理平台 数据库初始化脚本
-- 字符集：utf8mb4，引擎：InnoDB
-- 说明：本文件只负责建库、系统权限域与统计快照表；业务表见 03~06 脚本

CREATE DATABASE IF NOT EXISTS smart_agriculture
    DEFAULT CHARACTER SET utf8mb4
    DEFAULT COLLATE utf8mb4_general_ci;

USE smart_agriculture;

-- ----------------------------
-- 租户
-- ----------------------------
CREATE TABLE IF NOT EXISTS sys_tenant (
    id          VARCHAR(32)  NOT NULL COMMENT '租户ID',
    name        VARCHAR(100) NOT NULL COMMENT '租户名称',
    short_name  VARCHAR(50)  DEFAULT NULL COMMENT '简称',
    code        VARCHAR(64)  NOT NULL COMMENT '租户编码',
    contact     VARCHAR(50)  DEFAULT NULL COMMENT '联系人',
    phone       VARCHAR(20)  DEFAULT NULL COMMENT '联系电话',
    status      VARCHAR(20)  NOT NULL DEFAULT 'active' COMMENT '状态 active/disabled',
    plan        VARCHAR(32)  DEFAULT NULL COMMENT '套餐',
    created_at  VARCHAR(20)  DEFAULT NULL COMMENT '创建日期',
    PRIMARY KEY (id),
    UNIQUE KEY uk_tenant_code (code)
) ENGINE = InnoDB COMMENT = '租户表';

-- ----------------------------
-- 用户
-- ----------------------------
CREATE TABLE IF NOT EXISTS sys_user (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    username    VARCHAR(50)  NOT NULL COMMENT '登录账号',
    password    VARCHAR(100) NOT NULL COMMENT '密码（BCrypt）',
    real_name   VARCHAR(50)  DEFAULT NULL COMMENT '姓名',
    phone       VARCHAR(20)  DEFAULT NULL COMMENT '手机号',
    email       VARCHAR(100) DEFAULT NULL COMMENT '邮箱',
    role_key    VARCHAR(50)  NOT NULL COMMENT '角色标识',
    role_name   VARCHAR(50)  DEFAULT NULL COMMENT '角色名称',
    tenant_id   VARCHAR(32)  NOT NULL COMMENT '租户ID',
    dept_name   VARCHAR(50)  DEFAULT NULL COMMENT '部门',
    avatar      VARCHAR(255) DEFAULT NULL COMMENT '头像',
    department  VARCHAR(50)  DEFAULT NULL COMMENT '所属部门（账号管理页）',
    base        VARCHAR(100) DEFAULT NULL COMMENT '所属基地',
    status      VARCHAR(20)  NOT NULL DEFAULT '启用' COMMENT '状态',
    last_login  VARCHAR(20)  DEFAULT NULL COMMENT '最近登录',
    permissions VARCHAR(500) DEFAULT NULL COMMENT '权限标识，逗号分隔',
    created_at  VARCHAR(20)  DEFAULT NULL COMMENT '创建时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_user_tenant_username (tenant_id, username),
    UNIQUE KEY uk_user_phone (phone)
) ENGINE = InnoDB COMMENT = '用户表';

-- ----------------------------
-- 角色
-- ----------------------------
CREATE TABLE IF NOT EXISTS sys_role (
    role_key    VARCHAR(50)  NOT NULL COMMENT '角色标识',
    name        VARCHAR(50)  NOT NULL COMMENT '角色名称',
    description VARCHAR(200) DEFAULT NULL COMMENT '角色描述',
    user_count  INT          NOT NULL DEFAULT 0 COMMENT '用户数',
    PRIMARY KEY (role_key)
) ENGINE = InnoDB COMMENT = '角色表';

-- ----------------------------
-- 菜单（菜单权限管理页使用）
-- ----------------------------
CREATE TABLE IF NOT EXISTS sys_menu (
    id          VARCHAR(32)  NOT NULL COMMENT '菜单ID',
    parent_id   VARCHAR(32)  DEFAULT NULL COMMENT '上级菜单ID',
    name        VARCHAR(50)  NOT NULL COMMENT '菜单名称',
    type        VARCHAR(20)  NOT NULL DEFAULT 'menu' COMMENT 'dir/menu/button',
    path        VARCHAR(200) DEFAULT NULL COMMENT '路由路径',
    component   VARCHAR(200) DEFAULT NULL COMMENT '组件路径',
    permission  VARCHAR(100) DEFAULT NULL COMMENT '权限标识',
    icon        VARCHAR(50)  DEFAULT NULL COMMENT '图标',
    sort        INT          NOT NULL DEFAULT 0 COMMENT '排序',
    status      VARCHAR(20)  NOT NULL DEFAULT 'active' COMMENT '状态',
    PRIMARY KEY (id),
    KEY idx_menu_parent (parent_id)
) ENGINE = InnoDB COMMENT = '菜单表';

-- ----------------------------
-- 角色动态路由菜单配置
-- ----------------------------
CREATE TABLE IF NOT EXISTS sys_role_menu_config (
    role_key VARCHAR(50) NOT NULL COMMENT '角色标识',
    payload  LONGTEXT    NOT NULL COMMENT '菜单树 JSON',
    PRIMARY KEY (role_key)
) ENGINE = InnoDB COMMENT = '角色动态路由菜单配置';

-- ----------------------------
-- 权限项（角色授权穿梭树）
-- ----------------------------
CREATE TABLE IF NOT EXISTS sys_permission (
    id        VARCHAR(50) NOT NULL COMMENT '权限标识',
    label     VARCHAR(50) NOT NULL COMMENT '权限名称',
    parent_id VARCHAR(50) DEFAULT NULL COMMENT '上级权限',
    sort      INT         NOT NULL DEFAULT 0 COMMENT '排序',
    PRIMARY KEY (id),
    KEY idx_permission_parent (parent_id)
) ENGINE = InnoDB COMMENT = '权限项表';

CREATE TABLE IF NOT EXISTS sys_role_permission (
    role_key       VARCHAR(50) NOT NULL COMMENT '角色标识',
    permission_key VARCHAR(50) NOT NULL COMMENT '权限标识',
    PRIMARY KEY (role_key, permission_key)
) ENGINE = InnoDB COMMENT = '角色权限关联表';

-- ----------------------------
-- 员工
-- ----------------------------
CREATE TABLE IF NOT EXISTS sys_staff (
    id              VARCHAR(50) NOT NULL COMMENT '员工ID',
    tenant_id       VARCHAR(32) NOT NULL COMMENT '租户ID',
    name            VARCHAR(50) NOT NULL COMMENT '姓名',
    staff_no        VARCHAR(50) NOT NULL COMMENT '工号',
    role            VARCHAR(50) DEFAULT NULL COMMENT '岗位',
    plot_name       VARCHAR(100) DEFAULT NULL COMMENT '负责地块',
    phone           VARCHAR(20) DEFAULT NULL COMMENT '手机号',
    hire_date       VARCHAR(20) DEFAULT NULL COMMENT '入职日期',
    month_hours     INT         NOT NULL DEFAULT 0 COMMENT '本月工时',
    status          VARCHAR(20) NOT NULL DEFAULT 'active' COMMENT '状态',
    attendance_rate INT         NOT NULL DEFAULT 0 COMMENT '出勤率',
    PRIMARY KEY (id),
    UNIQUE KEY uk_staff_tenant_no (tenant_id, staff_no)
) ENGINE = InnoDB COMMENT = '员工表';

-- ----------------------------
-- 日志
-- ----------------------------
CREATE TABLE IF NOT EXISTS sys_login_log (
    id       VARCHAR(32) NOT NULL COMMENT '日志ID',
    time     VARCHAR(20) DEFAULT NULL COMMENT '时间',
    username VARCHAR(50) DEFAULT NULL COMMENT '账号',
    name     VARCHAR(50) DEFAULT NULL COMMENT '姓名',
    ip       VARCHAR(50) DEFAULT NULL COMMENT 'IP',
    location VARCHAR(50) DEFAULT NULL COMMENT '归属地',
    client   VARCHAR(100) DEFAULT NULL COMMENT '客户端',
    status   VARCHAR(20) DEFAULT NULL COMMENT '状态',
    PRIMARY KEY (id),
    KEY idx_login_username (username),
    KEY idx_login_time (time)
) ENGINE = InnoDB COMMENT = '登录日志';

CREATE TABLE IF NOT EXISTS sys_operation_log (
    id       VARCHAR(32) NOT NULL COMMENT '日志ID',
    time     VARCHAR(20) DEFAULT NULL COMMENT '时间',
    username VARCHAR(50) DEFAULT NULL COMMENT '账号',
    name     VARCHAR(50) DEFAULT NULL COMMENT '姓名',
    module   VARCHAR(50) DEFAULT NULL COMMENT '模块',
    action   VARCHAR(50) DEFAULT NULL COMMENT '操作',
    detail   VARCHAR(255) DEFAULT NULL COMMENT '详情',
    ip       VARCHAR(50) DEFAULT NULL COMMENT 'IP',
    status   VARCHAR(20) DEFAULT NULL COMMENT '状态',
    PRIMARY KEY (id),
    KEY idx_operation_username (username),
    KEY idx_operation_time (time)
) ENGINE = InnoDB COMMENT = '操作日志';

-- ----------------------------
-- 统计快照：大屏、看板等只读聚合数据
-- ----------------------------
CREATE TABLE IF NOT EXISTS stat_snapshot (
    tenant_id    VARCHAR(32) NOT NULL COMMENT '租户ID',
    snapshot_key VARCHAR(64) NOT NULL COMMENT '快照键',
    payload      LONGTEXT    NOT NULL COMMENT '快照 JSON',
    updated_at   VARCHAR(20) DEFAULT NULL COMMENT '更新时间',
    PRIMARY KEY (tenant_id, snapshot_key)
) ENGINE = InnoDB COMMENT = '统计快照表';
