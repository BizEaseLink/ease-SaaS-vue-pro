-- =============================================================
-- 打印任务可编辑（当前任务列表：改份数 / 编辑表单与页面 / 预览 / 开始打印）
-- 日期：2026-12-26
-- 要点：
-- 1. fruit_print_job 新增 label_title（标签/明细标题）与 data_json（任务当前数据）
-- 2. 待打印任务 PENDING 可反复编辑份数与数据；执行打印后冻结到 fruit_print_record，历史不被改写（INV-9）
-- 3. 幂等升级，含回滚段
-- =============================================================

SET @col_exists = (
  SELECT COUNT(*) FROM information_schema.COLUMNS
  WHERE TABLE_SCHEMA = DATABASE()
    AND TABLE_NAME = 'fruit_print_job'
    AND COLUMN_NAME = 'label_title'
);
SET @alter_sql = IF(@col_exists = 0,
  'ALTER TABLE `fruit_print_job` ADD COLUMN `label_title` VARCHAR(255) NULL DEFAULT '''' COMMENT ''标签/来源单据明细标题'' AFTER `biz_id`',
  'SELECT 1'
);
PREPARE stmt FROM @alter_sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @col_exists = (
  SELECT COUNT(*) FROM information_schema.COLUMNS
  WHERE TABLE_SCHEMA = DATABASE()
    AND TABLE_NAME = 'fruit_print_job'
    AND COLUMN_NAME = 'data_json'
);
SET @alter_sql = IF(@col_exists = 0,
  'ALTER TABLE `fruit_print_job` ADD COLUMN `data_json` TEXT NULL COMMENT ''待打印任务当前数据（表单值/动态字段/预览最终值）'' AFTER `print_count`',
  'SELECT 1'
);
PREPARE stmt FROM @alter_sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- ------------------------------------------------------------
-- 回滚段
-- ------------------------------------------------------------
-- ALTER TABLE `fruit_print_job` DROP COLUMN `label_title`;
-- ALTER TABLE `fruit_print_job` DROP COLUMN `data_json`;
