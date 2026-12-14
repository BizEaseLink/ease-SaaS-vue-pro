package cn.iocoder.yudao.module.fruit.controller.admin.batch.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Schema(description = "管理后台 - 生产批次推荐 Response VO")
@Data
public class ProductionBatchRecommendRespVO {

    @Schema(description = "推荐批次（可复用则返回，否则为 null）")
    private ProductionBatchRespVO recommendedBatch;

    @Schema(description = "其他可选批次（OPEN 态）")
    private List<ProductionBatchRespVO> alternativeBatches = new ArrayList<>();

    @Schema(description = "该品种批次间隔天数（自然日，INV-12）")
    private Integer batchIntervalDays;

    @Schema(description = "推荐批次与基准日的自然日差（仅推荐批次有值）")
    private Long dayGap;

    @Schema(description = "是否可复用（dayGap ∈ [0, batchIntervalDays]，无推荐批次时为 false）")
    private Boolean canReuse;

}
