package cn.iocoder.yudao.module.fruit.dal.dataobject.inventory.inbound;

import lombok.*;
import java.math.BigDecimal;
import com.baomidou.mybatisplus.annotation.*;
import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;

/**
 * 成品入库明细 DO
 *
 * @author backend-dev
 */
@TableName("fruit_product_inbound_item")
@KeySequence("fruit_product_inbound_item_seq")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProductInboundItemDO extends TenantBaseDO {

    /**
     * 编号
     */
    @TableId
    private Long id;
    /**
     * 入库单头编号
     */
    private Long inboundId;
    /**
     * 产品快照编号（category=FINISHED，INV-24/25）
     */
    private Long productId;
    /**
     * 入库数量（kg，INV-26，>0）
     */
    private BigDecimal quantity;
    /**
     * 备注
     */
    private String remark;

}
