package cn.iocoder.yudao.module.fruit.controller.admin.dashboard.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 经营看板指标组 VO（日或月维度，D36）
 *
 * @author backend-dev
 */
@Schema(description = "管理后台 - 经营看板指标组 VO")
@Data
public class OverviewMetricsVO {

    @Schema(description = "采购入库重量（kg）", example = "500.000")
    private BigDecimal purchaseWeight;

    @Schema(description = "采购金额（元）", example = "15000.00")
    private BigDecimal purchaseAmount;

    @Schema(description = "生产投入/产出重量（kg，按入库时间）", example = "400.000")
    private BigDecimal productionInputWeight;

    @Schema(description = "销售发货金额（元，按发货日）", example = "20000.00")
    private BigDecimal salesAmount;

    @Schema(description = "已收款金额（元，按核销日）", example = "12000.00")
    private BigDecimal receivedAmount;

    @Schema(description = "待收款金额（元，应收余额全量）", example = "8000.00")
    private BigDecimal pendingReceiveAmount;

    @Schema(description = "已确认索赔金额（元）", example = "500.00")
    private BigDecimal claimAmount;

    @Schema(description = "已确认折让金额（元）", example = "1000.00")
    private BigDecimal discountAmount;

    @Schema(description = "计件工资金额（元，已结算）", example = "3000.00")
    private BigDecimal laborAmount;

}
