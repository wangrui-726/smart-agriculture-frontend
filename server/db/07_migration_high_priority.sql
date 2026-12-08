-- 高优先级修复对应的数据库迁移（仅对已存在的旧库执行一次）
-- 新库直接执行 01_core.sql / 03_farm_trace.sql / 06_screen_mobile_h5.sql 即可，无需本脚本

-- 1. 打卡记录支持多张照片
ALTER TABLE farm_plan_checkin
    ADD COLUMN photos_json LONGTEXT COMMENT '打卡照片 JSON 数组' AFTER photo;

-- 2. 移动端工时关联真实工单
ALTER TABLE mobile_work_log
    ADD COLUMN plan_id BIGINT DEFAULT NULL COMMENT '关联工单ID' AFTER user_id,
    ADD KEY idx_work_log_plan (tenant_id, plan_id);

-- 3. 移动端采收关联溯源批次
ALTER TABLE mobile_harvest
    ADD COLUMN batch_no VARCHAR(40) DEFAULT NULL COMMENT '生成的溯源批次号' AFTER user_id,
    ADD UNIQUE KEY uk_harvest_batch (tenant_id, batch_no);

-- 4. 策略启停日志需要记录更完整的动作描述
ALTER TABLE iot_command_log
    MODIFY COLUMN action VARCHAR(100) DEFAULT NULL COMMENT '执行动作';

-- 5. 手机号全局唯一（执行前请先确认无重复手机号与空字符串）
--    SELECT phone, COUNT(*) FROM sys_user WHERE phone IS NOT NULL AND phone <> '' GROUP BY phone HAVING COUNT(*) > 1;
ALTER TABLE sys_user
    DROP INDEX idx_user_phone,
    ADD UNIQUE KEY uk_user_phone (phone);
