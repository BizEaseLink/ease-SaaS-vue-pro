-- =============================================================
-- 出货单司机信息 + 生产批次号规则隐藏生产日期
-- 日期：2026-12-26
-- 要点：
-- 1. fruit_sales_delivery 新增司机姓名 / 司机电话 / 车牌号
-- 2. PRODUCTION_BATCH 编码规则由「-yyyymmdd- 按日流水」改为「- 按年 4 位流水」，
--    批次号不再体现生产日期（新号形如 FR003-0001-芒果）
-- 3. 幂等升级，含回滚段
-- =============================================================

SET @col_exists = (
  SELECT COUNT(*) FROM information_schema.COLUMNS
  WHERE TABLE_SCHEMA = DATABASE()
    AND TABLE_NAME = 'fruit_sales_delivery'
    AND COLUMN_NAME = 'driver_name'
);
SET @alter_sql = IF(@col_exists = 0,
  'ALTER TABLE `fruit_sales_delivery` ADD COLUMN `driver_name` VARCHAR(64) NULL DEFAULT NULL COMMENT ''司机姓名'' AFTER `cancel_reason`',
  'SELECT 1'
);
PREPARE stmt FROM @alter_sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @col_exists = (
  SELECT COUNT(*) FROM information_schema.COLUMNS
  WHERE TABLE_SCHEMA = DATABASE()
    AND TABLE_NAME = 'fruit_sales_delivery'
    AND COLUMN_NAME = 'driver_phone'
);
SET @alter_sql = IF(@col_exists = 0,
  'ALTER TABLE `fruit_sales_delivery` ADD COLUMN `driver_phone` VARCHAR(32) NULL DEFAULT NULL COMMENT ''司机电话'' AFTER `driver_name`',
  'SELECT 1'
);
PREPARE stmt FROM @alter_sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @col_exists = (
  SELECT COUNT(*) FROM information_schema.COLUMNS
  WHERE TABLE_SCHEMA = DATABASE()
    AND TABLE_NAME = 'fruit_sales_delivery'
    AND COLUMN_NAME = 'vehicle_no'
);
SET @alter_sql = IF(@col_exists = 0,
  'ALTER TABLE `fruit_sales_delivery` ADD COLUMN `vehicle_no` VARCHAR(32) NULL DEFAULT NULL COMMENT ''车牌号'' AFTER `driver_phone`',
  'SELECT 1'
);
PREPARE stmt FROM @alter_sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 批次号规则：只匹配旧模板才更新，避免重复执行时反复清零流水
UPDATE `fruit_code_rule`
SET `template` = '-',
    `sn_type` = 3,
    `sn_length` = 4,
    `current_sn` = 0,
    `last_reset_key` = '',
    `updater` = 'team-lead',
    `update_time` = NOW()
WHERE `biz_type` = 'PRODUCTION_BATCH'
  AND `template` = '-yyyymmdd-'
  AND `deleted` = b'0';

-- 存量批次号脱敏：把「品种码-yyyyMMdd-流水[-品种名]」按创建顺序重编为「品种码-0001[-品种名]」
SET @batch_migrated = (
  SELECT COUNT(*) FROM `fruit_production_batch`
  WHERE `deleted` = b'0' AND `batch_no` REGEXP '^[A-Za-z0-9]+-[0-9]{8}-[0-9]+(-.*)?$'
);
DROP TEMPORARY TABLE IF EXISTS `tmp_batch_renumber`;
CREATE TEMPORARY TABLE `tmp_batch_renumber` AS
SELECT `id`, ROW_NUMBER() OVER (ORDER BY `create_time`, `id`) AS rn, `batch_no` AS old_no
FROM `fruit_production_batch`
WHERE `deleted` = b'0' AND `batch_no` REGEXP '^[A-Za-z0-9]+-[0-9]{8}-[0-9]+(-.*)?$';
UPDATE `fruit_production_batch` b
JOIN `tmp_batch_renumber` t ON t.`id` = b.`id`
SET b.`batch_no` = CONCAT(
  SUBSTRING_INDEX(t.`old_no`, '-', 1), '-', LPAD(t.rn, 4, '0'),
  IF(t.`old_no` REGEXP '^[A-Za-z0-9]+-[0-9]{8}-[0-9]+-.+$',
     CONCAT('-', SUBSTRING_INDEX(t.`old_no`, '-', -1)), '')
);
DROP TEMPORARY TABLE IF EXISTS `tmp_batch_renumber`;
-- 流水号接着已迁移的最大号继续，避免新批次号撞号
UPDATE `fruit_code_rule`
SET `current_sn` = COALESCE((
      SELECT MAX(CAST(SUBSTRING_INDEX(SUBSTRING_INDEX(`batch_no`, '-', 2), '-', -1) AS UNSIGNED))
      FROM `fruit_production_batch`
      WHERE `deleted` = b'0' AND `batch_no` REGEXP '^[A-Za-z0-9]+-[0-9]{4}(-.+)?$'
    ), 0),
    `last_reset_key` = DATE_FORMAT(NOW(), '%Y'),
    `updater` = 'team-lead',
    `update_time` = NOW()
WHERE `biz_type` = 'PRODUCTION_BATCH' AND `deleted` = b'0' AND @batch_migrated > 0;

-- ------------------------------------------------------------
-- 回滚段
-- ------------------------------------------------------------
-- ALTER TABLE `fruit_sales_delivery` DROP COLUMN `driver_name`, DROP COLUMN `driver_phone`, DROP COLUMN `vehicle_no`;
-- UPDATE `fruit_code_rule` SET `template` = '-yyyymmdd-', `sn_type` = 1, `sn_length` = 3
-- WHERE `biz_type` = 'PRODUCTION_BATCH' AND `deleted` = b'0';
