-- ============================================================
-- 水果加工「清空环境 + 初始化」脚本（幂等，可重复执行）
-- 保留配置项：fruit_code_rule（编码规则，仅重置流水）、system_* 全部系统配置
-- 清空范围：除编码规则外的全部 fruit_* 业务数据表（含基础资料/单据/库存/成本/打印/Word记录）
-- 初始化：老板 / 管理员 / 仓管 / 生产 4 个角色 + 部门岗位 + 演示账号
-- ============================================================

SET FOREIGN_KEY_CHECKS = 0;

-- 1. 清空业务数据（TRUNCATE 重置自增 id，保证干净环境）
-- 由生成脚本展开的具体 TRUNCATE 语句见下方
TRUNCATE TABLE `fruit_accounts_receivable`;
TRUNCATE TABLE `fruit_backup_record`;
TRUNCATE TABLE `fruit_batch_cost_record`;
TRUNCATE TABLE `fruit_claim`;
TRUNCATE TABLE `fruit_claim_payment`;
TRUNCATE TABLE `fruit_customer`;
TRUNCATE TABLE `fruit_customer_receipt`;
TRUNCATE TABLE `fruit_employee`;
TRUNCATE TABLE `fruit_inventory_balance`;
TRUNCATE TABLE `fruit_inventory_check`;
TRUNCATE TABLE `fruit_inventory_check_item`;
TRUNCATE TABLE `fruit_inventory_transaction`;
TRUNCATE TABLE `fruit_inventory_transfer`;
TRUNCATE TABLE `fruit_inventory_transfer_item`;
TRUNCATE TABLE `fruit_label_template`;
TRUNCATE TABLE `fruit_label_template_version`;
TRUNCATE TABLE `fruit_payroll`;
TRUNCATE TABLE `fruit_payroll_adjustment`;
TRUNCATE TABLE `fruit_payroll_adjustment_item`;
TRUNCATE TABLE `fruit_payroll_deduction`;
TRUNCATE TABLE `fruit_payroll_detail`;
TRUNCATE TABLE `fruit_piecework_price`;
TRUNCATE TABLE `fruit_print_job`;
TRUNCATE TABLE `fruit_print_record`;
TRUNCATE TABLE `fruit_process_type`;
TRUNCATE TABLE `fruit_product`;
TRUNCATE TABLE `fruit_product_attribute`;
TRUNCATE TABLE `fruit_product_attribute_value`;
TRUNCATE TABLE `fruit_product_inbound`;
TRUNCATE TABLE `fruit_product_inbound_item`;
TRUNCATE TABLE `fruit_product_outbound`;
TRUNCATE TABLE `fruit_product_outbound_item`;
TRUNCATE TABLE `fruit_production_batch`;
TRUNCATE TABLE `fruit_production_labor_detail`;
TRUNCATE TABLE `fruit_production_record`;
TRUNCATE TABLE `fruit_raw_material_receipt`;
TRUNCATE TABLE `fruit_raw_material_receipt_item`;
TRUNCATE TABLE `fruit_receipt_allocation`;
TRUNCATE TABLE `fruit_sales_cost_detail`;
TRUNCATE TABLE `fruit_sales_delivery`;
TRUNCATE TABLE `fruit_sales_delivery_item`;
TRUNCATE TABLE `fruit_sales_discount`;
TRUNCATE TABLE `fruit_sales_order`;
TRUNCATE TABLE `fruit_sales_order_item`;
TRUNCATE TABLE `fruit_sales_return`;
TRUNCATE TABLE `fruit_sales_return_item`;
TRUNCATE TABLE `fruit_settlement_account`;
TRUNCATE TABLE `fruit_supplier`;
TRUNCATE TABLE `fruit_type`;
TRUNCATE TABLE `fruit_warehouse`;
TRUNCATE TABLE `fruit_warehouse_location`;
TRUNCATE TABLE `fruit_word_report_record`;

SET FOREIGN_KEY_CHECKS = 1;

-- 2. 保留编码规则配置，仅重置流水
UPDATE `fruit_code_rule`
SET `current_sn` = 0, `last_reset_key` = ''
WHERE `deleted` = b'0';

-- 3. 清理旧自定义水果加工角色（会计/生产管理员/仓库管理员），改由 4 个新角色承接
DELETE FROM `system_role_menu` WHERE `role_id` IN (3001, 3002, 3003);
DELETE FROM `system_role` WHERE `id` IN (3001, 3002, 3003);

-- 4. 创建 4 个业务角色（固定 ID 3101~3104，tenant_id=1）
INSERT IGNORE INTO `system_role` (`id`, `name`, `code`, `sort`, `data_scope`, `data_scope_dept_ids`, `status`, `type`, `remark`, `creator`, `create_time`, `updater`, `update_time`, `deleted`, `tenant_id`)
VALUES
(3101, '老板', 'fruit_boss', 10, 1, '', 0, 2, '查看全部经营数据与金额', 1, NOW(), 1, NOW(), b'0', 1),
(3102, '管理员', 'fruit_admin', 11, 1, '', 0, 2, '全部业务操作与系统配置', 1, NOW(), 1, NOW(), b'0', 1),
(3103, '仓管', 'fruit_warehouse', 12, 1, '', 0, 2, '验收/出入库/库存/标签打印，不显示金额', 1, NOW(), 1, NOW(), b'0', 1),
(3104, '生产', 'fruit_production', 13, 1, '', 0, 2, '生产/批次/计件录入，不显示金额', 1, NOW(), 1, NOW(), b'0', 1);

-- 5. 角色授权（先清后插，保证幂等且权限随脚本固定）
DELETE FROM `system_role_menu` WHERE `role_id` IN (3101, 3102, 3103, 3104);

-- 老板 / 管理员：全部水果加工菜单 + 全部 fruit 权限点（含金额）
INSERT IGNORE INTO `system_role_menu` (`role_id`, `menu_id`, `creator`, `create_time`, `updater`, `update_time`, `deleted`, `tenant_id`)
SELECT r.`id`, m.`id`, 1, NOW(), 1, NOW(), b'0', 1
FROM `system_role` r
CROSS JOIN `system_menu` m
WHERE r.`id` IN (3101, 3102)
  AND m.`deleted` = b'0'
  AND (m.`id` = 25538 OR m.`parent_id` = 25538 OR m.`parent_id` BETWEEN 25800 AND 25806
       OR (m.`type` = 3 AND m.`permission` LIKE 'fruit:%'));

-- 仓管：基础资料 / 原料与生产 / 成品与库存 / 打印与单据 + 全部非金额 fruit 权限点
INSERT IGNORE INTO `system_role_menu` (`role_id`, `menu_id`, `creator`, `create_time`, `updater`, `update_time`, `deleted`, `tenant_id`)
SELECT r.`id`, m.`id`, 1, NOW(), 1, NOW(), b'0', 1
FROM `system_role` r
CROSS JOIN `system_menu` m
WHERE r.`id` = 3103
  AND m.`deleted` = b'0'
  AND (m.`id` = 25538 OR m.`id` BETWEEN 25800 AND 25806 OR m.`parent_id` IN (25800, 25801, 25803, 25806)
       OR (m.`type` = 3 AND m.`permission` LIKE 'fruit:%' AND m.`permission` NOT LIKE '%query-amount%'));

-- 生产：基础资料 / 原料与生产 / 工资管理 / 成品与库存 / 打印与单据 + 全部非金额 fruit 权限点
INSERT IGNORE INTO `system_role_menu` (`role_id`, `menu_id`, `creator`, `create_time`, `updater`, `update_time`, `deleted`, `tenant_id`)
SELECT r.`id`, m.`id`, 1, NOW(), 1, NOW(), b'0', 1
FROM `system_role` r
CROSS JOIN `system_menu` m
WHERE r.`id` = 3104
  AND m.`deleted` = b'0'
  AND (m.`id` = 25538 OR m.`id` BETWEEN 25800 AND 25806 OR m.`parent_id` IN (25800, 25801, 25802, 25803, 25806)
       OR (m.`type` = 3 AND m.`permission` LIKE 'fruit:%' AND m.`permission` NOT LIKE '%query-amount%'));

-- 6. 部门与岗位（水果加工专属，tenant_id=1）
INSERT IGNORE INTO `system_dept` (`id`, `name`, `parent_id`, `sort`, `status`, `creator`, `create_time`, `updater`, `update_time`, `deleted`, `tenant_id`)
VALUES
(3101, '湛江都赢', 0, 1, 0, 1, NOW(), 1, NOW(), b'0', 1),
(3102, '管理层', 3101, 1, 0, 1, NOW(), 1, NOW(), b'0', 1),
(3103, '生产部', 3101, 2, 0, 1, NOW(), 1, NOW(), b'0', 1),
(3104, '仓库部', 3101, 3, 0, 1, NOW(), 1, NOW(), b'0', 1);

INSERT IGNORE INTO `system_post` (`id`, `code`, `name`, `sort`, `status`, `remark`, `creator`, `create_time`, `updater`, `update_time`, `deleted`, `tenant_id`)
VALUES
(4101, 'fruit_boss', '老板', 1, 0, '水果加工老板', 1, NOW(), 1, NOW(), b'0', 1),
(4102, 'fruit_admin', '管理员', 2, 0, '水果加工管理员', 1, NOW(), 1, NOW(), b'0', 1),
(4103, 'fruit_warehouse', '仓管', 3, 0, '仓库管理员', 1, NOW(), 1, NOW(), b'0', 1),
(4104, 'fruit_production', '生产', 4, 0, '生产管理员', 1, NOW(), 1, NOW(), b'0', 1);

-- 7. 演示账号（4 个角色各 1 个，初始密码 admin123，对应部门与岗位）
INSERT IGNORE INTO `system_users` (`id`, `username`, `password`, `nickname`, `dept_id`, `post_ids`, `status`, `creator`, `create_time`, `updater`, `update_time`, `deleted`, `tenant_id`)
SELECT 3201, 'fruitboss', '$2a$04$1v0b1V60pVbCKdA1yQ0QzOZWCveKH4UD4cE/W1o4nuu/WzGXT8ufa', '老板', 3102, '[4101]', 0, 1, NOW(), 1, NOW(), b'0', 1 FROM `system_users` WHERE `id` = 1;
INSERT IGNORE INTO `system_users` (`id`, `username`, `password`, `nickname`, `dept_id`, `post_ids`, `status`, `creator`, `create_time`, `updater`, `update_time`, `deleted`, `tenant_id`)
SELECT 3202, 'fruitadmin', '$2a$04$1v0b1V60pVbCKdA1yQ0QzOZWCveKH4UD4cE/W1o4nuu/WzGXT8ufa', '管理员', 3102, '[4102]', 0, 1, NOW(), 1, NOW(), b'0', 1 FROM `system_users` WHERE `id` = 1;
INSERT IGNORE INTO `system_users` (`id`, `username`, `password`, `nickname`, `dept_id`, `post_ids`, `status`, `creator`, `create_time`, `updater`, `update_time`, `deleted`, `tenant_id`)
SELECT 3203, 'fruitwarehouse', '$2a$04$/.uZgY4g.n6R.lTCxYuQreDLPkoFI.h9LRGk962HK/0/hZjFgPPx2', '仓管', 3104, '[4103]', 0, 1, NOW(), 1, NOW(), b'0', 1 FROM `system_users` WHERE `id` = 1;
INSERT IGNORE INTO `system_users` (`id`, `username`, `password`, `nickname`, `dept_id`, `post_ids`, `status`, `creator`, `create_time`, `updater`, `update_time`, `deleted`, `tenant_id`)
SELECT 3204, 'fruitproduction', '$2a$04$/.uZgY4g.n6R.lTCxYuQreDLPkoFI.h9LRGk962HK/0/hZjFgPPx2', '生产', 3103, '[4104]', 0, 1, NOW(), 1, NOW(), b'0', 1 FROM `system_users` WHERE `id` = 1;

INSERT IGNORE INTO `system_user_role` (`user_id`, `role_id`, `creator`, `create_time`, `updater`, `update_time`, `deleted`, `tenant_id`)
VALUES
(3201, 3101, 1, NOW(), 1, NOW(), b'0', 1),
(3202, 3102, 1, NOW(), 1, NOW(), b'0', 1),
(3203, 3103, 1, NOW(), 1, NOW(), b'0', 1),
(3204, 3104, 1, NOW(), 1, NOW(), b'0', 1);

-- 8. 演示账号与超管密码（幂等：老板/管理员/超管 Dy721016，仓管/生产 Dy000000）
UPDATE `system_users` SET `password` = '$2a$04$1v0b1V60pVbCKdA1yQ0QzOZWCveKH4UD4cE/W1o4nuu/WzGXT8ufa' WHERE `username` IN ('admin', 'fruitboss', 'fruitadmin') AND `deleted` = b'0';
UPDATE `system_users` SET `password` = '$2a$04$/.uZgY4g.n6R.lTCxYuQreDLPkoFI.h9LRGk962HK/0/hZjFgPPx2' WHERE `username` IN ('fruitwarehouse', 'fruitproduction') AND `deleted` = b'0';

-- 9. 清理多余部门/岗位/角色/员工/账号（仅保留超管 admin + 4 个业务角色/账号/岗位 + 湛江都赢部门树）
UPDATE `system_dept` SET `deleted` = b'1' WHERE `tenant_id` = 1 AND `id` NOT IN (3101, 3102, 3103, 3104);
UPDATE `system_dept` SET `name` = '湛江都赢', `parent_id` = 0 WHERE `id` = 3101;
UPDATE `system_post` SET `deleted` = b'1' WHERE `tenant_id` = 1 AND `id` NOT IN (4101, 4102, 4103, 4104);
UPDATE `system_role` SET `deleted` = b'1' WHERE `tenant_id` = 1 AND `id` NOT IN (1, 3101, 3102, 3103, 3104);
UPDATE `system_users` SET `deleted` = b'1', `status` = 1 WHERE `tenant_id` = 1 AND `id` NOT IN (1, 3201, 3202, 3203, 3204);
UPDATE `system_users` SET `nickname` = '超级管理员', `dept_id` = 3102, `post_ids` = '[4102]' WHERE `id` = 1;
DELETE FROM `system_user_role` WHERE `user_id` NOT IN (1, 3201, 3202, 3203, 3204) OR `role_id` NOT IN (1, 3101, 3102, 3103, 3104);
DELETE FROM `system_role_menu` WHERE `role_id` NOT IN (1, 3101, 3102, 3103, 3104);

-- 10. 菜单瘦身（仅保留水果加工 + 必要系统管理/基础设施菜单）
-- 菜单瘦身：仅保留「水果加工」+ 必要系统管理/基础设施菜单
-- 其余底座自带模块（商城/CRM/ERP/MES/WMS/AI 等）逻辑删除
-- 幂等，可重复执行

-- 1. 删除多余的顶级模块菜单（保留 1 系统管理、2 基础设施、25538 水果加工）
UPDATE `system_menu`
SET `deleted` = b'1', `update_time` = NOW()
WHERE `deleted` = b'0'
  AND `parent_id` = 0
  AND `id` NOT IN (1, 2, 25538);

-- 2. 系统管理：仅保留用户/角色/菜单/部门/岗位/字典管理
UPDATE `system_menu`
SET `deleted` = b'1', `update_time` = NOW()
WHERE `deleted` = b'0'
  AND `parent_id` = 1
  AND `id` NOT IN (4, 5, 6, 7, 8, 9);

-- 3. 基础设施：仅保留配置管理、文件管理、定时任务、API 日志
UPDATE `system_menu`
SET `deleted` = b'1', `update_time` = NOW()
WHERE `deleted` = b'0'
  AND `parent_id` = 2
  AND `id` NOT IN (10, 14, 193, 88);

-- 4. 清理已删菜单的角色关联
DELETE rm FROM `system_role_menu` rm
LEFT JOIN `system_menu` m ON m.`id` = rm.`menu_id`
WHERE m.`id` IS NULL OR m.`deleted` = b'1';

-- 11. 租户初始化（1=湛江都赢、2=租户2）
-- 湛江都赢：租户初始化（幂等）
-- 仅保留两个租户：1=湛江都赢、2=租户2

-- 1. 租户 1 改名为「湛江都赢」，启用
UPDATE `system_tenant`
SET `name` = '湛江都赢',
    `status` = 0,
    `deleted` = b'0',
    `expire_time` = '2099-12-31 23:59:59',
    `account_count` = 9999
WHERE `id` = 1;

-- 2. 新增租户 2「租户2」（若已存在则不覆盖名称以外的配置）
INSERT IGNORE INTO `system_tenant`
(`id`, `name`, `contact_name`, `contact_mobile`, `status`, `websites`, `package_id`, `expire_time`,
 `account_count`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
SELECT
    2, '租户2', '湛江都赢', NULL, 0, '', 0, '2099-12-31 23:59:59',
    9999, '1', NOW(), '1', NOW(), b'0'
FROM DUAL;

-- 3. 其余示例租户停用并逻辑删除，确保登录页只出现两个租户
UPDATE `system_tenant`
SET `status` = 1, `deleted` = b'1'
WHERE `id` NOT IN (1, 2);

-- 4. 兜底：租户 2 名称为「租户2」
UPDATE `system_tenant` SET `name` = '租户2', `status` = 0, `deleted` = b'0' WHERE `id` = 2;

-- 回滚说明：
-- UPDATE `system_tenant` SET `name` = '芋道源码' WHERE `id` = 1;
-- DELETE FROM `system_tenant` WHERE `id` = 2;

-- 12. 租户2 初始化（与租户1 一致的账号、角色、部门岗位与权限）
-- 湛江都赢：租户2 初始化（幂等）
-- 组织、岗位、角色、权限与账号与租户1「湛江都赢」完全一致，
-- 仅主键 ID 与 tenant_id 不同；用户名、密码、角色名/编码均保持一致。
-- ID 映射：部门 3101~3104 -> 5101~5104；岗位 4101~4104 -> 6101~6104；
--          角色 1->7100、3101~3104 -> 7101~7104；用户 1->8100、3201~3204 -> 8101~8104

-- 0. 先清租户2 的关联，保证重跑时权限与租户1 严格同步
DELETE FROM `system_role_menu` WHERE `tenant_id` = 2;
DELETE FROM `system_user_role` WHERE `tenant_id` = 2;

-- 1. 部门（湛江都赢 -> 管理层 / 生产部 / 仓库部）
INSERT IGNORE INTO `system_dept`
(`id`, `name`, `parent_id`, `sort`, `status`, `creator`, `create_time`, `updater`, `update_time`, `deleted`, `tenant_id`)
SELECT
    CASE `id` WHEN 3101 THEN 5101 WHEN 3102 THEN 5102 WHEN 3103 THEN 5103 WHEN 3104 THEN 5104 END,
    `name`,
    CASE `parent_id` WHEN 3101 THEN 5101 ELSE `parent_id` END,
    `sort`, `status`, `creator`, `create_time`, `updater`, `update_time`, `deleted`, 2
FROM `system_dept`
WHERE `tenant_id` = 1 AND `deleted` = b'0' AND `id` BETWEEN 3101 AND 3104;

-- 2. 岗位（老板 / 管理员 / 仓管 / 生产）
INSERT IGNORE INTO `system_post`
(`id`, `name`, `code`, `status`, `sort`, `creator`, `create_time`, `updater`, `update_time`, `deleted`, `tenant_id`)
SELECT
    `id` + 2000, `name`, `code`, `status`, `sort`, `creator`, `create_time`, `updater`, `update_time`, `deleted`, 2
FROM `system_post`
WHERE `tenant_id` = 1 AND `deleted` = b'0' AND `id` BETWEEN 4101 AND 4104;

-- 3. 角色（超级管理员 / 老板 / 管理员 / 仓管 / 生产，含权限）
INSERT IGNORE INTO `system_role`
(`id`, `name`, `code`, `status`, `type`, `data_scope`, `remark`, `creator`, `create_time`, `updater`, `update_time`, `deleted`, `tenant_id`)
SELECT
    CASE `id` WHEN 1 THEN 7100 ELSE `id` + 4000 END,
    `name`, `code`, `status`, `type`, `data_scope`, `remark`,
    `creator`, `create_time`, `updater`, `update_time`, `deleted`, 2
FROM `system_role`
WHERE `tenant_id` = 1 AND `deleted` = b'0' AND `id` IN (1, 3101, 3102, 3103, 3104);

-- 4. 账号（admin / fruitboss / fruitadmin / fruitwarehouse / fruitproduction，密码一致；邮箱手机置空避免唯一索引冲突）
INSERT IGNORE INTO `system_users`
(`id`, `username`, `password`, `nickname`, `status`, `dept_id`, `post_ids`, `email`, `mobile`, `sex`,
 `creator`, `create_time`, `updater`, `update_time`, `deleted`, `tenant_id`)
SELECT
    CASE `id` WHEN 1 THEN 8100 ELSE `id` + 4900 END,
    `username`, `password`, `nickname`, `status`,
    CASE `dept_id` WHEN 3102 THEN 5102 WHEN 3103 THEN 5103 WHEN 3104 THEN 5104 ELSE `dept_id` END,
    REPLACE(REPLACE(REPLACE(REPLACE(`post_ids`, '4101', '6101'), '4102', '6102'), '4103', '6103'), '4104', '6104'),
    NULL, NULL, `sex`,
    `creator`, `create_time`, `updater`, `update_time`, `deleted`, 2
FROM `system_users`
WHERE `tenant_id` = 1 AND `deleted` = b'0' AND `id` IN (1, 3201, 3202, 3203, 3204);

-- 5. 用户-角色关联
INSERT IGNORE INTO `system_user_role`
(`user_id`, `role_id`, `creator`, `create_time`, `updater`, `update_time`, `deleted`, `tenant_id`)
SELECT
    CASE ur.`user_id` WHEN 1 THEN 8100 ELSE ur.`user_id` + 4900 END,
    CASE ur.`role_id` WHEN 1 THEN 7100 ELSE ur.`role_id` + 4000 END,
    ur.`creator`, ur.`create_time`, ur.`updater`, ur.`update_time`, ur.`deleted`, 2
FROM `system_user_role` ur
WHERE ur.`tenant_id` = 1 AND ur.`deleted` = b'0'
  AND ur.`user_id` IN (1, 3201, 3202, 3203, 3204)
  AND ur.`role_id` IN (1, 3101, 3102, 3103, 3104);

-- 6. 角色-菜单权限（仅同步未删除菜单）
INSERT IGNORE INTO `system_role_menu`
(`role_id`, `menu_id`, `creator`, `create_time`, `updater`, `update_time`, `deleted`, `tenant_id`)
SELECT
    CASE rm.`role_id` WHEN 1 THEN 7100 ELSE rm.`role_id` + 4000 END,
    rm.`menu_id`,
    rm.`creator`, rm.`create_time`, rm.`updater`, rm.`update_time`, rm.`deleted`, 2
FROM `system_role_menu` rm
JOIN `system_menu` m ON m.`id` = rm.`menu_id` AND m.`deleted` = b'0'
WHERE rm.`tenant_id` = 1 AND rm.`deleted` = b'0'
  AND rm.`role_id` IN (1, 3101, 3102, 3103, 3104);

-- 回滚说明：
-- DELETE FROM `system_role_menu` WHERE `tenant_id` = 2;
-- DELETE FROM `system_user_role` WHERE `tenant_id` = 2;
-- DELETE FROM `system_users` WHERE `tenant_id` = 2;
-- DELETE FROM `system_role` WHERE `tenant_id` = 2;
-- DELETE FROM `system_post` WHERE `tenant_id` = 2;
-- DELETE FROM `system_dept` WHERE `tenant_id` = 2;

-- 13. 新增销售部、销售角色与账号
-- 湛江都赢：新增销售部、销售角色与销售账号（幂等，两租户同步）
-- 销售角色：销售订单/发货/收款/索赔/折让/退货/客户/报价与对账/标签打印
-- 金额权限仅限：发货单金额、应收金额；不含成本/工资/验收/计件金额

-- 1. 部门：销售部（T1 3105 / T2 5105）
INSERT IGNORE INTO `system_dept`
(`id`, `name`, `parent_id`, `sort`, `status`, `creator`, `create_time`, `updater`, `update_time`, `deleted`, `tenant_id`)
SELECT 3105, '销售部', 3101, 4, 0, '1', NOW(), '1', NOW(), b'0', 1 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM `system_dept` WHERE `id` = 3105);
INSERT IGNORE INTO `system_dept`
(`id`, `name`, `parent_id`, `sort`, `status`, `creator`, `create_time`, `updater`, `update_time`, `deleted`, `tenant_id`)
SELECT 5105, '销售部', 5101, 4, 0, '1', NOW(), '1', NOW(), b'0', 2 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM `system_dept` WHERE `id` = 5105);

-- 2. 岗位：销售（T1 4105 / T2 6105）
INSERT IGNORE INTO `system_post`
(`id`, `name`, `code`, `status`, `sort`, `creator`, `create_time`, `updater`, `update_time`, `deleted`, `tenant_id`)
VALUES (4105, '销售', 'fruit_sales', 0, 5, '1', NOW(), '1', NOW(), b'0', 1),
       (6105, '销售', 'fruit_sales', 0, 5, '1', NOW(), '1', NOW(), b'0', 2);

-- 3. 角色：销售（T1 3105 / T2 7105）
INSERT IGNORE INTO `system_role`
(`id`, `name`, `code`, `status`, `type`, `data_scope`, `remark`, `creator`, `create_time`, `updater`, `update_time`, `deleted`, `tenant_id`)
VALUES (3105, '销售', 'fruit_sales', 0, 2, 1, '销售订单/发货/收款/对账/报价，仅销售与应收金额', '1', NOW(), '1', NOW(), b'0', 1),
       (7105, '销售', 'fruit_sales', 0, 2, 1, '销售订单/发货/收款/对账/报价，仅销售与应收金额', '1', NOW(), '1', NOW(), b'0', 2);

-- 4. 演示账号：fruitsales（密码 Dy000000，两租户同名）
INSERT IGNORE INTO `system_users`
(`id`, `username`, `password`, `nickname`, `status`, `dept_id`, `post_ids`, `email`, `mobile`, `sex`,
 `creator`, `create_time`, `updater`, `update_time`, `deleted`, `tenant_id`)
VALUES (3205, 'fruitsales', '$2a$04$/.uZgY4g.n6R.lTCxYuQreDLPkoFI.h9LRGk962HK/0/hZjFgPPx2',
        '销售', 0, 3105, '[4105]', NULL, NULL, 0, '1', NOW(), '1', NOW(), b'0', 1),
       (8105, 'fruitsales', '$2a$04$/.uZgY4g.n6R.lTCxYuQreDLPkoFI.h9LRGk962HK/0/hZjFgPPx2',
        '销售', 0, 5105, '[6105]', NULL, NULL, 0, '1', NOW(), '1', NOW(), b'0', 2);

-- 5. 用户-角色关联
INSERT IGNORE INTO `system_user_role`
(`user_id`, `role_id`, `creator`, `create_time`, `updater`, `update_time`, `deleted`, `tenant_id`)
VALUES (3205, 3105, '1', NOW(), '1', NOW(), b'0', 1),
       (8105, 7105, '1', NOW(), '1', NOW(), b'0', 2);

-- 6. 销售角色授权（先清后插，保证幂等）
DELETE FROM `system_role_menu` WHERE `role_id` IN (3105, 7105);

-- 6.1 菜单：分组目录 + 销售相关页面
INSERT IGNORE INTO `system_role_menu`
(`role_id`, `menu_id`, `creator`, `create_time`, `updater`, `update_time`, `deleted`, `tenant_id`)
SELECT 3105, m.`id`, '1', NOW(), '1', NOW(), b'0', 1
FROM `system_menu` m
WHERE m.`deleted` = b'0' AND m.`type` IN (1, 2)
  AND (
    m.`id` IN (25538, 25800, 25801, 25802, 25803, 25804, 25805, 25806)
    OR m.`id` IN (25539, 25551, 25563, 25575, 25587, 25593, 25605,
                  25682, 25689, 25696, 25704, 25712, 25719,
                  25761, 25781, 25782, 25783)
  );

-- 6.2 权限点：销售业务链 + 客户/产品/仓库/编码/打印/看板/导出 + 发货与应收金额
INSERT IGNORE INTO `system_role_menu`
(`role_id`, `menu_id`, `creator`, `create_time`, `updater`, `update_time`, `deleted`, `tenant_id`)
SELECT 3105, m.`id`, '1', NOW(), '1', NOW(), b'0', 1
FROM `system_role_menu` rm
JOIN `system_menu` m ON m.`id` = rm.`menu_id` AND m.`deleted` = b'0'
WHERE rm.`role_id` = 3102 AND rm.`deleted` = b'0' AND m.`type` = 3
  AND (
    m.`permission` LIKE 'fruit:customer:%'
    OR m.`permission` LIKE 'fruit:sales-order:%'
    OR m.`permission` LIKE 'fruit:sales-delivery:%'
    OR m.`permission` LIKE 'fruit:customer-receipt:%'
    OR m.`permission` LIKE 'fruit:claim:%'
    OR m.`permission` LIKE 'fruit:sales-discount:%'
    OR m.`permission` LIKE 'fruit:sales-return:%'
    OR m.`permission` LIKE 'fruit:accounts-receivable:%'
    OR m.`permission` LIKE 'fruit:dashboard:%'
    OR m.`permission` LIKE 'fruit:word-report:%'
    OR m.`permission` LIKE 'fruit:label-print:%'
    OR m.`permission` LIKE 'fruit:label-template:%'
    OR m.`permission` LIKE 'fruit:print-record:%'
    OR m.`permission` LIKE 'fruit:excel:%'
    OR m.`permission` LIKE 'fruit:product:%'
    OR m.`permission` LIKE 'fruit:product-attribute:%'
    OR m.`permission` LIKE 'fruit:fruit-type:%'
    OR m.`permission` LIKE 'fruit:warehouse:%'
    OR m.`permission` LIKE 'fruit:settlement-account:%'
    OR m.`permission` LIKE 'fruit:code-rule:%'
  );

-- 6.3 同步销售角色授权到租户2（3105 -> 7105）
INSERT IGNORE INTO `system_role_menu`
(`role_id`, `menu_id`, `creator`, `create_time`, `updater`, `update_time`, `deleted`, `tenant_id`)
SELECT 7105, rm.`menu_id`, rm.`creator`, rm.`create_time`, rm.`updater`, rm.`update_time`, rm.`deleted`, 2
FROM `system_role_menu` rm
WHERE rm.`role_id` = 3105 AND rm.`deleted` = b'0';

-- 回滚说明：
-- DELETE FROM `system_role_menu` WHERE `role_id` IN (3105, 7105);
-- DELETE FROM `system_user_role` WHERE `user_id` IN (3205, 8105);
-- DELETE FROM `system_users` WHERE `id` IN (3205, 8105);
-- DELETE FROM `system_role` WHERE `id` IN (3105, 7105);
-- DELETE FROM `system_post` WHERE `id` IN (4105, 6105);
-- DELETE FROM `system_dept` WHERE `id` IN (3105, 5105);

-- 修复应收金额查询按钮的孤儿父菜单（25726 已不存在，挂回收款核销 25696 下）
UPDATE `system_menu` SET `parent_id` = 25696 WHERE `id` = 25728 AND `parent_id` = 25726;

-- 14. 菜单层级扁平化（去掉水果加工一级目录）
-- 湛江都赢：菜单层级扁平化（幂等）
-- 去掉「水果加工」一级目录(25538)，把 7 个业务分组提升为与
-- 「系统管理」「基础设施」同级的一级菜单；子菜单 path 已是绝对路径，URL 不变。

-- 1. 七个分组提升为一级目录，path 统一为绝对路径，排序置前
UPDATE `system_menu`
SET `parent_id` = 0,
    `path` = CASE WHEN `path` LIKE '/%' THEN `path` ELSE CONCAT('/', `path`) END,
    `sort` = `id` - 25799
WHERE `id` BETWEEN 25800 AND 25806 AND `deleted` = b'0';

-- 2. 逻辑删除「水果加工」一级目录并清理角色关联
UPDATE `system_menu` SET `deleted` = b'1' WHERE `id` = 25538;
DELETE FROM `system_role_menu` WHERE `menu_id` = 25538;

-- 回滚说明：
-- UPDATE `system_menu` SET `parent_id` = 25538, `sort` = `id` - 25799,
--   `path` = SUBSTRING(`path`, 2) WHERE `id` BETWEEN 25800 AND 25806;
-- UPDATE `system_menu` SET `deleted` = b'0' WHERE `id` = 25538;

-- 3. 清理业务角色下没有实际菜单的空分组授权
DELETE rm FROM `system_role_menu` rm
JOIN (
  SELECT r.`role_id`, r.`menu_id`
  FROM `system_role_menu` r
  WHERE r.`role_id` IN (3101, 3102, 3103, 3104, 3105, 7101, 7102, 7103, 7104, 7105)
    AND r.`menu_id` BETWEEN 25800 AND 25806
    AND NOT EXISTS (
      SELECT 1 FROM (SELECT `role_id`, `menu_id` FROM `system_role_menu` WHERE `deleted` = b'0') x
      JOIN `system_menu` m ON m.`id` = x.`menu_id` AND m.`deleted` = b'0' AND m.`type` = 2
      WHERE x.`role_id` = r.`role_id` AND m.`parent_id` = r.`menu_id`
    )
) d ON d.`role_id` = rm.`role_id` AND d.`menu_id` = rm.`menu_id`;
