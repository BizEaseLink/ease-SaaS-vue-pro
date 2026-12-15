-- =============================================================
-- 工资扣款/补助模型重构：从"按日范围"改为"按项+按员工"
-- 日期：2026-12-15  执行人：team-lead
-- 变更：
--   fruit_payroll_deduction 新增 employee_id、item_name
--   移除 scope_type、target_date（不再按日，改为按扣款项作为列、按员工个性化）
-- 回滚：见文件末尾
-- =============================================================

ALTER TABLE `fruit_payroll_deduction`
    ADD COLUMN `employee_id` bigint NOT NULL DEFAULT '0' COMMENT '员工编号（0=全部员工，实际按员工逐行落库）' AFTER `type`,
    ADD COLUMN `item_name` varchar(64) NOT NULL DEFAULT '' COMMENT '扣款/补助项名称（如午餐扣款、交通补助）' AFTER `employee_id`;

ALTER TABLE `fruit_payroll_deduction`
    DROP COLUMN `scope_type`,
    DROP COLUMN `target_date`;

-- =============================================================
-- 回滚
-- =============================================================
-- ALTER TABLE `fruit_payroll_deduction`
--     ADD COLUMN `scope_type` varchar(16) NOT NULL DEFAULT 'MONTHLY' COMMENT '范围' AFTER `type`,
--     ADD COLUMN `target_date` date DEFAULT NULL COMMENT '单笔目标日期' AFTER `scope_type`;
-- ALTER TABLE `fruit_payroll_deduction`
--     DROP COLUMN `item_name`,
--     DROP COLUMN `employee_id`;
