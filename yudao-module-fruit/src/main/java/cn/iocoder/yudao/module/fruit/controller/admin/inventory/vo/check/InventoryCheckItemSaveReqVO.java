package cn.iocoder.yudao.module.fruit.controller.admin.inventory.vo.check;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import javax.validation.constraints.*;
import java.math.BigDecimal;

@Schema(description = "管理后台 - 库存盘点明细新增/修改 Request VO")
@Data
public class InventoryCheckItemSaveReqVO {

    @Schema(description = "编号", example = "29009")
    private Long id;

    @Schema(description = "产品快照编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "2048")
    @NotNull(message = "产品编号不能为空")
    private Long productId;

    @Schema(description = "批次编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "3072")
    @NotNull(message = "批次编号不能为空")
    private Long batchId;

    @Schema(description = "库位编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "0")
    @NotNull(message = "库位编号不能为空")
    private Long locationId;

    @Schema(description = "实盘数量（>=0）", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "实盘数量不能为空")
    @DecimalMin(value = "0", message = "实盘数量不能为负")
    private BigDecimal actualQuantity;

    @Schema(description = "差异原因", example = "损耗")
    private String remark;

}
