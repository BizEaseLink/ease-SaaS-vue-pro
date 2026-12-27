-- =============================================================
-- 标签模板绑定单据类型（阶段 8 增强）
-- 日期：2026-12-26
-- 要点：
-- 1. fruit_label_template 新增 biz_type，模板按单据类型筛选，动态字段按单据类型限定
-- 2. biz_type 为空表示通用模板（兼容历史数据与旧模板）
-- 3. 幂等升级，含回滚段
-- =============================================================

SET @col_exists = (
  SELECT COUNT(*) FROM information_schema.COLUMNS
  WHERE TABLE_SCHEMA = DATABASE()
    AND TABLE_NAME = 'fruit_label_template'
    AND COLUMN_NAME = 'biz_type'
);
SET @alter_sql = IF(@col_exists = 0,
  'ALTER TABLE `fruit_label_template` ADD COLUMN `biz_type` VARCHAR(32) NULL DEFAULT NULL COMMENT ''绑定单据类型（RAW_RECEIPT/PRODUCTION_RECORD/PRODUCT_INBOUND/PRODUCT_OUTBOUND/SALES_DELIVERY/SALES_ORDER，空表示通用）'' AFTER `template_code`',
  'SELECT 1'
);
PREPARE stmt FROM @alter_sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- ------------------------------------------------------------
-- 回滚段
-- ------------------------------------------------------------
-- ALTER TABLE `fruit_label_template` DROP COLUMN `biz_type`;
