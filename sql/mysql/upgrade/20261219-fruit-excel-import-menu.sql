-- =============================================================
-- BE-8.5 阶段8 Excel 导入服务：导入菜单与权限点
-- 日期：2026-12-19  执行人：backend-dev
-- 依据：ExcelController（/fruit/excel）@PreAuthorize 权限点
--       GET /template → fruit:excel:template
--       POST /import   → fruit:excel:import
-- 要点：
-- 1. 新建「Excel导入」父菜单（type=2），挂载于水果加工(25538)下
-- 2. 两个按钮级权限点（type=3）：下载模板 / 导入数据
-- 3. 父菜单按 path 定位，权限点按 permission 定位，NOT EXISTS 保证可重放
-- 4. component 预留 fruit/excel/index，由 FE-8.5 落地页面后对齐（KP-7）
-- =============================================================

-- ------------------------------------------------------------
-- 父菜单：Excel导入
-- ------------------------------------------------------------
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `updater`)
SELECT 'Excel导入', '', 2, 90, 25538, 'excel-import', '', 'fruit/excel/index', 0, b'1', b'1', b'1', 'backend-dev', 'backend-dev'
WHERE NOT EXISTS (SELECT 1 FROM `system_menu` WHERE `path` = 'excel-import' AND `type` = 2 AND `deleted` = 0);

SET @excelParentId := (SELECT id FROM `system_menu` WHERE `path` = 'excel-import' AND `type` = 2 AND `deleted` = 0 LIMIT 1);

-- ------------------------------------------------------------
-- 按钮：下载模板 fruit:excel:template
-- ------------------------------------------------------------
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `updater`)
SELECT '下载模板', 'fruit:excel:template', 3, 1, @excelParentId, '', '', '', 0, b'1', b'1', b'1', 'backend-dev', 'backend-dev'
WHERE @excelParentId IS NOT NULL
  AND NOT EXISTS (SELECT 1 FROM `system_menu` WHERE `permission` = 'fruit:excel:template' AND `deleted` = 0);

-- ------------------------------------------------------------
-- 按钮：导入数据 fruit:excel:import
-- ------------------------------------------------------------
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `updater`)
SELECT '导入数据', 'fruit:excel:import', 3, 2, @excelParentId, '', '', '', 0, b'1', b'1', b'1', 'backend-dev', 'backend-dev'
WHERE @excelParentId IS NOT NULL
  AND NOT EXISTS (SELECT 1 FROM `system_menu` WHERE `permission` = 'fruit:excel:import' AND `deleted` = 0);

-- ------------------------------------------------------------
-- 回滚段（删除本次新增的 Excel 导入菜单与权限点）
-- ------------------------------------------------------------
-- DELETE FROM `system_menu`
-- WHERE `path` = 'excel-import'
--    OR `permission` IN ('fruit:excel:template', 'fruit:excel:import');
