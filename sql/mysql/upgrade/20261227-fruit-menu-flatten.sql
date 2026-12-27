-- ============================================================
-- 湛江都赢：菜单层级扁平化（幂等）
-- 去掉「水果加工」一级目录(25538)，把 7 个业务分组提升为与
-- 「系统管理」「基础设施」同级的一级菜单；子菜单 path 已是绝对路径，URL 不变。
-- ============================================================

-- 1. 七个分组提升为一级目录，path 统一为绝对路径，排序置前
UPDATE `system_menu`
SET `parent_id` = 0,
    `path` = CASE WHEN `path` LIKE '/%' THEN `path` ELSE CONCAT('/', `path`) END,
    `sort` = `id` - 25799
WHERE `id` BETWEEN 25800 AND 25806 AND `deleted` = b'0';

-- 2. 逻辑删除「水果加工」一级目录并清理角色关联
UPDATE `system_menu` SET `deleted` = b'1' WHERE `id` = 25538;
DELETE FROM `system_role_menu` WHERE `menu_id` = 25538;

-- 回滚说明：
-- UPDATE `system_menu` SET `parent_id` = 25538, `sort` = `id` - 25799,
--   `path` = SUBSTRING(`path`, 2) WHERE `id` BETWEEN 25800 AND 25806;
-- UPDATE `system_menu` SET `deleted` = b'0' WHERE `id` = 25538;

-- 3. 清理业务角色下没有实际菜单的空分组授权
DELETE rm FROM `system_role_menu` rm
JOIN (
  SELECT r.`role_id`, r.`menu_id`
  FROM `system_role_menu` r
  WHERE r.`role_id` IN (3101, 3102, 3103, 3104, 3105, 7101, 7102, 7103, 7104, 7105)
    AND r.`menu_id` BETWEEN 25800 AND 25806
    AND NOT EXISTS (
      SELECT 1 FROM (SELECT `role_id`, `menu_id` FROM `system_role_menu` WHERE `deleted` = b'0') x
      JOIN `system_menu` m ON m.`id` = x.`menu_id` AND m.`deleted` = b'0' AND m.`type` = 2
      WHERE x.`role_id` = r.`role_id` AND m.`parent_id` = r.`menu_id`
    )
) d ON d.`role_id` = rm.`role_id` AND d.`menu_id` = rm.`menu_id`;
