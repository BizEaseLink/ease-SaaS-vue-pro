-- =============================================================
-- 工资调整单明细表（补差按员工按项，员工可空=不挂个人/整单）
-- D21 补差明细，INV-9 不改写已结数据，仅调整单留痕
-- =============================================================
CREATE TABLE `fruit_payroll_adjustment_item` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
  `adjustment_id` bigint NOT NULL COMMENT '调整单编号',
  `payroll_id` bigint NOT NULL COMMENT '原结算单编号',
  `employee_id` bigint DEFAULT NULL COMMENT '员工编号（空=不挂个人/整单）',
  `type` varchar(16) NOT NULL COMMENT '类型（DEDUCTION 扣款 / SUBSIDY 补助）',
  `item_name` varchar(64) NOT NULL COMMENT '项名称',
  `amount` decimal(14,2) NOT NULL DEFAULT '0' COMMENT '金额（正数，扣款/补助均正数）',
  `reason` varchar(255) DEFAULT NULL COMMENT '原因',
  `creator` varchar(64) DEFAULT '' COMMENT '创建人',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT '0' COMMENT '租户编号',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_adjustment_id` (`adjustment_id`) USING BTREE,
  INDEX `idx_payroll_id` (`payroll_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='工资调整单补差明细';

-- =============================================================
-- 回滚
-- =============================================================
-- DROP TABLE IF EXISTS `fruit_payroll_adjustment_item`;
