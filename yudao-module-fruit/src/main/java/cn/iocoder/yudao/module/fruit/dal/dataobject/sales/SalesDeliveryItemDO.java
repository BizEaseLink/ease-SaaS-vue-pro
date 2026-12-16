package cn.iocoder.yudao.module.fruit.dal.dataobject.sales;

import lombok.*;
import java.math.BigDecimal;
import com.baomidou.mybatisplus.annotation.*;
import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;

/**
 * 销售发货明细 DO（存实际出库 batch_id，D25）
 *
 * @author backend-dev
 */
@TableName("fruit_sales_delivery_item")
@KeySequence("fruit_sales_delivery_item_seq")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SalesDeliveryItemDO extends TenantBaseDO {

    @TableId
    private Long id;
    /** 发货单头编号 */
    private Long deliveryId;
    /** 产品快照编号 */
    private Long productId;
    /** 实际出库批次编号（FIFO 解析或人工选批） */
    private Long batchId;
    /** 发货数量（kg，>0） */
    private BigDecimal quantity;
    /** 单价快照（取订单明细单价） */
    private BigDecimal unitPrice;
    /** 金额 = quantity × unit_price */
    private BigDecimal amount;

}
