-- =============================================================
-- BE-4 阶段4 工资结算闭环：菜单权限
-- 日期：2026-12-15  执行人：backend-dev
-- 依据：FruitPayrollController / FruitPayrollAdjustmentController @PreAuthorize
--       及 ProductionLaborDetailController summary 端点
-- 要点：
-- 1. 工资结算单菜单（payroll）挂载于 /fruit 顶级目录，sort 取 17
-- 2. 工资调整单菜单（payroll-adjustment）sort 取 18
-- 3. production-labor-detail 已有菜单（阶段3），补 summary 权限点
-- 4. 权限标识与 Controller @PreAuthorize 及前端 v-hasPermi 逐字对齐（KP-7）
-- 5. 父菜单按 path 定位，重放安全
-- =============================================================

-- ------------------------------------------------------------
-- 菜单：工资结算单管理
-- ------------------------------------------------------------
SET @topId := (SELECT id FROM system_menu WHERE path = '/fruit' AND type = 1 AND deleted = 0 LIMIT 1);
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `updater`) VALUES ('工资结算单', '', 2, 17, @topId, 'payroll', '', 'fruit/payroll/index', 'Payroll', 0, b'1', b'1', b'1', 'backend-dev', 'backend-dev');
SET @parentId := LAST_INSERT_ID();
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `updater`) VALUES
('结算单查询', 'fruit:payroll:query', 3, 1, @parentId, '', '', '', 0, b'1', b'1', b'1', 'backend-dev', 'backend-dev'),
('结算单金额查询', 'fruit:payroll:query-amount', 3, 2, @parentId, '', '', '', 0, b'1', b'1', b'1', 'backend-dev', 'backend-dev'),
('结算单创建', 'fruit:payroll:create', 3, 3, @parentId, '', '', '', 0, b'1', b'1', b'1', 'backend-dev', 'backend-dev'),
('结算单确认', 'fruit:payroll:confirm', 3, 4, @parentId, '', '', '', 0, b'1', b'1', b'1', 'backend-dev', 'backend-dev'),
('结算单反确认', 'fruit:payroll:cancel', 3, 5, @parentId, '', '', '', 0, b'1', b'1', b'1', 'backend-dev', 'backend-dev');

-- 新建/编辑结算页路由菜单（type=2 可导航菜单，挂 fruit:payroll:create 权限，供前端 /fruit/payroll/create 跳转）
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `updater`)
VALUES ('新建结算', 'fruit:payroll:create', 2, 6, @parentId, 'create', '', 'fruit/payroll/create', 'PayrollCreate', 0, b'1', b'1', b'1', 'backend-dev', 'backend-dev');

-- ------------------------------------------------------------
-- 菜单：工资调整单
-- ------------------------------------------------------------
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `updater`) VALUES ('工资调整单', '', 2, 18, @topId, 'payroll-adjustment', '', 'fruit/payroll-adjustment/index', 'PayrollAdjustment', 0, b'1', b'1', b'1', 'backend-dev', 'backend-dev');
SET @adjParentId := LAST_INSERT_ID();
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `updater`) VALUES
('调整单查询', 'fruit:payroll-adjustment:query', 3, 1, @adjParentId, '', '', '', 0, b'1', b'1', b'1', 'backend-dev', 'backend-dev'),
('调整单创建', 'fruit:payroll-adjustment:create', 3, 2, @adjParentId, '', '', '', 0, b'1', b'1', b'1', 'backend-dev', 'backend-dev');

-- ------------------------------------------------------------
-- 计件明细补 summary 权限点（阶段3已有 page/query，补 summary）
-- 生产记录菜单下补一条"计件明细汇总"权限（与 page 同级，复用 fruit:production-labor-detail:query）
-- 阶段3已建 production-labor-detail 菜单及 query 权限，summary 复用同一权限点，无需新增菜单行
-- 若需独立权限点，在此追加：
-- INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `updater`)
-- VALUES ('计件明细汇总', 'fruit:production-labor-detail:summary', 3, 7, @labParentId, '', '', '', 0, b'1', b'1', b'1', 'backend-dev', 'backend-dev');
-- 当前按 plan §5 权限点表，summary 使用 fruit:production-labor-detail:query，无需新增

-- 菜单回滚：
-- DELETE FROM `system_menu` WHERE `permission` LIKE 'fruit:payroll-adjustment:%' OR `permission` LIKE 'fruit:payroll:%';
-- SET @topId := (SELECT id FROM system_menu WHERE path = '/fruit' AND type = 1 AND deleted = 0 LIMIT 1);
-- DELETE FROM `system_menu` WHERE `parent_id` = @topId AND `type` = 2 AND `sort` IN (17, 18) AND `creator` = 'backend-dev';
