-- ============================================================
-- 湛江都赢：新增销售部、销售角色与销售账号（幂等，两租户同步）
-- 销售角色：销售订单/发货/收款/索赔/折让/退货/客户/报价与对账/标签打印
-- 金额权限仅限：发货单金额、应收金额；不含成本/工资/验收/计件金额
-- ============================================================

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
