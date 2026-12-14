-- =============================================================
-- #单位统一：FRUIT_UNIT 计量单位字典 + 存量 unit 清洗
-- 日期：2026-12-15  执行人：backend-dev
-- 依据：用户单位体系统一需求（重量/计件/包装全套单位，以 kg 为基准存储）
-- 要点：
-- 1. 新增字典类型 FRUIT_UNIT（重量 WEIGHT / 包装 PACKAGE / 计数 COUNT 三类）
-- 2. 重量单位 kg(1)、斤(0.5)、吨(1000)；包装单位按具体规格独立 value（box_12_5=12.5kg、box_10=10kg、bag_20=20kg）；计数单位 件、筐（不可换算）
-- 3. 换算系数为稳定业务常量，定义在 UnitConvertUtil；remark 仅作文档说明，便于后续扩展为字典驱动
-- 4. 存量 fruit_product.unit 自由文本清洗归一为字典 value（吨→ton、公斤/千克→kg、箱→box_12_5、袋→bag_20、空/字典外→kg）
-- 5. 所有重量字段以 kg 为基准存储，录入按产品单位×系数转 kg，单价固定元/kg
-- =============================================================

-- =============================================================
-- 1. 字典类型
-- =============================================================
INSERT INTO `system_dict_type` (`id`, `name`, `type`, `status`, `remark`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES (NULL, '计量单位', 'FRUIT_UNIT', 0, '产品/业务计量单位（重量/包装/计数，换算系数见 remark）', 'backend-dev', NOW(), '', NOW(), b'0');

-- =============================================================
-- 2. 字典数据（remark 记录换算系数与类型，与 UnitConvertUtil 常量一致）
-- =============================================================
INSERT INTO `system_dict_data` (`sort`, `label`, `value`, `dict_type`, `status`, `color_type`, `css_class`, `remark`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES (1, '千克', 'kg', 'FRUIT_UNIT', 0, 'primary', '', '重量单位；换算系数:1；类型:WEIGHT', 'backend-dev', NOW(), '', NOW(), b'0');
INSERT INTO `system_dict_data` (`sort`, `label`, `value`, `dict_type`, `status`, `color_type`, `css_class`, `remark`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES (2, '斤', 'jin', 'FRUIT_UNIT', 0, 'primary', '', '重量单位；换算系数:0.5；类型:WEIGHT', 'backend-dev', NOW(), '', NOW(), b'0');
INSERT INTO `system_dict_data` (`sort`, `label`, `value`, `dict_type`, `status`, `color_type`, `css_class`, `remark`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES (3, '吨', 'ton', 'FRUIT_UNIT', 0, 'primary', '', '重量单位；换算系数:1000；类型:WEIGHT', 'backend-dev', NOW(), '', NOW(), b'0');
INSERT INTO `system_dict_data` (`sort`, `label`, `value`, `dict_type`, `status`, `color_type`, `css_class`, `remark`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES (4, '12.5kg/箱', 'box_12_5', 'FRUIT_UNIT', 0, 'warning', '', '包装单位；换算系数:12.5；类型:PACKAGE', 'backend-dev', NOW(), '', NOW(), b'0');
INSERT INTO `system_dict_data` (`sort`, `label`, `value`, `dict_type`, `status`, `color_type`, `css_class`, `remark`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES (5, '10kg/箱', 'box_10', 'FRUIT_UNIT', 0, 'warning', '', '包装单位；换算系数:10；类型:PACKAGE', 'backend-dev', NOW(), '', NOW(), b'0');
INSERT INTO `system_dict_data` (`sort`, `label`, `value`, `dict_type`, `status`, `color_type`, `css_class`, `remark`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES (6, '20kg/袋', 'bag_20', 'FRUIT_UNIT', 0, 'warning', '', '包装单位；换算系数:20；类型:PACKAGE', 'backend-dev', NOW(), '', NOW(), b'0');
INSERT INTO `system_dict_data` (`sort`, `label`, `value`, `dict_type`, `status`, `color_type`, `css_class`, `remark`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES (7, '件', 'piece', 'FRUIT_UNIT', 0, 'info', '', '计数单位；不可换算为重量；类型:COUNT', 'backend-dev', NOW(), '', NOW(), b'0');
INSERT INTO `system_dict_data` (`sort`, `label`, `value`, `dict_type`, `status`, `color_type`, `css_class`, `remark`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES (8, '筐', 'basket', 'FRUIT_UNIT', 0, 'info', '', '计数单位；不可换算为重量；类型:COUNT', 'backend-dev', NOW(), '', NOW(), b'0');

-- =============================================================
-- 3. 存量 unit 清洗：自由文本归一为字典 value
--    已知同义词映射：吨→ton、公斤/千克→kg、箱→box_12_5、袋→bag_20
--    其余空值或字典外值兜底为 kg（重量基准）
-- =============================================================
UPDATE `fruit_product` SET `unit` = 'ton' WHERE `unit` = '吨';
UPDATE `fruit_product` SET `unit` = 'kg' WHERE `unit` = '公斤' OR `unit` = '千克';
UPDATE `fruit_product` SET `unit` = 'jin' WHERE `unit` = '斤';
UPDATE `fruit_product` SET `unit` = 'box_12_5' WHERE `unit` = '箱' OR `unit` = 'box';
UPDATE `fruit_product` SET `unit` = 'bag_20' WHERE `unit` = '袋' OR `unit` = 'bag';
UPDATE `fruit_product` SET `unit` = 'kg' WHERE `unit` IS NULL OR `unit` = '' OR `unit` NOT IN ('kg', 'jin', 'ton', 'box_12_5', 'box_10', 'bag_20', 'piece', 'basket');

-- =============================================================
-- 回滚
-- =============================================================
-- -- 注意：已按新单位换算的验收单历史数据（重量字段已存 kg）无法无损还原单位，仅还原产品主数据 unit
-- UPDATE `fruit_product` SET `unit` = '吨' WHERE `unit` = 'ton';
-- UPDATE `fruit_product` SET `unit` = 'kg' WHERE `unit` IN ('jin', 'box_12_5', 'box_10', 'bag_20', 'piece', 'basket');
-- DELETE FROM `system_dict_data` WHERE `dict_type` = 'FRUIT_UNIT';
-- DELETE FROM `system_dict_type` WHERE `type` = 'FRUIT_UNIT';
