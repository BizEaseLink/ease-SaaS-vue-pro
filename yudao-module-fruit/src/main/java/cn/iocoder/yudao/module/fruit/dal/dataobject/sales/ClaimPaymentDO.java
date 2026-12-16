package cn.iocoder.yudao.module.fruit.dal.dataobject.sales;

import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import com.baomidou.mybatisplus.annotation.*;
import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;

/**
 * 索赔赔偿付款 DO（独立记录，不冲应收，INV-10）
 *
 * @author backend-dev
 */
@TableName("fruit_claim_payment")
@KeySequence("fruit_claim_payment_seq")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ClaimPaymentDO extends TenantBaseDO {

    @TableId
    private Long id;
    /** 付款单号（CLAIM_PAYMENT 编码规则生成，唯一） */
    private String paymentNo;
    /** 关联索赔单编号 */
    private Long claimId;
    /** 实际付款金额 */
    private BigDecimal paymentAmount;
    /** 付款时间 */
    private LocalDateTime paymentTime;
    /** 付款方式（字典） */
    private String payMethod;
    /** 备注 */
    private String remark;

}
