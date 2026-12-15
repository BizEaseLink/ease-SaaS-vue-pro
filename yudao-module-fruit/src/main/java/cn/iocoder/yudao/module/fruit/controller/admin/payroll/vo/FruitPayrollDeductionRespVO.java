package cn.iocoder.yudao.module.fruit.controller.admin.payroll.vo;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

@Schema(description = "管理后台 - 工资扣款/补助 Response VO")
@Data
public class FruitPayrollDeductionRespVO {

    @Schema(description = "编号")
    private Long id;
    @Schema(description = "结算单编号")
    private Long payrollId;
    @Schema(description = "类型（DEDUCTION/SUBSIDY）")
    private String type;
    @Schema(description = "员工编号")
    private Long employeeId;
    @Schema(description = "扣款/补助项名称")
    private String itemName;
    @Schema(description = "金额")
    @JsonSerialize(using = ToStringSerializer.class)
    private BigDecimal amount;
    @Schema(description = "原因")
    private String reason;

}
