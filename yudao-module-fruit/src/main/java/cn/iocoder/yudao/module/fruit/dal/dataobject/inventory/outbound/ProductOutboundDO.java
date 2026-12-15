package cn.iocoder.yudao.module.fruit.dal.dataobject.inventory.outbound;

import lombok.*;
import java.time.LocalDateTime;
import com.baomidou.mybatisplus.annotation.*;
import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;

/**
 * 成品出库单（头）DO
 *
 * @author backend-dev
 */
@TableName("fruit_product_outbound")
@KeySequence("fruit_product_outbound_seq")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProductOutboundDO extends TenantBaseDO {

    /**
     * 编号
     */
    @TableId
    private Long id;
    /**
     * 出库单号（PRODUCT_OUTBOUND 编码规则生成，唯一）
     */
    private String outboundNo;
    /**
     * 出库仓库编号（产品库）
     */
    private Long warehouseId;
    /**
     * 出库库位编号（属于所选仓库，0=无库位哨兵）
     */
    private Long locationId;
    /**
     * 出库时间
     */
    private LocalDateTime outboundTime;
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
