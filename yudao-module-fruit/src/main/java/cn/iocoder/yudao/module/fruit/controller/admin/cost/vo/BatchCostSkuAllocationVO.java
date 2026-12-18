package cn.iocoder.yudao.module.fruit.controller.admin.cost.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 批次成本 SKU 分摊 Response VO
 *
 * @author backend-dev
 */
@Schema(description = "管理后台 - 批次成本 SKU 分摊 Response VO")
@Data
public class BatchCostSkuAllocationVO {

    @Schema(description = "产品快照编号", example = "4096")
    private Long productId;

    @Schema(description = "产品名称", example = "菠萝汁")
    private String productName;

    @Schema(description = "该产品产出重量（kg）", example = "600.000")
    private BigDecimal outputWeight;

    @Schema(description = "分摊成本 = 单位估算成本 × 产出重量", example = "9000.00")
    private BigDecimal allocatedCost;

}
