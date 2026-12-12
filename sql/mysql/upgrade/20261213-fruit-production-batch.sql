-- =============================================================
-- BE-2.1 生产批次表：fruit_production_batch
-- 日期：2026-12-13  执行人：backend-dev
-- 依据：docs/table-dictionary.md §2.4 + session-4-phase2-plan.md §3 BE-2.1
-- 要点：
-- 1. batch_no 唯一（uk 含 tenant_id），由编码规则 PRODUCTION_BATCH 生成
-- 2. status 一期仅 OPEN（CLOSED/ARCHIVED 与 close_reason 留阶段 3）
-- 3. last_production_date 仅由实际生产记录更新（INV-13），一期不写入
-- =============================================================

-- 1. 生产批次
CREATE TABLE `fruit_production_batch` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '编号',
  `batch_no` VARCHAR(32) NOT NULL COMMENT '批次号（PRODUCTION_BATCH 编码规则生成，唯一）',
  `fruit_type_id` BIGINT NOT NULL COMMENT '品种编号（批次区分维度）',
  `start_date` DATE NOT NULL COMMENT '创建日',
  `last_production_date` DATE NULL DEFAULT NULL COMMENT '最后生产日（仅由实际生产记录更新，INV-13，阶段 3 接入）',
  `status` VARCHAR(16) NOT NULL DEFAULT 'OPEN' COMMENT '状态（OPEN/CLOSED/ARCHIVED，一期仅 OPEN）',
  `close_reason` VARCHAR(255) NULL DEFAULT NULL COMMENT '关闭原因（阶段 3 接入）',
  `remark` VARCHAR(255) NULL DEFAULT NULL COMMENT '备注',
  `creator` VARCHAR(64) NULL DEFAULT '' COMMENT '创建者',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` VARCHAR(64) NULL DEFAULT '' COMMENT '更新者',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` BIT(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` BIGINT NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_batch_no` (`tenant_id`, `batch_no`) USING BTREE,
  INDEX `idx_fruit_type` (`fruit_type_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '生产批次';

-- =============================================================
-- 回滚
-- =============================================================
-- DROP TABLE IF EXISTS `fruit_production_batch`;

-- ------------------------------------------------------------
-- 菜单：生产批次管理（FE-2.1 使用）
-- 父菜单按 path 定位，重放安全
-- ------------------------------------------------------------
SET @topId := (SELECT id FROM system_menu WHERE path = '/fruit' AND type = 1 AND deleted = 0 LIMIT 1);
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `updater`) VALUES ('生产批次', '', 2, 14, @topId, 'production-batch', '', 'fruit/production-batch/index', 'ProductionBatch', 0, b'1', b'1', b'1', 'backend-dev', 'backend-dev');
SET @parentId := LAST_INSERT_ID();
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `updater`) VALUES
('批次查询', 'fruit:production-batch:query', 3, 1, @parentId, '', '', '', 0, b'1', b'1', b'1', 'backend-dev', 'backend-dev'),
('批次创建', 'fruit:production-batch:create', 3, 2, @parentId, '', '', '', 0, b'1', b'1', b'1', 'backend-dev', 'backend-dev'),
('批次更新', 'fruit:production-batch:update', 3, 3, @parentId, '', '', '', 0, b'1', b'1', b'1', 'backend-dev', 'backend-dev'),
('批次删除', 'fruit:production-batch:delete', 3, 4, @parentId, '', '', '', 0, b'1', b'1', b'1', 'backend-dev', 'backend-dev');

-- 菜单回滚：
-- DELETE FROM `system_menu` WHERE `permission` LIKE 'fruit:production-batch:%';
-- SET @topId := (SELECT id FROM system_menu WHERE path = '/fruit' AND type = 1 AND deleted = 0 LIMIT 1);
-- DELETE FROM `system_menu` WHERE `parent_id` = @topId AND `type` = 2 AND `sort` = 14 AND `creator` = 'backend-dev';
