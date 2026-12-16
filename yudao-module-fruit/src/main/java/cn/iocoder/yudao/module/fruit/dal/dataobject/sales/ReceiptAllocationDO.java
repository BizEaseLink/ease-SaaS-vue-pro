package cn.iocoder.yudao.module.fruit.dal.dataobject.sales;

import lombok.*;
import java.math.BigDecimal;
import com.baomidou.mybatisplus.annotation.*;
import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;

/**
 * 收款核销分配 DO（一收一应收一行）
 *
 * @author backend-dev
 */
@TableName("fruit_receipt_allocation")
@KeySequence("fruit_receipt_allocation_seq")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReceiptAllocationDO extends TenantBaseDO {

    @TableId
    private Long id;
    /** 收款单编号 */
    private Long receiptId;
    /** 应收单编号 */
    private Long receivableId;
    /** 本次核销金额（≤ 该应收可核销余额） */
    private BigDecimal allocatedAmount;

}
