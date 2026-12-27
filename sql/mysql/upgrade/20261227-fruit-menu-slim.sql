-- ============================================================
-- 菜单瘦身：仅保留「水果加工」+ 必要系统管理/基础设施菜单
-- 其余底座自带模块（商城/CRM/ERP/MES/WMS/AI 等）逻辑删除
-- 幂等，可重复执行
-- ============================================================

-- 1. 删除多余的顶级模块菜单（保留 1 系统管理、2 基础设施、25538 水果加工）
UPDATE `system_menu`
SET `deleted` = b'1', `update_time` = NOW()
WHERE `deleted` = b'0'
  AND `parent_id` = 0
  AND `id` NOT IN (1, 2, 25538);

-- 2. 系统管理：仅保留用户/角色/菜单/部门/岗位/字典管理
UPDATE `system_menu`
SET `deleted` = b'1', `update_time` = NOW()
WHERE `deleted` = b'0'
  AND `parent_id` = 1
  AND `id` NOT IN (4, 5, 6, 7, 8, 9);

-- 3. 基础设施：仅保留配置管理、文件管理、定时任务、API 日志
UPDATE `system_menu`
SET `deleted` = b'1', `update_time` = NOW()
WHERE `deleted` = b'0'
  AND `parent_id` = 2
  AND `id` NOT IN (10, 14, 193, 88);

-- 4. 清理已删菜单的角色关联
DELETE rm FROM `system_role_menu` rm
LEFT JOIN `system_menu` m ON m.`id` = rm.`menu_id`
WHERE m.`id` IS NULL OR m.`deleted` = b'1';
