-- =============================================================
-- TEST_CR* 编码规则测试残留清理
-- 日期：2026-12-13  执行人：backend-dev
-- 依据：阶段 1 编码规则 #16 测试遗留
-- 要点：
-- 1. fruit_code_rule 表有 5 条 TEST_CR* 开头的测试编码规则残留（id=25/26/27/28/29）
-- 2. 这些规则为测试阶段创建（creator=1，create_time 2026-12-12 17:23-18:37）
-- 3. fruit_code_rule 表无外键依赖，业务单据单号不存储 biz_type，删除不影响运行
-- 4. 先备份到 fruit_code_rule_bak_20261213，再删除
-- =============================================================

-- 1. 备份 TEST_CR* 测试残留规则
CREATE TABLE IF NOT EXISTS fruit_code_rule_bak_20261213 AS
SELECT * FROM fruit_code_rule WHERE biz_type LIKE 'TEST_CR%';

-- 2. 删除 TEST_CR* 测试残留规则
DELETE FROM fruit_code_rule WHERE biz_type LIKE 'TEST_CR%';

-- =============================================================
-- 回滚（如需恢复）
-- =============================================================
-- DELETE FROM fruit_code_rule_bak_20261213; -- 先清空备份表
-- INSERT INTO fruit_code_rule SELECT * FROM fruit_code_rule_bak_20261213;
