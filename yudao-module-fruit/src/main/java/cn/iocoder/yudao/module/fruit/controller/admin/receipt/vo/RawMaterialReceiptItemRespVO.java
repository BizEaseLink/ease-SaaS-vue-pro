package cn.iocoder.yudao.module.fruit.controller.admin.receipt.vo;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import java.math.BigDecimal;

@Schema(description = "管理后台 - 原料验收单明细 Response VO")
@Data
public class RawMaterialReceiptItemRespVO {

    @Schema(description = "编号", example = "29009")
    private Long id;

    @Schema(description = "验收单头编号", example = "3072")
    private Long receiptId;

    @Schema(description = "品种编号", example = "1024")
    private Long fruitTypeId;

    @Schema(description = "品种名称（打印展示）")
    private String fruitTypeName;

    @Schema(description = "原料 SKU 编号", example = "2048")
    private Long productId;

    @Schema(description = "原料 SKU 名称（打印展示）")
    private String productName;

    @Schema(description = "到货重量", example = "1000.000")
    @JsonSerialize(using = ToStringSerializer.class)
    private BigDecimal supplierWeight;

    @Schema(description = "扣减比例", example = "0.05000")
    @JsonSerialize(using = ToStringSerializer.class)
    private BigDecimal deductionRate;

    @Schema(description = "扣减重量", example = "50.000")
    @JsonSerialize(using = ToStringSerializer.class)
    private BigDecimal deductionWeight;

    @Schema(description = "入库净重", example = "950.000")
    @JsonSerialize(using = ToStringSerializer.class)
    private BigDecimal acceptedWeight;

    @Schema(description = "扣减原因", example = "腐烂")
    private String deductionReason;

    @Schema(description = "单价", example = "3.0000")
    @JsonSerialize(using = ToStringSerializer.class)
    private BigDecimal unitPrice;

    @Schema(description = "结算额", example = "2850.00")
    @JsonSerialize(using = ToStringSerializer.class)
    private BigDecimal settlementAmount;

    @Schema(description = "备注", example = "随便")
    private String remark;

}
