-- =============================================================
-- BE-3 第一批：基础资料 8 表建表（fruit_type / supplier / customer /
--   employee / warehouse / warehouse_location / product / process_type）
-- 日期：2026-12-12  执行人：backend-dev
-- 依据：docs/table-dictionary.md §0/§2/§3 + V2 需求 §9.2/§9.3/§13.1
--
-- 约定说明：
-- 1. 所有业务表前缀 fruit_（table-dictionary §0）
-- 2. 公共字段对齐 yudao TenantBaseDO（id/tenant_id/creator/updater/
--    create_time/update_time/deleted）
-- 3. status 语义按 yudao 框架 CommonStatusEnum：0=开启 1=停用
--    （table-dictionary §2 写的"0 停用 1 启用"与框架冲突，以框架为准，
--     已在 findings 记录并通知 team-lead 修文档）
-- 4. 防重复唯一索引按 INV §0.3 落库：unique(tenant_id, code)
--    注意：与逻辑删除 bit 有已知冲突（docs §4 待确认项），基础资料
--    删除场景由 Service 校验兜底，后续统一处理
-- =============================================================

-- 1. 水果品种
CREATE TABLE `fruit_type` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '编号',
  `code` VARCHAR(32) NOT NULL DEFAULT '' COMMENT '品种编码',
  `name` VARCHAR(64) NOT NULL DEFAULT '' COMMENT '品种名称（如 菠萝/芒果）',
  `batch_interval_days` INT NOT NULL DEFAULT 2 COMMENT '批次推荐间隔天数（自然日，INV-12 可配置）',
  `status` TINYINT NOT NULL DEFAULT 0 COMMENT '状态（0开启 1停用）',
  `remark` VARCHAR(255) NULL DEFAULT NULL COMMENT '备注',
  `creator` VARCHAR(64) NULL DEFAULT '' COMMENT '创建者',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` VARCHAR(64) NULL DEFAULT '' COMMENT '更新者',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` BIT(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` BIGINT NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_fruit_type_code` (`tenant_id`, `code`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '水果品种';

-- 2. 供应商
CREATE TABLE `fruit_supplier` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '编号',
  `code` VARCHAR(32) NOT NULL DEFAULT '' COMMENT '供应商编码',
  `name` VARCHAR(64) NOT NULL DEFAULT '' COMMENT '供应商名称',
  `contact_name` VARCHAR(32) NULL DEFAULT NULL COMMENT '联系人',
  `contact_mobile` VARCHAR(20) NULL DEFAULT NULL COMMENT '联系电话',
  `status` TINYINT NOT NULL DEFAULT 0 COMMENT '状态（0开启 1停用）',
  `remark` VARCHAR(255) NULL DEFAULT NULL COMMENT '备注',
  `creator` VARCHAR(64) NULL DEFAULT '' COMMENT '创建者',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` VARCHAR(64) NULL DEFAULT '' COMMENT '更新者',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` BIT(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` BIGINT NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_supplier_code` (`tenant_id`, `code`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '供应商';

-- 3. 客户
CREATE TABLE `fruit_customer` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '编号',
  `code` VARCHAR(32) NOT NULL DEFAULT '' COMMENT '客户编码',
  `name` VARCHAR(64) NOT NULL DEFAULT '' COMMENT '客户名称',
  `contact_name` VARCHAR(32) NULL DEFAULT NULL COMMENT '联系人',
  `contact_mobile` VARCHAR(20) NULL DEFAULT NULL COMMENT '联系电话',
  `address` VARCHAR(255) NULL DEFAULT NULL COMMENT '地址',
  `status` TINYINT NOT NULL DEFAULT 0 COMMENT '状态（0开启 1停用）',
  `remark` VARCHAR(255) NULL DEFAULT NULL COMMENT '备注',
  `creator` VARCHAR(64) NULL DEFAULT '' COMMENT '创建者',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` VARCHAR(64) NULL DEFAULT '' COMMENT '更新者',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` BIT(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` BIGINT NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_customer_code` (`tenant_id`, `code`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '客户';

-- 4. 员工档案（不登录，table-dictionary 2.2）
CREATE TABLE `fruit_employee` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '编号',
  `code` VARCHAR(32) NOT NULL DEFAULT '' COMMENT '员工编码',
  `name` VARCHAR(64) NOT NULL DEFAULT '' COMMENT '员工姓名',
  `mobile` VARCHAR(20) NULL DEFAULT NULL COMMENT '手机号',
  `status` TINYINT NOT NULL DEFAULT 0 COMMENT '状态（0开启 1停用；停用不影响历史工资）',
  `remark` VARCHAR(255) NULL DEFAULT NULL COMMENT '备注',
  `creator` VARCHAR(64) NULL DEFAULT '' COMMENT '创建者',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` VARCHAR(64) NULL DEFAULT '' COMMENT '更新者',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` BIT(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` BIGINT NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_employee_code` (`tenant_id`, `code`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '员工档案（不登录）';

-- 5. 仓库
CREATE TABLE `fruit_warehouse` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '编号',
  `code` VARCHAR(32) NOT NULL DEFAULT '' COMMENT '仓库编码',
  `name` VARCHAR(64) NOT NULL DEFAULT '' COMMENT '仓库名称（如 成品仓/原料仓）',
  `sort` INT NOT NULL DEFAULT 0 COMMENT '显示顺序',
  `status` TINYINT NOT NULL DEFAULT 0 COMMENT '状态（0开启 1停用）',
  `remark` VARCHAR(255) NULL DEFAULT NULL COMMENT '备注',
  `creator` VARCHAR(64) NULL DEFAULT '' COMMENT '创建者',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` VARCHAR(64) NULL DEFAULT '' COMMENT '更新者',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` BIT(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` BIGINT NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_warehouse_code` (`tenant_id`, `code`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '仓库';

-- 6. 库位/冰库分区（V2 §9.3：库位挂在仓库下，Tag 不入主数据）
CREATE TABLE `fruit_warehouse_location` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '编号',
  `warehouse_id` BIGINT NOT NULL COMMENT '仓库编号（fruit_warehouse.id）',
  `code` VARCHAR(32) NOT NULL DEFAULT '' COMMENT '库位编码（仓库内唯一）',
  `name` VARCHAR(64) NOT NULL DEFAULT '' COMMENT '库位名称（如 一号冰库 A 区）',
  `sort` INT NOT NULL DEFAULT 0 COMMENT '显示顺序',
  `status` TINYINT NOT NULL DEFAULT 0 COMMENT '状态（0开启 1停用）',
  `remark` VARCHAR(255) NULL DEFAULT NULL COMMENT '备注',
  `creator` VARCHAR(64) NULL DEFAULT '' COMMENT '创建者',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` VARCHAR(64) NULL DEFAULT '' COMMENT '更新者',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` BIT(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` BIGINT NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_location_code` (`tenant_id`, `warehouse_id`, `code`) USING BTREE,
  INDEX `idx_location_warehouse` (`warehouse_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '库位/冰库分区';

-- 7. 产品 SKU（实际经营组合，不自动笛卡尔积，table-dictionary 2.3）
CREATE TABLE `fruit_product` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '编号',
  `code` VARCHAR(32) NOT NULL DEFAULT '' COMMENT '产品编码',
  `name` VARCHAR(128) NOT NULL DEFAULT '' COMMENT '产品名称（实际经营组合）',
  `fruit_type_id` BIGINT NOT NULL COMMENT '水果品种编号（fruit_type.id）',
  `attr_value_ids` VARCHAR(255) NULL DEFAULT NULL COMMENT '属性值组合（逗号分隔属性值 id，管理员手工组合）',
  `unit` VARCHAR(16) NULL DEFAULT NULL COMMENT '计量单位（如 kg）',
  `is_raw_material` BIT(1) NOT NULL DEFAULT b'0' COMMENT '是否原料 SKU（1是 0否）',
  `status` TINYINT NOT NULL DEFAULT 0 COMMENT '状态（0开启 1停用）',
  `remark` VARCHAR(255) NULL DEFAULT NULL COMMENT '备注',
  `creator` VARCHAR(64) NULL DEFAULT '' COMMENT '创建者',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` VARCHAR(64) NULL DEFAULT '' COMMENT '更新者',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` BIT(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` BIGINT NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_product_code` (`tenant_id`, `code`) USING BTREE,
  INDEX `idx_product_fruit_type` (`fruit_type_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '产品 SKU';

-- 8. 工序字典（一期仅 PEEL_CORE 去皮去心，INV-14）
CREATE TABLE `fruit_process_type` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '编号',
  `code` VARCHAR(32) NOT NULL DEFAULT '' COMMENT '工序编码（如 PEEL_CORE）',
  `name` VARCHAR(64) NOT NULL DEFAULT '' COMMENT '工序名称（如 去皮去心）',
  `sort` INT NOT NULL DEFAULT 0 COMMENT '显示顺序',
  `status` TINYINT NOT NULL DEFAULT 0 COMMENT '状态（0开启 1停用）',
  `remark` VARCHAR(255) NULL DEFAULT NULL COMMENT '备注',
  `creator` VARCHAR(64) NULL DEFAULT '' COMMENT '创建者',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` VARCHAR(64) NULL DEFAULT '' COMMENT '更新者',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` BIT(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` BIGINT NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_process_type_code` (`tenant_id`, `code`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '工序字典';

-- 初始数据：工序 PEEL_CORE（INV-14：去皮+去心合并为一个工序）
INSERT INTO `fruit_process_type` (`code`, `name`, `sort`, `status`, `creator`, `updater`, `tenant_id`)
VALUES ('PEEL_CORE', '去皮去心', 0, 0, 'backend-dev', 'backend-dev', 1);

-- =============================================================
-- 回滚（全部表均为新建，无存量数据，直接 DROP）
-- =============================================================
-- DROP TABLE IF EXISTS `fruit_type`;
-- DROP TABLE IF EXISTS `fruit_supplier`;
-- DROP TABLE IF EXISTS `fruit_customer`;
-- DROP TABLE IF EXISTS `fruit_employee`;
-- DROP TABLE IF EXISTS `fruit_warehouse`;
-- DROP TABLE IF EXISTS `fruit_warehouse_location`;
-- DROP TABLE IF EXISTS `fruit_product`;
-- DROP TABLE IF EXISTS `fruit_process_type`;

-- =============================================================
-- 顶级菜单「水果加工」（BE-3；codegen 各表菜单 SQL 将挂在它下面）
-- =============================================================
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `updater`)
VALUES ('水果加工', '', 1, 10, 0, '/fruit', 'fa:leaf', NULL, NULL, 0, b'1', b'1', b'1', 'backend-dev', 'backend-dev');

-- 回滚补充：
-- DELETE FROM `system_menu` WHERE `path` = '/fruit' AND `type` = 1 AND `creator` = 'backend-dev';

-- =============================================================
-- 基础资料 8 表菜单与权限按钮（BE-3；挂在顶级菜单「水果加工」下）
-- 权限点 fruit:<module>:<action>，对齐 docs/api-contracts.md
-- [REVIEW-FIX LOW-1] 父菜单 id 不再硬编码，按 path 定位（重放安全）
-- =============================================================
SET @topId := (SELECT id FROM system_menu WHERE path = '/fruit' AND type = 1 AND deleted = 0 LIMIT 1);
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `updater`) VALUES ('水果品种管理', '', 2, 1, @topId, 'fruit-type', '', 'fruit/fruit-type/index', 'FruitType', 0, b'1', b'1', b'1', 'backend-dev', 'backend-dev');
SET @parentId := LAST_INSERT_ID();
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `updater`) VALUES ('水果品种查询', 'fruit:fruit-type:query', 3, 1, @parentId, '', '', '', 0, b'1', b'1', b'1', 'backend-dev', 'backend-dev');
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `updater`) VALUES ('水果品种创建', 'fruit:fruit-type:create', 3, 2, @parentId, '', '', '', 0, b'1', b'1', b'1', 'backend-dev', 'backend-dev');
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `updater`) VALUES ('水果品种更新', 'fruit:fruit-type:update', 3, 3, @parentId, '', '', '', 0, b'1', b'1', b'1', 'backend-dev', 'backend-dev');
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `updater`) VALUES ('水果品种删除', 'fruit:fruit-type:delete', 3, 4, @parentId, '', '', '', 0, b'1', b'1', b'1', 'backend-dev', 'backend-dev');
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `updater`) VALUES ('水果品种导出', 'fruit:fruit-type:export', 3, 5, @parentId, '', '', '', 0, b'1', b'1', b'1', 'backend-dev', 'backend-dev');

INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `updater`) VALUES ('供应商管理', '', 2, 2, @topId, 'supplier', '', 'fruit/supplier/index', 'Supplier', 0, b'1', b'1', b'1', 'backend-dev', 'backend-dev');
SET @parentId := LAST_INSERT_ID();
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `updater`) VALUES ('供应商查询', 'fruit:supplier:query', 3, 1, @parentId, '', '', '', 0, b'1', b'1', b'1', 'backend-dev', 'backend-dev');
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `updater`) VALUES ('供应商创建', 'fruit:supplier:create', 3, 2, @parentId, '', '', '', 0, b'1', b'1', b'1', 'backend-dev', 'backend-dev');
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `updater`) VALUES ('供应商更新', 'fruit:supplier:update', 3, 3, @parentId, '', '', '', 0, b'1', b'1', b'1', 'backend-dev', 'backend-dev');
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `updater`) VALUES ('供应商删除', 'fruit:supplier:delete', 3, 4, @parentId, '', '', '', 0, b'1', b'1', b'1', 'backend-dev', 'backend-dev');
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `updater`) VALUES ('供应商导出', 'fruit:supplier:export', 3, 5, @parentId, '', '', '', 0, b'1', b'1', b'1', 'backend-dev', 'backend-dev');

INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `updater`) VALUES ('客户管理', '', 2, 3, @topId, 'customer', '', 'fruit/customer/index', 'Customer', 0, b'1', b'1', b'1', 'backend-dev', 'backend-dev');
SET @parentId := LAST_INSERT_ID();
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `updater`) VALUES ('客户查询', 'fruit:customer:query', 3, 1, @parentId, '', '', '', 0, b'1', b'1', b'1', 'backend-dev', 'backend-dev');
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `updater`) VALUES ('客户创建', 'fruit:customer:create', 3, 2, @parentId, '', '', '', 0, b'1', b'1', b'1', 'backend-dev', 'backend-dev');
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `updater`) VALUES ('客户更新', 'fruit:customer:update', 3, 3, @parentId, '', '', '', 0, b'1', b'1', b'1', 'backend-dev', 'backend-dev');
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `updater`) VALUES ('客户删除', 'fruit:customer:delete', 3, 4, @parentId, '', '', '', 0, b'1', b'1', b'1', 'backend-dev', 'backend-dev');
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `updater`) VALUES ('客户导出', 'fruit:customer:export', 3, 5, @parentId, '', '', '', 0, b'1', b'1', b'1', 'backend-dev', 'backend-dev');

INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `updater`) VALUES ('员工管理', '', 2, 4, @topId, 'employee', '', 'fruit/employee/index', 'Employee', 0, b'1', b'1', b'1', 'backend-dev', 'backend-dev');
SET @parentId := LAST_INSERT_ID();
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `updater`) VALUES ('员工查询', 'fruit:employee:query', 3, 1, @parentId, '', '', '', 0, b'1', b'1', b'1', 'backend-dev', 'backend-dev');
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `updater`) VALUES ('员工创建', 'fruit:employee:create', 3, 2, @parentId, '', '', '', 0, b'1', b'1', b'1', 'backend-dev', 'backend-dev');
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `updater`) VALUES ('员工更新', 'fruit:employee:update', 3, 3, @parentId, '', '', '', 0, b'1', b'1', b'1', 'backend-dev', 'backend-dev');
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `updater`) VALUES ('员工删除', 'fruit:employee:delete', 3, 4, @parentId, '', '', '', 0, b'1', b'1', b'1', 'backend-dev', 'backend-dev');
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `updater`) VALUES ('员工导出', 'fruit:employee:export', 3, 5, @parentId, '', '', '', 0, b'1', b'1', b'1', 'backend-dev', 'backend-dev');

INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `updater`) VALUES ('仓库管理', '', 2, 5, @topId, 'warehouse', '', 'fruit/warehouse/index', 'Warehouse', 0, b'1', b'1', b'1', 'backend-dev', 'backend-dev');
SET @parentId := LAST_INSERT_ID();
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `updater`) VALUES ('仓库查询', 'fruit:warehouse:query', 3, 1, @parentId, '', '', '', 0, b'1', b'1', b'1', 'backend-dev', 'backend-dev');
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `updater`) VALUES ('仓库创建', 'fruit:warehouse:create', 3, 2, @parentId, '', '', '', 0, b'1', b'1', b'1', 'backend-dev', 'backend-dev');
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `updater`) VALUES ('仓库更新', 'fruit:warehouse:update', 3, 3, @parentId, '', '', '', 0, b'1', b'1', b'1', 'backend-dev', 'backend-dev');
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `updater`) VALUES ('仓库删除', 'fruit:warehouse:delete', 3, 4, @parentId, '', '', '', 0, b'1', b'1', b'1', 'backend-dev', 'backend-dev');
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `updater`) VALUES ('仓库导出', 'fruit:warehouse:export', 3, 5, @parentId, '', '', '', 0, b'1', b'1', b'1', 'backend-dev', 'backend-dev');

INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `updater`) VALUES ('库位管理', '', 2, 6, @topId, 'warehouse-location', '', 'fruit/warehouse-location/index', 'WarehouseLocation', 0, b'1', b'1', b'1', 'backend-dev', 'backend-dev');
SET @parentId := LAST_INSERT_ID();
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `updater`) VALUES ('库位查询', 'fruit:warehouse-location:query', 3, 1, @parentId, '', '', '', 0, b'1', b'1', b'1', 'backend-dev', 'backend-dev');
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `updater`) VALUES ('库位创建', 'fruit:warehouse-location:create', 3, 2, @parentId, '', '', '', 0, b'1', b'1', b'1', 'backend-dev', 'backend-dev');
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `updater`) VALUES ('库位更新', 'fruit:warehouse-location:update', 3, 3, @parentId, '', '', '', 0, b'1', b'1', b'1', 'backend-dev', 'backend-dev');
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `updater`) VALUES ('库位删除', 'fruit:warehouse-location:delete', 3, 4, @parentId, '', '', '', 0, b'1', b'1', b'1', 'backend-dev', 'backend-dev');
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `updater`) VALUES ('库位导出', 'fruit:warehouse-location:export', 3, 5, @parentId, '', '', '', 0, b'1', b'1', b'1', 'backend-dev', 'backend-dev');

INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `updater`) VALUES ('产品管理', '', 2, 7, @topId, 'product', '', 'fruit/product/index', 'Product', 0, b'1', b'1', b'1', 'backend-dev', 'backend-dev');
SET @parentId := LAST_INSERT_ID();
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `updater`) VALUES ('产品查询', 'fruit:product:query', 3, 1, @parentId, '', '', '', 0, b'1', b'1', b'1', 'backend-dev', 'backend-dev');
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `updater`) VALUES ('产品创建', 'fruit:product:create', 3, 2, @parentId, '', '', '', 0, b'1', b'1', b'1', 'backend-dev', 'backend-dev');
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `updater`) VALUES ('产品更新', 'fruit:product:update', 3, 3, @parentId, '', '', '', 0, b'1', b'1', b'1', 'backend-dev', 'backend-dev');
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `updater`) VALUES ('产品删除', 'fruit:product:delete', 3, 4, @parentId, '', '', '', 0, b'1', b'1', b'1', 'backend-dev', 'backend-dev');
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `updater`) VALUES ('产品导出', 'fruit:product:export', 3, 5, @parentId, '', '', '', 0, b'1', b'1', b'1', 'backend-dev', 'backend-dev');

INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `updater`) VALUES ('工序管理', '', 2, 8, @topId, 'process-type', '', 'fruit/process-type/index', 'ProcessType', 0, b'1', b'1', b'1', 'backend-dev', 'backend-dev');
SET @parentId := LAST_INSERT_ID();
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `updater`) VALUES ('工序查询', 'fruit:process-type:query', 3, 1, @parentId, '', '', '', 0, b'1', b'1', b'1', 'backend-dev', 'backend-dev');
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `updater`) VALUES ('工序创建', 'fruit:process-type:create', 3, 2, @parentId, '', '', '', 0, b'1', b'1', b'1', 'backend-dev', 'backend-dev');
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `updater`) VALUES ('工序更新', 'fruit:process-type:update', 3, 3, @parentId, '', '', '', 0, b'1', b'1', b'1', 'backend-dev', 'backend-dev');
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `updater`) VALUES ('工序删除', 'fruit:process-type:delete', 3, 4, @parentId, '', '', '', 0, b'1', b'1', b'1', 'backend-dev', 'backend-dev');
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `updater`) VALUES ('工序导出', 'fruit:process-type:export', 3, 5, @parentId, '', '', '', 0, b'1', b'1', b'1', 'backend-dev', 'backend-dev');

-- 菜单回滚（按钮按权限前缀清、子菜单与顶级按变量定位清；[REVIEW-FIX] 重放演练发现原回滚漏删按钮）
-- SET @topId := (SELECT id FROM system_menu WHERE path = '/fruit' AND type = 1 AND deleted = 0 LIMIT 1);
-- DELETE FROM `system_menu` WHERE `permission` LIKE 'fruit:%';
-- DELETE FROM `system_menu` WHERE `parent_id` = @topId;
-- DELETE FROM `system_menu` WHERE `id` = @topId;

-- =============================================================
-- BE-3 第二批：基础资料 3 表（product_attribute(+value) / settlement_account / fruit_piecework_price）
-- =============================================================

-- 9. 产品属性定义（V2 §9.2：形态/规格/等级/包装，支持动态增加）
CREATE TABLE `fruit_product_attribute` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '编号',
  `code` VARCHAR(32) NOT NULL DEFAULT '' COMMENT '属性编码',
  `name` VARCHAR(64) NOT NULL DEFAULT '' COMMENT '属性名称（如 形态/规格/等级/包装）',
  `sort` INT NOT NULL DEFAULT 0 COMMENT '显示顺序',
  `status` TINYINT NOT NULL DEFAULT 0 COMMENT '状态（0开启 1停用）',
  `remark` VARCHAR(255) NULL DEFAULT NULL COMMENT '备注',
  `creator` VARCHAR(64) NULL DEFAULT '' COMMENT '创建者',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` VARCHAR(64) NULL DEFAULT '' COMMENT '更新者',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` BIT(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` BIGINT NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_attr_code` (`tenant_id`, `code`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '产品属性定义';

-- 10. 产品属性值（挂在属性下）
CREATE TABLE `fruit_product_attribute_value` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '编号',
  `attribute_id` BIGINT NOT NULL COMMENT '属性编号（fruit_product_attribute.id）',
  `value` VARCHAR(64) NOT NULL DEFAULT '' COMMENT '属性值（如果丁/8mm/AAA/10kg）',
  `sort` INT NOT NULL DEFAULT 0 COMMENT '显示顺序',
  `status` TINYINT NOT NULL DEFAULT 0 COMMENT '状态（0开启 1停用）',
  `remark` VARCHAR(255) NULL DEFAULT NULL COMMENT '备注',
  `creator` VARCHAR(64) NULL DEFAULT '' COMMENT '创建者',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` VARCHAR(64) NULL DEFAULT '' COMMENT '更新者',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` BIT(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` BIGINT NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_attr_value` (`tenant_id`, `attribute_id`, `value`) USING BTREE,
  INDEX `idx_attr_value_attr` (`attribute_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '产品属性值';

-- 11. 收付款结算账户（V2 §11.2/§11.6：收款/付款记录账户）
CREATE TABLE `fruit_settlement_account` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '编号',
  `code` VARCHAR(32) NOT NULL DEFAULT '' COMMENT '账户编码',
  `name` VARCHAR(64) NOT NULL DEFAULT '' COMMENT '账户名称（如 现金/微信/工行尾号1234）',
  `account_no` VARCHAR(64) NULL DEFAULT NULL COMMENT '账号/卡号（可空）',
  `sort` INT NOT NULL DEFAULT 0 COMMENT '显示顺序',
  `status` TINYINT NOT NULL DEFAULT 0 COMMENT '状态（0开启 1停用）',
  `remark` VARCHAR(255) NULL DEFAULT NULL COMMENT '备注',
  `creator` VARCHAR(64) NULL DEFAULT '' COMMENT '创建者',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` VARCHAR(64) NULL DEFAULT '' COMMENT '更新者',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` BIT(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` BIGINT NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_account_code` (`tenant_id`, `code`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '收付款结算账户';

-- 12. 计件默认单价（HIGH-2；唯一 品种×工序，INV-3：改本表不影响历史快照）
CREATE TABLE `fruit_piecework_price` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '编号',
  `fruit_type_id` BIGINT NOT NULL COMMENT '水果品种编号（fruit_type.id）',
  `process_type_id` BIGINT NOT NULL COMMENT '工序编号（fruit_process_type.id）',
  `unit_price` DECIMAL(12,4) NOT NULL COMMENT '默认单价（元/kg，DECIMAL(12,4)）',
  `status` TINYINT NOT NULL DEFAULT 0 COMMENT '状态（0开启 1停用）',
  `remark` VARCHAR(255) NULL DEFAULT NULL COMMENT '备注',
  `creator` VARCHAR(64) NULL DEFAULT '' COMMENT '创建者',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` VARCHAR(64) NULL DEFAULT '' COMMENT '更新者',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` BIT(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` BIGINT NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_piecework_price` (`tenant_id`, `fruit_type_id`, `process_type_id`) USING BTREE,
  INDEX `idx_pwp_fruit_type` (`fruit_type_id`) USING BTREE,
  INDEX `idx_pwp_process_type` (`process_type_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '计件默认单价';

-- 第二批回滚：
-- DROP TABLE IF EXISTS `fruit_product_attribute_value`;
-- DROP TABLE IF EXISTS `fruit_product_attribute`;
-- DROP TABLE IF EXISTS `fruit_settlement_account`;
-- DROP TABLE IF EXISTS `fruit_piecework_price`;

-- 第二批菜单与权限按钮（产品属性/结算账户/计件单价）
-- [REVIEW-FIX LOW-1] 同上，父菜单按 path 定位
SET @topId := (SELECT id FROM system_menu WHERE path = '/fruit' AND type = 1 AND deleted = 0 LIMIT 1);
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `updater`) VALUES ('产品属性管理', '', 2, 9, @topId, 'product-attribute', '', 'fruit/product-attribute/index', 'ProductAttribute', 0, b'1', b'1', b'1', 'backend-dev', 'backend-dev');
SET @parentId := LAST_INSERT_ID();
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `updater`) VALUES ('产品属性查询', 'fruit:product-attribute:query', 3, 1, @parentId, '', '', '', 0, b'1', b'1', b'1', 'backend-dev', 'backend-dev');
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `updater`) VALUES ('产品属性创建', 'fruit:product-attribute:create', 3, 2, @parentId, '', '', '', 0, b'1', b'1', b'1', 'backend-dev', 'backend-dev');
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `updater`) VALUES ('产品属性更新', 'fruit:product-attribute:update', 3, 3, @parentId, '', '', '', 0, b'1', b'1', b'1', 'backend-dev', 'backend-dev');
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `updater`) VALUES ('产品属性删除', 'fruit:product-attribute:delete', 3, 4, @parentId, '', '', '', 0, b'1', b'1', b'1', 'backend-dev', 'backend-dev');
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `updater`) VALUES ('产品属性导出', 'fruit:product-attribute:export', 3, 5, @parentId, '', '', '', 0, b'1', b'1', b'1', 'backend-dev', 'backend-dev');

INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `updater`) VALUES ('结算账户管理', '', 2, 10, @topId, 'settlement-account', '', 'fruit/settlement-account/index', 'SettlementAccount', 0, b'1', b'1', b'1', 'backend-dev', 'backend-dev');
SET @parentId := LAST_INSERT_ID();
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `updater`) VALUES ('结算账户查询', 'fruit:settlement-account:query', 3, 1, @parentId, '', '', '', 0, b'1', b'1', b'1', 'backend-dev', 'backend-dev');
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `updater`) VALUES ('结算账户创建', 'fruit:settlement-account:create', 3, 2, @parentId, '', '', '', 0, b'1', b'1', b'1', 'backend-dev', 'backend-dev');
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `updater`) VALUES ('结算账户更新', 'fruit:settlement-account:update', 3, 3, @parentId, '', '', '', 0, b'1', b'1', b'1', 'backend-dev', 'backend-dev');
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `updater`) VALUES ('结算账户删除', 'fruit:settlement-account:delete', 3, 4, @parentId, '', '', '', 0, b'1', b'1', b'1', 'backend-dev', 'backend-dev');
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `updater`) VALUES ('结算账户导出', 'fruit:settlement-account:export', 3, 5, @parentId, '', '', '', 0, b'1', b'1', b'1', 'backend-dev', 'backend-dev');

INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `updater`) VALUES ('计件单价管理', '', 2, 11, @topId, 'piecework-price', '', 'fruit/piecework-price/index', 'PieceworkPrice', 0, b'1', b'1', b'1', 'backend-dev', 'backend-dev');
SET @parentId := LAST_INSERT_ID();
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `updater`) VALUES ('计件单价查询', 'fruit:piecework-price:query', 3, 1, @parentId, '', '', '', 0, b'1', b'1', b'1', 'backend-dev', 'backend-dev');
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `updater`) VALUES ('计件单价创建', 'fruit:piecework-price:create', 3, 2, @parentId, '', '', '', 0, b'1', b'1', b'1', 'backend-dev', 'backend-dev');
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `updater`) VALUES ('计件单价更新', 'fruit:piecework-price:update', 3, 3, @parentId, '', '', '', 0, b'1', b'1', b'1', 'backend-dev', 'backend-dev');
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `updater`) VALUES ('计件单价删除', 'fruit:piecework-price:delete', 3, 4, @parentId, '', '', '', 0, b'1', b'1', b'1', 'backend-dev', 'backend-dev');
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `updater`) VALUES ('计件单价导出', 'fruit:piecework-price:export', 3, 5, @parentId, '', '', '', 0, b'1', b'1', b'1', 'backend-dev', 'backend-dev');

-- 第二批菜单回滚：
-- DELETE FROM `system_menu` WHERE `permission` LIKE 'fruit:product-attribute:%' OR `permission` LIKE 'fruit:settlement-account:%' OR `permission` LIKE 'fruit:piecework-price:%';
-- SET @topId2 := (SELECT id FROM system_menu WHERE path = '/fruit' AND type = 1 AND deleted = 0 LIMIT 1);
-- DELETE FROM `system_menu` WHERE `parent_id` = @topId2 AND `type` = 2 AND `sort` >= 9 AND `creator` = 'backend-dev';
