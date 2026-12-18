package cn.iocoder.yudao.module.fruit.controller.admin.dashboard.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * 估算毛利 Response VO（INV-16）
 *
 * <p>净销售收入 = 已确认发货金额 − 已确认折让 − 已确认冲减应收的索赔（INV-10 索赔不冲应收，当前恒为 0，预留口径）
 * 估算毛利 = 净销售收入 − 已销售估算成本。
 *
 * @author backend-dev
 */
@Schema(description = "管理后台 - 估算毛利 Response VO")
@Data
public class GrossMarginRespVO {

    @Schema(description = "已确认发货金额合计（净销售收入基数）", example = "100000.00")
    private BigDecimal deliveryAmount;

    @Schema(description = "已确认折让金额合计（减项）", example = "2000.00")
    private BigDecimal discountAmount;

    @Schema(description = "已确认冲减应收的索赔金额合计（INV-10 不冲应收，当前恒为 0，预留口径）", example = "0.00")
    private BigDecimal claimOffsetAmount;

    @Schema(description = "净销售收入 = 发货金额 − 折让 − 冲减应收索赔", example = "98000.00")
    private BigDecimal netSalesAmount;

    @Schema(description = "已销售估算成本合计（仅 ESTIMATED 行，PENDING 不计入）", example = "60000.00")
    private BigDecimal estimatedCostAmount;

    @Schema(description = "估算毛利 = 净销售收入 − 已销售估算成本", example = "38000.00")
    private BigDecimal grossMargin;

    @Schema(description = "估算毛利率（净销售收入 > 0 时计算，否则为 null）", example = "38.78")
    private BigDecimal grossMarginRate;

    @Schema(description = "待核算批次清单（PENDING，不得为 0 时需先补批次成本，INV-4）")
    private List<PendingBatchItemVO> pendingBatches;

}
