package cn.iocoder.yudao.module.fruit.controller.admin.sales.vo.receipt;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import javax.validation.Valid;
import javax.validation.constraints.*;
import java.math.BigDecimal;
import java.util.List;

@Schema(description = "管理后台 - 收款手工核销 Request VO")
@Data
public class ReceiptAllocateReqVO {

    @Schema(description = "收款单编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "29008")
    @NotNull(message = "收款单编号不能为空")
    private Long receiptId;

    @Schema(description = "核销分配列表（可多条，一笔收款核销多单应收）", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "核销分配不能为空")
    @Valid
    private List<ReceiptAllocationSaveReqVO> allocations;

}
