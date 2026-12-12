-- =============================================================
-- BE-2.2 库存账本服务：inventory_balance + inventory_transaction
-- 日期：2026-12-12  执行人：backend-dev
-- 依据：docs/inventory-ledger.md（§1-6）+ docs/table-dictionary.md §2.10/2.11
-- 要点：
-- 1. 四维（product×batch×warehouse×location）一律 NOT NULL DEFAULT 0，0 哨兵（HIGH-1）
-- 2. 余额表物理删除：deleted 列仅存框架字段（MP 逻辑删除过滤需要），应用只做物理删除
--    （自定义 @Delete），uk_balance 不含 deleted，删除后唯一键可复用
-- 3. 流水是事实来源（INV-5），余额是派生缓存，可由流水重建
-- =============================================================

-- 1. 四维余额（缓存，派生数据）
CREATE TABLE `fruit_inventory_balance` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '编号',
  `product_id` BIGINT NOT NULL COMMENT '产品编号（原料/成品统一 SKU）',
  `batch_id` BIGINT NOT NULL DEFAULT 0 COMMENT '批次编号（0=无批次哨兵，HIGH-1）',
  `warehouse_id` BIGINT NOT NULL COMMENT '仓库编号',
  `location_id` BIGINT NOT NULL DEFAULT 0 COMMENT '库位编号（0=无库位哨兵，HIGH-1）',
  `quantity` DECIMAL(12,3) NOT NULL DEFAULT 0 COMMENT '余额（非负，INV-6）',
  `creator` VARCHAR(64) NULL DEFAULT '' COMMENT '创建者',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` VARCHAR(64) NULL DEFAULT '' COMMENT '更新者',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` BIT(1) NOT NULL DEFAULT b'0' COMMENT '是否删除（仅框架字段，应用不做逻辑删除）',
  `tenant_id` BIGINT NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_balance` (`tenant_id`, `product_id`, `batch_id`, `warehouse_id`, `location_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '库存四维余额（派生缓存）';

-- 2. 库存流水（事实来源，INV-5）
CREATE TABLE `fruit_inventory_transaction` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '编号',
  `transaction_no` VARCHAR(32) NOT NULL COMMENT '流水号',
  `transaction_type` VARCHAR(16) NOT NULL COMMENT '流水类型（IN/OUT/TRANSFER_IN/TRANSFER_OUT/ADJUST）',
  `biz_type` VARCHAR(32) NOT NULL COMMENT '业务类型字典（验收/投入/成品入库/销售出库/样品/领用/报废/调拨/盘盈盘亏）',
  `source_type` VARCHAR(32) NULL DEFAULT NULL COMMENT '来源单据类型（可追溯）',
  `source_id` BIGINT NULL DEFAULT NULL COMMENT '来源单据编号（可追溯）',
  `product_id` BIGINT NOT NULL COMMENT '产品编号',
  `batch_id` BIGINT NOT NULL DEFAULT 0 COMMENT '批次编号（0=无批次哨兵）',
  `warehouse_id` BIGINT NOT NULL COMMENT '仓库编号',
  `location_id` BIGINT NOT NULL DEFAULT 0 COMMENT '库位编号（0=无库位哨兵）',
  `quantity` DECIMAL(12,3) NOT NULL COMMENT '变动数量（正负）',
  `balance_after` DECIMAL(12,3) NOT NULL COMMENT '变动后余额（便于核对）',
  `occurred_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '发生时间',
  `creator` VARCHAR(64) NULL DEFAULT '' COMMENT '创建者',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` VARCHAR(64) NULL DEFAULT '' COMMENT '更新者',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` BIT(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` BIGINT NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_tx_dim` (`tenant_id`, `product_id`, `batch_id`, `warehouse_id`, `location_id`) USING BTREE,
  INDEX `idx_tx_source` (`source_type`, `source_id`) USING BTREE,
  INDEX `idx_tx_biz` (`biz_type`) USING BTREE,
  INDEX `idx_tx_time` (`occurred_at`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '库存流水（事实来源）';

-- =============================================================
-- 回滚
-- =============================================================
-- DROP TABLE IF EXISTS `fruit_inventory_transaction`;
-- DROP TABLE IF EXISTS `fruit_inventory_balance`;

-- ------------------------------------------------------------
-- 菜单：原料库存（余额+流水查询 + 变动/重建，FE-2.3 使用）
-- 幂等：先删旧（子菜单+按钮）再插，重放安全
-- [REVIEW-FIX MEDIUM-1] change/rebuild 独立权限点，不挂 query
-- ------------------------------------------------------------
SET @topId := (SELECT id FROM system_menu WHERE path = '/fruit' AND type = 1 AND deleted = 0 LIMIT 1);
DELETE FROM `system_menu` WHERE `permission` IN ('fruit:inventory:query', 'fruit:inventory:change', 'fruit:inventory:rebuild');
DELETE FROM `system_menu` WHERE `parent_id` = @topId AND `type` = 2 AND `sort` = 13 AND `creator` = 'backend-dev';
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `updater`) VALUES ('原料库存', '', 2, 13, @topId, 'inventory', '', 'fruit/inventory/index', 'Inventory', 0, b'1', b'1', b'1', 'backend-dev', 'backend-dev');
SET @parentId := LAST_INSERT_ID();
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `updater`) VALUES
('库存查询', 'fruit:inventory:query', 3, 1, @parentId, '', '', '', 0, b'1', b'1', b'1', 'backend-dev', 'backend-dev'),
('库存变动', 'fruit:inventory:change', 3, 2, @parentId, '', '', '', 0, b'1', b'1', b'1', 'backend-dev', 'backend-dev'),
('余额重建', 'fruit:inventory:rebuild', 3, 3, @parentId, '', '', '', 0, b'1', b'1', b'1', 'backend-dev', 'backend-dev');

-- 菜单回滚：
-- DELETE FROM `system_menu` WHERE `permission` LIKE 'fruit:inventory:%';
-- SET @topId := (SELECT id FROM system_menu WHERE path = '/fruit' AND type = 1 AND deleted = 0 LIMIT 1);
-- DELETE FROM `system_menu` WHERE `parent_id` = @topId AND `type` = 2 AND `sort` = 13 AND `creator` = 'backend-dev';
