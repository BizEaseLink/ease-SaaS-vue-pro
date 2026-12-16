package cn.iocoder.yudao.module.fruit.dal.dataobject.sales;

import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import com.baomidou.mybatisplus.annotation.*;
import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;

/**
 * 客户收款单（头）DO
 *
 * @author backend-dev
 */
@TableName("fruit_customer_receipt")
@KeySequence("fruit_customer_receipt_seq")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CustomerReceiptDO extends TenantBaseDO {

    @TableId
    private Long id;
    /** 收款单号（CUSTOMER_RECEIPT 编码规则生成，唯一） */
    private String receiptNo;
    /** 客户编号 */
    private Long customerId;
    /** 实收金额 */
    private BigDecimal receiptAmount;
    /** 收款时间 */
    private LocalDateTime receiptTime;
    /** 已核销分配合计（≤ 实收） */
    private BigDecimal allocatedAmount;
    /** 状态（DRAFT/CONFIRMED/CANCELLED） */
    private String status;
    /** 确认人 */
    private String confirmUser;
    /** 确认时间 */
    private LocalDateTime confirmTime;
    /** 反确认原因 */
    private String cancelReason;
    /** 备注 */
    private String remark;

}
