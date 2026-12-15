package cn.iocoder.yudao.module.fruit.dal.dataobject.inventory.inbound;

import lombok.*;
import java.time.LocalDateTime;
import com.baomidou.mybatisplus.annotation.*;
import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;

/**
 * 成品入库单（头）DO
 *
 * @author backend-dev
 */
@TableName("fruit_product_inbound")
@KeySequence("fruit_product_inbound_seq")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProductInboundDO extends TenantBaseDO {

    /**
     * 编号
     */
    @TableId
    private Long id;
    /**
     * 入库单号（PRODUCT_INBOUND 编码规则生成，唯一）
     */
    private String inboundNo;
    /**
     * 生产批次编号（单批次，INV-21）
     */
    private Long batchId;
    /**
     * 入库仓库编号（产品库 PRODUCT，INV-22）
     */
    private Long warehouseId;
    /**
     * 入库库位编号（属于所选仓库，0=无库位哨兵）
     */
    private Long locationId;
    /**
     * 入库时间（独立记录，D18，FIFO 依据）
     */
    private LocalDateTime inboundTime;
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
