-- =============================================================
-- BE-3.1 批次管理增强：生产批次 reopen_reason + 生产记录表（最小结构）
-- 日期：2026-12-14  执行人：backend-dev
-- 依据：docs/state-machines.md §2.0 + decisions.md D18 + task_plan BE-3.1
-- 要点：
-- 1. fruit_production_batch 加 reopen_reason（reopen 时记录原因）
-- 2. fruit_production_record 建表（最小结构，供 close 校验 DRAFT 生产单；BE-3.2 做 CRUD）
-- 3. 不删改历史数据，仅新增
-- =============================================================

-- 1. 生产批次加 reopen_reason
ALTER TABLE `fruit_production_batch`
    ADD COLUMN `reopen_reason` VARCHAR(255) NULL DEFAULT NULL COMMENT '重开原因（reopen 时记录）' AFTER `close_reason`;

-- 2. 生产记录表（最小结构，BE-3.2 做 CRUD + confirm/cancel）
--    依据 docs/table-dictionary.md §2.6：record_no 唯一、不含成品规格/产量（INV-21）
CREATE TABLE `fruit_production_record` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '编号',
  `record_no` VARCHAR(32) NOT NULL COMMENT '记录号（PRODUCTION_RECORD 编码规则生成，唯一）',
  `production_batch_id` BIGINT NOT NULL COMMENT '生产批次编号（D-07 必选）',
  `production_date` DATE NOT NULL COMMENT '生产日期',
  `input_weight` DECIMAL(12,3) NOT NULL COMMENT '投入重量（去皮原料量，INV-21 不录产出）',
  `status` VARCHAR(16) NOT NULL DEFAULT 'DRAFT' COMMENT '状态（DRAFT/CONFIRMED/CANCELLED）',
  `remark` VARCHAR(255) NULL DEFAULT NULL COMMENT '备注',
  `creator` VARCHAR(64) NULL DEFAULT '' COMMENT '创建者',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` VARCHAR(64) NULL DEFAULT '' COMMENT '更新者',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` BIT(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` BIGINT NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_record_no` (`tenant_id`, `record_no`) USING BTREE,
  INDEX `idx_batch_id` (`production_batch_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '生产记录';

-- =============================================================
-- 回滚
-- =============================================================
-- ALTER TABLE `fruit_production_batch` DROP COLUMN `reopen_reason`;
-- DROP TABLE IF EXISTS `fruit_production_record`;
