-- =============================================================
-- BE-8.3 阶段8 标签打印任务与记录快照（D42）
-- 日期：2026-12-26
-- 依据：session-9-phase8-plan.md §4 / §5 BE-8.3 / §7 权限点
-- 要点：
-- 1. fruit_print_job：模板与任务分离，记录来源单据、模板版本、份数、状态、操作人
-- 2. fruit_print_record：冻结模板 JSON 快照 + 注入后的数据快照（INV-9 历史不被改写）
-- 3. 标准审计字段 + tenant_id + deleted；含回滚段
-- =============================================================

CREATE TABLE `fruit_print_job` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '编号',
  `biz_type` VARCHAR(32) NOT NULL DEFAULT 'LABEL' COMMENT '业务类型（LABEL 标签 / DOCUMENT 单据 / WORD 报告）',
  `biz_id` BIGINT NULL DEFAULT NULL COMMENT '来源单据/批次 ID',
  `template_id` BIGINT NOT NULL COMMENT '标签模板 ID',
  `template_version` INT NOT NULL COMMENT '模板版本号（快照用）',
  `print_count` INT NOT NULL DEFAULT 1 COMMENT '打印份数',
  `status` VARCHAR(16) NOT NULL DEFAULT 'SUCCESS' COMMENT '状态（PENDING / PRINTING / SUCCESS / FAILED）',
  `adapter_type` VARCHAR(32) NOT NULL DEFAULT 'BROWSER' COMMENT '打印适配器类型（BROWSER / SDK / COMMAND）',
  `print_time` DATETIME NULL DEFAULT NULL COMMENT '打印时间',
  `operator` VARCHAR(64) NULL DEFAULT '' COMMENT '操作人',
  `creator` VARCHAR(64) NULL DEFAULT '' COMMENT '创建者',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` VARCHAR(64) NULL DEFAULT '' COMMENT '更新者',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` BIT(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` BIGINT NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_print_job_template` (`template_id`, `template_version`) USING BTREE,
  INDEX `idx_print_job_biz` (`biz_type`, `biz_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '打印任务';

CREATE TABLE `fruit_print_record` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '编号',
  `print_job_id` BIGINT NOT NULL COMMENT '打印任务 ID',
  `template_snapshot` TEXT NOT NULL COMMENT '模板 JSON 快照（修改模板不影响历史打印，INV-9）',
  `data_snapshot` TEXT NOT NULL COMMENT '注入后的打印数据快照',
  `print_count` INT NOT NULL DEFAULT 1 COMMENT '实际打印份数',
  `print_time` DATETIME NOT NULL COMMENT '打印时间',
  `operator` VARCHAR(64) NULL DEFAULT '' COMMENT '操作人',
  `creator` VARCHAR(64) NULL DEFAULT '' COMMENT '创建者',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` VARCHAR(64) NULL DEFAULT '' COMMENT '更新者',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` BIT(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` BIGINT NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_print_record_job` (`print_job_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '打印记录快照';

-- ------------------------------------------------------------
-- 权限点：挂水果加工(25538)下，type=3 按钮级
-- ------------------------------------------------------------
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `updater`)
SELECT '标签打印查询', 'fruit:label-print:query', 3, 99, 25538, '', '', '', 0, b'1', b'1', b'1', 'team-lead', 'team-lead'
WHERE NOT EXISTS (SELECT 1 FROM `system_menu` WHERE `permission` = 'fruit:label-print:query' AND `deleted` = 0);

INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `updater`)
SELECT '标签打印执行', 'fruit:label-print:print', 3, 100, 25538, '', '', '', 0, b'1', b'1', b'1', 'team-lead', 'team-lead'
WHERE NOT EXISTS (SELECT 1 FROM `system_menu` WHERE `permission` = 'fruit:label-print:print' AND `deleted` = 0);

INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `updater`)
SELECT '打印记录查询', 'fruit:print-record:query', 3, 101, 25538, '', '', '', 0, b'1', b'1', b'1', 'team-lead', 'team-lead'
WHERE NOT EXISTS (SELECT 1 FROM `system_menu` WHERE `permission` = 'fruit:print-record:query' AND `deleted` = 0);

-- ------------------------------------------------------------
-- 回滚段（INV-19）
-- ------------------------------------------------------------
-- DROP TABLE IF EXISTS `fruit_print_record`;
-- DROP TABLE IF EXISTS `fruit_print_job`;
-- DELETE FROM `system_menu` WHERE `permission` IN ('fruit:label-print:query', 'fruit:label-print:print', 'fruit:print-record:query');
