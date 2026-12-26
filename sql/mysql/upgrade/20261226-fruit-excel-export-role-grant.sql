-- =============================================================
-- 阶段8 补授权：为已分配 Excel 导入/模板权限的角色补齐导出权限
-- 日期：2026-12-26  执行人：team-lead
-- 背景：Excel 导入导出下沉到各业务表格页后，普通角色(role_id=2)有
--       fruit:excel:template / fruit:excel:import，但缺 fruit:excel:export，
--       导致表格内「导出 Excel」按钮被 v-hasPermi 隐藏且后端拒绝。
-- 要点：按已有 template 权限的角色集合补 export，NOT EXISTS 保证可重放
-- =============================================================

INSERT INTO `system_role_menu` (`role_id`, `menu_id`, `creator`, `updater`)
SELECT rm.role_id, m_export.id, 'team-lead', 'team-lead'
FROM `system_role_menu` rm
JOIN `system_menu` m ON m.id = rm.menu_id AND m.permission = 'fruit:excel:template' AND m.deleted = b'0'
JOIN `system_menu` m_export ON m_export.permission = 'fruit:excel:export' AND m_export.deleted = b'0'
WHERE rm.deleted = b'0'
  AND NOT EXISTS (
      SELECT 1 FROM `system_role_menu` rm2
      WHERE rm2.role_id = rm.role_id AND rm2.menu_id = m_export.id AND rm2.deleted = b'0'
  );

-- ------------------------------------------------------------
-- 回滚段
-- ------------------------------------------------------------
-- DELETE FROM `system_role_menu` WHERE `menu_id` = (SELECT id FROM `system_menu` WHERE `permission` = 'fruit:excel:export' LIMIT 1) AND `creator` = 'team-lead';
