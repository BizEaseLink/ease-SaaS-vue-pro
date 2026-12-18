package cn.iocoder.yudao.module.fruit.controller.admin.cost.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 销售出库成本快照 Response VO
 *
 * @author backend-dev
 */
@Schema(description = "管理后台 - 销售出库成本快照 Response VO")
@Data
public class FruitSalesCostDetailRespVO {

    @Schema(description = "编号", example = "1")
    private Long id;

    @Schema(description = "发货单头编号", example = "1024")
    private Long deliveryId;

    @Schema(description = "发货单明细编号", example = "5120")
    private Long deliveryItemId;

    @Schema(description = "出库批次编号", example = "2048")
    private Long batchId;

    @Schema(description = "产品快照编号", example = "4096")
    private Long productId;

    @Schema(description = "销售出库重量（kg）", example = "100.000")
    private BigDecimal soldWeight;

    @Schema(description = "估算单位成本（元/kg，PENDING 时为 null，INV-4）", example = "15.0000")
    private BigDecimal unitCost;

    @Schema(description = "估算成本金额（PENDING 时为 null，INV-4）", example = "1500.00")
    private BigDecimal costAmount;

    @Schema(description = "核算状态（ESTIMATED/PENDING）", example = "ESTIMATED")
    private String calcStatus;

    @Schema(description = "重算时间（待核算转正时更新，D37）")
    private LocalDateTime recalcTime;

}
