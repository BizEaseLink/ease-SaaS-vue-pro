package cn.iocoder.yudao.module.fruit.controller.admin.inventory.vo;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

@Schema(description = "管理后台 - 库存余额 Response VO")
@Data
public class InventoryBalanceRespVO {

    @Schema(description = "编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Long id;

    @Schema(description = "产品编号", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long productId;

    @Schema(description = "批次编号（0=无批次）")
    private Long batchId;

    @Schema(description = "仓库编号", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long warehouseId;

    @Schema(description = "库位编号（0=无库位）")
    private Long locationId;

    @Schema(description = "仓库名称")
    private String warehouseName;

    @Schema(description = "库位名称")
    private String locationName;

    @Schema(description = "余额", requiredMode = Schema.RequiredMode.REQUIRED, example = "1250.500")
    @JsonSerialize(using = ToStringSerializer.class) // [INV-1] 数量按字符串序列化，禁浮点
    private BigDecimal quantity;

}
