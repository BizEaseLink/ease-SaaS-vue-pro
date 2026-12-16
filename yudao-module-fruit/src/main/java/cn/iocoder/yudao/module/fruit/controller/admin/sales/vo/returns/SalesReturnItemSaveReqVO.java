package cn.iocoder.yudao.module.fruit.controller.admin.sales.vo.returns;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import javax.validation.constraints.*;
import java.math.BigDecimal;

@Schema(description = "管理后台 - 销售退货明细新增/修改 Request VO")
@Data
public class SalesReturnItemSaveReqVO {

    @Schema(description = "编号", example = "29009")
    private Long id;

    @Schema(description = "产品快照编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "2048")
    @NotNull(message = "产品编号不能为空")
    private Long productId;

    @Schema(description = "退货回库批次编号（沿用原发货批次，追溯）", requiredMode = Schema.RequiredMode.REQUIRED, example = "3072")
    @NotNull(message = "批次不能为空")
    private Long batchId;

    @Schema(description = "退货数量（kg，>0）", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "退货数量不能为空")
    @DecimalMin(value = "0.001", message = "退货数量必须大于 0")
    private BigDecimal quantity;

    @Schema(description = "单价快照（元/kg，取原发货明细单价）", example = "12.5000")
    @NotNull(message = "单价不能为空")
    @DecimalMin(value = "0.0000", message = "单价不能小于 0")
    private BigDecimal unitPrice;

}
