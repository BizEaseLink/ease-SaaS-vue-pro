-- =============================================================
-- BE-3.2 生产记录补字段 + 计件明细表
-- 日期：2026-12-14  执行人：backend-dev
-- 要点：
-- 1. fruit_production_record 补品种/员工/计件数量字段（7 项录入，BE-3.1 建的最小结构补全）
-- 2. 新建 fruit_production_labor_detail 计件明细表（单价快照，结算留阶段 4，INV-3）
-- 3. 回滚段
-- =============================================================

-- =============================================================
-- 1. fruit_production_record 补字段
-- =============================================================
ALTER TABLE `fruit_production_record`
  ADD COLUMN `fruit_type_id` BIGINT NOT NULL DEFAULT 0 COMMENT '品种编号' AFTER `production_batch_id`,
  ADD COLUMN `employee_id` BIGINT NOT NULL DEFAULT 0 COMMENT '员工编号' AFTER `fruit_type_id`,
  ADD COLUMN `piecework_quantity` DECIMAL(12,3) NOT NULL DEFAULT 0 COMMENT '去皮去心计件数量（INV-14 PEEL_CORE）' AFTER `employee_id`;

-- =============================================================
-- 2. 计件明细表
-- =============================================================
CREATE TABLE `fruit_production_labor_detail` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
  `production_record_id` bigint NOT NULL COMMENT '生产记录编号',
  `employee_id` bigint NOT NULL COMMENT '员工编号',
  `process_type_id` bigint NOT NULL COMMENT '工序编号（PEEL_CORE 去皮去心，INV-14）',
  `quantity` decimal(12,3) NOT NULL DEFAULT '0' COMMENT '计件数量',
  `unit_price` decimal(12,4) NOT NULL DEFAULT '0' COMMENT '单价快照（元/kg，INV-3，不受后续单价变更影响）',
  `settlement_status` varchar(16) NOT NULL DEFAULT 'UNSETTLED' COMMENT '结算状态（UNSETTLED/SETTLED，阶段4结算）',
  `remark` varchar(255) DEFAULT NULL COMMENT '备注',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT '0' COMMENT '租户编号',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='生产计件明细表';

-- =============================================================
-- 回滚
-- =============================================================
-- DROP TABLE IF EXISTS `fruit_production_labor_detail`;
-- ALTER TABLE `fruit_production_record`
--   DROP COLUMN `fruit_type_id`,
--   DROP COLUMN `employee_id`,
--   DROP COLUMN `piecework_quantity`;
