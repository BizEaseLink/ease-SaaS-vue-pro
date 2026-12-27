-- =============================================================
-- Word 单据报告（客户对账表 / 出货单 / 检验报告 / 报价单）
-- 日期：2026-12-26
-- 说明：原「Word检验报告」页升级为四类 Word 单据报告入口，沿用原菜单路径与权限点；
--       为已有 fruit Excel 权限的普通角色补齐 Word 报告权限
-- =============================================================

UPDATE `system_menu`
SET `name` = 'Word单据报告', `updater` = 'team-lead', `update_time` = NOW()
WHERE `path` = 'word-report' AND `type` = 2 AND `deleted` = b'0';

UPDATE `system_menu`
SET `name` = 'Word单据报告生成', `updater` = 'team-lead', `update_time` = NOW()
WHERE `permission` = 'fruit:word-report:generate' AND `type` = 3 AND `deleted` = b'0';

INSERT INTO `system_role_menu` (`role_id`, `menu_id`, `creator`, `updater`, `create_time`, `update_time`)
SELECT rm.role_id, m.id, 'team-lead', 'team-lead', NOW(), NOW()
FROM `system_role_menu` rm
JOIN `system_menu` m ON m.permission = 'fruit:word-report:generate' AND m.type = 2 AND m.deleted = b'0'
JOIN `system_menu` m_excel ON m_excel.permission = 'fruit:excel:export' AND m_excel.deleted = b'0'
WHERE rm.menu_id = m_excel.id AND rm.deleted = b'0'
  AND NOT EXISTS (
      SELECT 1 FROM `system_role_menu` rm2
      WHERE rm2.role_id = rm.role_id AND rm2.menu_id = m.id AND rm2.deleted = b'0'
  );

-- ------------------------------------------------------------
-- 回滚段
-- ------------------------------------------------------------
-- UPDATE `system_menu` SET `name` = 'Word检验报告' WHERE `path` = 'word-report' AND `type` = 2;
-- DELETE FROM `system_role_menu` WHERE `menu_id` = (SELECT id FROM `system_menu` WHERE `permission` = 'fruit:word-report:generate' AND `type` = 2 LIMIT 1) AND `creator` = 'team-lead';
