package cn.iocoder.yudao.module.fruit.controller.admin.receipt.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import javax.validation.constraints.*;
import java.math.BigDecimal;

@Schema(description = "管理后台 - 原料验收单明细新增/修改 Request VO")
@Data
public class RawMaterialReceiptItemSaveReqVO {

    @Schema(description = "编号", example = "29009")
    private Long id;

    @Schema(description = "品种编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1024")
    @NotNull(message = "品种编号不能为空")
    private Long fruitTypeId;

    @Schema(description = "原料 SKU 编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "2048")
    @NotNull(message = "原料 SKU 编号不能为空")
    private Long productId;

    @Schema(description = "到货重量（>0）", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "到货重量不能为空")
    @DecimalMin(value = "0.001", message = "到货重量必须大于 0")
    private BigDecimal supplierWeight;

    @Schema(description = "扣减比例（≥0，与扣减重量二选一必填）", example = "0.05")
    @DecimalMin(value = "0", message = "扣减比例不能为负")
    private BigDecimal deductionRate;

    @Schema(description = "扣减重量（与扣减比例二选一必填）", example = "50")
    @DecimalMin(value = "0", message = "扣减重量不能为负")
    private BigDecimal deductionWeight;

    @Schema(description = "扣减原因（腐烂/损坏/杂质/不达标）", example = "腐烂")
    private String deductionReason;

    @Schema(description = "单价", requiredMode = Schema.RequiredMode.REQUIRED, example = "3.0000")
    @NotNull(message = "单价不能为空")
    @DecimalMin(value = "0", message = "单价不能为负")
    private BigDecimal unitPrice;

    @Schema(description = "备注", example = "随便")
    private String remark;

}
