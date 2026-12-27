-- =============================================================
-- 标签模板编码接入 fruit_code_rule 编码规则（幂等）
-- 日期：2026-12-26
-- 规则：LT + yyyy + 4 位流水，按年重置（sn_type=3），可在「编码规则管理」修改
-- =============================================================

INSERT INTO `fruit_code_rule`
  (`biz_type`, `prefix`, `template`, `sn_type`, `sn_length`, `current_sn`, `last_reset_key`,
   `is_system`, `status`, `creator`, `updater`, `tenant_id`)
SELECT 'LABEL_TEMPLATE', 'LT', 'yyyy', 3, 4, 0, '', b'1', 0, 'backend-dev', 'backend-dev', 1
FROM DUAL
WHERE NOT EXISTS (
  SELECT 1 FROM `fruit_code_rule` WHERE `biz_type` = 'LABEL_TEMPLATE' AND `tenant_id` = 1 LIMIT 1
);

UPDATE `fruit_code_rule`
SET `remark` = '标签模板编码，新增模板或复制模板不填 templateCode 时自动生成'
WHERE `biz_type` = 'LABEL_TEMPLATE' AND `tenant_id` = 1;
