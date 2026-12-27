-- ============================================================
-- 阶段 8 业务角色与权限点补齐（Gate-8 A 项）
-- 1) 普通角色(role_id=2)补授阶段 8 全部权限点及标签/打印菜单
-- 2) 按 V1.1.6 角色矩阵新建 3 个水果加工业务角色：会计 / 生产管理员 / 仓库管理员
--    生产管理员、仓库管理员不授予任何 *-query-amount 金额权限（INV-17）
-- 幂等：全部 INSERT IGNORE / NOT EXISTS
-- ============================================================

-- 1. 普通角色补授阶段 8 权限点（含计件明细查询，闭环 reviewer MEDIUM-1）
INSERT IGNORE INTO `system_role_menu` (`role_id`, `menu_id`, `creator`, `create_time`, `updater`, `update_time`, `deleted`, `tenant_id`)
SELECT 2, m.`id`, 1, NOW(), 1, NOW(), b'0', 1
FROM `system_menu` m
WHERE m.`deleted` = b'0'
  AND m.`type` = 3
  AND (m.`permission` LIKE 'fruit:label%'
       OR m.`permission` LIKE 'fruit:print%'
       OR m.`permission` LIKE 'fruit:word-report%'
       OR m.`permission` LIKE 'fruit:excel%'
       OR m.`permission` LIKE 'fruit:backup%'
       OR m.`permission` = 'fruit:production-labor-detail:query');

-- 普通角色补授标签模板/标签打印/Word 单据报告菜单
INSERT IGNORE INTO `system_role_menu` (`role_id`, `menu_id`, `creator`, `create_time`, `updater`, `update_time`, `deleted`, `tenant_id`)
SELECT 2, m.`id`, 1, NOW(), 1, NOW(), b'0', 1
FROM `system_menu` m
WHERE m.`deleted` = b'0' AND m.`id` IN (25781, 25782, 25783);

-- 2. 创建 3 个水果加工业务角色（固定 ID 3001~3003，tenant_id=1）
INSERT IGNORE INTO `system_role` (`id`, `name`, `code`, `sort`, `data_scope`, `data_scope_dept_ids`, `status`, `type`, `remark`, `creator`, `create_time`, `updater`, `update_time`, `deleted`, `tenant_id`)
VALUES
(3001, '水果加工-会计', 'fruit_accountant', 20, 1, '', 0, 2, '可查看全部经营与金额数据（含金额权限）', 1, NOW(), 1, NOW(), b'0', 1),
(3002, '水果加工-生产管理员', 'fruit_prod_admin', 21, 1, '', 0, 2, '生产/计件/库存录入，不显示采购/销售/工资金额', 1, NOW(), 1, NOW(), b'0', 1),
(3003, '水果加工-仓库管理员', 'fruit_warehouse_admin', 22, 1, '', 0, 2, '验收/出入库/库存/标签打印，不显示采购/销售金额', 1, NOW(), 1, NOW(), b'0', 1);

-- 3. 会计：全部水果加工菜单 + 全部 fruit 权限点（含金额）
INSERT IGNORE INTO `system_role_menu` (`role_id`, `menu_id`, `creator`, `create_time`, `updater`, `update_time`, `deleted`, `tenant_id`)
SELECT 3001, m.`id`, 1, NOW(), 1, NOW(), b'0', 1
FROM `system_menu` m
WHERE m.`deleted` = b'0'
  AND (m.`id` = 25538 OR m.`parent_id` = 25538 OR m.`parent_id` BETWEEN 25800 AND 25806
       OR (m.`type` = 3 AND m.`permission` LIKE 'fruit:%'));

-- 4. 生产管理员：基础资料/原料生产/工资/成品库存/打印单据 + 全部非金额 fruit 权限点
INSERT IGNORE INTO `system_role_menu` (`role_id`, `menu_id`, `creator`, `create_time`, `updater`, `update_time`, `deleted`, `tenant_id`)
SELECT 3002, m.`id`, 1, NOW(), 1, NOW(), b'0', 1
FROM `system_menu` m
WHERE m.`deleted` = b'0'
  AND (m.`id` = 25538 OR m.`parent_id` BETWEEN 25800 AND 25806
       OR (m.`type` = 3 AND m.`permission` LIKE 'fruit:%' AND m.`permission` NOT LIKE '%query-amount%'));

-- 5. 仓库管理员：基础资料/原料生产/成品库存/打印单据 + 全部非金额 fruit 权限点
INSERT IGNORE INTO `system_role_menu` (`role_id`, `menu_id`, `creator`, `create_time`, `updater`, `update_time`, `deleted`, `tenant_id`)
SELECT 3003, m.`id`, 1, NOW(), 1, NOW(), b'0', 1
FROM `system_menu` m
WHERE m.`deleted` = b'0'
  AND (m.`id` = 25538 OR m.`parent_id` IN (25800, 25801, 25803, 25806)
       OR (m.`type` = 3 AND m.`permission` LIKE 'fruit:%' AND m.`permission` NOT LIKE '%query-amount%'));

-- 5.1 补齐父目录链路（框架 filterDisableMenus 会因祖先缺失而隐藏整棵子树）
INSERT IGNORE INTO `system_role_menu` (`role_id`, `menu_id`, `creator`, `create_time`, `updater`, `update_time`, `deleted`, `tenant_id`)
SELECT r.`id`, m.`id`, 1, NOW(), 1, NOW(), b'0', 1
FROM `system_role` r
CROSS JOIN `system_menu` m
WHERE r.`id` IN (2, 3001, 3002, 3003)
  AND m.`deleted` = b'0'
  AND (m.`id` = 25538 OR m.`id` BETWEEN 25800 AND 25806);

-- 6. 兼容已执行过旧版本的库：把新授记录的 tenant_id 修正为 1（否则按租户过滤时权限不可见）
UPDATE `system_role_menu` rm
JOIN `system_menu` m ON m.`id` = rm.`menu_id`
SET rm.`tenant_id` = 1
WHERE rm.`deleted` = b'0'
  AND rm.`tenant_id` = 0
  AND rm.`role_id` IN (2, 3001, 3002, 3003)
  AND (m.`id` = 25538 OR m.`parent_id` = 25538 OR m.`parent_id` BETWEEN 25800 AND 25806
       OR (m.`type` = 3 AND m.`permission` LIKE 'fruit:%'));

-- 7. INV-17 断言：生产管理员/仓库管理员无任何金额权限点
-- SELECT COUNT(*) FROM system_role_menu rm JOIN system_menu m ON m.id=rm.menu_id
-- WHERE rm.role_id IN (3002,3003) AND rm.deleted=0 AND m.permission LIKE 'fruit:%query-amount%'; -- 期望 0
