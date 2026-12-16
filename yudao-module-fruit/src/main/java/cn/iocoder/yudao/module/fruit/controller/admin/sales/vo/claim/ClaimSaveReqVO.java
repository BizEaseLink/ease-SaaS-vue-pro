package cn.iocoder.yudao.module.fruit.controller.admin.sales.vo.claim;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import javax.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Schema(description = "管理后台 - 索赔单新增/修改 Request VO")
@Data
public class ClaimSaveReqVO {

    @Schema(description = "编号", example = "29009")
    private Long id;

    @Schema(description = "索赔单号（空则按 CLAIM 编码规则自动生成）", example = "CL202612001")
    private String claimNo;

    @Schema(description = "客户编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "2048")
    @NotNull(message = "客户不能为空")
    private Long customerId;

    @Schema(description = "关联订单编号（可空）", example = "29008")
    private Long orderId;

    @Schema(description = "关联发货单编号（可空）", example = "29007")
    private Long deliveryId;

    @Schema(description = "产品编号（可空）", example = "2048")
    private Long productId;

    @Schema(description = "批次编号（可空）", example = "3072")
    private Long batchId;

    @Schema(description = "问题原因")
    private String reason;

    @Schema(description = "索赔金额（>0）", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "索赔金额不能为空")
    @DecimalMin(value = "0.01", message = "索赔金额必须大于 0")
    private BigDecimal claimAmount;

    @Schema(description = "处理方式（字典：单独赔偿/冲减应收等）", requiredMode = Schema.RequiredMode.REQUIRED, example = "SEPARATE_COMPENSATION")
    @NotBlank(message = "处理方式不能为空")
    private String handleType;

    @Schema(description = "证据附件")
    private String evidenceUrl;

    @Schema(description = "备注", example = "随便")
    private String remark;

}
