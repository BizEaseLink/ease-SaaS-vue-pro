-- =============================================================
-- #28 仓库类型 + 入库库位过滤
-- 日期：2026-12-13  执行人：backend-dev
-- 依据：用户核心需求（仓库原料库/产品库类型，入库按物料类型过滤库位）
-- 要点：
-- 1. 新增字典类型 FRUIT_WAREHOUSE_TYPE（RAW=原料库、PRODUCT=产品库，可扩展）
-- 2. fruit_warehouse 加 type 字段（存量默认 RAW 原料库，保持历史可用）
-- 3. fruit_raw_material_receipt 加 location_id 字段（存量默认 0，与库存四维哨兵一致）
-- =============================================================

-- =============================================================
-- 1. 字典类型
-- =============================================================
INSERT INTO `system_dict_type` (`id`, `name`, `type`, `status`, `remark`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES (NULL, '仓库类型', 'FRUIT_WAREHOUSE_TYPE', 0, '水果加工仓库类型（原料库/产品库）', 'backend-dev', NOW(), '', NOW(), b'0');

-- =============================================================
-- 2. 字典数据
-- =============================================================
INSERT INTO `system_dict_data` (`sort`, `label`, `value`, `dict_type`, `status`, `color_type`, `css_class`, `remark`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES (1, '原料库', 'RAW', 'FRUIT_WAREHOUSE_TYPE', 0, 'primary', '', '原料验收入库使用', 'backend-dev', NOW(), '', NOW(), b'0');
INSERT INTO `system_dict_data` (`sort`, `label`, `value`, `dict_type`, `status`, `color_type`, `css_class`, `remark`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES (2, '产品库', 'PRODUCT', 'FRUIT_WAREHOUSE_TYPE', 0, 'success', '', '成品入库使用', 'backend-dev', NOW(), '', NOW(), b'0');

-- =============================================================
-- 3. fruit_warehouse 加 type 字段
-- =============================================================
ALTER TABLE `fruit_warehouse`
  ADD COLUMN `type` VARCHAR(32) NOT NULL DEFAULT 'RAW' COMMENT '仓库类型（RAW=原料库、PRODUCT=产品库，FRUIT_WAREHOUSE_TYPE 字典）' AFTER `name`;

-- =============================================================
-- 4. fruit_raw_material_receipt 加 location_id 字段
-- =============================================================
ALTER TABLE `fruit_raw_material_receipt`
  ADD COLUMN `location_id` BIGINT NOT NULL DEFAULT 0 COMMENT '入库库位编号（库存四维之一，0=无库位哨兵；存量 0 保留历史）' AFTER `warehouse_id`;

-- =============================================================
-- 回滚
-- =============================================================
-- ALTER TABLE `fruit_raw_material_receipt` DROP COLUMN `location_id`;
-- ALTER TABLE `fruit_warehouse` DROP COLUMN `type`;
-- DELETE FROM `system_dict_data` WHERE `dict_type` = 'FRUIT_WAREHOUSE_TYPE';
-- DELETE FROM `system_dict_type` WHERE `type` = 'FRUIT_WAREHOUSE_TYPE';
