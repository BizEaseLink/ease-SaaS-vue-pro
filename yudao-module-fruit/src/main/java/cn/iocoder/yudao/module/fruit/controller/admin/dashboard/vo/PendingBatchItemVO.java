package cn.iocoder.yudao.module.fruit.controller.admin.dashboard.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 待核算批次项 VO（INV-4：待核算不得为 0，需先补批次成本）
 *
 * @author backend-dev
 */
@Schema(description = "管理后台 - 待核算批次项 VO")
@Data
public class PendingBatchItemVO {

    @Schema(description = "生产批次编号", example = "2048")
    private Long batchId;

    @Schema(description = "批次号", example = "PC20261201001")
    private String batchNo;

    @Schema(description = "待核算销售出库重量合计（kg）", example = "100.000")
    private BigDecimal pendingWeight;

}
