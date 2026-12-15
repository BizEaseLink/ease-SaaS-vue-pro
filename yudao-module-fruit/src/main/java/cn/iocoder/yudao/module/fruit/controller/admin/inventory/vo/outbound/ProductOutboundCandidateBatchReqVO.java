package cn.iocoder.yudao.module.fruit.controller.admin.inventory.vo.outbound;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import javax.validation.constraints.NotNull;

@Schema(description = "管理后台 - 成品出库 FIFO 候选批次 Request VO")
@Data
public class ProductOutboundCandidateBatchReqVO {

    @Schema(description = "产品编号（必填）", requiredMode = Schema.RequiredMode.REQUIRED, example = "2048")
    @NotNull(message = "产品编号不能为空")
    private Long productId;

    @Schema(description = "仓库编号（可选，不传则跨仓库）", example = "2048")
    private Long warehouseId;

    @Schema(description = "库位编号（可选，0=无库位哨兵，不传则跨库位）", example = "0")
    private Long locationId;

}
