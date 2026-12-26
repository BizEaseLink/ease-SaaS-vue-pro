-- 经营看板（阶段A）：产品表新增安全库存阈值列
-- 用途：低库存预警（库存 < 安全库存阈值触发预警）
-- 日期：2026-12-19

ALTER TABLE fruit_product
    ADD COLUMN safe_stock DECIMAL(12,3) NULL DEFAULT NULL COMMENT '安全库存阈值（kg，低于此值触发低库存预警）' AFTER status;

-- ------------------------------------------------------------
-- 回滚段（INV-19）
-- ------------------------------------------------------------
-- ALTER TABLE fruit_product DROP COLUMN safe_stock;
