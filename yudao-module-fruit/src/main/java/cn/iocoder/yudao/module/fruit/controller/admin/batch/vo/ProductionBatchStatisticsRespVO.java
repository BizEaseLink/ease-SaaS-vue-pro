package cn.iocoder.yudao.module.fruit.controller.admin.batch.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import java.math.BigDecimal;

@Schema(description = "管理后台 - 生产批次统计 Response VO")
@Data
public class ProductionBatchStatisticsRespVO {

    @Schema(description = "批次编号")
    private Long batchId;

    @Schema(description = "批次号")
    private String batchNo;

    @Schema(description = "累计1：原料入库（验收流水累计，D18）")
    private BigDecimal totalInputWeight;

    @Schema(description = "累计2：去皮原料投入（生产投入流水累计，D18）")
    private BigDecimal totalPeeledInputWeight;

    @Schema(description = "累计3：产品（阶段 5 成品入库累计预留）")
    private BigDecimal totalOutputWeight;

    @Schema(description = "初加工去皮损耗 = 1 - 2（正数，负数取 0）")
    private BigDecimal peelingLoss;

    @Schema(description = "加工产品损耗 = 2 - 3（阶段 5 预留）")
    private BigDecimal processingLoss;

}
