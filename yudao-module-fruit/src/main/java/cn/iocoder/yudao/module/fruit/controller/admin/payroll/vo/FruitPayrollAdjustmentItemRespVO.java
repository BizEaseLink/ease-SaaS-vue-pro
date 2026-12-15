package cn.iocoder.yudao.module.fruit.controller.admin.payroll.vo;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

@Schema(description = "管理后台 - 工资调整单补差明细 Response VO")
@Data
public class FruitPayrollAdjustmentItemRespVO {

    @Schema(description = "编号")
    private Long id;
    @Schema(description = "调整单编号")
    private Long adjustmentId;
    @Schema(description = "原结算单编号")
    private Long payrollId;
    @Schema(description = "员工编号（空=不挂个人/整单）")
    private Long employeeId;
    @Schema(description = "类型（DEDUCTION 扣款 / SUBSIDY 补助）")
    private String type;
    @Schema(description = "项名称")
    private String itemName;
    @Schema(description = "金额（正数）")
    @JsonSerialize(using = ToStringSerializer.class)
    private BigDecimal amount;
    @Schema(description = "原因")
    private String reason;

}
