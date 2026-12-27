-- ============================================================
-- 湛江都赢：租户初始化（幂等）
-- 仅保留两个租户：1=湛江都赢、2=租户2
-- ============================================================

-- 1. 租户 1 改名为「湛江都赢」，启用
UPDATE `system_tenant`
SET `name` = '湛江都赢',
    `status` = 0,
    `deleted` = b'0',
    `expire_time` = '2099-12-31 23:59:59',
    `account_count` = 9999
WHERE `id` = 1;

-- 2. 新增租户 2「租户2」（若已存在则不覆盖名称以外的配置）
INSERT IGNORE INTO `system_tenant`
(`id`, `name`, `contact_name`, `contact_mobile`, `status`, `websites`, `package_id`, `expire_time`,
 `account_count`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
SELECT
    2, '租户2', '湛江都赢', NULL, 0, '', 0, '2099-12-31 23:59:59',
    9999, '1', NOW(), '1', NOW(), b'0'
FROM DUAL;

-- 3. 其余示例租户停用并逻辑删除，确保登录页只出现两个租户
UPDATE `system_tenant`
SET `status` = 1, `deleted` = b'1'
WHERE `id` NOT IN (1, 2);

-- 4. 兜底：租户 2 名称为「租户2」
UPDATE `system_tenant` SET `name` = '租户2', `status` = 0, `deleted` = b'0' WHERE `id` = 2;

-- 回滚说明：
-- UPDATE `system_tenant` SET `name` = '芋道源码' WHERE `id` = 1;
-- DELETE FROM `system_tenant` WHERE `id` = 2;
