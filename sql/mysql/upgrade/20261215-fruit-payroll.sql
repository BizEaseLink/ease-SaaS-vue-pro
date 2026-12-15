-- =============================================================
-- BE-4 阶段4 工资结算闭环：表结构迁移
-- 日期：2026-12-15  执行人：backend-dev
-- 要点：
-- 1. fruit_payroll 工资结算单（DRAFT/CONFIRMED/CANCELLED）
-- 2. fruit_payroll_detail 工资明细快照（uk 防重复结算，D22）
-- 3. fruit_payroll_deduction 扣款/补助（MONTHLY/SINGLE，D20）
-- 4. fruit_payroll_adjustment 调整单（SUPPLEMENT/REVERSE，D21，INV-9）
-- 5. 编码规则 PAYROLL 种子已存在于 20261212-fruit-code-rule.sql，无需新建
-- 6. 回滚段
-- =============================================================

-- =============================================================
-- 1. fruit_payroll 工资结算单
-- =============================================================
CREATE TABLE `fruit_payroll` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
  `payroll_no` varchar(64) NOT NULL COMMENT '结算单号（编码规则 PAYROLL）',
  `period_start` date NOT NULL COMMENT '结算区间起',
  `period_end` date NOT NULL COMMENT '结算区间止',
  `status` varchar(16) NOT NULL DEFAULT 'DRAFT' COMMENT '状态（DRAFT/CONFIRMED/CANCELLED）',
  `total_amount` decimal(14,2) NOT NULL DEFAULT '0' COMMENT '计件总额（后端重算）',
  `deduction_amount` decimal(14,2) NOT NULL DEFAULT '0' COMMENT '扣款合计',
  `subsidy_amount` decimal(14,2) NOT NULL DEFAULT '0' COMMENT '补助合计',
  `net_amount` decimal(14,2) NOT NULL DEFAULT '0' COMMENT '实发=计件总额-扣款+补助',
  `employee_scope` varchar(512) DEFAULT NULL COMMENT '员工范围描述',
  `confirm_user` varchar(64) DEFAULT NULL COMMENT '确认人',
  `confirm_time` datetime DEFAULT NULL COMMENT '确认时间',
  `cancel_reason` varchar(512) DEFAULT NULL COMMENT '反确认原因',
  `remark` varchar(255) DEFAULT NULL COMMENT '备注',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT '0' COMMENT '租户编号',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_payroll_no` (`tenant_id`, `payroll_no`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='工资结算单';

-- =============================================================
-- 2. fruit_payroll_detail 工资明细快照
-- =============================================================
CREATE TABLE `fruit_payroll_detail` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
  `payroll_id` bigint NOT NULL COMMENT '结算单编号',
  `production_labor_detail_id` bigint NOT NULL COMMENT '计件明细编号（唯一，防重复结算 D22）',
  `employee_id` bigint NOT NULL COMMENT '员工编号快照',
  `fruit_type_id` bigint NOT NULL DEFAULT '0' COMMENT '品种编号快照',
  `process_type_id` bigint NOT NULL DEFAULT '0' COMMENT '工序编号快照（PEEL_CORE）',
  `production_date` date DEFAULT NULL COMMENT '生产日期快照',
  `quantity` decimal(12,3) NOT NULL DEFAULT '0' COMMENT '计件数量快照',
  `unit_price` decimal(12,4) NOT NULL DEFAULT '0' COMMENT '实际单价快照（元/kg，INV-3）',
  `amount` decimal(14,2) NOT NULL DEFAULT '0' COMMENT '金额快照=quantity×unit_price',
  `remark` varchar(255) DEFAULT NULL COMMENT '备注',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT '0' COMMENT '租户编号',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_payroll_detail` (`tenant_id`, `production_labor_detail_id`) USING BTREE,
  INDEX `idx_payroll_id` (`payroll_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='工资结算明细快照';

-- =============================================================
-- 3. fruit_payroll_deduction 扣款/补助
-- =============================================================
CREATE TABLE `fruit_payroll_deduction` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
  `payroll_id` bigint NOT NULL COMMENT '结算单编号',
  `type` varchar(16) NOT NULL COMMENT '类型（DEDUCTION 扣款 / SUBSIDY 补助）',
  `scope_type` varchar(16) NOT NULL COMMENT '范围（MONTHLY 按月固定 / SINGLE 单笔临时）',
  `target_date` date DEFAULT NULL COMMENT '单笔目标日期（SINGLE 用，MONTHLY 可空）',
  `amount` decimal(14,2) NOT NULL DEFAULT '0' COMMENT '金额（正数）',
  `reason` varchar(255) DEFAULT NULL COMMENT '原因',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT '0' COMMENT '租户编号',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_payroll_id` (`payroll_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='工资扣款补助';

-- =============================================================
-- 4. fruit_payroll_adjustment 调整单
-- =============================================================
CREATE TABLE `fruit_payroll_adjustment` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
  `payroll_id` bigint NOT NULL COMMENT '原结算单编号',
  `type` varchar(16) NOT NULL COMMENT '类型（SUPPLEMENT 补差 / REVERSE 冲销）',
  `adjust_amount` decimal(14,2) NOT NULL DEFAULT '0' COMMENT '调整额（补差为正/负，冲销为负）',
  `reason` varchar(512) DEFAULT NULL COMMENT '原因',
  `creator` varchar(64) DEFAULT '' COMMENT '创建人',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT '0' COMMENT '租户编号',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_payroll_id` (`payroll_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='工资调整单';

-- =============================================================
-- 回滚
-- =============================================================
-- DROP TABLE IF EXISTS `fruit_payroll_adjustment`;
-- DROP TABLE IF EXISTS `fruit_payroll_deduction`;
-- DROP TABLE IF EXISTS `fruit_payroll_detail`;
-- DROP TABLE IF EXISTS `fruit_payroll`;
