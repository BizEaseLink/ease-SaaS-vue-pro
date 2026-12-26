-- =============================================================
-- BE-8.4 阶段8 Word 检验报告权限点（D42）
-- 日期：2026-12-26
-- 依据：session-9-phase8-plan.md §5 BE-8.4 / §7 权限点
-- =============================================================

INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `updater`)
SELECT 'Word检验报告生成', 'fruit:word-report:generate', 3, 102, 25538, '', '', '', 0, b'1', b'1', b'1', 'team-lead', 'team-lead'
WHERE NOT EXISTS (SELECT 1 FROM `system_menu` WHERE `permission` = 'fruit:word-report:generate' AND `deleted` = 0);

-- ------------------------------------------------------------
-- 回滚段（INV-19）
-- ------------------------------------------------------------
-- DELETE FROM `system_menu` WHERE `permission` = 'fruit:word-report:generate';
