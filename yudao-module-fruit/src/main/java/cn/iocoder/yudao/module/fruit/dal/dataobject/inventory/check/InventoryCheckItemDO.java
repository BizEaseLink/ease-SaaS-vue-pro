package cn.iocoder.yudao.module.fruit.dal.dataobject.inventory.check;

import lombok.*;
import java.math.BigDecimal;
import com.baomidou.mybatisplus.annotation.*;
import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;

/**
 * 库存盘点明细 DO（快照系统账面数量）
 *
 * @author backend-dev
 */
@TableName("fruit_inventory_check_item")
@KeySequence("fruit_inventory_check_item_seq")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InventoryCheckItemDO extends TenantBaseDO {

    /**
     * 编号
     */
    @TableId
    private Long id;
    /**
     * 盘点单头编号
     */
    private Long checkId;
    /**
     * 产品快照编号
     */
    private Long productId;
    /**
     * 批次编号
     */
    private Long batchId;
    /**
     * 库位编号
     */
    private Long locationId;
    /**
     * 系统账面数量（盘点时快照）
     */
    private BigDecimal systemQuantity;
    /**
     * 实盘数量（>=0）
     */
    private BigDecimal actualQuantity;
    /**
     * 差异 = 实盘 − 账面
     */
    private BigDecimal diffQuantity;
    /**
     * 差异原因
     */
    private String remark;

}
