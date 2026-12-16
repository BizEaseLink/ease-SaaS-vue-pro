package cn.iocoder.yudao.module.fruit.dal.dataobject.sales;

import lombok.*;
import java.math.BigDecimal;
import com.baomidou.mybatisplus.annotation.*;
import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;

/**
 * 应收记录 DO（一发货单对应一应收，INV-16）
 *
 * @author backend-dev
 */
@TableName("fruit_accounts_receivable")
@KeySequence("fruit_accounts_receivable_seq")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AccountsReceivableDO extends TenantBaseDO {

    @TableId
    private Long id;
    /** 应收单号 */
    private String arNo;
    /** 来源发货单编号 */
    private Long deliveryId;
    /** 客户快照编号 */
    private Long customerId;
    /** 原始应收金额（= 发货金额） */
    private BigDecimal originalAmount;
    /** 已确认折让合计 */
    private BigDecimal discountedAmount;
    /** 已确认应收调整（退货等冲减）合计 */
    private BigDecimal adjustedAmount;
    /** 已核销收款合计 */
    private BigDecimal allocatedAmount;
    /** 应收余额 = 原始 − 折让 − 调整 − 核销 */
    private BigDecimal balanceAmount;
    /** 状态（OPEN/PARTIAL/FULLY_SETTLED） */
    private String status;

}
