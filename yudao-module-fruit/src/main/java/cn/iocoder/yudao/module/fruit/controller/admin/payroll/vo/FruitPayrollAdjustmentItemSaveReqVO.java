package cn.iocoder.yudao.module.fruit.controller.admin.payroll.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;

@Schema(description = "管理后台 - 工资调整单补差明细 Request VO")
@Data
public class FruitPayrollAdjustmentItemSaveReqVO {

    @Schema(description = "员工编号（空=不挂个人/整单）")
    private Long employeeId;
    @Schema(description = "类型（DEDUCTION 扣款 / SUBSIDY 补助）", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "明细类型不能为空")
    private String type;
    @Schema(description = "项名称", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "项名称不能为空")
    private String itemName;
    @Schema(description = "金额（正数）", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "明细金额不能为空")
    @DecimalMin(value = "0.00", message = "明细金额不能为负")
    private BigDecimal amount;
    @Schema(description = "原因")
    private String reason;

}
