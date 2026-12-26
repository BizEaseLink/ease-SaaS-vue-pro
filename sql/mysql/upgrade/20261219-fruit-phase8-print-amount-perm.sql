-- =============================================================
-- BE-8.1 阶段8 单据打印数据支撑：打印金额查询权限点（INV-17）
-- 日期：2026-12-19  执行人：backend-dev
-- 依据：RawMaterialReceiptController / ProductionLaborDetailController
--       / SalesDeliveryController 的 get 端点 INV-17 金额剥离（无 query-amount 权限时金额置空）
-- 要点：
-- 1. 为 3 张带金额单据补 query-amount 权限点（验收单/计件明细/发货单），
--    与已有 fruit:payroll:query-amount / fruit:accounts-receivable:query-amount 模式一致
-- 2. 权限点挂载于各自单据主菜单下，type=3（按钮级），不建可见入口
-- 3. 父菜单按 path 定位，NOT EXISTS 保证可重放
-- 4. 权限标识与 Controller PERM_QUERY_AMOUNT 及前端打印中心契约逐字对齐（KP-7）
-- =============================================================

-- ------------------------------------------------------------
-- 原料验收单：补 fruit:raw-receipt:query-amount
-- ------------------------------------------------------------
SET @rawReceiptParentId := (SELECT id FROM system_menu WHERE path = 'raw-receipt' AND type = 2 AND deleted = 0 LIMIT 1);
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `updater`)
SELECT '验收单金额查询', 'fruit:raw-receipt:query-amount', 3, 99, @rawReceiptParentId, '', '', '', 0, b'1', b'1', b'1', 'backend-dev', 'backend-dev'
WHERE @rawReceiptParentId IS NOT NULL
  AND NOT EXISTS (SELECT 1 FROM system_menu WHERE permission = 'fruit:raw-receipt:query-amount' AND deleted = 0);

-- ------------------------------------------------------------
-- 生产计件明细：补 fruit:production-labor-detail:query-amount
-- 注意：阶段3 未创建 production-labor-detail 主菜单（pre-existing gap，
--       全库无 fruit:production-labor-detail:* 任何权限点）。为不扩大 BE-8.1 范围，
--       暂将金额查询按钮挂载于「生产记录」菜单(production-record)下，待 team-lead
--       授权后补建独立计件明细菜单再迁移。
-- ------------------------------------------------------------
SET @laborDetailParentId := (SELECT id FROM system_menu WHERE path = 'production-record' AND type = 2 AND deleted = 0 LIMIT 1);
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `updater`)
SELECT '计件明细金额查询', 'fruit:production-labor-detail:query-amount', 3, 99, @laborDetailParentId, '', '', '', 0, b'1', b'1', b'1', 'backend-dev', 'backend-dev'
WHERE @laborDetailParentId IS NOT NULL
  AND NOT EXISTS (SELECT 1 FROM system_menu WHERE permission = 'fruit:production-labor-detail:query-amount' AND deleted = 0);

-- ------------------------------------------------------------
-- 销售发货单：补 fruit:sales-delivery:query-amount
-- 注意：发货单主菜单 path 为 sales-delivery（Controller RequestMapping 为 /fruit/delivery-order，
--       D33 仅统一端点路径，菜单 path 仍为 sales-delivery），按 path 定位。
-- ------------------------------------------------------------
SET @deliveryParentId := (SELECT id FROM system_menu WHERE path = 'sales-delivery' AND type = 2 AND deleted = 0 LIMIT 1);
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `updater`)
SELECT '发货单金额查询', 'fruit:sales-delivery:query-amount', 3, 99, @deliveryParentId, '', '', '', 0, b'1', b'1', b'1', 'backend-dev', 'backend-dev'
WHERE @deliveryParentId IS NOT NULL
  AND NOT EXISTS (SELECT 1 FROM system_menu WHERE permission = 'fruit:sales-delivery:query-amount' AND deleted = 0);

-- ------------------------------------------------------------
-- 回滚段（仅删除本次新增的 3 个金额权限点，不动主菜单）
-- ------------------------------------------------------------
-- DELETE FROM `system_menu`
-- WHERE `permission` IN ('fruit:raw-receipt:query-amount',
--                        'fruit:production-labor-detail:query-amount',
--                        'fruit:sales-delivery:query-amount');
