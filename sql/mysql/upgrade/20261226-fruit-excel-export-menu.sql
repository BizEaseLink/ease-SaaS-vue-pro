-- =============================================================
-- BE-8.6 阶段8 Excel 导出：导出按钮权限点
-- 日期：2026-12-26
-- 依据：ExcelController GET /fruit/excel/export → fruit:excel:export
-- 要点：挂载于 Excel 导入菜单（path=excel-import）下，NOT EXISTS 可重放，含回滚段
-- =============================================================

UPDATE `system_menu` SET `name` = 'Excel导入导出' WHERE `path` = 'excel-import' AND `type` = 2 AND `deleted` = 0;

SET @excelParentId := (SELECT id FROM `system_menu` WHERE `path` = 'excel-import' AND `type` = 2 AND `deleted` = 0 LIMIT 1);
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `updater`)
SELECT '导出数据', 'fruit:excel:export', 3, 3, @excelParentId, '', '', '', 0, b'1', b'1', b'1', 'team-lead', 'team-lead'
WHERE @excelParentId IS NOT NULL
  AND NOT EXISTS (SELECT 1 FROM `system_menu` WHERE `permission` = 'fruit:excel:export' AND `deleted` = 0);

-- ------------------------------------------------------------
-- 回滚段
-- ------------------------------------------------------------
-- DELETE FROM `system_menu` WHERE `permission` = 'fruit:excel:export';
-- UPDATE `system_menu` SET `name` = 'Excel导入' WHERE `path` = 'excel-import' AND `type` = 2 AND `deleted` = 0;
