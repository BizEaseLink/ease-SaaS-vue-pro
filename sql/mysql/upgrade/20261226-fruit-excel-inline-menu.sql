-- =============================================================
-- 阶段8 调整：Excel 导入导出下沉到各业务表格页，移除统一出口菜单
-- 日期：2026-12-26  执行人：team-lead
-- 依据：用户反馈「导入导出在各个table内才是，不是一个出口」
-- 要点：
-- 1. 逻辑删除统一出口菜单 path=excel-import（component=fruit/excel/index）
-- 2. 保留 3 个按钮权限点（fruit:excel:template/import/export），
--    上挂到「水果加工」父菜单(25538)，供各业务表格页 v-hasPermi 使用
-- 3. 服务端统一端点 /fruit/excel/template|import|export 不变（KP-7 权限点不变）
-- =============================================================

UPDATE `system_menu`
SET `deleted` = b'1', `updater` = 'team-lead'
WHERE `path` = 'excel-import' AND `type` = 2 AND `deleted` = b'0';

UPDATE `system_menu`
SET `parent_id` = 25538, `updater` = 'team-lead'
WHERE `permission` IN ('fruit:excel:template', 'fruit:excel:import', 'fruit:excel:export')
  AND `deleted` = b'0';

-- ------------------------------------------------------------
-- 回滚段（恢复统一 Excel 入口，按钮权限重新挂回其下）
-- ------------------------------------------------------------
-- UPDATE `system_menu` SET `deleted` = b'0', `updater` = 'team-lead'
-- WHERE `path` = 'excel-import' AND `type` = 2;
-- UPDATE `system_menu` SET `parent_id` = (SELECT id FROM (SELECT id FROM `system_menu` WHERE `path` = 'excel-import' AND `type` = 2 LIMIT 1) t), `updater` = 'team-lead'
-- WHERE `permission` IN ('fruit:excel:template', 'fruit:excel:import', 'fruit:excel:export');
