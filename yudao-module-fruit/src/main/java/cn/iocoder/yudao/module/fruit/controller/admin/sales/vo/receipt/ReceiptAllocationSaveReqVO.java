package cn.iocoder.yudao.module.fruit.controller.admin.sales.vo.receipt;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import javax.validation.constraints.*;
import java.math.BigDecimal;

@Schema(description = "管理后台 - 收款核销分配 Request VO")
@Data
public class ReceiptAllocationSaveReqVO {

    @Schema(description = "应收单编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "29007")
    @NotNull(message = "应收单编号不能为空")
    private Long receivableId;

    @Schema(description = "本次核销金额（>0，≤该应收可核销余额）", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "核销金额不能为空")
    @DecimalMin(value = "0.01", message = "核销金额必须大于 0")
    private BigDecimal allocatedAmount;

}
