package cn.iocoder.yudao.module.fruit.controller.admin.cost.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 批次成本追溯来源 Response VO
 *
 * @author backend-dev
 */
@Schema(description = "管理后台 - 批次成本追溯来源 Response VO")
@Data
public class BatchCostSourceRecordVO {

    @Schema(description = "成本类型（RAW_MATERIAL/LABOR）", example = "RAW_MATERIAL")
    private String costType;

    @Schema(description = "来源单据类型（RECEIPT/PAYROLL）", example = "RECEIPT")
    private String sourceType;

    @Schema(description = "来源单据编号", example = "1024")
    private Long sourceId;

    @Schema(description = "来源单据单号（展示用）", example = "RAW2026120001")
    private String sourceNo;

    @Schema(description = "金额", example = "12000.00")
    private BigDecimal amount;

}
