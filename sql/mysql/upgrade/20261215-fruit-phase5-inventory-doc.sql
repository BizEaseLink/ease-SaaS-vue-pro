-- =============================================================
-- BE-5.1 阶段 5 成品与库存作业：8 张表 + 编码规则种子 + 菜单权限
-- 日期：2026-12-15  执行人：backend-dev
-- 依据：session-6-phase5-plan.md §2（表结构）+ §5（权限点）+ decisions.md D25-D28
-- 要点：
-- 1. 四类单据：成品入库/出库/调拨/盘点，每类头表+明细表，共 8 表
-- 2. 头表挂编码规则生成的单号（PRODUCT_INBOUND/PRODUCT_OUTBOUND/INVENTORY_TRANSFER/INVENTORY_CHECK）
-- 3. 明细存 product_id 快照（INV-25），不存分类值
-- 4. 成品入库明细 uk(tenant_id, inbound_id, product_id) 同单同产品不重复
-- 5. 出库明细存 batch_id（D25 FIFO 解析或人工选批）
-- 6. 盘点明细快照 system_quantity（盘点时账面），diff=实盘−账面
-- 7. 状态 DRAFT/CONFIRMED/CANCELLED；标准审计字段 + tenant_id + deleted
-- =============================================================

-- ------------------------------------------------------------
-- 1. 成品入库单（头）
-- ------------------------------------------------------------
CREATE TABLE `fruit_product_inbound` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '编号',
  `inbound_no` VARCHAR(32) NOT NULL COMMENT '入库单号（PRODUCT_INBOUND 编码规则生成，唯一）',
  `batch_id` BIGINT NOT NULL COMMENT '生产批次编号（单批次，INV-21）',
  `warehouse_id` BIGINT NOT NULL COMMENT '入库仓库编号（产品库 PRODUCT，INV-22）',
  `location_id` BIGINT NOT NULL COMMENT '入库库位编号（属于所选仓库，0=无库位哨兵）',
  `inbound_time` DATETIME NOT NULL COMMENT '入库时间（独立记录，D18，FIFO 依据）',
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
  UNIQUE INDEX `uk_inbound_no` (`tenant_id`, `inbound_no`) USING BTREE,
  INDEX `idx_batch` (`batch_id`) USING BTREE,
  INDEX `idx_warehouse` (`warehouse_id`) USING BTREE,
  INDEX `idx_inbound_time` (`inbound_time`) USING BTREE,
  INDEX `idx_status` (`status`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '成品入库单（头）';

-- ------------------------------------------------------------
-- 2. 成品入库明细
-- ------------------------------------------------------------
CREATE TABLE `fruit_product_inbound_item` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '编号',
  `inbound_id` BIGINT NOT NULL COMMENT '入库单头编号',
  `product_id` BIGINT NOT NULL COMMENT '产品快照编号（category=FINISHED，INV-24/25）',
  `quantity` DECIMAL(12,3) NOT NULL COMMENT '入库数量（kg，INV-26，>0）',
  `remark` VARCHAR(255) NULL DEFAULT NULL COMMENT '备注',
  `creator` VARCHAR(64) NULL DEFAULT '' COMMENT '创建者',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` VARCHAR(64) NULL DEFAULT '' COMMENT '更新者',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` BIT(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` BIGINT NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_inbound_product` (`tenant_id`, `inbound_id`, `product_id`) USING BTREE,
  INDEX `idx_item_product` (`product_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '成品入库明细';

-- ------------------------------------------------------------
-- 3. 成品出库单（头）
-- ------------------------------------------------------------
CREATE TABLE `fruit_product_outbound` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '编号',
  `outbound_no` VARCHAR(32) NOT NULL COMMENT '出库单号（PRODUCT_OUTBOUND 编码规则生成，唯一）',
  `warehouse_id` BIGINT NOT NULL COMMENT '出库仓库编号（产品库）',
  `location_id` BIGINT NOT NULL COMMENT '出库库位编号（属于所选仓库，0=无库位哨兵）',
  `outbound_time` DATETIME NOT NULL COMMENT '出库时间',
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
  UNIQUE INDEX `uk_outbound_no` (`tenant_id`, `outbound_no`) USING BTREE,
  INDEX `idx_warehouse` (`warehouse_id`) USING BTREE,
  INDEX `idx_outbound_time` (`outbound_time`) USING BTREE,
  INDEX `idx_status` (`status`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '成品出库单（头）';

-- ------------------------------------------------------------
-- 4. 成品出库明细（存实际出库 batch_id，D25）
-- ------------------------------------------------------------
CREATE TABLE `fruit_product_outbound_item` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '编号',
  `outbound_id` BIGINT NOT NULL COMMENT '出库单头编号',
  `product_id` BIGINT NOT NULL COMMENT '产品快照编号',
  `batch_id` BIGINT NOT NULL COMMENT '实际出库批次编号（FIFO 解析或人工选批，D25）',
  `quantity` DECIMAL(12,3) NOT NULL COMMENT '出库数量（kg，>0）',
  `remark` VARCHAR(255) NULL DEFAULT NULL COMMENT '备注',
  `creator` VARCHAR(64) NULL DEFAULT '' COMMENT '创建者',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` VARCHAR(64) NULL DEFAULT '' COMMENT '更新者',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` BIT(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` BIGINT NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_outbound_id` (`outbound_id`) USING BTREE,
  INDEX `idx_item_product` (`product_id`) USING BTREE,
  INDEX `idx_item_batch` (`batch_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '成品出库明细';

-- ------------------------------------------------------------
-- 5. 调拨单（头）
-- ------------------------------------------------------------
CREATE TABLE `fruit_inventory_transfer` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '编号',
  `transfer_no` VARCHAR(32) NOT NULL COMMENT '调拨单号（INVENTORY_TRANSFER 编码规则生成，唯一）',
  `from_warehouse_id` BIGINT NOT NULL COMMENT '调出仓库编号',
  `from_location_id` BIGINT NOT NULL COMMENT '调出库位编号（属于调出仓库，0=无库位哨兵）',
  `to_warehouse_id` BIGINT NOT NULL COMMENT '调入仓库编号',
  `to_location_id` BIGINT NOT NULL COMMENT '调入库位编号（属于调入仓库，0=无库位哨兵）',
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
  UNIQUE INDEX `uk_transfer_no` (`tenant_id`, `transfer_no`) USING BTREE,
  INDEX `idx_from_warehouse` (`from_warehouse_id`) USING BTREE,
  INDEX `idx_to_warehouse` (`to_warehouse_id`) USING BTREE,
  INDEX `idx_status` (`status`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '库存调拨单（头）';

-- ------------------------------------------------------------
-- 6. 调拨明细
-- ------------------------------------------------------------
CREATE TABLE `fruit_inventory_transfer_item` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '编号',
  `transfer_id` BIGINT NOT NULL COMMENT '调拨单头编号',
  `product_id` BIGINT NOT NULL COMMENT '产品快照编号',
  `batch_id` BIGINT NOT NULL COMMENT '批次编号',
  `quantity` DECIMAL(12,3) NOT NULL COMMENT '调拨数量（kg，>0）',
  `creator` VARCHAR(64) NULL DEFAULT '' COMMENT '创建者',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` VARCHAR(64) NULL DEFAULT '' COMMENT '更新者',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` BIT(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` BIGINT NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_transfer_id` (`transfer_id`) USING BTREE,
  INDEX `idx_item_product` (`product_id`) USING BTREE,
  INDEX `idx_item_batch` (`batch_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '库存调拨明细';

-- ------------------------------------------------------------
-- 7. 盘点单（头）
-- ------------------------------------------------------------
CREATE TABLE `fruit_inventory_check` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '编号',
  `check_no` VARCHAR(32) NOT NULL COMMENT '盘点单号（INVENTORY_CHECK 编码规则生成，唯一）',
  `warehouse_id` BIGINT NOT NULL COMMENT '盘点仓库编号',
  `check_time` DATETIME NOT NULL COMMENT '盘点时间',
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
  UNIQUE INDEX `uk_check_no` (`tenant_id`, `check_no`) USING BTREE,
  INDEX `idx_warehouse` (`warehouse_id`) USING BTREE,
  INDEX `idx_check_time` (`check_time`) USING BTREE,
  INDEX `idx_status` (`status`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '库存盘点单（头）';

-- ------------------------------------------------------------
-- 8. 盘点明细（快照系统账面数量）
-- ------------------------------------------------------------
CREATE TABLE `fruit_inventory_check_item` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '编号',
  `check_id` BIGINT NOT NULL COMMENT '盘点单头编号',
  `product_id` BIGINT NOT NULL COMMENT '产品快照编号',
  `batch_id` BIGINT NOT NULL COMMENT '批次编号',
  `location_id` BIGINT NOT NULL COMMENT '库位编号',
  `system_quantity` DECIMAL(12,3) NOT NULL COMMENT '系统账面数量（盘点时快照）',
  `actual_quantity` DECIMAL(12,3) NOT NULL COMMENT '实盘数量（>=0）',
  `diff_quantity` DECIMAL(12,3) NOT NULL COMMENT '差异 = 实盘 − 账面',
  `remark` VARCHAR(255) NULL DEFAULT NULL COMMENT '差异原因',
  `creator` VARCHAR(64) NULL DEFAULT '' COMMENT '创建者',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` VARCHAR(64) NULL DEFAULT '' COMMENT '更新者',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` BIT(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` BIGINT NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_check_id` (`check_id`) USING BTREE,
  INDEX `idx_item_product` (`product_id`) USING BTREE,
  INDEX `idx_item_batch` (`batch_id`) USING BTREE,
  INDEX `idx_item_location` (`location_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '库存盘点明细';

-- =============================================================
-- 编码规则种子（阶段 5 四类单据）
-- 幂等：先按 biz_type 删除再插入，重放安全
-- =============================================================
DELETE FROM `fruit_code_rule` WHERE `biz_type` IN
  ('PRODUCT_INBOUND', 'PRODUCT_OUTBOUND', 'INVENTORY_TRANSFER', 'INVENTORY_CHECK');
INSERT INTO `fruit_code_rule` (`biz_type`, `prefix`, `template`, `sn_type`, `sn_length`, `current_sn`, `last_reset_key`, `is_system`, `status`, `remark`, `creator`, `updater`, `tenant_id`) VALUES
('PRODUCT_INBOUND',    'PI',  'yyyymm', 2, 4, 0, '', 1, 0, '成品入库单编号，阶段 5 接入', 'backend-dev', 'backend-dev', 1),
('PRODUCT_OUTBOUND',   'PO',  'yyyymm', 2, 4, 0, '', 1, 0, '成品出库单编号，阶段 5 接入', 'backend-dev', 'backend-dev', 1),
('INVENTORY_TRANSFER', 'IT',  'yyyymm', 2, 4, 0, '', 1, 0, '库存调拨单编号，阶段 5 接入', 'backend-dev', 'backend-dev', 1),
('INVENTORY_CHECK',    'IC',  'yyyymm', 2, 4, 0, '', 1, 0, '库存盘点单编号，阶段 5 接入', 'backend-dev', 'backend-dev', 1);

-- =============================================================
-- 菜单与权限按钮（挂在顶级菜单「水果加工」/fruit 下）
-- 权限标识与 Controller @PreAuthorize 及前端 v-hasPermi 逐字对齐（KP-7）
-- 父菜单按 path 定位，重放安全
-- sort 顺延：生产记录 16、工资 17，成品入库 20、成品出库 21、调拨 22、盘点 23
-- =============================================================
SET @topId := (SELECT id FROM system_menu WHERE path = '/fruit' AND type = 1 AND deleted = 0 LIMIT 1);

-- 成品入库单
DELETE FROM `system_menu` WHERE `permission` LIKE 'fruit:product-inbound:%';
DELETE FROM `system_menu` WHERE `parent_id` = @topId AND `type` = 2 AND `sort` = 20 AND `creator` = 'backend-dev';
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `updater`) VALUES ('成品入库单', '', 2, 20, @topId, 'product-inbound', '', 'fruit/product-inbound/index', 'ProductInbound', 0, b'1', b'1', b'1', 'backend-dev', 'backend-dev');
SET @parentId := LAST_INSERT_ID();
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `updater`) VALUES
('入库查询', 'fruit:product-inbound:query',  3, 1, @parentId, '', '', '', 0, b'1', b'1', b'1', 'backend-dev', 'backend-dev'),
('入库创建', 'fruit:product-inbound:create', 3, 2, @parentId, '', '', '', 0, b'1', b'1', b'1', 'backend-dev', 'backend-dev'),
('入库更新', 'fruit:product-inbound:update', 3, 3, @parentId, '', '', '', 0, b'1', b'1', b'1', 'backend-dev', 'backend-dev'),
('入库删除', 'fruit:product-inbound:delete', 3, 4, @parentId, '', '', '', 0, b'1', b'1', b'1', 'backend-dev', 'backend-dev'),
('入库确认', 'fruit:product-inbound:confirm', 3, 5, @parentId, '', '', '', 0, b'1', b'1', b'1', 'backend-dev', 'backend-dev'),
('入库反确认', 'fruit:product-inbound:cancel', 3, 6, @parentId, '', '', '', 0, b'1', b'1', b'1', 'backend-dev', 'backend-dev');

-- 成品出库单
DELETE FROM `system_menu` WHERE `permission` LIKE 'fruit:product-outbound:%';
DELETE FROM `system_menu` WHERE `parent_id` = @topId AND `type` = 2 AND `sort` = 21 AND `creator` = 'backend-dev';
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `updater`) VALUES ('成品出库单', '', 2, 21, @topId, 'product-outbound', '', 'fruit/product-outbound/index', 'ProductOutbound', 0, b'1', b'1', b'1', 'backend-dev', 'backend-dev');
SET @parentId := LAST_INSERT_ID();
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `updater`) VALUES
('出库查询', 'fruit:product-outbound:query',  3, 1, @parentId, '', '', '', 0, b'1', b'1', b'1', 'backend-dev', 'backend-dev'),
('出库创建', 'fruit:product-outbound:create', 3, 2, @parentId, '', '', '', 0, b'1', b'1', b'1', 'backend-dev', 'backend-dev'),
('出库更新', 'fruit:product-outbound:update', 3, 3, @parentId, '', '', '', 0, b'1', b'1', b'1', 'backend-dev', 'backend-dev'),
('出库删除', 'fruit:product-outbound:delete', 3, 4, @parentId, '', '', '', 0, b'1', b'1', b'1', 'backend-dev', 'backend-dev'),
('出库确认', 'fruit:product-outbound:confirm', 3, 5, @parentId, '', '', '', 0, b'1', b'1', b'1', 'backend-dev', 'backend-dev'),
('出库反确认', 'fruit:product-outbound:cancel', 3, 6, @parentId, '', '', '', 0, b'1', b'1', b'1', 'backend-dev', 'backend-dev');

-- 调拨单
DELETE FROM `system_menu` WHERE `permission` LIKE 'fruit:inventory-transfer:%';
DELETE FROM `system_menu` WHERE `parent_id` = @topId AND `type` = 2 AND `sort` = 22 AND `creator` = 'backend-dev';
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `updater`) VALUES ('库存调拨单', '', 2, 22, @topId, 'inventory-transfer', '', 'fruit/inventory-transfer/index', 'InventoryTransfer', 0, b'1', b'1', b'1', 'backend-dev', 'backend-dev');
SET @parentId := LAST_INSERT_ID();
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `updater`) VALUES
('调拨查询', 'fruit:inventory-transfer:query',  3, 1, @parentId, '', '', '', 0, b'1', b'1', b'1', 'backend-dev', 'backend-dev'),
('调拨创建', 'fruit:inventory-transfer:create', 3, 2, @parentId, '', '', '', 0, b'1', b'1', b'1', 'backend-dev', 'backend-dev'),
('调拨更新', 'fruit:inventory-transfer:update', 3, 3, @parentId, '', '', '', 0, b'1', b'1', b'1', 'backend-dev', 'backend-dev'),
('调拨删除', 'fruit:inventory-transfer:delete', 3, 4, @parentId, '', '', '', 0, b'1', b'1', b'1', 'backend-dev', 'backend-dev'),
('调拨确认', 'fruit:inventory-transfer:confirm', 3, 5, @parentId, '', '', '', 0, b'1', b'1', b'1', 'backend-dev', 'backend-dev'),
('调拨反确认', 'fruit:inventory-transfer:cancel', 3, 6, @parentId, '', '', '', 0, b'1', b'1', b'1', 'backend-dev', 'backend-dev');

-- 盘点单
DELETE FROM `system_menu` WHERE `permission` LIKE 'fruit:inventory-check:%';
DELETE FROM `system_menu` WHERE `parent_id` = @topId AND `type` = 2 AND `sort` = 23 AND `creator` = 'backend-dev';
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `updater`) VALUES ('库存盘点单', '', 2, 23, @topId, 'inventory-check', '', 'fruit/inventory-check/index', 'InventoryCheck', 0, b'1', b'1', b'1', 'backend-dev', 'backend-dev');
SET @parentId := LAST_INSERT_ID();
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `updater`) VALUES
('盘点查询', 'fruit:inventory-check:query',  3, 1, @parentId, '', '', '', 0, b'1', b'1', b'1', 'backend-dev', 'backend-dev'),
('盘点创建', 'fruit:inventory-check:create', 3, 2, @parentId, '', '', '', 0, b'1', b'1', b'1', 'backend-dev', 'backend-dev'),
('盘点更新', 'fruit:inventory-check:update', 3, 3, @parentId, '', '', '', 0, b'1', b'1', b'1', 'backend-dev', 'backend-dev'),
('盘点删除', 'fruit:inventory-check:delete', 3, 4, @parentId, '', '', '', 0, b'1', b'1', b'1', 'backend-dev', 'backend-dev'),
('盘点确认', 'fruit:inventory-check:confirm', 3, 5, @parentId, '', '', '', 0, b'1', b'1', b'1', 'backend-dev', 'backend-dev'),
('盘点反确认', 'fruit:inventory-check:cancel', 3, 6, @parentId, '', '', '', 0, b'1', b'1', b'1', 'backend-dev', 'backend-dev');

-- =============================================================
-- 回滚
-- =============================================================
-- 1. 菜单回滚
-- DELETE FROM `system_menu` WHERE `permission` LIKE 'fruit:product-inbound:%';
-- DELETE FROM `system_menu` WHERE `permission` LIKE 'fruit:product-outbound:%';
-- DELETE FROM `system_menu` WHERE `permission` LIKE 'fruit:inventory-transfer:%';
-- DELETE FROM `system_menu` WHERE `permission` LIKE 'fruit:inventory-check:%';
-- SET @topId := (SELECT id FROM system_menu WHERE path = '/fruit' AND type = 1 AND deleted = 0 LIMIT 1);
-- DELETE FROM `system_menu` WHERE `parent_id` = @topId AND `type` = 2 AND `sort` IN (20,21,22,23) AND `creator` = 'backend-dev';
-- 2. 编码规则种子回滚
-- DELETE FROM `fruit_code_rule` WHERE `biz_type` IN ('PRODUCT_INBOUND','PRODUCT_OUTBOUND','INVENTORY_TRANSFER','INVENTORY_CHECK');
-- 3. 表回滚
-- DROP TABLE IF EXISTS `fruit_inventory_check_item`;
-- DROP TABLE IF EXISTS `fruit_inventory_check`;
-- DROP TABLE IF EXISTS `fruit_inventory_transfer_item`;
-- DROP TABLE IF EXISTS `fruit_inventory_transfer`;
-- DROP TABLE IF EXISTS `fruit_product_outbound_item`;
-- DROP TABLE IF EXISTS `fruit_product_outbound`;
-- DROP TABLE IF EXISTS `fruit_product_inbound_item`;
-- DROP TABLE IF EXISTS `fruit_product_inbound`;
