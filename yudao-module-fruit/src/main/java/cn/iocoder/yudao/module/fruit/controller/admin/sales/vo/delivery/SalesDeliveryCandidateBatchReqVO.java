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

}
