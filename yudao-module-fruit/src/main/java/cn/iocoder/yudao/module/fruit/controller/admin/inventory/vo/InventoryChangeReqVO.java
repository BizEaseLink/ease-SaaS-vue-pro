package cn.iocoder.yudao.module.fruit.controller.admin.inventory.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.DecimalMax;
import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Schema(description = "管理后台 - 库存变动 Request VO")
@Data
public class InventoryChangeReqVO {

    @Schema(description = "业务类型（验收/投入/成品入库/销售出库/样品/领用/报废/调拨/盘盈盘亏）", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "业务类型不能为空")
    private String bizType;

    @Schema(description = "流水类型（IN/OUT/TRANSFER_IN/TRANSFER_OUT/ADJUST）", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "流水类型不能为空")
    private String transactionType;

    @Schema(description = "产品编号", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "产品编号不能为空")
    private Long productId;

    @Schema(description = "批次编号（可空，空=0 无批次哨兵）")
    private Long batchId;

    @Schema(description = "仓库编号", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "仓库编号不能为空")
    private Long warehouseId;

    @Schema(description = "库位编号（可空，空=0 无库位哨兵）")
    private Long locationId;

    @Schema(description = "变动数量（正=入库/增加，负=出库/扣减）", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "变动数量不能为空")
    @DecimalMin(value = "-999999999999.999", message = "变动数量超出 DECIMAL(12,3) 范围")
    @DecimalMax(value = "999999999999.999", message = "变动数量超出 DECIMAL(12,3) 范围")
    private java.math.BigDecimal quantity;

    @Schema(description = "来源单据类型（可追溯，可空）")
    private String sourceType;

    @Schema(description = "来源单据编号（可追溯，可空）")
    private Long sourceId;

}
