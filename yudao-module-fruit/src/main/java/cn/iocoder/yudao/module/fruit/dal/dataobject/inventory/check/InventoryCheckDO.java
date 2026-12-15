package cn.iocoder.yudao.module.fruit.dal.dataobject.inventory.check;

import lombok.*;
import java.time.LocalDateTime;
import com.baomidou.mybatisplus.annotation.*;
import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;

/**
 * 库存盘点单（头）DO
 *
 * @author backend-dev
 */
@TableName("fruit_inventory_check")
@KeySequence("fruit_inventory_check_seq")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InventoryCheckDO extends TenantBaseDO {

    /**
     * 编号
     */
    @TableId
    private Long id;
    /**
     * 盘点单号（INVENTORY_CHECK 编码规则生成，唯一）
     */
    private String checkNo;
    /**
     * 盘点仓库编号
     */
    private Long warehouseId;
    /**
     * 盘点时间
     */
    private LocalDateTime checkTime;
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
    private LocalDateTime confirmTime;
    /**
     * 反确认原因
     */
    private String cancelReason;
    /**
     * 备注
     */
    private String remark;

}
