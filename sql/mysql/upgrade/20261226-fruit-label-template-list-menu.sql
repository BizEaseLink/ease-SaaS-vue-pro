-- =============================================================
-- 标签模板两级页面：一级「标签模板列表」 + 二级「标签设计器」（静态隐藏路由）
-- 幂等：将原「标签设计器」菜单(25781)改为列表页入口，设计器不再单独挂侧边栏
-- =============================================================

UPDATE `system_menu`
SET `name` = '标签模板',
    `path` = 'label-templates',
    `icon` = 'mdi:label-variant-outline',
    `component` = 'fruit/labelTemplate/index',
    `permission` = 'fruit:label-template:query',
    `updater` = 'team-lead'
WHERE `path` = 'label-designer' AND `type` = 2 AND `deleted` = 0;

INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `updater`)
SELECT '标签模板', 'fruit:label-template:query', 2, 91, 25538, 'label-templates', 'mdi:label-variant-outline', 'fruit/labelTemplate/index', 0, b'1', b'1', b'1', 'team-lead', 'team-lead'
WHERE NOT EXISTS (SELECT 1 FROM `system_menu` WHERE `path` = 'label-templates' AND `type` = 2 AND `deleted` = 0);

-- ------------------------------------------------------------
-- 回滚段
-- UPDATE `system_menu` SET `name` = '标签设计器', `path` = 'label-designer', `component` = 'fruit/labelDesigner/index' WHERE `path` = 'label-templates' AND `type` = 2;
-- ------------------------------------------------------------
