-- 索赔管理 / 销售折让 拆分为独立菜单页面
-- 原 claim-discount/index 同页双 Tab 拆为 claim/index 与 discount/index 两个独立页面
-- 仅更新菜单组件路径，权限点与菜单结构不变

UPDATE `system_menu`
SET `component` = 'fruit/claim/index', `updater` = 'backend-dev'
WHERE `name` = '索赔管理' AND `type` = 2 AND `permission` = '';

UPDATE `system_menu`
SET `component` = 'fruit/discount/index', `updater` = 'backend-dev'
WHERE `name` = '销售折让' AND `type` = 2 AND `permission` = '';
