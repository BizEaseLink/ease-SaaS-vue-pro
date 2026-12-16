package cn.iocoder.yudao.module.fruit.controller.admin.sales.vo.delivery;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import javax.validation.constraints.*;
import java.math.BigDecimal;

@Schema(description = "管理后台 - 销售发货明细新增/修改 Request VO")
@Data
public class SalesDeliveryItemSaveReqVO {

    @Schema(description = "编号", example = "29009")
    private Long id;

    @Schema(description = "产品快照编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "2048")
    @NotNull(message = "产品编号不能为空")
    private Long productId;

    @Schema(description = "实际出库批次编号（FIFO 解析或人工选批，D25；不传则 confirm 时按 FIFO 默认）", example = "3072")
    private Long batchId;

    @Schema(description = "发货数量（kg，>0）", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "发货数量不能为空")
    @DecimalMin(value = "0.001", message = "发货数量必须大于 0")
    private BigDecimal quantity;

    @Schema(description = "单价快照（元/kg，取订单明细单价，D30）", requiredMode = Schema.RequiredMode.REQUIRED, example = "12.5000")
    @NotNull(message = "单价不能为空")
    @DecimalMin(value = "0.0000", message = "单价不能小于 0")
    private BigDecimal unitPrice;

}
