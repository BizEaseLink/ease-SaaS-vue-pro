package cn.iocoder.yudao.module.fruit.dal.dataobject.sales;

import lombok.*;
import java.math.BigDecimal;
import com.baomidou.mybatisplus.annotation.*;
import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;

/**
 * 销售退货明细 DO（沿用原发货批次，追溯）
 *
 * @author backend-dev
 */
@TableName("fruit_sales_return_item")
@KeySequence("fruit_sales_return_item_seq")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SalesReturnItemDO extends TenantBaseDO {

    @TableId
    private Long id;
    /** 退货单头编号 */
    private Long returnId;
    /** 产品快照编号 */
    private Long productId;
    /** 退货回库批次编号（沿用原发货批次） */
    private Long batchId;
    /** 退货数量（kg，>0） */
    private BigDecimal quantity;
    /** 单价快照（取原发货明细单价） */
    private BigDecimal unitPrice;
    /** 金额 = quantity × unit_price */
    private BigDecimal amount;

}
