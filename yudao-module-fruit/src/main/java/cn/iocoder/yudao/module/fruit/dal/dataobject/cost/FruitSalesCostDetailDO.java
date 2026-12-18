package cn.iocoder.yudao.module.fruit.dal.dataobject.cost;

import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import com.baomidou.mybatisplus.annotation.*;
import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;

/**
 * 销售出库成本快照 DO
 *
 * <p>发货 confirm 时同事务写快照（D37）：批次成本 ESTIMATED 时 unit_cost/cost_amount 有值，
 * PENDING 时为 null（INV-4 不得伪造 0）。批次成本补齐后级联重算更新（D37）。
 *
 * @author backend-dev
 */
@TableName("fruit_sales_cost_detail")
@KeySequence("fruit_sales_cost_detail_seq")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FruitSalesCostDetailDO extends TenantBaseDO {

    /** 核算状态：已核算 */
    public static final String CALC_STATUS_ESTIMATED = "ESTIMATED";
    /** 核算状态：待核算 */
    public static final String CALC_STATUS_PENDING = "PENDING";

    @TableId
    private Long id;
    /** 发货单明细编号（uk 唯一，一发货明细一行快照） */
    private Long deliveryItemId;
    /** 发货单头编号（便于按单过滤） */
    private Long deliveryId;
    /** 出库批次编号 */
    private Long batchId;
    /** 产品快照编号 */
    private Long productId;
    /** 销售出库重量（kg，INV-26） */
    private BigDecimal soldWeight;
    /** 估算单位成本（元/kg，PENDING 时为 null，INV-4） */
    private BigDecimal unitCost;
    /** 估算成本金额（PENDING 时为 null，INV-4） */
    private BigDecimal costAmount;
    /** 核算状态（ESTIMATED / PENDING） */
    private String calcStatus;
    /** 重算时间（待核算转正时更新，D37） */
    private LocalDateTime recalcTime;

}
