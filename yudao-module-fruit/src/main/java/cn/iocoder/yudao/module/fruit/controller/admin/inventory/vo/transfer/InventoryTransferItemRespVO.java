package cn.iocoder.yudao.module.fruit.controller.admin.inventory.vo.transfer;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import java.math.BigDecimal;

@Schema(description = "管理后台 - 库存调拨明细 Response VO")
@Data
public class InventoryTransferItemRespVO {

    @Schema(description = "编号", example = "29009")
    private Long id;

    @Schema(description = "调拨单头编号", example = "29009")
    private Long transferId;

    @Schema(description = "产品快照编号", example = "2048")
    private Long productId;

    @Schema(description = "批次编号", example = "3072")
    private Long batchId;

    @Schema(description = "调拨数量（kg）", example = "100.000")
    @JsonSerialize(using = ToStringSerializer.class)
    private BigDecimal quantity;

}
