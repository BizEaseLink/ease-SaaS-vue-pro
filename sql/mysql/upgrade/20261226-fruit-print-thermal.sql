-- =============================================================
-- 普通打印 / 蓝牙热敏打印参数与设备快照
-- 日期：2026-12-26
-- 要点：
-- 1. fruit_print_job 记录打印分辨率、指令集、蓝牙设备名
-- 2. fruit_print_record 记录打印方式、分辨率、指令集、蓝牙设备名（审计用）
-- 3. 幂等升级，含回滚段
-- =============================================================

SET @col_exists = (
  SELECT COUNT(*) FROM information_schema.COLUMNS
  WHERE TABLE_SCHEMA = DATABASE()
    AND TABLE_NAME = 'fruit_print_job'
    AND COLUMN_NAME = 'print_dpi'
);
SET @alter_sql = IF(@col_exists = 0,
  'ALTER TABLE `fruit_print_job` ADD COLUMN `print_dpi` VARCHAR(16) NULL DEFAULT NULL COMMENT ''蓝牙热敏打印分辨率 DEFAULT 203 300'' AFTER `adapter_type`',
  'SELECT 1'
);
PREPARE stmt FROM @alter_sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @col_exists = (
  SELECT COUNT(*) FROM information_schema.COLUMNS
  WHERE TABLE_SCHEMA = DATABASE()
    AND TABLE_NAME = 'fruit_print_job'
    AND COLUMN_NAME = 'print_command'
);
SET @alter_sql = IF(@col_exists = 0,
  'ALTER TABLE `fruit_print_job` ADD COLUMN `print_command` VARCHAR(16) NULL DEFAULT NULL COMMENT ''热敏打印指令集 DEFAULT TSPL CPCL ESC ZPL PPLB'' AFTER `print_dpi`',
  'SELECT 1'
);
PREPARE stmt FROM @alter_sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @col_exists = (
  SELECT COUNT(*) FROM information_schema.COLUMNS
  WHERE TABLE_SCHEMA = DATABASE()
    AND TABLE_NAME = 'fruit_print_job'
    AND COLUMN_NAME = 'device_name'
);
SET @alter_sql = IF(@col_exists = 0,
  'ALTER TABLE `fruit_print_job` ADD COLUMN `device_name` VARCHAR(128) NULL DEFAULT NULL COMMENT ''蓝牙打印机名称'' AFTER `print_command`',
  'SELECT 1'
);
PREPARE stmt FROM @alter_sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @col_exists = (
  SELECT COUNT(*) FROM information_schema.COLUMNS
  WHERE TABLE_SCHEMA = DATABASE()
    AND TABLE_NAME = 'fruit_print_record'
    AND COLUMN_NAME = 'adapter_type'
);
SET @alter_sql = IF(@col_exists = 0,
  'ALTER TABLE `fruit_print_record` ADD COLUMN `adapter_type` VARCHAR(32) NULL DEFAULT NULL COMMENT ''打印方式 BROWSER BLUETOOTH'' AFTER `print_count`',
  'SELECT 1'
);
PREPARE stmt FROM @alter_sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @col_exists = (
  SELECT COUNT(*) FROM information_schema.COLUMNS
  WHERE TABLE_SCHEMA = DATABASE()
    AND TABLE_NAME = 'fruit_print_record'
    AND COLUMN_NAME = 'print_dpi'
);
SET @alter_sql = IF(@col_exists = 0,
  'ALTER TABLE `fruit_print_record` ADD COLUMN `print_dpi` VARCHAR(16) NULL DEFAULT NULL COMMENT ''热敏打印分辨率'' AFTER `adapter_type`',
  'SELECT 1'
);
PREPARE stmt FROM @alter_sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @col_exists = (
  SELECT COUNT(*) FROM information_schema.COLUMNS
  WHERE TABLE_SCHEMA = DATABASE()
    AND TABLE_NAME = 'fruit_print_record'
    AND COLUMN_NAME = 'print_command'
);
SET @alter_sql = IF(@col_exists = 0,
  'ALTER TABLE `fruit_print_record` ADD COLUMN `print_command` VARCHAR(16) NULL DEFAULT NULL COMMENT ''热敏打印指令集'' AFTER `print_dpi`',
  'SELECT 1'
);
PREPARE stmt FROM @alter_sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @col_exists = (
  SELECT COUNT(*) FROM information_schema.COLUMNS
  WHERE TABLE_SCHEMA = DATABASE()
    AND TABLE_NAME = 'fruit_print_record'
    AND COLUMN_NAME = 'device_name'
);
SET @alter_sql = IF(@col_exists = 0,
  'ALTER TABLE `fruit_print_record` ADD COLUMN `device_name` VARCHAR(128) NULL DEFAULT NULL COMMENT ''蓝牙打印机名称'' AFTER `print_command`',
  'SELECT 1'
);
PREPARE stmt FROM @alter_sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- ------------------------------------------------------------
-- 回滚段
-- ------------------------------------------------------------
-- ALTER TABLE `fruit_print_job` DROP COLUMN `print_dpi`, DROP COLUMN `print_command`, DROP COLUMN `device_name`;
-- ALTER TABLE `fruit_print_record` DROP COLUMN `adapter_type`, DROP COLUMN `print_dpi`, DROP COLUMN `print_command`, DROP COLUMN `device_name`;
