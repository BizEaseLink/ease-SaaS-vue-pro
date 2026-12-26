-- =============================================================
-- BE-8.7 阶段8 备份核心：备份记录表 + 权限点（D41）
-- 日期：2026-12-26
-- 依据：session-9-phase8-plan.md §5 BE-8.7 / §7 权限点
-- 要点：
-- 1. fruit_backup_record：记录每次备份（手动/定时）的文件、耗时、状态与失败原因
-- 2. 不存数据库明文口令；备份由 scripts/backup/mysql-backup.sh 通过环境变量读取凭据执行
-- 3. 标准审计字段 + tenant_id + deleted；含回滚段
-- =============================================================

CREATE TABLE `fruit_backup_record` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '编号',
  `backup_no` VARCHAR(32) NOT NULL COMMENT '备份单号',
  `file_name` VARCHAR(255) NULL DEFAULT '' COMMENT '备份文件名（gzip 后）',
  `file_path` VARCHAR(512) NULL DEFAULT '' COMMENT '备份文件绝对路径（仅服务器本地）',
  `file_size` BIGINT NULL DEFAULT 0 COMMENT '文件大小（字节）',
  `trigger_type` VARCHAR(16) NOT NULL DEFAULT 'MANUAL' COMMENT '触发方式（MANUAL 手动 / SCHEDULER 定时）',
  `status` VARCHAR(16) NOT NULL DEFAULT 'SUCCESS' COMMENT '备份状态（SUCCESS 成功 / FAILED 失败）',
  `duration_ms` INT NULL DEFAULT 0 COMMENT '耗时（毫秒）',
  `error_message` VARCHAR(1000) NULL DEFAULT '' COMMENT '失败原因',
  `operator` VARCHAR(64) NULL DEFAULT '' COMMENT '操作人（手动用户名 / scheduler）',
  `start_time` DATETIME NOT NULL COMMENT '开始时间',
  `end_time` DATETIME NULL DEFAULT NULL COMMENT '结束时间',
  `creator` VARCHAR(64) NULL DEFAULT '' COMMENT '创建者',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` VARCHAR(64) NULL DEFAULT '' COMMENT '更新者',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` BIT(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` BIGINT NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_backup_no` (`tenant_id`, `backup_no`) USING BTREE,
  INDEX `idx_backup_status` (`status`) USING BTREE,
  INDEX `idx_start_time` (`start_time`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '数据备份记录';

-- ------------------------------------------------------------
-- 权限点：挂水果加工(25538)下，type=3 按钮级，不建可见菜单
-- ------------------------------------------------------------
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `updater`)
SELECT '备份记录查询', 'fruit:backup:query', 3, 95, 25538, '', '', '', 0, b'1', b'1', b'1', 'team-lead', 'team-lead'
WHERE NOT EXISTS (SELECT 1 FROM `system_menu` WHERE `permission` = 'fruit:backup:query' AND `deleted` = 0);

INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `updater`)
SELECT '手动触发备份', 'fruit:backup:manual', 3, 96, 25538, '', '', '', 0, b'1', b'1', b'1', 'team-lead', 'team-lead'
WHERE NOT EXISTS (SELECT 1 FROM `system_menu` WHERE `permission` = 'fruit:backup:manual' AND `deleted` = 0);

-- ------------------------------------------------------------
-- 回滚段（INV-19）
-- ------------------------------------------------------------
-- DROP TABLE IF EXISTS `fruit_backup_record`;
-- DELETE FROM `system_menu` WHERE `permission` IN ('fruit:backup:query', 'fruit:backup:manual');
