-- =============================================================
-- #29 产品分类字典改造：是否原料 → 分类（原料/半成品/成品/其他）
-- 日期：2026-12-14  执行人：backend-dev
-- 依据：用户核心需求（产品 SKU 由二分布尔改为四类字典，按业务场景约束可选分类）
-- 要点：
-- 1. 新增字典类型 FRUIT_PRODUCT_CATEGORY（原料/RAW、半成品/SEMI_FINISHED、成品/FINISHED、其他/OTHER）
-- 2. fruit_product.is_raw_material（bit(1)）→ category（VARCHAR(32)）
--    存量映射：is_raw_material=1 → RAW（原料），is_raw_material=0 → FINISHED（成品）
--    替换顺序：先 CHANGE COLUMN（重命名+改类型），再 UPDATE 赋值（顺序不能反）
-- 3. 选品约束（服务端硬约束，前端过滤仅缩小候选）：
--    - 原料验收单：仅 RAW
--    - 去皮生产（生产记录）：仅 SEMI_FINISHED
--    - 成品入库（阶段5）：FINISHED 或 SEMI_FINISHED
--    - OTHER（其他）：仅产品管理可选，业务单据不可选
-- =============================================================

-- =============================================================
-- 1. 字典类型
-- =============================================================
INSERT INTO `system_dict_type` (`id`, `name`, `type`, `status`, `remark`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES (NULL, '产品分类', 'FRUIT_PRODUCT_CATEGORY', 0, '水果加工产品分类（原料/半成品/成品/其他）', 'backend-dev', NOW(), '', NOW(), b'0');

-- =============================================================
-- 2. 字典数据
-- =============================================================
INSERT INTO `system_dict_data` (`sort`, `label`, `value`, `dict_type`, `status`, `color_type`, `css_class`, `remark`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES (1, '原料', 'RAW', 'FRUIT_PRODUCT_CATEGORY', 0, 'primary', '', '原料验收单选品专用', 'backend-dev', NOW(), '', NOW(), b'0');
INSERT INTO `system_dict_data` (`sort`, `label`, `value`, `dict_type`, `status`, `color_type`, `css_class`, `remark`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES (2, '半成品', 'SEMI_FINISHED', 'FRUIT_PRODUCT_CATEGORY', 0, 'warning', '', '去皮生产（生产记录）选品专用', 'backend-dev', NOW(), '', NOW(), b'0');
INSERT INTO `system_dict_data` (`sort`, `label`, `value`, `dict_type`, `status`, `color_type`, `css_class`, `remark`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES (3, '成品', 'FINISHED', 'FRUIT_PRODUCT_CATEGORY', 0, 'success', '', '成品入库选品专用', 'backend-dev', NOW(), '', NOW(), b'0');
INSERT INTO `system_dict_data` (`sort`, `label`, `value`, `dict_type`, `status`, `color_type`, `css_class`, `remark`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES (4, '其他', 'OTHER', 'FRUIT_PRODUCT_CATEGORY', 0, 'info', '', '仅产品管理可选，业务单据不可选', 'backend-dev', NOW(), '', NOW(), b'0');

-- =============================================================
-- 3. 列替换：is_raw_material（bit(1)）→ category（VARCHAR(32)）
--    先 CHANGE COLUMN 重命名+改类型（bit 值 b'0'/b'1' 转为字符串 '0'/'1'），
--    再 UPDATE 映射为字典值。顺序不能反：未重命名前 category 列不存在，无法 SET。
-- =============================================================
ALTER TABLE `fruit_product`
  CHANGE COLUMN `is_raw_material` `category` VARCHAR(32) NOT NULL DEFAULT 'FINISHED'
  COMMENT '产品分类（FRUIT_PRODUCT_CATEGORY 字典：RAW=原料、SEMI_FINISHED=半成品、FINISHED=成品、OTHER=其他）';

-- =============================================================
-- 4. 存量数据迁移：UPDATE 赋值（CHANGE 后 bit 值已转为 '0'/'1' 字符串）
--    is_raw_material=1 → RAW（原料），is_raw_material=0 → FINISHED（成品）
--    注：CASE WHEN 对 NULL 会走 ELSE→FINISHED，依赖原列 bit NOT NULL 约束（无 NULL 值）
-- =============================================================
UPDATE `fruit_product`
SET `category` = CASE WHEN `category` = '1' THEN 'RAW' ELSE 'FINISHED' END;

-- =============================================================
-- 回滚
-- =============================================================
-- ALTER TABLE `fruit_product`
--   CHANGE COLUMN `category` `is_raw_material` BIT(1) NOT NULL DEFAULT b'0'
--   COMMENT '是否原料 SKU（1是 0否）';
-- -- 注意：回滚后 is_raw_material 的值需按业务规则反向映射，且已改分类的产品无法无损还原
-- DELETE FROM `system_dict_data` WHERE `dict_type` = 'FRUIT_PRODUCT_CATEGORY';
-- DELETE FROM `system_dict_type` WHERE `type` = 'FRUIT_PRODUCT_CATEGORY';
