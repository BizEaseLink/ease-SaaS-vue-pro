-- ============================================================
-- Word 单据报告生成记录（数据结构快照，不存 .docx 文件）
-- 覆盖客户对账表 / 出货单 / 检验报告 / 报价单
-- ============================================================
CREATE TABLE IF NOT EXISTS `fruit_word_report_record` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `report_type` varchar(32) NOT NULL COMMENT '报告类型：STATEMENT/DELIVERY/INSPECTION/QUOTATION',
  `biz_no` varchar(100) DEFAULT '' COMMENT '业务单号（对账期间/出货单号/检验报告号/报价单号）',
  `title` varchar(200) DEFAULT '' COMMENT '记录标题',
  `customer_id` bigint DEFAULT NULL COMMENT '客户编号',
  `customer_name` varchar(100) DEFAULT '' COMMENT '客户名称',
  `params_json` text COMMENT '生成参数 JSON',
  `data_json` longtext COMMENT '渲染数据快照 JSON（可按快照预览与重新生成 Word）',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`),
  KEY `idx_type_time` (`report_type`, `create_time`),
  KEY `idx_biz_no` (`biz_no`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='Word 单据报告生成记录（数据结构快照）';
