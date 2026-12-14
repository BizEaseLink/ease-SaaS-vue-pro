-- =============================================================
-- BE-3.2 生产记录菜单权限：production-record
-- 日期：2026-12-14  执行人：backend-dev
-- 依据：ProductionRecordController 六端点 @PreAuthorize
-- 要点：
-- 1. 生产批次迁移 SQL（20261213-fruit-production-batch.sql）仅有表结构，缺菜单，本次补齐
-- 2. 挂载于 /fruit 顶级目录（与生产批次同级），sort 取 16（生产批次 14、原料验收单 15 之后顺延，避免 sort 冲突）
-- 3. 权限标识与 Controller @PreAuthorize 及前端 v-hasPermi 逐字对齐（KP-7）
--    fruit:production-record:create/update/delete/query/confirm/cancel
-- 4. 父菜单按 path 定位，重放安全
-- =============================================================

-- ------------------------------------------------------------
-- 菜单：生产记录管理（FE-3.2 使用）
-- 父菜单按 path 定位，重放安全
-- ------------------------------------------------------------
SET @topId := (SELECT id FROM system_menu WHERE path = '/fruit' AND type = 1 AND deleted = 0 LIMIT 1);
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `updater`) VALUES ('生产记录', '', 2, 16, @topId, 'production-record', '', 'fruit/production-record/index', 'ProductionRecord', 0, b'1', b'1', b'1', 'backend-dev', 'backend-dev');
SET @parentId := LAST_INSERT_ID();
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `updater`) VALUES
('记录查询', 'fruit:production-record:query', 3, 1, @parentId, '', '', '', 0, b'1', b'1', b'1', 'backend-dev', 'backend-dev'),
('记录创建', 'fruit:production-record:create', 3, 2, @parentId, '', '', '', 0, b'1', b'1', b'1', 'backend-dev', 'backend-dev'),
('记录更新', 'fruit:production-record:update', 3, 3, @parentId, '', '', '', 0, b'1', b'1', b'1', 'backend-dev', 'backend-dev'),
('记录删除', 'fruit:production-record:delete', 3, 4, @parentId, '', '', '', 0, b'1', b'1', b'1', 'backend-dev', 'backend-dev'),
('记录确认', 'fruit:production-record:confirm', 3, 5, @parentId, '', '', '', 0, b'1', b'1', b'1', 'backend-dev', 'backend-dev'),
('记录反确认', 'fruit:production-record:cancel', 3, 6, @parentId, '', '', '', 0, b'1', b'1', b'1', 'backend-dev', 'backend-dev');

-- 菜单回滚：
-- DELETE FROM `system_menu` WHERE `permission` LIKE 'fruit:production-record:%';
-- SET @topId := (SELECT id FROM system_menu WHERE path = '/fruit' AND type = 1 AND deleted = 0 LIMIT 1);
-- DELETE FROM `system_menu` WHERE `parent_id` = @topId AND `type` = 2 AND `sort` = 16 AND `creator` = 'backend-dev';
