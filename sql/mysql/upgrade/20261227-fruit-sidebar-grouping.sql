-- ============================================================
-- 水果加工侧边栏分级：34 个平铺二级菜单归入 7 个业务分组目录
-- 保持浏览器访问路径不变：子菜单 path 改为绝对路径 /fruit/<原path>
-- 幂等：固定目录 ID 25800~25806，重复执行安全
-- ============================================================

-- 1. 新增 7 个分组目录（type=1，parent_id=25538，复用已注册 MDI 图标）
INSERT INTO `system_menu` (`id`, `name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES
(25800, '基础资料', '', 1, 1, 25538, 'fruit-basic', 'mdi:package-variant-closed', NULL, NULL, 0, 1, 1, NOW(), 1, NOW(), b'0'),
(25801, '原料与生产', '', 1, 2, 25538, 'fruit-production', 'mdi:layers-triple-outline', NULL, NULL, 0, 1, 1, NOW(), 1, NOW(), b'0'),
(25802, '工资管理', '', 1, 3, 25538, 'fruit-payroll', 'mdi:account-cash-outline', NULL, NULL, 0, 1, 1, NOW(), 1, NOW(), b'0'),
(25803, '成品与库存', '', 1, 4, 25538, 'fruit-stock', 'mdi:warehouse', NULL, NULL, 0, 1, 1, NOW(), 1, NOW(), b'0'),
(25804, '销售与财务', '', 1, 5, 25538, 'fruit-sales', 'mdi:cart-outline', NULL, NULL, 0, 1, 1, NOW(), 1, NOW(), b'0'),
(25805, '成本与经营', '', 1, 6, 25538, 'fruit-analysis', 'mdi:chart-line-variant', NULL, NULL, 0, 1, 1, NOW(), 1, NOW(), b'0'),
(25806, '打印与单据', '', 1, 7, 25538, 'fruit-documents', 'mdi:printer-outline', NULL, NULL, 0, 1, 1, NOW(), 1, NOW(), b'0')
ON DUPLICATE KEY UPDATE `name` = VALUES(`name`), `parent_id` = VALUES(`parent_id`), `path` = VALUES(`path`), `icon` = VALUES(`icon`), `sort` = VALUES(`sort`), `deleted` = b'0', `update_time` = NOW();

-- 2. 给已拥有「水果加工」菜单的角色补授分组目录，否则分组不显示
INSERT IGNORE INTO `system_role_menu` (`role_id`, `menu_id`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
SELECT DISTINCT rm.`role_id`, g.`id`, 1, NOW(), 1, NOW(), b'0'
FROM `system_role_menu` rm
JOIN `system_menu` g ON g.`id` BETWEEN 25800 AND 25806 AND g.`deleted` = b'0'
WHERE rm.`deleted` = b'0'
  AND rm.`menu_id` IN (25538, 25539, 25545, 25551, 25557, 25563, 25569, 25575, 25581, 25587, 25593, 25599, 25605,
                       25612, 25617, 25621, 25628, 25644, 25651, 25654, 25661, 25668, 25675, 25682, 25689,
                       25696, 25704, 25712, 25719, 25756, 25759, 25761, 25781, 25782, 25783);

-- 3. 子菜单归入分组并改为绝对路径（URL 保持 /fruit/<原path>）
-- 基础资料
UPDATE `system_menu` SET `parent_id` = 25800, `path` = '/fruit/fruit-type', `sort` = 1 WHERE `id` = 25539;
UPDATE `system_menu` SET `parent_id` = 25800, `path` = '/fruit/supplier', `sort` = 2 WHERE `id` = 25545;
UPDATE `system_menu` SET `parent_id` = 25800, `path` = '/fruit/customer', `sort` = 3 WHERE `id` = 25551;
UPDATE `system_menu` SET `parent_id` = 25800, `path` = '/fruit/employee', `sort` = 4 WHERE `id` = 25557;
UPDATE `system_menu` SET `parent_id` = 25800, `path` = '/fruit/warehouse', `sort` = 5 WHERE `id` = 25563;
UPDATE `system_menu` SET `parent_id` = 25800, `path` = '/fruit/warehouse-location', `sort` = 6 WHERE `id` = 25569;
UPDATE `system_menu` SET `parent_id` = 25800, `path` = '/fruit/product', `sort` = 7 WHERE `id` = 25575;
UPDATE `system_menu` SET `parent_id` = 25800, `path` = '/fruit/process-type', `sort` = 8 WHERE `id` = 25581;
UPDATE `system_menu` SET `parent_id` = 25800, `path` = '/fruit/product-attribute', `sort` = 9 WHERE `id` = 25587;
UPDATE `system_menu` SET `parent_id` = 25800, `path` = '/fruit/settlement-account', `sort` = 10 WHERE `id` = 25593;
UPDATE `system_menu` SET `parent_id` = 25800, `path` = '/fruit/piecework-price', `sort` = 11 WHERE `id` = 25599;
UPDATE `system_menu` SET `parent_id` = 25800, `path` = '/fruit/code-rule', `sort` = 12 WHERE `id` = 25605;
-- 原料与生产
UPDATE `system_menu` SET `parent_id` = 25801, `path` = '/fruit/inventory', `sort` = 1 WHERE `id` = 25617;
UPDATE `system_menu` SET `parent_id` = 25801, `path` = '/fruit/production-batch', `sort` = 2 WHERE `id` = 25612;
UPDATE `system_menu` SET `parent_id` = 25801, `path` = '/fruit/raw-receipt', `sort` = 3 WHERE `id` = 25621;
UPDATE `system_menu` SET `parent_id` = 25801, `path` = '/fruit/production-record', `sort` = 4 WHERE `id` = 25628;
-- 工资管理
UPDATE `system_menu` SET `parent_id` = 25802, `path` = '/fruit/payroll', `sort` = 1 WHERE `id` = 25644;
UPDATE `system_menu` SET `parent_id` = 25802, `path` = '/fruit/payroll-adjustment', `sort` = 2 WHERE `id` = 25651;
-- 成品与库存
UPDATE `system_menu` SET `parent_id` = 25803, `path` = '/fruit/product-inbound', `sort` = 1 WHERE `id` = 25654;
UPDATE `system_menu` SET `parent_id` = 25803, `path` = '/fruit/product-outbound', `sort` = 2 WHERE `id` = 25661;
UPDATE `system_menu` SET `parent_id` = 25803, `path` = '/fruit/inventory-transfer', `sort` = 3 WHERE `id` = 25668;
UPDATE `system_menu` SET `parent_id` = 25803, `path` = '/fruit/inventory-check', `sort` = 4 WHERE `id` = 25675;
-- 销售与财务
UPDATE `system_menu` SET `parent_id` = 25804, `path` = '/fruit/sales-order', `sort` = 1 WHERE `id` = 25682;
UPDATE `system_menu` SET `parent_id` = 25804, `path` = '/fruit/sales-delivery', `sort` = 2 WHERE `id` = 25689;
UPDATE `system_menu` SET `parent_id` = 25804, `path` = '/fruit/customer-receipt', `sort` = 3 WHERE `id` = 25696;
UPDATE `system_menu` SET `parent_id` = 25804, `path` = '/fruit/claim', `sort` = 4 WHERE `id` = 25704;
UPDATE `system_menu` SET `parent_id` = 25804, `path` = '/fruit/sales-discount', `sort` = 5 WHERE `id` = 25712;
UPDATE `system_menu` SET `parent_id` = 25804, `path` = '/fruit/sales-return', `sort` = 6 WHERE `id` = 25719;
-- 成本与经营
UPDATE `system_menu` SET `parent_id` = 25805, `path` = '/fruit/batch-cost', `sort` = 1 WHERE `id` = 25756;
UPDATE `system_menu` SET `parent_id` = 25805, `path` = '/fruit/sales-cost', `sort` = 2 WHERE `id` = 25759;
UPDATE `system_menu` SET `parent_id` = 25805, `path` = '/fruit/dashboard', `sort` = 3 WHERE `id` = 25761;
-- 打印与单据
UPDATE `system_menu` SET `parent_id` = 25806, `path` = '/fruit/label-templates', `sort` = 1 WHERE `id` = 25781;
UPDATE `system_menu` SET `parent_id` = 25806, `path` = '/fruit/label-print', `sort` = 2 WHERE `id` = 25782;
UPDATE `system_menu` SET `parent_id` = 25806, `path` = '/fruit/word-report', `sort` = 3 WHERE `id` = 25783;

-- ------------------------------------------------------------
-- 回滚参考（如需恢复平铺）：
-- DELETE FROM system_role_menu WHERE menu_id BETWEEN 25800 AND 25806;
-- DELETE FROM system_menu WHERE id BETWEEN 25800 AND 25806;
-- 将 34 条子菜单 parent_id 恢复为 25538、path 去掉前导 '/fruit'，sort 恢复原值（见 Git 历史）。
-- ------------------------------------------------------------
