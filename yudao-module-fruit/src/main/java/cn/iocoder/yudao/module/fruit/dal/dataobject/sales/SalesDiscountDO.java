package cn.iocoder.yudao.module.fruit.dal.dataobject.sales;

import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import com.baomidou.mybatisplus.annotation.*;
import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;

/**
 * 销售折让单（头）DO（confirm 更新应收 discounted_amount，INV-10）
 *
 * @author backend-dev
 */
@TableName("fruit_sales_discount")
@KeySequence("fruit_sales_discount_seq")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SalesDiscountDO extends TenantBaseDO {

    @TableId
    private Long id;
    /** 折让单号（SALES_DISCOUNT 编码规则生成，唯一） */
    private String discountNo;
    /** 客户编号 */
    private Long customerId;
    /** 关联发货单编号（→ 应收） */
    private Long deliveryId;
    /** 折让金额 */
    private BigDecimal discountAmount;
    /** 折让原因 */
    private String reason;
    /** 状态（DRAFT/CONFIRMED/CANCELLED） */
    private String status;
    /** 确认人 */
    private String confirmUser;
    /** 确认时间 */
    private LocalDateTime confirmTime;

}
