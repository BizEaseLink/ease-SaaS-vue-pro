-- ============================================================
-- 湛江都赢：租户2 初始化（幂等）
-- 组织、岗位、角色、权限与账号与租户1「湛江都赢」完全一致，
-- 仅主键 ID 与 tenant_id 不同；用户名、密码、角色名/编码均保持一致。
-- ID 映射：部门 3101~3104 -> 5101~5104；岗位 4101~4104 -> 6101~6104；
--          角色 1->7100、3101~3104 -> 7101~7104；用户 1->8100、3201~3204 -> 8101~8104
-- ============================================================

-- 0. 先清租户2 的关联，保证重跑时权限与租户1 严格同步
DELETE FROM `system_role_menu` WHERE `tenant_id` = 2;
DELETE FROM `system_user_role` WHERE `tenant_id` = 2;

-- 1. 部门（湛江都赢 -> 管理层 / 生产部 / 仓库部）
INSERT IGNORE INTO `system_dept`
(`id`, `name`, `parent_id`, `sort`, `status`, `creator`, `create_time`, `updater`, `update_time`, `deleted`, `tenant_id`)
SELECT
    CASE `id` WHEN 3101 THEN 5101 WHEN 3102 THEN 5102 WHEN 3103 THEN 5103 WHEN 3104 THEN 5104 END,
    `name`,
    CASE `parent_id` WHEN 3101 THEN 5101 ELSE `parent_id` END,
    `sort`, `status`, `creator`, `create_time`, `updater`, `update_time`, `deleted`, 2
FROM `system_dept`
WHERE `tenant_id` = 1 AND `deleted` = b'0' AND `id` BETWEEN 3101 AND 3104;

-- 2. 岗位（老板 / 管理员 / 仓管 / 生产）
INSERT IGNORE INTO `system_post`
(`id`, `name`, `code`, `status`, `sort`, `creator`, `create_time`, `updater`, `update_time`, `deleted`, `tenant_id`)
SELECT
    `id` + 2000, `name`, `code`, `status`, `sort`, `creator`, `create_time`, `updater`, `update_time`, `deleted`, 2
FROM `system_post`
WHERE `tenant_id` = 1 AND `deleted` = b'0' AND `id` BETWEEN 4101 AND 4104;

-- 3. 角色（超级管理员 / 老板 / 管理员 / 仓管 / 生产，含权限）
INSERT IGNORE INTO `system_role`
(`id`, `name`, `code`, `status`, `type`, `data_scope`, `remark`, `creator`, `create_time`, `updater`, `update_time`, `deleted`, `tenant_id`)
SELECT
    CASE `id` WHEN 1 THEN 7100 ELSE `id` + 4000 END,
    `name`, `code`, `status`, `type`, `data_scope`, `remark`,
    `creator`, `create_time`, `updater`, `update_time`, `deleted`, 2
FROM `system_role`
WHERE `tenant_id` = 1 AND `deleted` = b'0' AND `id` IN (1, 3101, 3102, 3103, 3104);

-- 4. 账号（admin / fruitboss / fruitadmin / fruitwarehouse / fruitproduction，密码一致；邮箱手机置空避免唯一索引冲突）
INSERT IGNORE INTO `system_users`
(`id`, `username`, `password`, `nickname`, `status`, `dept_id`, `post_ids`, `email`, `mobile`, `sex`,
 `creator`, `create_time`, `updater`, `update_time`, `deleted`, `tenant_id`)
SELECT
    CASE `id` WHEN 1 THEN 8100 ELSE `id` + 4900 END,
    `username`, `password`, `nickname`, `status`,
    CASE `dept_id` WHEN 3102 THEN 5102 WHEN 3103 THEN 5103 WHEN 3104 THEN 5104 ELSE `dept_id` END,
    REPLACE(REPLACE(REPLACE(REPLACE(`post_ids`, '4101', '6101'), '4102', '6102'), '4103', '6103'), '4104', '6104'),
    NULL, NULL, `sex`,
    `creator`, `create_time`, `updater`, `update_time`, `deleted`, 2
FROM `system_users`
WHERE `tenant_id` = 1 AND `deleted` = b'0' AND `id` IN (1, 3201, 3202, 3203, 3204);

-- 5. 用户-角色关联
INSERT IGNORE INTO `system_user_role`
(`user_id`, `role_id`, `creator`, `create_time`, `updater`, `update_time`, `deleted`, `tenant_id`)
SELECT
    CASE ur.`user_id` WHEN 1 THEN 8100 ELSE ur.`user_id` + 4900 END,
    CASE ur.`role_id` WHEN 1 THEN 7100 ELSE ur.`role_id` + 4000 END,
    ur.`creator`, ur.`create_time`, ur.`updater`, ur.`update_time`, ur.`deleted`, 2
FROM `system_user_role` ur
WHERE ur.`tenant_id` = 1 AND ur.`deleted` = b'0'
  AND ur.`user_id` IN (1, 3201, 3202, 3203, 3204)
  AND ur.`role_id` IN (1, 3101, 3102, 3103, 3104);

-- 6. 角色-菜单权限（仅同步未删除菜单）
INSERT IGNORE INTO `system_role_menu`
(`role_id`, `menu_id`, `creator`, `create_time`, `updater`, `update_time`, `deleted`, `tenant_id`)
SELECT
    CASE rm.`role_id` WHEN 1 THEN 7100 ELSE rm.`role_id` + 4000 END,
    rm.`menu_id`,
    rm.`creator`, rm.`create_time`, rm.`updater`, rm.`update_time`, rm.`deleted`, 2
FROM `system_role_menu` rm
JOIN `system_menu` m ON m.`id` = rm.`menu_id` AND m.`deleted` = b'0'
WHERE rm.`tenant_id` = 1 AND rm.`deleted` = b'0'
  AND rm.`role_id` IN (1, 3101, 3102, 3103, 3104);

-- 回滚说明：
-- DELETE FROM `system_role_menu` WHERE `tenant_id` = 2;
-- DELETE FROM `system_user_role` WHERE `tenant_id` = 2;
-- DELETE FROM `system_users` WHERE `tenant_id` = 2;
-- DELETE FROM `system_role` WHERE `tenant_id` = 2;
-- DELETE FROM `system_post` WHERE `tenant_id` = 2;
-- DELETE FROM `system_dept` WHERE `tenant_id` = 2;
