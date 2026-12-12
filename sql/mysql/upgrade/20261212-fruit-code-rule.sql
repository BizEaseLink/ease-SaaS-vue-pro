-- =============================================================
-- 编码规则模块（SPMS 式 + 周期重置修正，方案 session-3-code-rule-plan.md）
-- 日期：2026-12-12  执行人：backend-dev
-- 要点：
-- 1. fruit_code_rule 取代 fruit_document_sequence（后者未建表，文档已标注退役）
-- 2. last_reset_key 实现真正的跨周期归 1（修正 SPMS 只 ++ 不重置的缺陷）
-- 3. 并发取号靠 SELECT ... FOR UPDATE 行锁（见 Mapper）
-- =============================================================

CREATE TABLE `fruit_code_rule` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '编号',
  `biz_type` VARCHAR(32) NOT NULL DEFAULT '' COMMENT '业务类型编码（见 CodeRuleBizTypeEnum，唯一）',
  `prefix` VARCHAR(16) NOT NULL DEFAULT '' COMMENT '编码前缀',
  `template` VARCHAR(64) NOT NULL DEFAULT '' COMMENT '编码模板（只允许 yyyy/yy/mm/dd/hh 小写参数与字面量，如 yyyymm）',
  `sn_type` TINYINT NOT NULL DEFAULT 4 COMMENT '流水号重置策略（1按日 2按月 3按年 4不更新）',
  `sn_length` TINYINT NOT NULL DEFAULT 4 COMMENT '流水号位数（1-10）',
  `current_sn` INT NOT NULL DEFAULT 0 COMMENT '当前序号（非负，行锁保护）',
  `last_reset_key` VARCHAR(16) NOT NULL DEFAULT '' COMMENT '上次重置周期键（yyyyMMdd/yyyyMM/yyyy/空）',
  `is_system` BIT(1) NOT NULL DEFAULT b'0' COMMENT '是否内置规则（不可删可改）',
  `status` TINYINT NOT NULL DEFAULT 0 COMMENT '状态（0开启 1停用）',
  `creator` VARCHAR(64) NULL DEFAULT '' COMMENT '创建者',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` VARCHAR(64) NULL DEFAULT '' COMMENT '更新者',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` BIT(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` BIGINT NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_code_rule` (`tenant_id`, `biz_type`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '编码规则';

-- ------------------------------------------------------------
-- 内置种子（基础资料 11 + 单据 16 = 27 类，方案终审口径；is_system=1, current_sn=0）
-- 模板与重置周期保持一致：年→yyyy、月→yyyyMM、日→yyyyMMdd、不更新→''
-- PIECEWORK_PRICE 无 code 字段不接入自动生成（种子保留与 SPMS 22 类对齐）
-- PRODUCT_ATTRIBUTE 有 code 字段，补充种子接入自动生成（对方案的 +1 修正）
-- ------------------------------------------------------------
INSERT INTO `fruit_code_rule` (`biz_type`, `prefix`, `template`, `sn_type`, `sn_length`, `current_sn`, `last_reset_key`, `is_system`, `status`, `creator`, `updater`, `tenant_id`) VALUES
('FRUIT_TYPE',         'FR',  '',          4, 3, 0, '', 1, 0, 'backend-dev', 'backend-dev', 1),
('SUPPLIER',           'SUP', 'yyyy',      3, 4, 0, '', 1, 0, 'backend-dev', 'backend-dev', 1),
('CUSTOMER',           'CT',  'yyyy',      3, 4, 0, '', 1, 0, 'backend-dev', 'backend-dev', 1),
('EMPLOYEE',           'EMP', '',          4, 4, 0, '', 1, 0, 'backend-dev', 'backend-dev', 1),
('WAREHOUSE',          'WH',  '',          4, 3, 0, '', 1, 0, 'backend-dev', 'backend-dev', 1),
('WAREHOUSE_LOCATION', 'WL',  '',          4, 4, 0, '', 1, 0, 'backend-dev', 'backend-dev', 1),
('PRODUCT',            'PD',  '',          4, 4, 0, '', 1, 0, 'backend-dev', 'backend-dev', 1),
('PRODUCT_ATTRIBUTE',  'PA',  '',          4, 3, 0, '', 1, 0, 'backend-dev', 'backend-dev', 1),
('PROCESS_TYPE',       'OP',  '',          4, 3, 0, '', 1, 0, 'backend-dev', 'backend-dev', 1),
('SETTLEMENT_ACCOUNT', 'SA',  '',          4, 3, 0, '', 1, 0, 'backend-dev', 'backend-dev', 1),
('PIECEWORK_PRICE',    'PW',  '',          4, 3, 0, '', 1, 0, 'backend-dev', 'backend-dev', 1),
('PURCHASE_ORDER',     'PO',  'yyyymm',    2, 4, 0, '', 1, 0, 'backend-dev', 'backend-dev', 1),
('RAW_RECEIPT',        'RC',  'yyyymm',    2, 4, 0, '', 1, 0, 'backend-dev', 'backend-dev', 1),
('PRODUCTION_BATCH',   '',    'yyyymmdd',  1, 3, 0, '', 1, 0, 'backend-dev', 'backend-dev', 1),
('PRODUCTION_RECORD',  'PR',  'yyyymm',    2, 4, 0, '', 1, 0, 'backend-dev', 'backend-dev', 1),
('FINISHED_RECEIPT',   'FG',  'yyyymm',    2, 4, 0, '', 1, 0, 'backend-dev', 'backend-dev', 1),
('PAYROLL',            'PY',  'yyyymm',    2, 4, 0, '', 1, 0, 'backend-dev', 'backend-dev', 1),
('SALES_ORDER',        'SO',  'yyyymm',    2, 4, 0, '', 1, 0, 'backend-dev', 'backend-dev', 1),
('DELIVERY_ORDER',     'DO',  'yyyymm',    2, 4, 0, '', 1, 0, 'backend-dev', 'backend-dev', 1),
('CUSTOMER_RECEIPT',   'CR',  'yyyymm',    2, 4, 0, '', 1, 0, 'backend-dev', 'backend-dev', 1),
('CLAIM',              'CL',  'yyyymm',    2, 4, 0, '', 1, 0, 'backend-dev', 'backend-dev', 1),
('SALES_DISCOUNT',     'SD',  'yyyymm',    2, 4, 0, '', 1, 0, 'backend-dev', 'backend-dev', 1),
('STOCK_TRANSFER',     'TR',  'yyyymm',    2, 4, 0, '', 1, 0, 'backend-dev', 'backend-dev', 1),
('STOCK_ADJUSTMENT',   'AD',  'yyyymm',    2, 4, 0, '', 1, 0, 'backend-dev', 'backend-dev', 1),
('SALES_RETURN',       'RT',  'yyyymm',    2, 4, 0, '', 1, 0, 'backend-dev', 'backend-dev', 1),
('CLAIM_PAYMENT',      'CP',  'yyyymm',    2, 4, 0, '', 1, 0, 'backend-dev', 'backend-dev', 1),
('SUPPLIER_PAYMENT',   'SP',  'yyyymm',    2, 4, 0, '', 1, 0, 'backend-dev', 'backend-dev', 1);

-- ------------------------------------------------------------
-- 菜单与权限按钮（挂在顶级菜单「水果加工」下）
-- [REVIEW-FIX LOW-1] 父菜单 id 不硬编码，按 path 定位（重放安全）
-- ------------------------------------------------------------
SET @topId := (SELECT id FROM system_menu WHERE path = '/fruit' AND type = 1 AND deleted = 0 LIMIT 1);
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `updater`) VALUES ('编码规则管理', '', 2, 12, @topId, 'code-rule', '', 'fruit/code-rule/index', 'CodeRule', 0, b'1', b'1', b'1', 'backend-dev', 'backend-dev');
SET @parentId := LAST_INSERT_ID();
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `updater`) VALUES
('编码规则查询', 'fruit:code-rule:query',  3, 1, @parentId, '', '', '', 0, b'1', b'1', b'1', 'backend-dev', 'backend-dev'),
('编码规则创建', 'fruit:code-rule:create', 3, 2, @parentId, '', '', '', 0, b'1', b'1', b'1', 'backend-dev', 'backend-dev'),
('编码规则更新', 'fruit:code-rule:update', 3, 3, @parentId, '', '', '', 0, b'1', b'1', b'1', 'backend-dev', 'backend-dev'),
('编码规则删除', 'fruit:code-rule:delete', 3, 4, @parentId, '', '', '', 0, b'1', b'1', b'1', 'backend-dev', 'backend-dev');

-- =============================================================
-- 回滚
-- =============================================================
-- DELETE FROM `system_menu` WHERE `permission` LIKE 'fruit:code-rule:%';
-- SET @topId := (SELECT id FROM system_menu WHERE path = '/fruit' AND type = 1 AND deleted = 0 LIMIT 1);
-- DELETE FROM `system_menu` WHERE `parent_id` = @topId AND `type` = 2 AND `sort` = 12 AND `creator` = 'backend-dev';
-- DROP TABLE IF EXISTS `fruit_code_rule`;
