package cn.iocoder.yudao.module.fruit.controller.admin.dashboard.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * 经营总览 Response VO（D36 日+月双维度）
 *
 * @author backend-dev
 */
@Schema(description = "管理后台 - 经营总览 Response VO")
@Data
public class OverviewRespVO {

    @Schema(description = "今日指标")
    private OverviewMetricsVO day;

    @Schema(description = "本月指标")
    private OverviewMetricsVO month;

    @Schema(description = "各 SKU 成品产量与库存")
    private List<InventorySkuVO> inventory;

    @Schema(description = "低库存预警清单（库存 < 安全库存阈值的 SKU）")
    private List<LowStockVO> lowStock;

    @Schema(description = "估算毛利概览（全量，含待核算批次清单）")
    private GrossMarginRespVO grossMargin;

    @Schema(description = "待核算批次数量")
    private Integer pendingBatchCount;

    @Schema(description = "待核算原因清单")
    private List<String> pendingReasons;

}
