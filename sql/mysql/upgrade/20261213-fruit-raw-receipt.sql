-- =============================================================
-- BE-2.3 原料验收单：fruit_raw_material_receipt + _item
-- 日期：2026-12-13  执行人：backend-dev
-- 依据：docs/table-dictionary.md §2.5 + state-machines §2.1 + inventory-ledger §5
-- 要点：
-- 1. 头挂单一生产批次（D-07），warehouse_id 为入库仓库（库存四维之一）
-- 2. 明细 deduction_rate/deduction_weight 二选一必填，重量为准（MEDIUM-3）
-- 3. confirm 后端重算净重/金额，事务写原料入库流水+余额按批次累计
-- 4. cancel 反确认校验批次余额 ≥ 入库量（MEDIUM-6）
-- =============================================================

-- 1. 验收单头
CREATE TABLE `fruit_raw_material_receipt` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '编号',
  `receipt_no` VARCHAR(32) NOT NULL COMMENT '验收单号（RAW_RECEIPT 编码规则生成，唯一）',
  `supplier_id` BIGINT NOT NULL COMMENT '供应商编号',
  `production_batch_id` BIGINT NOT NULL COMMENT '生产批次编号（D-07 必填，验收关联批次）',
  `warehouse_id` BIGINT NOT NULL COMMENT '入库仓库编号（库存四维之一）',
  `receipt_date` DATE NOT NULL COMMENT '验收日期',
  `status` VARCHAR(16) NOT NULL DEFAULT 'DRAFT' COMMENT '状态（DRAFT/CONFIRMED/CANCELLED）',
  `total_supplier_weight` DECIMAL(12,3) NOT NULL DEFAULT 0 COMMENT '到货总重（Σ明细，confirm 重算）',
  `total_deduction_weight` DECIMAL(12,3) NOT NULL DEFAULT 0 COMMENT '扣减总重（Σ明细，confirm 重算）',
  `total_accepted_weight` DECIMAL(12,3) NOT NULL DEFAULT 0 COMMENT '入库总重（Σ明细，confirm 重算）',
  `total_amount` DECIMAL(14,2) NOT NULL DEFAULT 0 COMMENT '结算总额（Σ明细，confirm 重算）',
  `remark` VARCHAR(255) NULL DEFAULT NULL COMMENT '备注',
  `creator` VARCHAR(64) NULL DEFAULT '' COMMENT '创建者',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` VARCHAR(64) NULL DEFAULT '' COMMENT '更新者',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` BIT(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` BIGINT NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_receipt_no` (`tenant_id`, `receipt_no`) USING BTREE,
  INDEX `idx_batch` (`production_batch_id`) USING BTREE,
  INDEX `idx_supplier` (`supplier_id`) USING BTREE,
  INDEX `idx_receipt_date` (`receipt_date`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '原料验收单（头）';

-- 2. 验收单明细
CREATE TABLE `fruit_raw_material_receipt_item` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '编号',
  `receipt_id` BIGINT NOT NULL COMMENT '验收单头编号',
  `fruit_type_id` BIGINT NOT NULL COMMENT '品种编号',
  `product_id` BIGINT NOT NULL COMMENT '原料 SKU 编号',
  `supplier_weight` DECIMAL(12,3) NOT NULL COMMENT '到货重量（>0）',
  `deduction_rate` DECIMAL(8,5) NULL DEFAULT NULL COMMENT '扣减比例（≥0，与 deduction_weight 二选一必填）',
  `deduction_weight` DECIMAL(12,3) NULL DEFAULT NULL COMMENT '扣减重量（与 rate 二选一必填，可由 rate×到货重推导）',
  `accepted_weight` DECIMAL(12,3) NOT NULL DEFAULT 0 COMMENT '入库净重 = 到货−扣减（confirm 后端重算）',
  `deduction_reason` VARCHAR(64) NULL DEFAULT NULL COMMENT '扣减原因（腐烂/损坏/杂质/不达标）',
  `unit_price` DECIMAL(12,4) NOT NULL COMMENT '单价',
  `settlement_amount` DECIMAL(14,2) NOT NULL DEFAULT 0 COMMENT '结算额 = 净重×单价（confirm 后端重算）',
  `remark` VARCHAR(255) NULL DEFAULT NULL COMMENT '备注',
  `creator` VARCHAR(64) NULL DEFAULT '' COMMENT '创建者',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` VARCHAR(64) NULL DEFAULT '' COMMENT '更新者',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` BIT(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` BIGINT NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_receipt_id` (`receipt_id`) USING BTREE,
  INDEX `idx_item_product` (`product_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '原料验收单（明细）';

-- =============================================================
-- 回滚
-- =============================================================
-- DROP TABLE IF EXISTS `fruit_raw_material_receipt_item`;
-- DROP TABLE IF EXISTS `fruit_raw_material_receipt`;

-- ------------------------------------------------------------
-- 菜单：原料验收单（FE-2.2 使用）
-- 幂等：先删旧（子菜单+按钮）再插，重放安全
-- ------------------------------------------------------------
SET @topId := (SELECT id FROM system_menu WHERE path = '/fruit' AND type = 1 AND deleted = 0 LIMIT 1);
DELETE FROM `system_menu` WHERE `permission` LIKE 'fruit:raw-receipt:%';
DELETE FROM `system_menu` WHERE `parent_id` = @topId AND `type` = 2 AND `sort` = 15 AND `creator` = 'backend-dev';
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `updater`) VALUES ('原料验收单', '', 2, 15, @topId, 'raw-receipt', '', 'fruit/raw-receipt/index', 'RawReceipt', 0, b'1', b'1', b'1', 'backend-dev', 'backend-dev');
SET @parentId := LAST_INSERT_ID();
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `updater`) VALUES
('验收单查询', 'fruit:raw-receipt:query', 3, 1, @parentId, '', '', '', 0, b'1', b'1', b'1', 'backend-dev', 'backend-dev'),
('验收单创建', 'fruit:raw-receipt:create', 3, 2, @parentId, '', '', '', 0, b'1', b'1', b'1', 'backend-dev', 'backend-dev'),
('验收单更新', 'fruit:raw-receipt:update', 3, 3, @parentId, '', '', '', 0, b'1', b'1', b'1', 'backend-dev', 'backend-dev'),
('验收单删除', 'fruit:raw-receipt:delete', 3, 4, @parentId, '', '', '', 0, b'1', b'1', b'1', 'backend-dev', 'backend-dev'),
('验收单确认', 'fruit:raw-receipt:confirm', 3, 5, @parentId, '', '', '', 0, b'1', b'1', b'1', 'backend-dev', 'backend-dev'),
('验收单反确认', 'fruit:raw-receipt:cancel', 3, 6, @parentId, '', '', '', 0, b'1', b'1', b'1', 'backend-dev', 'backend-dev');

-- 菜单回滚：
-- DELETE FROM `system_menu` WHERE `permission` LIKE 'fruit:raw-receipt:%';
-- SET @topId := (SELECT id FROM system_menu WHERE path = '/fruit' AND type = 1 AND deleted = 0 LIMIT 1);
-- DELETE FROM `system_menu` WHERE `parent_id` = @topId AND `type` = 2 AND `sort` = 15 AND `creator` = 'backend-dev';
