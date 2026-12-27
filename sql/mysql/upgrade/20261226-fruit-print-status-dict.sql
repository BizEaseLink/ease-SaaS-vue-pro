-- =============================================================
-- 标签打印状态字典与单据类型转义（FE-8.3 / BE-8.3 完善）
-- 日期：2026-12-26
-- 要点：
-- 1. 新增 FRUIT_PRINT_STATUS 打印状态字典（PENDING 待打印 / PRINTING 打印中 / SUCCESS 已打印 / FAILED 打印失败）
-- 2. 新增 FRUIT_PRINT_BIZ_TYPE 打印单据类型字典，用于任务列表 biz_type 转义与筛选
-- 3. 全部幂等写入，可重复执行
-- =============================================================

INSERT INTO `system_dict_type` (`id`, `name`, `type`, `status`, `remark`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
SELECT NULL, '打印状态', 'FRUIT_PRINT_STATUS', 0, '标签打印任务状态，与 fruit_print_job.status 对应', 'team-lead', NOW(), '', NOW(), b'0'
WHERE NOT EXISTS (SELECT 1 FROM `system_dict_type` WHERE `type` = 'FRUIT_PRINT_STATUS');

INSERT INTO `system_dict_data` (`sort`, `label`, `value`, `dict_type`, `status`, `color_type`, `css_class`, `remark`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
SELECT 1, '待打印', 'PENDING', 'FRUIT_PRINT_STATUS', 0, 'info', '', '任务已创建，等待打印', 'team-lead', NOW(), '', NOW(), b'0'
WHERE NOT EXISTS (SELECT 1 FROM `system_dict_data` WHERE `dict_type` = 'FRUIT_PRINT_STATUS' AND `value` = 'PENDING');
INSERT INTO `system_dict_data` (`sort`, `label`, `value`, `dict_type`, `status`, `color_type`, `css_class`, `remark`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
SELECT 2, '打印中', 'PRINTING', 'FRUIT_PRINT_STATUS', 0, 'warning', '', '打印适配器执行中', 'team-lead', NOW(), '', NOW(), b'0'
WHERE NOT EXISTS (SELECT 1 FROM `system_dict_data` WHERE `dict_type` = 'FRUIT_PRINT_STATUS' AND `value` = 'PRINTING');
INSERT INTO `system_dict_data` (`sort`, `label`, `value`, `dict_type`, `status`, `color_type`, `css_class`, `remark`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
SELECT 3, '已打印', 'SUCCESS', 'FRUIT_PRINT_STATUS', 0, 'success', '', '打印完成，快照已冻结', 'team-lead', NOW(), '', NOW(), b'0'
WHERE NOT EXISTS (SELECT 1 FROM `system_dict_data` WHERE `dict_type` = 'FRUIT_PRINT_STATUS' AND `value` = 'SUCCESS');
INSERT INTO `system_dict_data` (`sort`, `label`, `value`, `dict_type`, `status`, `color_type`, `css_class`, `remark`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
SELECT 4, '打印失败', 'FAILED', 'FRUIT_PRINT_STATUS', 0, 'danger', '', '打印执行失败', 'team-lead', NOW(), '', NOW(), b'0'
WHERE NOT EXISTS (SELECT 1 FROM `system_dict_data` WHERE `dict_type` = 'FRUIT_PRINT_STATUS' AND `value` = 'FAILED');

INSERT INTO `system_dict_type` (`id`, `name`, `type`, `status`, `remark`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
SELECT NULL, '打印单据类型', 'FRUIT_PRINT_BIZ_TYPE', 0, '标签打印任务业务单据类型，与 fruit_print_job.biz_type 对应', 'team-lead', NOW(), '', NOW(), b'0'
WHERE NOT EXISTS (SELECT 1 FROM `system_dict_type` WHERE `type` = 'FRUIT_PRINT_BIZ_TYPE');

INSERT INTO `system_dict_data` (`sort`, `label`, `value`, `dict_type`, `status`, `color_type`, `css_class`, `remark`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
SELECT 1, '原料验收单', 'RAW_RECEIPT', 'FRUIT_PRINT_BIZ_TYPE', 0, 'primary', '', '', 'team-lead', NOW(), '', NOW(), b'0'
WHERE NOT EXISTS (SELECT 1 FROM `system_dict_data` WHERE `dict_type` = 'FRUIT_PRINT_BIZ_TYPE' AND `value` = 'RAW_RECEIPT');
INSERT INTO `system_dict_data` (`sort`, `label`, `value`, `dict_type`, `status`, `color_type`, `css_class`, `remark`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
SELECT 2, '生产记录单', 'PRODUCTION_RECORD', 'FRUIT_PRINT_BIZ_TYPE', 0, 'primary', '', '', 'team-lead', NOW(), '', NOW(), b'0'
WHERE NOT EXISTS (SELECT 1 FROM `system_dict_data` WHERE `dict_type` = 'FRUIT_PRINT_BIZ_TYPE' AND `value` = 'PRODUCTION_RECORD');
INSERT INTO `system_dict_data` (`sort`, `label`, `value`, `dict_type`, `status`, `color_type`, `css_class`, `remark`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
SELECT 3, '计件明细单', 'PRODUCTION_LABOR_DETAIL', 'FRUIT_PRINT_BIZ_TYPE', 0, 'primary', '', '', 'team-lead', NOW(), '', NOW(), b'0'
WHERE NOT EXISTS (SELECT 1 FROM `system_dict_data` WHERE `dict_type` = 'FRUIT_PRINT_BIZ_TYPE' AND `value` = 'PRODUCTION_LABOR_DETAIL');
INSERT INTO `system_dict_data` (`sort`, `label`, `value`, `dict_type`, `status`, `color_type`, `css_class`, `remark`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
SELECT 4, '成品入库单', 'PRODUCT_INBOUND', 'FRUIT_PRINT_BIZ_TYPE', 0, 'primary', '', '', 'team-lead', NOW(), '', NOW(), b'0'
WHERE NOT EXISTS (SELECT 1 FROM `system_dict_data` WHERE `dict_type` = 'FRUIT_PRINT_BIZ_TYPE' AND `value` = 'PRODUCT_INBOUND');
INSERT INTO `system_dict_data` (`sort`, `label`, `value`, `dict_type`, `status`, `color_type`, `css_class`, `remark`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
SELECT 5, '成品出库单', 'PRODUCT_OUTBOUND', 'FRUIT_PRINT_BIZ_TYPE', 0, 'primary', '', '', 'team-lead', NOW(), '', NOW(), b'0'
WHERE NOT EXISTS (SELECT 1 FROM `system_dict_data` WHERE `dict_type` = 'FRUIT_PRINT_BIZ_TYPE' AND `value` = 'PRODUCT_OUTBOUND');
INSERT INTO `system_dict_data` (`sort`, `label`, `value`, `dict_type`, `status`, `color_type`, `css_class`, `remark`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
SELECT 6, '销售发货单', 'SALES_DELIVERY', 'FRUIT_PRINT_BIZ_TYPE', 0, 'primary', '', '', 'team-lead', NOW(), '', NOW(), b'0'
WHERE NOT EXISTS (SELECT 1 FROM `system_dict_data` WHERE `dict_type` = 'FRUIT_PRINT_BIZ_TYPE' AND `value` = 'SALES_DELIVERY');
INSERT INTO `system_dict_data` (`sort`, `label`, `value`, `dict_type`, `status`, `color_type`, `css_class`, `remark`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
SELECT 7, '销售订单', 'SALES_ORDER', 'FRUIT_PRINT_BIZ_TYPE', 0, 'primary', '', '', 'team-lead', NOW(), '', NOW(), b'0'
WHERE NOT EXISTS (SELECT 1 FROM `system_dict_data` WHERE `dict_type` = 'FRUIT_PRINT_BIZ_TYPE' AND `value` = 'SALES_ORDER');
INSERT INTO `system_dict_data` (`sort`, `label`, `value`, `dict_type`, `status`, `color_type`, `css_class`, `remark`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
SELECT 8, '通用标签', 'LABEL', 'FRUIT_PRINT_BIZ_TYPE', 0, 'info', '', '', 'team-lead', NOW(), '', NOW(), b'0'
WHERE NOT EXISTS (SELECT 1 FROM `system_dict_data` WHERE `dict_type` = 'FRUIT_PRINT_BIZ_TYPE' AND `value` = 'LABEL');
INSERT INTO `system_dict_data` (`sort`, `label`, `value`, `dict_type`, `status`, `color_type`, `css_class`, `remark`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
SELECT 9, '单据打印', 'DOCUMENT', 'FRUIT_PRINT_BIZ_TYPE', 0, 'info', '', '', 'team-lead', NOW(), '', NOW(), b'0'
WHERE NOT EXISTS (SELECT 1 FROM `system_dict_data` WHERE `dict_type` = 'FRUIT_PRINT_BIZ_TYPE' AND `value` = 'DOCUMENT');
INSERT INTO `system_dict_data` (`sort`, `label`, `value`, `dict_type`, `status`, `color_type`, `css_class`, `remark`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
SELECT 10, 'Word 报告', 'WORD', 'FRUIT_PRINT_BIZ_TYPE', 0, 'info', '', '', 'team-lead', NOW(), '', NOW(), b'0'
WHERE NOT EXISTS (SELECT 1 FROM `system_dict_data` WHERE `dict_type` = 'FRUIT_PRINT_BIZ_TYPE' AND `value` = 'WORD');

-- ------------------------------------------------------------
-- 回滚段
-- ------------------------------------------------------------
-- DELETE FROM `system_dict_data` WHERE `dict_type` IN ('FRUIT_PRINT_STATUS', 'FRUIT_PRINT_BIZ_TYPE');
-- DELETE FROM `system_dict_type` WHERE `type` IN ('FRUIT_PRINT_STATUS', 'FRUIT_PRINT_BIZ_TYPE');
