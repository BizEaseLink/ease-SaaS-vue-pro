package cn.iocoder.yudao.module.fruit.dal.dataobject.cost;

import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import com.baomidou.mybatisplus.annotation.*;
import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;

/**
 * 批次成本归集快照 DO
 *
 * <p>记录批次原料成本（验收单采购金额全额，D34）与计件工资（已结算明细金额）的归集来源，
 * 带 rule_version 与 calc_time 快照，规则版本变更不改历史快照（INV-16）。
 *
 * @author backend-dev
 */
@TableName("fruit_batch_cost_record")
@KeySequence("fruit_batch_cost_record_seq")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FruitBatchCostRecordDO extends TenantBaseDO {

    /** 成本类型：原料 */
    public static final String COST_TYPE_RAW_MATERIAL = "RAW_MATERIAL";
    /** 成本类型：计件工资 */
    public static final String COST_TYPE_LABOR = "LABOR";

    /** 核算状态：已核算 */
    public static final String CALC_STATUS_ESTIMATED = "ESTIMATED";
    /** 核算状态：待核算 */
    public static final String CALC_STATUS_PENDING = "PENDING";

    /** 来源单据类型：验收单 */
    public static final String SOURCE_TYPE_RECEIPT = "RECEIPT";
    /** 来源单据类型：计件明细 */
    public static final String SOURCE_TYPE_PAYROLL = "PAYROLL";

    /** 一期规则版本（规则未变前不变更，INV-16） */
    public static final String RULE_VERSION_V1 = "v1.0";

    @TableId
    private Long id;
    /** 生产批次编号 */
    private Long batchId;
    /** 成本类型（RAW_MATERIAL / LABOR） */
    private String costType;
    /** 金额（原料=验收单采购金额全额，计件=已结算明细金额） */
    private BigDecimal amount;
    /** 来源单据类型（RECEIPT / PAYROLL） */
    private String sourceType;
    /** 来源单据编号（验收单 id / 计件明细 id） */
    private Long sourceId;
    /** 规则版本（快照，INV-16） */
    private String ruleVersion;
    /** 计算时间 */
    private LocalDateTime calcTime;
    /** 核算状态（ESTIMATED / PENDING，INV-4） */
    private String calcStatus;

}
