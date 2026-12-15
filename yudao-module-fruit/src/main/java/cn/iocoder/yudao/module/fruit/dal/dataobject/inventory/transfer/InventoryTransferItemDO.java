package cn.iocoder.yudao.module.fruit.dal.dataobject.inventory.transfer;

import lombok.*;
import java.math.BigDecimal;
import com.baomidou.mybatisplus.annotation.*;
import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;

/**
 * 库存调拨明细 DO
 *
 * @author backend-dev
 */
@TableName("fruit_inventory_transfer_item")
@KeySequence("fruit_inventory_transfer_item_seq")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InventoryTransferItemDO extends TenantBaseDO {

    /**
     * 编号
     */
    @TableId
    private Long id;
    /**
     * 调拨单头编号
     */
    private Long transferId;
    /**
     * 产品快照编号
     */
    private Long productId;
    /**
     * 批次编号
     */
    private Long batchId;
    /**
     * 调拨数量（kg，>0）
     */
    private BigDecimal quantity;

}
