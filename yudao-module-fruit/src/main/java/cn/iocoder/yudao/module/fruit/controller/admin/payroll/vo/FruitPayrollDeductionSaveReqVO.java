package cn.iocoder.yudao.module.fruit.controller.admin.payroll.vo;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;

@Schema(description = "管理后台 - 工资扣款/补助项 Request VO")
@Data
public class FruitPayrollDeductionSaveReqVO {

    @Schema(description = "类型（DEDUCTION 扣款 / SUBSIDY 补助）", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "类型不能为空")
    private String type;
    @Schema(description = "范围（MONTHLY 按月固定 / SINGLE 单笔临时）", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "范围类型不能为空")
    private String scopeType;
    @Schema(description = "单笔目标日期（SINGLE 用，MONTHLY 可空）")
    private LocalDate targetDate;
    @Schema(description = "金额（正数）", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "金额不能为空")
    @DecimalMin(value = "0.01", message = "金额必须大于 0")
    @JsonSerialize(using = ToStringSerializer.class)
    private BigDecimal amount;
    @Schema(description = "原因")
    private String reason;

}
