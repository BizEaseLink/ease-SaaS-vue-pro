package cn.iocoder.yudao.module.fruit.dal.dataobject.sales;

import lombok.*;
import java.math.BigDecimal;
import com.baomidou.mybatisplus.annotation.*;
import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;

/**
 * 销售订单明细 DO
 *
 * @author backend-dev
 */
@TableName("fruit_sales_order_item")
@KeySequence("fruit_sales_order_item_seq")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SalesOrderItemDO extends TenantBaseDO {

    @TableId
    private Long id;
    /** 订单头编号 */
    private Long orderId;
    /** 产品快照编号（category=FINISHED） */
    private Long productId;
    /** 数量（kg，>0） */
    private BigDecimal quantity;
    /** 单价（元/kg，手工录入） */
    private BigDecimal unitPrice;
    /** 金额 = quantity × unit_price */
    private BigDecimal amount;
    /** 已发货数量（累计，防超发） */
    private BigDecimal deliveredQuantity;
    /** 备注 */
    private String remark;

}
