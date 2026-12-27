-- =============================================================
-- BE-8.2 阶段8 标签模板与版本（D42）
-- 日期：2026-12-26
-- 依据：session-9-phase8-plan.md §4 / §5 BE-8.2 / §7 权限点
-- 要点：
-- 1. fruit_label_template：模板主表，模板编码唯一（D13，含已删除占用检查）
-- 2. fruit_label_template_version：模板版本表，编辑生成新版本，历史可追溯
-- 3. 固定 80×90mm 热敏标签；模板 JSON 存元素坐标/尺寸/样式/字段绑定
-- 4. 标准审计字段 + tenant_id + deleted；含回滚段
-- =============================================================

CREATE TABLE `fruit_label_template` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '编号',
  `template_name` VARCHAR(128) NOT NULL COMMENT '模板名称',
  `template_code` VARCHAR(64) NOT NULL COMMENT '模板编码（唯一，D13）',
  `biz_type` VARCHAR(32) NULL DEFAULT NULL COMMENT '绑定单据类型（空表示通用模板）',
  `size_width` DECIMAL(8,2) NOT NULL DEFAULT 80.00 COMMENT '标签宽(mm)',
  `size_height` DECIMAL(8,2) NOT NULL DEFAULT 90.00 COMMENT '标签高(mm)',
  `printer_type` VARCHAR(32) NOT NULL DEFAULT 'THERMAL' COMMENT '打印机类型（THERMAL 热敏 / TRANSFER 热转印，预留）',
  `current_version` INT NOT NULL DEFAULT 1 COMMENT '当前版本号',
  `status` VARCHAR(16) NOT NULL DEFAULT 'ENABLED' COMMENT '状态（ENABLED 启用 / DISABLED 停用）',
  `remark` VARCHAR(512) NULL DEFAULT '' COMMENT '备注',
  `creator` VARCHAR(64) NULL DEFAULT '' COMMENT '创建者',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` VARCHAR(64) NULL DEFAULT '' COMMENT '更新者',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` BIT(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` BIGINT NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_template_code` (`tenant_id`, `template_code`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '标签模板';

CREATE TABLE `fruit_label_template_version` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '编号',
  `template_id` BIGINT NOT NULL COMMENT '模板 ID',
  `version` INT NOT NULL COMMENT '版本号',
  `template_json` TEXT NOT NULL COMMENT '模板 JSON（元素坐标/尺寸/样式/字段绑定）',
  `change_log` VARCHAR(512) NULL DEFAULT '' COMMENT '变更说明',
  `creator_id` BIGINT NULL DEFAULT NULL COMMENT '创建人编号',
  `creator` VARCHAR(64) NULL DEFAULT '' COMMENT '创建者',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` VARCHAR(64) NULL DEFAULT '' COMMENT '更新者',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` BIT(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` BIGINT NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_template_version` (`tenant_id`, `template_id`, `version`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '标签模板版本';

-- ------------------------------------------------------------
-- 权限点：挂水果加工(25538)下，type=3 按钮级
-- ------------------------------------------------------------
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `updater`)
SELECT '标签模板查询', 'fruit:label-template:query', 3, 97, 25538, '', '', '', 0, b'1', b'1', b'1', 'team-lead', 'team-lead'
WHERE NOT EXISTS (SELECT 1 FROM `system_menu` WHERE `permission` = 'fruit:label-template:query' AND `deleted` = 0);

INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `updater`)
SELECT '标签模板维护', 'fruit:label-template:update', 3, 98, 25538, '', '', '', 0, b'1', b'1', b'1', 'team-lead', 'team-lead'
WHERE NOT EXISTS (SELECT 1 FROM `system_menu` WHERE `permission` = 'fruit:label-template:update' AND `deleted` = 0);

-- ------------------------------------------------------------
-- 回滚段（INV-19）
-- ------------------------------------------------------------
-- DROP TABLE IF EXISTS `fruit_label_template_version`;
-- DROP TABLE IF EXISTS `fruit_label_template`;
-- DELETE FROM `system_menu` WHERE `permission` IN ('fruit:label-template:query', 'fruit:label-template:update');
