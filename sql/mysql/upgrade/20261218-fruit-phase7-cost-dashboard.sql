-- =============================================================
-- BE-7.1 阶段 7 成本与经营看板：2 张表 + 菜单权限
-- 日期：2026-12-18  执行人：backend-dev
-- 依据：session-8-phase7-plan.md §4（表结构）+ §7（权限点）+ decisions.md D34-D37
-- 要点：
-- 1. fruit_batch_cost_record：批次成本归集快照（原料全额 D34 + 计件已结算），uk(tenant_id,batch_id,cost_type,source_id)
-- 2. fruit_sales_cost_detail：销售出库成本快照（发货 confirm 写快照 D37），uk(tenant_id,delivery_item_id)
-- 3. 金额 DECIMAL(14,2)、重量 DECIMAL(12,3)、单价 DECIMAL(12,4)（INV-1）
-- 4. calc_status：ESTIMATED（已核算）/ PENDING（待核算，INV-4 不得伪造 0）
-- 5. rule_version 快照：一期固定 "v1.0"，规则版本变更不改历史快照（INV-16）
-- 6. 标准审计字段 + tenant_id + deleted
-- =============================================================

-- ------------------------------------------------------------
-- 1. 批次成本归集快照
-- ------------------------------------------------------------
CREATE TABLE `fruit_batch_cost_record` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '编号',
  `batch_id` BIGINT NOT NULL COMMENT '生产批次编号（fruit_production_batch）',
  `cost_type` VARCHAR(16) NOT NULL COMMENT '成本类型（RAW_MATERIAL 原料 / LABOR 计件工资）',
  `amount` DECIMAL(14,2) NOT NULL COMMENT '金额（原料=验收单采购金额全额，计件=已结算明细金额）',
  `source_type` VARCHAR(32) NOT NULL COMMENT '来源单据类型（RECEIPT 验收单 / PAYROLL 计件明细）',
  `source_id` BIGINT NOT NULL COMMENT '来源单据编号（验收单 id / 计件明细 id）',
  `rule_version` VARCHAR(16) NOT NULL DEFAULT 'v1.0' COMMENT '规则版本（快照，INV-16）',
  `calc_time` DATETIME NOT NULL COMMENT '计算时间',
  `calc_status` VARCHAR(16) NOT NULL DEFAULT 'ESTIMATED' COMMENT '核算状态（ESTIMATED 已核算 / PENDING 待核算，INV-4）',
  `creator` VARCHAR(64) NULL DEFAULT '' COMMENT '创建者',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` VARCHAR(64) NULL DEFAULT '' COMMENT '更新者',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` BIT(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` BIGINT NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_batch_cost_source` (`tenant_id`, `batch_id`, `cost_type`, `source_id`) USING BTREE,
  INDEX `idx_batch_id` (`batch_id`) USING BTREE,
  INDEX `idx_calc_status` (`calc_status`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '批次成本归集快照';

-- ------------------------------------------------------------
-- 2. 销售出库成本快照
-- ------------------------------------------------------------
CREATE TABLE `fruit_sales_cost_detail` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '编号',
  `delivery_item_id` BIGINT NOT NULL COMMENT '发货单明细编号（fruit_sales_delivery_item，uk 唯一）',
  `delivery_id` BIGINT NOT NULL COMMENT '发货单头编号（fruit_sales_delivery，便于按单过滤）',
  `batch_id` BIGINT NOT NULL COMMENT '出库批次编号',
  `product_id` BIGINT NOT NULL COMMENT '产品快照编号',
  `sold_weight` DECIMAL(12,3) NOT NULL COMMENT '销售出库重量（kg，INV-26）',
  `unit_cost` DECIMAL(12,4) NULL DEFAULT NULL COMMENT '估算单位成本（元/kg，PENDING 时为 null，INV-4）',
  `cost_amount` DECIMAL(14,2) NULL DEFAULT NULL COMMENT '估算成本金额（PENDING 时为 null，INV-4）',
  `calc_status` VARCHAR(16) NOT NULL DEFAULT 'PENDING' COMMENT '核算状态（ESTIMATED 已核算 / PENDING 待核算）',
  `recalc_time` DATETIME NULL DEFAULT NULL COMMENT '重算时间（待核算转正时更新，D37）',
  `creator` VARCHAR(64) NULL DEFAULT '' COMMENT '创建者',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` VARCHAR(64) NULL DEFAULT '' COMMENT '更新者',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` BIT(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` BIGINT NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_delivery_item` (`tenant_id`, `delivery_item_id`) USING BTREE,
  INDEX `idx_delivery_id` (`delivery_id`) USING BTREE,
  INDEX `idx_batch_id` (`batch_id`) USING BTREE,
  INDEX `idx_calc_status` (`calc_status`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '销售出库成本快照';

-- ------------------------------------------------------------
-- 3. 菜单与权限按钮（挂在顶级菜单「水果加工」/fruit 下）
-- 权限标识与 Controller @PreAuthorize 及前端 v-hasPermi 逐字对齐（KP-7）
-- 父菜单按 path 定位，重放安全
-- ------------------------------------------------------------
SET @topId := (SELECT id FROM system_menu WHERE path = '/fruit' AND type = 1 AND deleted = 0 LIMIT 1);

-- 批次成本（sort=30，紧随阶段6退货管理 sort=29）
DELETE FROM `system_menu` WHERE `permission` LIKE 'fruit:batch-cost:%';
DELETE FROM `system_menu` WHERE `parent_id` = @topId AND `type` = 2 AND `sort` = 30 AND `creator` = 'backend-dev';
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `updater`) VALUES ('批次成本', '', 2, 30, @topId, 'batch-cost', '', 'fruit/batch-cost/index', 'BatchCost', 0, b'1', b'1', b'1', 'backend-dev', 'backend-dev');
SET @parentId := LAST_INSERT_ID();
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `updater`) VALUES
('批次成本查询', 'fruit:batch-cost:query',     3, 1, @parentId, '', '', '', 0, b'1', b'1', b'1', 'backend-dev', 'backend-dev'),
('批次成本计算', 'fruit:batch-cost:calculate', 3, 2, @parentId, '', '', '', 0, b'1', b'1', b'1', 'backend-dev', 'backend-dev');

-- 销售成本（sort=31）
DELETE FROM `system_menu` WHERE `permission` LIKE 'fruit:sales-cost:%';
DELETE FROM `system_menu` WHERE `parent_id` = @topId AND `type` = 2 AND `sort` = 31 AND `creator` = 'backend-dev';
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `updater`) VALUES ('销售成本', '', 2, 31, @topId, 'sales-cost', '', 'fruit/sales-cost/index', 'SalesCost', 0, b'1', b'1', b'1', 'backend-dev', 'backend-dev');
SET @parentId := LAST_INSERT_ID();
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `updater`) VALUES
('销售成本查询', 'fruit:sales-cost:query', 3, 1, @parentId, '', '', '', 0, b'1', b'1', b'1', 'backend-dev', 'backend-dev');

-- 经营看板（sort=32）
DELETE FROM `system_menu` WHERE `permission` LIKE 'fruit:dashboard:%';
DELETE FROM `system_menu` WHERE `permission` LIKE 'fruit:cost:%';
DELETE FROM `system_menu` WHERE `parent_id` = @topId AND `type` = 2 AND `sort` = 32 AND `creator` = 'backend-dev';
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `updater`) VALUES ('经营看板', '', 2, 32, @topId, 'dashboard', '', 'fruit/dashboard/index', 'Dashboard', 0, b'1', b'1', b'1', 'backend-dev', 'backend-dev');
SET @parentId := LAST_INSERT_ID();
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `updater`) VALUES
('看板查询',      'fruit:dashboard:query',    3, 1, @parentId, '', '', '', 0, b'1', b'1', b'1', 'backend-dev', 'backend-dev'),
('成本查询',      'fruit:cost:query',         3, 2, @parentId, '', '', '', 0, b'1', b'1', b'1', 'backend-dev', 'backend-dev'),
('成本金额查询',  'fruit:cost:query-amount',  3, 3, @parentId, '', '', '', 0, b'1', b'1', b'1', 'backend-dev', 'backend-dev');

-- =============================================================
-- 回滚
-- =============================================================
-- 1. 删除菜单与权限点（按 sort + creator 定位，重放安全）
DELETE FROM `system_menu` WHERE `permission` LIKE 'fruit:batch-cost:%';
DELETE FROM `system_menu` WHERE `permission` LIKE 'fruit:sales-cost:%';
DELETE FROM `system_menu` WHERE `permission` LIKE 'fruit:dashboard:%';
DELETE FROM `system_menu` WHERE `permission` LIKE 'fruit:cost:%';
DELETE FROM `system_menu` WHERE `parent_id` = @topId AND `type` = 2 AND `sort` IN (30, 31, 32) AND `creator` = 'backend-dev';
-- 2. 删表（谨慎：表内为成本快照数据，非业务主数据；回滚前确认无依赖）
-- DROP TABLE IF EXISTS `fruit_sales_cost_detail`;
-- DROP TABLE IF EXISTS `fruit_batch_cost_record`;
