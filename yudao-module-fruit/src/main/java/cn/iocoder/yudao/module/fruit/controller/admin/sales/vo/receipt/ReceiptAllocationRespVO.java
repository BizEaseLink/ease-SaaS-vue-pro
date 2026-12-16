package cn.iocoder.yudao.module.fruit.controller.admin.sales.vo.receipt;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import java.math.BigDecimal;

@Schema(description = "管理后台 - 收款核销分配 Response VO")
@Data
public class ReceiptAllocationRespVO {

    @Schema(description = "编号", example = "29009")
    private Long id;

    @Schema(description = "收款单编号", example = "29008")
    private Long receiptId;

    @Schema(description = "应收单编号", example = "29007")
    private Long receivableId;

    @Schema(description = "本次核销金额", example = "500.00")
    @JsonSerialize(using = ToStringSerializer.class)
    private BigDecimal allocatedAmount;

}
