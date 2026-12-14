package cn.iocoder.yudao.module.fruit.controller.admin.inventory.vo;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Schema(description = "管理后台 - 库存流水 Response VO")
@Data
public class InventoryTransactionRespVO {

    @Schema(description = "编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Long id;

    @Schema(description = "流水号", requiredMode = Schema.RequiredMode.REQUIRED)
    private String transactionNo;

    @Schema(description = "流水类型")
    private String transactionType;

    @Schema(description = "业务类型")
    private String bizType;

    @Schema(description = "来源单据类型")
    private String sourceType;

    @Schema(description = "来源单据编号")
    private Long sourceId;

    @Schema(description = "产品编号")
    private Long productId;

    @Schema(description = "批次编号（0=无批次）")
    private Long batchId;

    @Schema(description = "仓库编号")
    private Long warehouseId;

    @Schema(description = "库位编号（0=无库位）")
    private Long locationId;

    @Schema(description = "仓库名称")
    private String warehouseName;

    @Schema(description = "库位名称")
    private String locationName;

    @Schema(description = "变动数量（正负）")
    @JsonSerialize(using = ToStringSerializer.class) // [INV-1]
    private BigDecimal quantity;

    @Schema(description = "变动后余额")
    @JsonSerialize(using = ToStringSerializer.class) // [INV-1]
    private BigDecimal balanceAfter;

    @Schema(description = "发生时间")
    private LocalDateTime occurredAt;

}
