-- =============================================================
-- BE-6.1 阶段 6 销售、收款与售后：12 张表 + 编码规则种子 + 菜单权限
-- 日期：2026-12-16  执行人：backend-dev
-- 依据：session-7-phase6-plan.md §2（表结构）+ §5（权限点）+ decisions.md D29-D32
-- 要点：
-- 1. 七类单据：销售订单/发货单/收款单/索赔单/索赔付款/折让单/退货单（7 头表 + 4 明细表 + 1 应收 = 12 表）
-- 2. 头表挂编码规则生成的单号（SALES_ORDER/SALES_DELIVERY/CUSTOMER_RECEIPT/CLAIM/CLAIM_PAYMENT/SALES_DISCOUNT/SALES_RETURN）
-- 3. 金额一律 DECIMAL(14,2)，重量 DECIMAL(12,3)，单价 DECIMAL(12,4)（INV-1）
-- 4. 明细存 product_id 快照（INV-25），发货/退货明细存 batch_id（FIFO/追溯）
-- 5. 应收记录：original/discounted/adjusted/allocated/balance 五金额字段，余额=原始−折让−调整−核销（INV-16）
-- 6. 状态 DRAFT/CONFIRMED/CANCELLED；应收状态 OPEN/PARTIAL/FULLY_SETTLED
-- 7. 标准审计字段 + tenant_id + deleted
-- =============================================================

-- ------------------------------------------------------------
-- 1. 销售订单（头）
-- ------------------------------------------------------------
CREATE TABLE `fruit_sales_order` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '编号',
  `order_no` VARCHAR(32) NOT NULL COMMENT '订单号（SALES_ORDER 编码规则生成，唯一）',
  `customer_id` BIGINT NOT NULL COMMENT '客户编号（fruit_customer）',
  `order_time` DATETIME NOT NULL COMMENT '下单时间',
  `order_amount` DECIMAL(14,2) NOT NULL DEFAULT 0 COMMENT '订单总金额（由明细汇总，confirm 时重算）',
  `status` VARCHAR(16) NOT NULL DEFAULT 'DRAFT' COMMENT '状态（DRAFT/CONFIRMED/CANCELLED）',
  `confirm_user` VARCHAR(64) NULL DEFAULT NULL COMMENT '确认人',
  `confirm_time` DATETIME NULL DEFAULT NULL COMMENT '确认时间',
  `cancel_reason` VARCHAR(255) NULL DEFAULT NULL COMMENT '取消原因',
  `remark` VARCHAR(255) NULL DEFAULT NULL COMMENT '备注',
  `creator` VARCHAR(64) NULL DEFAULT '' COMMENT '创建者',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` VARCHAR(64) NULL DEFAULT '' COMMENT '更新者',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` BIT(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` BIGINT NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_order_no` (`tenant_id`, `order_no`) USING BTREE,
  INDEX `idx_customer` (`customer_id`) USING BTREE,
  INDEX `idx_order_time` (`order_time`) USING BTREE,
  INDEX `idx_status` (`status`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '销售订单（头）';

-- ------------------------------------------------------------
-- 2. 销售订单明细
-- ------------------------------------------------------------
CREATE TABLE `fruit_sales_order_item` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '编号',
  `order_id` BIGINT NOT NULL COMMENT '订单头编号',
  `product_id` BIGINT NOT NULL COMMENT '产品快照编号（category=FINISHED，INV-24/25）',
  `quantity` DECIMAL(12,3) NOT NULL COMMENT '数量（kg，INV-26，>0）',
  `unit_price` DECIMAL(12,4) NOT NULL COMMENT '单价（元/kg，手工录入，D30）',
  `amount` DECIMAL(14,2) NOT NULL COMMENT '金额 = quantity × unit_price',
  `delivered_quantity` DECIMAL(12,3) NOT NULL DEFAULT 0 COMMENT '已发货数量（累计，防超发）',
  `remark` VARCHAR(255) NULL DEFAULT NULL COMMENT '备注',
  `creator` VARCHAR(64) NULL DEFAULT '' COMMENT '创建者',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` VARCHAR(64) NULL DEFAULT '' COMMENT '更新者',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` BIT(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` BIGINT NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_order_product` (`tenant_id`, `order_id`, `product_id`) USING BTREE,
  INDEX `idx_order_id` (`order_id`) USING BTREE,
  INDEX `idx_item_product` (`product_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '销售订单明细';

-- ------------------------------------------------------------
-- 3. 发货单（头）（D29：销售发货与成品出库合并为发货单）
-- ------------------------------------------------------------
CREATE TABLE `fruit_sales_delivery` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '编号',
  `delivery_no` VARCHAR(32) NOT NULL COMMENT '发货单号（SALES_DELIVERY 编码规则生成，唯一）',
  `order_id` BIGINT NOT NULL COMMENT '关联销售订单编号',
  `customer_id` BIGINT NOT NULL COMMENT '客户快照编号',
  `warehouse_id` BIGINT NOT NULL COMMENT '出库仓库编号（产品库 PRODUCT，INV-22）',
  `location_id` BIGINT NOT NULL COMMENT '出库库位编号（属于所选仓库，0=无库位哨兵）',
  `delivery_time` DATETIME NOT NULL COMMENT '发货时间',
  `total_amount` DECIMAL(14,2) NOT NULL DEFAULT 0 COMMENT '本次发货金额（明细汇总）',
  `status` VARCHAR(16) NOT NULL DEFAULT 'DRAFT' COMMENT '状态（DRAFT/CONFIRMED/CANCELLED）',
  `confirm_user` VARCHAR(64) NULL DEFAULT NULL COMMENT '确认人',
  `confirm_time` DATETIME NULL DEFAULT NULL COMMENT '确认时间',
  `cancel_reason` VARCHAR(255) NULL DEFAULT NULL COMMENT '反确认原因',
  `remark` VARCHAR(255) NULL DEFAULT NULL COMMENT '备注',
  `creator` VARCHAR(64) NULL DEFAULT '' COMMENT '创建者',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` VARCHAR(64) NULL DEFAULT '' COMMENT '更新者',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` BIT(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` BIGINT NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_delivery_no` (`tenant_id`, `delivery_no`) USING BTREE,
  INDEX `idx_order_id` (`order_id`) USING BTREE,
  INDEX `idx_customer` (`customer_id`) USING BTREE,
  INDEX `idx_warehouse` (`warehouse_id`) USING BTREE,
  INDEX `idx_delivery_time` (`delivery_time`) USING BTREE,
  INDEX `idx_status` (`status`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '销售发货单（头）';

-- ------------------------------------------------------------
-- 4. 发货明细（存实际出库 batch_id，D25）
-- ------------------------------------------------------------
CREATE TABLE `fruit_sales_delivery_item` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '编号',
  `delivery_id` BIGINT NOT NULL COMMENT '发货单头编号',
  `product_id` BIGINT NOT NULL COMMENT '产品快照编号',
  `batch_id` BIGINT NOT NULL COMMENT '实际出库批次编号（FIFO 解析或人工选批，D25）',
  `quantity` DECIMAL(12,3) NOT NULL COMMENT '发货数量（kg，>0）',
  `unit_price` DECIMAL(12,4) NOT NULL COMMENT '单价快照（取订单明细单价，INV 快照口径）',
  `amount` DECIMAL(14,2) NOT NULL COMMENT '金额 = quantity × unit_price',
  `creator` VARCHAR(64) NULL DEFAULT '' COMMENT '创建者',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` VARCHAR(64) NULL DEFAULT '' COMMENT '更新者',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` BIT(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` BIGINT NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_delivery_product` (`tenant_id`, `delivery_id`, `product_id`) USING BTREE,
  INDEX `idx_delivery_id` (`delivery_id`) USING BTREE,
  INDEX `idx_item_product` (`product_id`) USING BTREE,
  INDEX `idx_item_batch` (`batch_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '销售发货明细';

-- ------------------------------------------------------------
-- 5. 应收记录（一发货单对应一应收，INV-16）
-- ------------------------------------------------------------
CREATE TABLE `fruit_accounts_receivable` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '编号',
  `ar_no` VARCHAR(32) NOT NULL COMMENT '应收单号（AR- 前缀自动生成）',
  `delivery_id` BIGINT NOT NULL COMMENT '来源发货单编号（一单对应一条应收来源）',
  `customer_id` BIGINT NOT NULL COMMENT '客户快照编号',
  `original_amount` DECIMAL(14,2) NOT NULL DEFAULT 0 COMMENT '原始应收金额（= 发货金额，INV-16 口径基础）',
  `discounted_amount` DECIMAL(14,2) NOT NULL DEFAULT 0 COMMENT '已确认折让合计',
  `adjusted_amount` DECIMAL(14,2) NOT NULL DEFAULT 0 COMMENT '已确认应收调整（退货等冲减）合计',
  `allocated_amount` DECIMAL(14,2) NOT NULL DEFAULT 0 COMMENT '已核销收款合计',
  `balance_amount` DECIMAL(14,2) NOT NULL DEFAULT 0 COMMENT '应收余额 = 原始 − 折让 − 调整 − 核销',
  `status` VARCHAR(16) NOT NULL DEFAULT 'OPEN' COMMENT '状态（OPEN/PARTIAL/FULLY_SETTLED）',
  `creator` VARCHAR(64) NULL DEFAULT '' COMMENT '创建者',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` VARCHAR(64) NULL DEFAULT '' COMMENT '更新者',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` BIT(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` BIGINT NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_delivery_id` (`tenant_id`, `delivery_id`) USING BTREE,
  UNIQUE INDEX `uk_ar_no` (`tenant_id`, `ar_no`) USING BTREE,
  INDEX `idx_customer` (`customer_id`) USING BTREE,
  INDEX `idx_status` (`status`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '应收记录';

-- ------------------------------------------------------------
-- 6. 客户收款单（头）
-- ------------------------------------------------------------
CREATE TABLE `fruit_customer_receipt` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '编号',
  `receipt_no` VARCHAR(32) NOT NULL COMMENT '收款单号（CUSTOMER_RECEIPT 编码规则生成，唯一）',
  `customer_id` BIGINT NOT NULL COMMENT '客户编号',
  `receipt_amount` DECIMAL(14,2) NOT NULL COMMENT '实收金额',
  `receipt_time` DATETIME NOT NULL COMMENT '收款时间',
  `allocated_amount` DECIMAL(14,2) NOT NULL DEFAULT 0 COMMENT '已核销分配合计（≤ 实收）',
  `status` VARCHAR(16) NOT NULL DEFAULT 'DRAFT' COMMENT '状态（DRAFT/CONFIRMED/CANCELLED）',
  `confirm_user` VARCHAR(64) NULL DEFAULT NULL COMMENT '确认人',
  `confirm_time` DATETIME NULL DEFAULT NULL COMMENT '确认时间',
  `cancel_reason` VARCHAR(255) NULL DEFAULT NULL COMMENT '反确认原因',
  `remark` VARCHAR(255) NULL DEFAULT NULL COMMENT '备注',
  `creator` VARCHAR(64) NULL DEFAULT '' COMMENT '创建者',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` VARCHAR(64) NULL DEFAULT '' COMMENT '更新者',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` BIT(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` BIGINT NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_receipt_no` (`tenant_id`, `receipt_no`) USING BTREE,
  INDEX `idx_customer` (`customer_id`) USING BTREE,
  INDEX `idx_receipt_time` (`receipt_time`) USING BTREE,
  INDEX `idx_status` (`status`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '客户收款单（头）';

-- ------------------------------------------------------------
-- 7. 收款核销分配（一收一应收一行，不重复核销行）
-- ------------------------------------------------------------
CREATE TABLE `fruit_receipt_allocation` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '编号',
  `receipt_id` BIGINT NOT NULL COMMENT '收款单编号',
  `receivable_id` BIGINT NOT NULL COMMENT '应收单编号',
  `allocated_amount` DECIMAL(14,2) NOT NULL COMMENT '本次核销金额（≤ 该应收可核销余额）',
  `creator` VARCHAR(64) NULL DEFAULT '' COMMENT '创建者',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` VARCHAR(64) NULL DEFAULT '' COMMENT '更新者',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` BIT(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` BIGINT NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_receipt_receivable` (`tenant_id`, `receipt_id`, `receivable_id`) USING BTREE,
  INDEX `idx_receipt_id` (`receipt_id`) USING BTREE,
  INDEX `idx_receivable_id` (`receivable_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '收款核销分配';

-- ------------------------------------------------------------
-- 8. 客户质量索赔单（头）
-- ------------------------------------------------------------
CREATE TABLE `fruit_claim` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '编号',
  `claim_no` VARCHAR(32) NOT NULL COMMENT '索赔单号（CLAIM 编码规则生成，唯一）',
  `customer_id` BIGINT NOT NULL COMMENT '客户编号',
  `order_id` BIGINT NULL DEFAULT NULL COMMENT '关联订单编号（可空）',
  `delivery_id` BIGINT NULL DEFAULT NULL COMMENT '关联发货单编号（可空）',
  `product_id` BIGINT NULL DEFAULT NULL COMMENT '产品编号（可空）',
  `batch_id` BIGINT NULL DEFAULT NULL COMMENT '批次编号（可空）',
  `reason` VARCHAR(500) NULL DEFAULT NULL COMMENT '问题原因',
  `claim_amount` DECIMAL(14,2) NOT NULL COMMENT '索赔金额',
  `handle_type` VARCHAR(32) NOT NULL COMMENT '处理方式（字典：单独赔偿/冲减应收等）',
  `status` VARCHAR(16) NOT NULL DEFAULT 'DRAFT' COMMENT '状态（DRAFT/CONFIRMED/CANCELLED）',
  `confirm_user` VARCHAR(64) NULL DEFAULT NULL COMMENT '确认人',
  `confirm_time` DATETIME NULL DEFAULT NULL COMMENT '确认时间',
  `evidence_url` VARCHAR(500) NULL DEFAULT NULL COMMENT '证据附件',
  `remark` VARCHAR(255) NULL DEFAULT NULL COMMENT '备注',
  `creator` VARCHAR(64) NULL DEFAULT '' COMMENT '创建者',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` VARCHAR(64) NULL DEFAULT '' COMMENT '更新者',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` BIT(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` BIGINT NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_claim_no` (`tenant_id`, `claim_no`) USING BTREE,
  INDEX `idx_customer` (`customer_id`) USING BTREE,
  INDEX `idx_order_id` (`order_id`) USING BTREE,
  INDEX `idx_delivery_id` (`delivery_id`) USING BTREE,
  INDEX `idx_status` (`status`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '客户质量索赔单（头）';

-- ------------------------------------------------------------
-- 9. 索赔赔偿付款（独立记录，不冲应收，INV-10）
-- ------------------------------------------------------------
CREATE TABLE `fruit_claim_payment` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '编号',
  `payment_no` VARCHAR(32) NOT NULL COMMENT '付款单号（CLAIM_PAYMENT 编码规则生成，唯一）',
  `claim_id` BIGINT NOT NULL COMMENT '关联索赔单编号',
  `payment_amount` DECIMAL(14,2) NOT NULL COMMENT '实际付款金额',
  `payment_time` DATETIME NOT NULL COMMENT '付款时间',
  `pay_method` VARCHAR(32) NULL DEFAULT NULL COMMENT '付款方式（字典）',
  `remark` VARCHAR(255) NULL DEFAULT NULL COMMENT '备注',
  `creator` VARCHAR(64) NULL DEFAULT '' COMMENT '创建者',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` VARCHAR(64) NULL DEFAULT '' COMMENT '更新者',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` BIT(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` BIGINT NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_payment_no` (`tenant_id`, `payment_no`) USING BTREE,
  INDEX `idx_claim_id` (`claim_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '索赔赔偿付款';

-- ------------------------------------------------------------
-- 10. 销售折让单（头）（confirm 更新应收 discounted_amount，INV-10）
-- ------------------------------------------------------------
CREATE TABLE `fruit_sales_discount` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '编号',
  `discount_no` VARCHAR(32) NOT NULL COMMENT '折让单号（SALES_DISCOUNT 编码规则生成，唯一）',
  `customer_id` BIGINT NOT NULL COMMENT '客户编号',
  `delivery_id` BIGINT NOT NULL COMMENT '关联发货单编号（→ 应收）',
  `discount_amount` DECIMAL(14,2) NOT NULL COMMENT '折让金额',
  `reason` VARCHAR(500) NULL DEFAULT NULL COMMENT '折让原因',
  `status` VARCHAR(16) NOT NULL DEFAULT 'DRAFT' COMMENT '状态（DRAFT/CONFIRMED/CANCELLED）',
  `confirm_user` VARCHAR(64) NULL DEFAULT NULL COMMENT '确认人',
  `confirm_time` DATETIME NULL DEFAULT NULL COMMENT '确认时间',
  `creator` VARCHAR(64) NULL DEFAULT '' COMMENT '创建者',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` VARCHAR(64) NULL DEFAULT '' COMMENT '更新者',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` BIT(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` BIGINT NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_discount_no` (`tenant_id`, `discount_no`) USING BTREE,
  INDEX `idx_customer` (`customer_id`) USING BTREE,
  INDEX `idx_delivery_id` (`delivery_id`) USING BTREE,
  INDEX `idx_status` (`status`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '销售折让单（头）';

-- ------------------------------------------------------------
-- 11. 退货单（头）（confirm 库存回流 + 应收调整，INV-11）
-- ------------------------------------------------------------
CREATE TABLE `fruit_sales_return` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '编号',
  `return_no` VARCHAR(32) NOT NULL COMMENT '退货单号（SALES_RETURN 编码规则生成，唯一）',
  `customer_id` BIGINT NOT NULL COMMENT '客户编号',
  `delivery_id` BIGINT NOT NULL COMMENT '关联原发货单编号',
  `warehouse_id` BIGINT NOT NULL COMMENT '退货入库仓库编号（产品库 PRODUCT）',
  `location_id` BIGINT NOT NULL COMMENT '退货入库库位编号（属于所选仓库，0=无库位哨兵）',
  `return_amount` DECIMAL(14,2) NOT NULL DEFAULT 0 COMMENT '退货金额（应收调整金额）',
  `return_time` DATETIME NOT NULL COMMENT '退货时间',
  `status` VARCHAR(16) NOT NULL DEFAULT 'DRAFT' COMMENT '状态（DRAFT/CONFIRMED/CANCELLED）',
  `confirm_user` VARCHAR(64) NULL DEFAULT NULL COMMENT '确认人',
  `confirm_time` DATETIME NULL DEFAULT NULL COMMENT '确认时间',
  `cancel_reason` VARCHAR(255) NULL DEFAULT NULL COMMENT '反确认原因',
  `remark` VARCHAR(255) NULL DEFAULT NULL COMMENT '备注',
  `creator` VARCHAR(64) NULL DEFAULT '' COMMENT '创建者',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` VARCHAR(64) NULL DEFAULT '' COMMENT '更新者',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` BIT(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` BIGINT NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_return_no` (`tenant_id`, `return_no`) USING BTREE,
  INDEX `idx_customer` (`customer_id`) USING BTREE,
  INDEX `idx_delivery_id` (`delivery_id`) USING BTREE,
  INDEX `idx_warehouse` (`warehouse_id`) USING BTREE,
  INDEX `idx_return_time` (`return_time`) USING BTREE,
  INDEX `idx_status` (`status`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '销售退货单（头）';

-- ------------------------------------------------------------
-- 12. 退货明细（沿用原发货批次，追溯）
-- ------------------------------------------------------------
CREATE TABLE `fruit_sales_return_item` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '编号',
  `return_id` BIGINT NOT NULL COMMENT '退货单头编号',
  `product_id` BIGINT NOT NULL COMMENT '产品快照编号',
  `batch_id` BIGINT NOT NULL COMMENT '退货回库批次编号（沿用原发货批次，追溯）',
  `quantity` DECIMAL(12,3) NOT NULL COMMENT '退货数量（kg，>0）',
  `unit_price` DECIMAL(12,4) NOT NULL COMMENT '单价快照（取原发货明细单价）',
  `amount` DECIMAL(14,2) NOT NULL COMMENT '金额 = quantity × unit_price',
  `creator` VARCHAR(64) NULL DEFAULT '' COMMENT '创建者',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` VARCHAR(64) NULL DEFAULT '' COMMENT '更新者',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` BIT(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` BIGINT NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_return_product` (`tenant_id`, `return_id`, `product_id`) USING BTREE,
  INDEX `idx_return_id` (`return_id`) USING BTREE,
  INDEX `idx_item_product` (`product_id`) USING BTREE,
  INDEX `idx_item_batch` (`batch_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '销售退货明细';

-- =============================================================
-- 编码规则种子（阶段 6 七类单据）
-- 幂等：先按 biz_type 删除再插入，重放安全
-- 注意：发货单用 SALES_DELIVERY（规划文件口径），与已有 DELIVERY_ORDER 并存
-- =============================================================
DELETE FROM `fruit_code_rule` WHERE `biz_type` IN
  ('SALES_ORDER', 'SALES_DELIVERY', 'CUSTOMER_RECEIPT', 'CLAIM', 'CLAIM_PAYMENT', 'SALES_DISCOUNT', 'SALES_RETURN');
INSERT INTO `fruit_code_rule` (`biz_type`, `prefix`, `template`, `sn_type`, `sn_length`, `current_sn`, `last_reset_key`, `is_system`, `status`, `remark`, `creator`, `updater`, `tenant_id`) VALUES
('SALES_ORDER',       'SO',  'yyyymm', 2, 4, 0, '', 1, 0, '销售订单编号，阶段 6 接入', 'backend-dev', 'backend-dev', 1),
('SALES_DELIVERY',    'SD',  'yyyymm', 2, 4, 0, '', 1, 0, '发货单编号，阶段 6 接入', 'backend-dev', 'backend-dev', 1),
('CUSTOMER_RECEIPT',  'CR',  'yyyymm', 2, 4, 0, '', 1, 0, '收款单编号，阶段 6 接入', 'backend-dev', 'backend-dev', 1),
('CLAIM',             'CL',  'yyyymm', 2, 4, 0, '', 1, 0, '索赔单编号，阶段 6 接入', 'backend-dev', 'backend-dev', 1),
('CLAIM_PAYMENT',     'CP',  'yyyymm', 2, 4, 0, '', 1, 0, '索赔付款单编号，阶段 6 接入', 'backend-dev', 'backend-dev', 1),
('SALES_DISCOUNT',    'DK',  'yyyymm', 2, 4, 0, '', 1, 0, '销售折让单编号，阶段 6 接入', 'backend-dev', 'backend-dev', 1),
('SALES_RETURN',      'RT',  'yyyymm', 2, 4, 0, '', 1, 0, '退货单编号，阶段 6 接入', 'backend-dev', 'backend-dev', 1);

-- =============================================================
-- 菜单与权限按钮（挂在顶级菜单「水果加工」/fruit 下）
-- 权限标识与 Controller @PreAuthorize 及前端 v-hasPermi 逐字对齐（KP-7）
-- 父菜单按 path 定位，重放安全
-- sort 顺延：阶段 5 盘点 23，阶段 6 从 24 起
-- =============================================================
SET @topId := (SELECT id FROM system_menu WHERE path = '/fruit' AND type = 1 AND deleted = 0 LIMIT 1);

-- 销售订单
DELETE FROM `system_menu` WHERE `permission` LIKE 'fruit:sales-order:%';
DELETE FROM `system_menu` WHERE `parent_id` = @topId AND `type` = 2 AND `sort` = 24 AND `creator` = 'backend-dev';
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `updater`) VALUES ('销售订单', '', 2, 24, @topId, 'sales-order', '', 'fruit/sales-order/index', 'SalesOrder', 0, b'1', b'1', b'1', 'backend-dev', 'backend-dev');
SET @parentId := LAST_INSERT_ID();
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `updater`) VALUES
('销售订单查询', 'fruit:sales-order:query',  3, 1, @parentId, '', '', '', 0, b'1', b'1', b'1', 'backend-dev', 'backend-dev'),
('销售订单创建', 'fruit:sales-order:create', 3, 2, @parentId, '', '', '', 0, b'1', b'1', b'1', 'backend-dev', 'backend-dev'),
('销售订单更新', 'fruit:sales-order:update', 3, 3, @parentId, '', '', '', 0, b'1', b'1', b'1', 'backend-dev', 'backend-dev'),
('销售订单删除', 'fruit:sales-order:delete', 3, 4, @parentId, '', '', '', 0, b'1', b'1', b'1', 'backend-dev', 'backend-dev'),
('销售订单确认', 'fruit:sales-order:confirm', 3, 5, @parentId, '', '', '', 0, b'1', b'1', b'1', 'backend-dev', 'backend-dev'),
('销售订单取消', 'fruit:sales-order:cancel', 3, 6, @parentId, '', '', '', 0, b'1', b'1', b'1', 'backend-dev', 'backend-dev');

-- 发货单
DELETE FROM `system_menu` WHERE `permission` LIKE 'fruit:sales-delivery:%';
DELETE FROM `system_menu` WHERE `parent_id` = @topId AND `type` = 2 AND `sort` = 25 AND `creator` = 'backend-dev';
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `updater`) VALUES ('发货单', '', 2, 25, @topId, 'sales-delivery', '', 'fruit/delivery-order/index', 'SalesDelivery', 0, b'1', b'1', b'1', 'backend-dev', 'backend-dev');
SET @parentId := LAST_INSERT_ID();
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `updater`) VALUES
('发货查询', 'fruit:sales-delivery:query',  3, 1, @parentId, '', '', '', 0, b'1', b'1', b'1', 'backend-dev', 'backend-dev'),
('发货创建', 'fruit:sales-delivery:create', 3, 2, @parentId, '', '', '', 0, b'1', b'1', b'1', 'backend-dev', 'backend-dev'),
('发货更新', 'fruit:sales-delivery:update', 3, 3, @parentId, '', '', '', 0, b'1', b'1', b'1', 'backend-dev', 'backend-dev'),
('发货删除', 'fruit:sales-delivery:delete', 3, 4, @parentId, '', '', '', 0, b'1', b'1', b'1', 'backend-dev', 'backend-dev'),
('发货确认', 'fruit:sales-delivery:confirm', 3, 5, @parentId, '', '', '', 0, b'1', b'1', b'1', 'backend-dev', 'backend-dev'),
('发货反确认', 'fruit:sales-delivery:cancel', 3, 6, @parentId, '', '', '', 0, b'1', b'1', b'1', 'backend-dev', 'backend-dev');

-- 收款核销
DELETE FROM `system_menu` WHERE `permission` LIKE 'fruit:customer-receipt:%';
DELETE FROM `system_menu` WHERE `parent_id` = @topId AND `type` = 2 AND `sort` = 26 AND `creator` = 'backend-dev';
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `updater`) VALUES ('收款核销', '', 2, 26, @topId, 'customer-receipt', '', 'fruit/customer-receipt/index', 'CustomerReceipt', 0, b'1', b'1', b'1', 'backend-dev', 'backend-dev');
SET @parentId := LAST_INSERT_ID();
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `updater`) VALUES
('收款查询', 'fruit:customer-receipt:query',  3, 1, @parentId, '', '', '', 0, b'1', b'1', b'1', 'backend-dev', 'backend-dev'),
('收款创建', 'fruit:customer-receipt:create', 3, 2, @parentId, '', '', '', 0, b'1', b'1', b'1', 'backend-dev', 'backend-dev'),
('收款更新', 'fruit:customer-receipt:update', 3, 3, @parentId, '', '', '', 0, b'1', b'1', b'1', 'backend-dev', 'backend-dev'),
('收款删除', 'fruit:customer-receipt:delete', 3, 4, @parentId, '', '', '', 0, b'1', b'1', b'1', 'backend-dev', 'backend-dev'),
('收款确认', 'fruit:customer-receipt:confirm', 3, 5, @parentId, '', '', '', 0, b'1', b'1', b'1', 'backend-dev', 'backend-dev'),
('收款反确认', 'fruit:customer-receipt:cancel', 3, 6, @parentId, '', '', '', 0, b'1', b'1', b'1', 'backend-dev', 'backend-dev'),
('收款核销', 'fruit:customer-receipt:allocate', 3, 7, @parentId, '', '', '', 0, b'1', b'1', b'1', 'backend-dev', 'backend-dev');

-- 索赔单
DELETE FROM `system_menu` WHERE `permission` LIKE 'fruit:claim:%';
DELETE FROM `system_menu` WHERE `parent_id` = @topId AND `type` = 2 AND `sort` = 27 AND `creator` = 'backend-dev';
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `updater`) VALUES ('索赔管理', '', 2, 27, @topId, 'claim', '', 'fruit/claim-discount/index', 'Claim', 0, b'1', b'1', b'1', 'backend-dev', 'backend-dev');
SET @parentId := LAST_INSERT_ID();
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `updater`) VALUES
('索赔查询', 'fruit:claim:query',  3, 1, @parentId, '', '', '', 0, b'1', b'1', b'1', 'backend-dev', 'backend-dev'),
('索赔创建', 'fruit:claim:create', 3, 2, @parentId, '', '', '', 0, b'1', b'1', b'1', 'backend-dev', 'backend-dev'),
('索赔更新', 'fruit:claim:update', 3, 3, @parentId, '', '', '', 0, b'1', b'1', b'1', 'backend-dev', 'backend-dev'),
('索赔删除', 'fruit:claim:delete', 3, 4, @parentId, '', '', '', 0, b'1', b'1', b'1', 'backend-dev', 'backend-dev'),
('索赔确认', 'fruit:claim:confirm', 3, 5, @parentId, '', '', '', 0, b'1', b'1', b'1', 'backend-dev', 'backend-dev'),
('索赔取消', 'fruit:claim:cancel', 3, 6, @parentId, '', '', '', 0, b'1', b'1', b'1', 'backend-dev', 'backend-dev'),
('索赔付款', 'fruit:claim:payment', 3, 7, @parentId, '', '', '', 0, b'1', b'1', b'1', 'backend-dev', 'backend-dev');

-- 销售折让
DELETE FROM `system_menu` WHERE `permission` LIKE 'fruit:sales-discount:%';
DELETE FROM `system_menu` WHERE `parent_id` = @topId AND `type` = 2 AND `sort` = 28 AND `creator` = 'backend-dev';
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `updater`) VALUES ('销售折让', '', 2, 28, @topId, 'sales-discount', '', 'fruit/claim-discount/index', 'SalesDiscount', 0, b'1', b'1', b'1', 'backend-dev', 'backend-dev');
SET @parentId := LAST_INSERT_ID();
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `updater`) VALUES
('折让查询', 'fruit:sales-discount:query',  3, 1, @parentId, '', '', '', 0, b'1', b'1', b'1', 'backend-dev', 'backend-dev'),
('折让创建', 'fruit:sales-discount:create', 3, 2, @parentId, '', '', '', 0, b'1', b'1', b'1', 'backend-dev', 'backend-dev'),
('折让更新', 'fruit:sales-discount:update', 3, 3, @parentId, '', '', '', 0, b'1', b'1', b'1', 'backend-dev', 'backend-dev'),
('折让删除', 'fruit:sales-discount:delete', 3, 4, @parentId, '', '', '', 0, b'1', b'1', b'1', 'backend-dev', 'backend-dev'),
('折让确认', 'fruit:sales-discount:confirm', 3, 5, @parentId, '', '', '', 0, b'1', b'1', b'1', 'backend-dev', 'backend-dev'),
('折让取消', 'fruit:sales-discount:cancel', 3, 6, @parentId, '', '', '', 0, b'1', b'1', b'1', 'backend-dev', 'backend-dev');

-- 退货单
DELETE FROM `system_menu` WHERE `permission` LIKE 'fruit:sales-return:%';
DELETE FROM `system_menu` WHERE `parent_id` = @topId AND `type` = 2 AND `sort` = 29 AND `creator` = 'backend-dev';
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `updater`) VALUES ('退货管理', '', 2, 29, @topId, 'sales-return', '', 'fruit/sales-return/index', 'SalesReturn', 0, b'1', b'1', b'1', 'backend-dev', 'backend-dev');
SET @parentId := LAST_INSERT_ID();
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `updater`) VALUES
('退货查询', 'fruit:sales-return:query',  3, 1, @parentId, '', '', '', 0, b'1', b'1', b'1', 'backend-dev', 'backend-dev'),
('退货创建', 'fruit:sales-return:create', 3, 2, @parentId, '', '', '', 0, b'1', b'1', b'1', 'backend-dev', 'backend-dev'),
('退货更新', 'fruit:sales-return:update', 3, 3, @parentId, '', '', '', 0, b'1', b'1', b'1', 'backend-dev', 'backend-dev'),
('退货删除', 'fruit:sales-return:delete', 3, 4, @parentId, '', '', '', 0, b'1', b'1', b'1', 'backend-dev', 'backend-dev'),
('退货确认', 'fruit:sales-return:confirm', 3, 5, @parentId, '', '', '', 0, b'1', b'1', b'1', 'backend-dev', 'backend-dev'),
('退货反确认', 'fruit:sales-return:cancel', 3, 6, @parentId, '', '', '', 0, b'1', b'1', b'1', 'backend-dev', 'backend-dev');

-- 应收查询
DELETE FROM `system_menu` WHERE `permission` LIKE 'fruit:accounts-receivable:%';
DELETE FROM `system_menu` WHERE `parent_id` = @topId AND `type` = 2 AND `sort` = 30 AND `creator` = 'backend-dev';
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `updater`) VALUES ('应收查询', '', 2, 30, @topId, 'accounts-receivable', '', 'fruit/accounts-receivable/index', 'AccountsReceivable', 0, b'1', b'1', b'1', 'backend-dev', 'backend-dev');
SET @parentId := LAST_INSERT_ID();
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `updater`) VALUES
('应收查询', 'fruit:accounts-receivable:query', 3, 1, @parentId, '', '', '', 0, b'1', b'1', b'1', 'backend-dev', 'backend-dev'),
('应收金额查询', 'fruit:accounts-receivable:query-amount', 3, 2, @parentId, '', '', '', 0, b'1', b'1', b'1', 'backend-dev', 'backend-dev');

-- =============================================================
-- 回滚
-- =============================================================
-- 1. 菜单回滚
-- DELETE FROM `system_menu` WHERE `permission` LIKE 'fruit:sales-order:%';
-- DELETE FROM `system_menu` WHERE `permission` LIKE 'fruit:sales-delivery:%';
-- DELETE FROM `system_menu` WHERE `permission` LIKE 'fruit:customer-receipt:%';
-- DELETE FROM `system_menu` WHERE `permission` LIKE 'fruit:claim:%';
-- DELETE FROM `system_menu` WHERE `permission` LIKE 'fruit:sales-discount:%';
-- DELETE FROM `system_menu` WHERE `permission` LIKE 'fruit:sales-return:%';
-- DELETE FROM `system_menu` WHERE `permission` LIKE 'fruit:accounts-receivable:%';
-- SET @topId := (SELECT id FROM system_menu WHERE path = '/fruit' AND type = 1 AND deleted = 0 LIMIT 1);
-- DELETE FROM `system_menu` WHERE `parent_id` = @topId AND `type` = 2 AND `sort` IN (24,25,26,27,28,29,30) AND `creator` = 'backend-dev';
-- 2. 编码规则种子回滚
-- DELETE FROM `fruit_code_rule` WHERE `biz_type` IN ('SALES_ORDER','SALES_DELIVERY','CUSTOMER_RECEIPT','CLAIM','CLAIM_PAYMENT','SALES_DISCOUNT','SALES_RETURN');
-- 3. 表回滚
-- DROP TABLE IF EXISTS `fruit_sales_return_item`;
-- DROP TABLE IF EXISTS `fruit_sales_return`;
-- DROP TABLE IF EXISTS `fruit_sales_discount`;
-- DROP TABLE IF EXISTS `fruit_claim_payment`;
-- DROP TABLE IF EXISTS `fruit_claim`;
-- DROP TABLE IF EXISTS `fruit_receipt_allocation`;
-- DROP TABLE IF EXISTS `fruit_customer_receipt`;
-- DROP TABLE IF EXISTS `fruit_accounts_receivable`;
-- DROP TABLE IF EXISTS `fruit_sales_delivery_item`;
-- DROP TABLE IF EXISTS `fruit_sales_delivery`;
-- DROP TABLE IF EXISTS `fruit_sales_order_item`;
-- DROP TABLE IF EXISTS `fruit_sales_order`;
