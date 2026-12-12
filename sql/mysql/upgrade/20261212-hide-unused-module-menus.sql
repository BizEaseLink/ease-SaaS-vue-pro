-- =============================================================
-- BE-4：隐藏 erp/wms/mes/crm 等未启用模块的预置菜单
-- 日期：2026-12-12  执行人：backend-dev
-- 目标：管理员登录仅见 系统管理(system)/基础设施(infra)/fruit(BE-3 菜单落地后)
--
-- 原理：
--   AuthController#getPermissionInfo → MenuServiceImpl#filterDisableMenus：
--   status=禁用 的菜单自身及其全部子孙都不会返回给前端（祖先级联）。
--   超管走 PermissionServiceImpl#getMenuIdListByRoleIds 取全表菜单，
--   因此删除 role_menu 授权对超管无效，必须改 system_menu.status。
--
-- 范围：仅更新顶级目录行（parent_id=0 且 id 不在 (1,2)），不改子孙行，
--   子孙由 filterDisableMenus 递归级联禁用。BE-3 的 fruit 顶级菜单不在
--   parent_id=0 排除名单之外，但其 id 为新增，不受本 UPDATE 影响。
--
-- 环境副作用：纯 DB 变更，无代码改动，无需重新构建或重启 48080。
-- =============================================================

-- 1. 备份（回滚依据）
DROP TABLE IF EXISTS system_menu_bak_20261212;
CREATE TABLE system_menu_bak_20261212 AS
SELECT id, name, status, visible + 0 AS visible
FROM system_menu
WHERE parent_id = 0 AND deleted = 0 AND id NOT IN (1, 2);

-- 2. 隐藏所有非 system/infra 的顶级菜单目录
--    覆盖：erp(597)/wms(1348)/mes(959)/crm(480) 及 pay/member/bpm/mall/
--    report/oa/hrm/fms/pms/ai1/iot/im/mp/cms/eam×3/ai2/作者动态/开发文档外链
UPDATE system_menu
SET status = 1,
    visible = b'0',
    updater = 'backend-dev',
    update_time = NOW()
WHERE parent_id = 0
  AND deleted = 0
  AND id NOT IN (1, 2);

-- =============================================================
-- 回滚（如需恢复所有模块菜单）
-- =============================================================
-- UPDATE system_menu m
-- JOIN system_menu_bak_20261212 b ON m.id = b.id
-- SET m.status = b.status,
--     m.visible = b.visible,
--     m.updater = 'rollback-be4',
--     m.update_time = NOW();
--
-- 确认无需回滚后清理备份表：
-- DROP TABLE IF EXISTS system_menu_bak_20261212;
