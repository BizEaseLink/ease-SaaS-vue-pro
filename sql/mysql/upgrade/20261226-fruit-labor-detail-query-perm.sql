-- =============================================================
-- BE-8.1 MEDIUM-1 闭环：补建计件明细查询权限点
-- 日期：2026-12-26
-- 依据：ProductionLaborDetailController @PreAuthorize('fruit:production-labor-detail:query')
--       / review-be-8.1-print-data MEDIUM-1 / review-fe-8.1-print-center 跨任务挂账
-- 要点：
-- 1. 阶段3 未创建 fruit:production-labor-detail:* 任何权限点，导致非超管访问
--    page/summary/get 端点全部 403，INV-17 金额剥离（query-amount）无法端到端验证
-- 2. 暂挂「生产记录」菜单(production-record)下，type=3 按钮级，不建可见入口
-- 3. 按 path 定位父菜单 + NOT EXISTS 保证可重放，与 20261219 金额权限 SQL 同风格
-- 4. 需与本文件一同落库后，用非超管(test 用户)验证 /get 端点金额置 null、名称仍填充
-- =============================================================

SET @laborDetailParentId := (SELECT id FROM system_menu WHERE path = 'production-record' AND type = 2 AND deleted = 0 LIMIT 1);
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `updater`)
SELECT '计件明细查询', 'fruit:production-labor-detail:query', 3, 98, @laborDetailParentId, '', '', '', 0, b'1', b'1', b'1', 'team-lead', 'team-lead'
WHERE @laborDetailParentId IS NOT NULL
  AND NOT EXISTS (SELECT 1 FROM system_menu WHERE permission = 'fruit:production-labor-detail:query' AND deleted = 0);

-- ------------------------------------------------------------
-- 回滚段
-- ------------------------------------------------------------
-- DELETE FROM `system_menu` WHERE `permission` = 'fruit:production-labor-detail:query';
