package cn.iocoder.yudao.module.fruit.dal.dataobject.inventory.outbound;

import lombok.*;
import java.math.BigDecimal;
import com.baomidou.mybatisplus.annotation.*;
import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;

/**
 * 成品出库明细 DO（存实际出库 batch_id，D25）
 *
 * @author backend-dev
 */
@TableName("fruit_product_outbound_item")
@KeySequence("fruit_product_outbound_item_seq")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProductOutboundItemDO extends TenantBaseDO {

    /**
     * 编号
     */
    @TableId
    private Long id;
    /**
     * 出库单头编号
     */
    private Long outboundId;
    /**
     * 产品快照编号
     */
    private Long productId;
    /**
     * 实际出库批次编号（FIFO 解析或人工选批，D25）
     */
    private Long batchId;
    /**
     * 出库数量（kg，>0）
     */
    private BigDecimal quantity;
    /**
     * 备注
     */
    private String remark;

}
