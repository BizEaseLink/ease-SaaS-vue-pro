package cn.iocoder.yudao.module.fruit.controller.admin.inventory.vo.transfer;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import javax.validation.constraints.*;
import java.math.BigDecimal;

@Schema(description = "管理后台 - 库存调拨明细新增/修改 Request VO")
@Data
public class InventoryTransferItemSaveReqVO {

    @Schema(description = "编号", example = "29009")
    private Long id;

    @Schema(description = "产品快照编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "2048")
    @NotNull(message = "产品编号不能为空")
    private Long productId;

    @Schema(description = "批次编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "3072")
    @NotNull(message = "批次编号不能为空")
    private Long batchId;

    @Schema(description = "调拨数量（kg，>0）", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "调拨数量不能为空")
    @DecimalMin(value = "0.001", message = "调拨数量必须大于 0")
    private BigDecimal quantity;

}
