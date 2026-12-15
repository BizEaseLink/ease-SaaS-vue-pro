package cn.iocoder.yudao.module.fruit.dal.dataobject.inventory.transfer;

import lombok.*;
import com.baomidou.mybatisplus.annotation.*;
import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;

/**
 * 库存调拨单（头）DO
 *
 * @author backend-dev
 */
@TableName("fruit_inventory_transfer")
@KeySequence("fruit_inventory_transfer_seq")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InventoryTransferDO extends TenantBaseDO {

    /**
     * 编号
     */
    @TableId
    private Long id;
    /**
     * 调拨单号（INVENTORY_TRANSFER 编码规则生成，唯一）
     */
    private String transferNo;
    /**
     * 调出仓库编号
     */
    private Long fromWarehouseId;
    /**
     * 调出库位编号（属于调出仓库，0=无库位哨兵）
     */
    private Long fromLocationId;
    /**
     * 调入仓库编号
     */
    private Long toWarehouseId;
    /**
     * 调入库位编号（属于调入仓库，0=无库位哨兵）
     */
    private Long toLocationId;
    /**
     * 状态（DRAFT/CONFIRMED/CANCELLED）
     */
    private String status;
    /**
     * 确认人
     */
    private String confirmUser;
    /**
     * 确认时间
     */
    private java.time.LocalDateTime confirmTime;
    /**
     * 反确认原因
     */
    private String cancelReason;
    /**
     * 备注
     */
    private String remark;

}
