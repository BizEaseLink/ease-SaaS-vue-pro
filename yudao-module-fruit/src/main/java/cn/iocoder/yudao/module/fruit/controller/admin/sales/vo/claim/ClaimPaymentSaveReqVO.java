package cn.iocoder.yudao.module.fruit.controller.admin.sales.vo.claim;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import javax.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Schema(description = "管理后台 - 索赔赔偿付款新增 Request VO")
@Data
public class ClaimPaymentSaveReqVO {

    @Schema(description = "关联索赔单编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "29008")
    @NotNull(message = "索赔单不能为空")
    private Long claimId;

    @Schema(description = "实际付款金额（>0）", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "付款金额不能为空")
    @DecimalMin(value = "0.01", message = "付款金额必须大于 0")
    private BigDecimal paymentAmount;

    @Schema(description = "付款时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "付款时间不能为空")
    private LocalDateTime paymentTime;

    @Schema(description = "付款方式（字典）")
    private String payMethod;

    @Schema(description = "备注", example = "随便")
    private String remark;

}
