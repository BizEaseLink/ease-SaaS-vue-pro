-- =============================================================
-- FE-8.2 / FE-8.3 / FE-8.4 阶段8 前端菜单入口
-- 日期：2026-12-26
-- 依据：session-9-phase8-plan.md §7 权限点（KP-7 逐字对齐）
-- 要点：动态路由 component 与前端页面路径一致；含回滚段
-- =============================================================

-- 标签设计器
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `updater`)
SELECT '标签设计器', 'fruit:label-template:query', 2, 91, 25538, 'label-designer', 'ep:edit-pen', 'fruit/labelDesigner/index', 0, b'1', b'1', b'1', 'team-lead', 'team-lead'
WHERE NOT EXISTS (SELECT 1 FROM `system_menu` WHERE `path` = 'label-designer' AND `type` = 2 AND `deleted` = 0);

-- 标签打印
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `updater`)
SELECT '标签打印', 'fruit:label-print:query', 2, 92, 25538, 'label-print', 'ep:printer', 'fruit/labelPrint/index', 0, b'1', b'1', b'1', 'team-lead', 'team-lead'
WHERE NOT EXISTS (SELECT 1 FROM `system_menu` WHERE `path` = 'label-print' AND `type` = 2 AND `deleted` = 0);

-- Word 检验报告
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `updater`)
SELECT 'Word检验报告', 'fruit:word-report:generate', 2, 93, 25538, 'word-report', 'ep:document', 'fruit/wordReport/index', 0, b'1', b'1', b'1', 'team-lead', 'team-lead'
WHERE NOT EXISTS (SELECT 1 FROM `system_menu` WHERE `path` = 'word-report' AND `type` = 2 AND `deleted` = 0);

-- ------------------------------------------------------------
-- 回滚段（INV-19）
-- ------------------------------------------------------------
-- DELETE FROM `system_menu` WHERE `path` IN ('label-designer', 'label-print', 'word-report') AND `type` = 2;
