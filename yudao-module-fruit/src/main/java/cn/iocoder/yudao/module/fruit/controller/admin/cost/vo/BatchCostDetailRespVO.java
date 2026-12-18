package cn.iocoder.yudao.module.fruit.controller.admin.cost.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 批次成本明细 Response VO
 *
 * @author backend-dev
 */
@Schema(description = "管理后台 - 批次成本明细 Response VO")
@Data
public class BatchCostDetailRespVO {

    @Schema(description = "生产批次编号", example = "2048")
    private Long batchId;

    @Schema(description = "批次号", example = "B202612001")
    private String batchNo;

    @Schema(description = "原料成本（Σ已确认验收单采购金额，全额 D34）", example = "12000.00")
    private BigDecimal rawMaterialCost;

    @Schema(description = "计件工资（Σ已结算计件明细金额）", example = "3000.00")
    private BigDecimal laborCost;

    @Schema(description = "批次生产成本 = 原料成本 + 计件工资", example = "15000.00")
    private BigDecimal productionCost;

    @Schema(description = "批次成品总产出重量（kg）", example = "1000.000")
    private BigDecimal totalOutputWeight;

    @Schema(description = "批次单位估算成本（元/kg，PENDING 时为 null，INV-4）", example = "15.0000")
    private BigDecimal unitCost;

    @Schema(description = "核算状态（ESTIMATED/PENDING，INV-4）", example = "ESTIMATED")
    private String calcStatus;

    @Schema(description = "待核算原因列表（PENDING 时非空，不得为 0 伪造）")
    private List<String> pendingReasons;

    @Schema(description = "各 SKU 分摊（按产出重量分摊，INV-16）")
    private List<BatchCostSkuAllocationVO> skuAllocations;

    @Schema(description = "追溯来源（来源单据类型/ID/金额）")
    private List<BatchCostSourceRecordVO> sourceRecords;

    @Schema(description = "计算时间")
    private LocalDateTime calcTime;

    @Schema(description = "规则版本（快照，INV-16）", example = "v1.0")
    private String ruleVersion;

}
