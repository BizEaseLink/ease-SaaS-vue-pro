package cn.iocoder.yudao.module.fruit.controller.admin.sales.vo.delivery;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import javax.validation.constraints.*;

@Schema(description = "管理后台 - 发货 FIFO 候选批次 Request VO")
@Data
public class SalesDeliveryCandidateBatchReqVO {

    @Schema(description = "销售订单编号（必填）", requiredMode = Schema.RequiredMode.REQUIRED, example = "29008")
    @NotNull(message = "订单编号不能为空")
    private Long orderId;

    @Schema(description = "发货仓库编号（可选，按仓库过滤候选批次）", example = "2048")
    private Long warehouseId;

    @Schema(description = "发货库位编号（可选，0=无库位哨兵，按库位过滤候选批次）", example = "0")
    private Long locationId;

}
