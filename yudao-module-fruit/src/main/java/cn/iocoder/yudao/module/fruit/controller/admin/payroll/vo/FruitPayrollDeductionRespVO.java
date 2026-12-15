package cn.iocoder.yudao.module.fruit.controller.admin.payroll.vo;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Schema(description = "管理后台 - 工资扣款/补助 Response VO")
@Data
public class FruitPayrollDeductionRespVO {

    @Schema(description = "编号")
    private Long id;
    @Schema(description = "结算单编号")
    private Long payrollId;
    @Schema(description = "类型（DEDUCTION/SUBSIDY）")
    private String type;
    @Schema(description = "范围（MONTHLY/SINGLE）")
    private String scopeType;
    @Schema(description = "单笔目标日期")
    private LocalDate targetDate;
    @Schema(description = "金额")
    @JsonSerialize(using = ToStringSerializer.class)
    private BigDecimal amount;
    @Schema(description = "原因")
    private String reason;

}
