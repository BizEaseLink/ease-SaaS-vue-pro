-- =============================================================
-- 阶段8 调整：侧边栏「水果加工」菜单图标统一为 MDI（Material Design Icons）
-- 日期：2026-12-26  执行人：team-lead
-- 依据：用户约定侧边栏如需 icon 统一用 MDI 那一套
-- 要点：
-- 1. 覆盖「水果加工」父菜单(25538)及其下全部 35 个二级菜单
-- 2. 图标名与前端 src/plugins/svgIcon/sidebarIconData.ts 本地注册子集一一对应
-- 3. 可重复执行（幂等 UPDATE），仅改 icon 字段，不动菜单结构与权限点
-- =============================================================

UPDATE `system_menu` SET `icon` = 'mdi:leaf' WHERE `id` = 25538 AND `deleted` = 0;
UPDATE `system_menu` SET `icon` = 'mdi:fruit-cherries' WHERE `id` = 25539 AND `deleted` = 0;
UPDATE `system_menu` SET `icon` = 'mdi:truck-delivery-outline' WHERE `id` = 25545 AND `deleted` = 0;
UPDATE `system_menu` SET `icon` = 'mdi:account-group-outline' WHERE `id` = 25551 AND `deleted` = 0;
UPDATE `system_menu` SET `icon` = 'mdi:account-tie-outline' WHERE `id` = 25557 AND `deleted` = 0;
UPDATE `system_menu` SET `icon` = 'mdi:warehouse' WHERE `id` = 25563 AND `deleted` = 0;
UPDATE `system_menu` SET `icon` = 'mdi:map-marker-radius-outline' WHERE `id` = 25569 AND `deleted` = 0;
UPDATE `system_menu` SET `icon` = 'mdi:package-variant-closed' WHERE `id` = 25575 AND `deleted` = 0;
UPDATE `system_menu` SET `icon` = 'mdi:cog-outline' WHERE `id` = 25581 AND `deleted` = 0;
UPDATE `system_menu` SET `icon` = 'mdi:tag-multiple-outline' WHERE `id` = 25587 AND `deleted` = 0;
UPDATE `system_menu` SET `icon` = 'mdi:bank-outline' WHERE `id` = 25593 AND `deleted` = 0;
UPDATE `system_menu` SET `icon` = 'mdi:currency-cny' WHERE `id` = 25599 AND `deleted` = 0;
UPDATE `system_menu` SET `icon` = 'mdi:identifier' WHERE `id` = 25605 AND `deleted` = 0;
UPDATE `system_menu` SET `icon` = 'mdi:layers-triple-outline' WHERE `id` = 25612 AND `deleted` = 0;
UPDATE `system_menu` SET `icon` = 'mdi:package-variant' WHERE `id` = 25617 AND `deleted` = 0;
UPDATE `system_menu` SET `icon` = 'mdi:clipboard-check-outline' WHERE `id` = 25621 AND `deleted` = 0;
UPDATE `system_menu` SET `icon` = 'mdi:clipboard-list-outline' WHERE `id` = 25628 AND `deleted` = 0;
UPDATE `system_menu` SET `icon` = 'mdi:account-cash-outline' WHERE `id` = 25644 AND `deleted` = 0;
UPDATE `system_menu` SET `icon` = 'mdi:scale-balance' WHERE `id` = 25651 AND `deleted` = 0;
UPDATE `system_menu` SET `icon` = 'mdi:package-down' WHERE `id` = 25654 AND `deleted` = 0;
UPDATE `system_menu` SET `icon` = 'mdi:package-up' WHERE `id` = 25661 AND `deleted` = 0;
UPDATE `system_menu` SET `icon` = 'mdi:swap-horizontal-bold' WHERE `id` = 25668 AND `deleted` = 0;
UPDATE `system_menu` SET `icon` = 'mdi:format-list-checks' WHERE `id` = 25675 AND `deleted` = 0;
UPDATE `system_menu` SET `icon` = 'mdi:cart-outline' WHERE `id` = 25682 AND `deleted` = 0;
UPDATE `system_menu` SET `icon` = 'mdi:truck-outline' WHERE `id` = 25689 AND `deleted` = 0;
UPDATE `system_menu` SET `icon` = 'mdi:credit-card-check-outline' WHERE `id` = 25696 AND `deleted` = 0;
UPDATE `system_menu` SET `icon` = 'mdi:alert-circle-outline' WHERE `id` = 25704 AND `deleted` = 0;
UPDATE `system_menu` SET `icon` = 'mdi:percent-outline' WHERE `id` = 25712 AND `deleted` = 0;
UPDATE `system_menu` SET `icon` = 'mdi:package-variant-remove' WHERE `id` = 25719 AND `deleted` = 0;
UPDATE `system_menu` SET `icon` = 'mdi:calculator-variant-outline' WHERE `id` = 25756 AND `deleted` = 0;
UPDATE `system_menu` SET `icon` = 'mdi:chart-line-variant' WHERE `id` = 25759 AND `deleted` = 0;
UPDATE `system_menu` SET `icon` = 'mdi:view-dashboard-outline' WHERE `id` = 25761 AND `deleted` = 0;
UPDATE `system_menu` SET `icon` = 'mdi:label-variant-outline' WHERE `id` = 25781 AND `deleted` = 0;
UPDATE `system_menu` SET `icon` = 'mdi:printer-outline' WHERE `id` = 25782 AND `deleted` = 0;
UPDATE `system_menu` SET `icon` = 'mdi:file-word-outline' WHERE `id` = 25783 AND `deleted` = 0;
