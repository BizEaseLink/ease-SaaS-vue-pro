package cn.iocoder.yudao.module.fruit.controller.admin.payroll.vo;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.Digits;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;

@Schema(description = "管理后台 - 工资结算明细项 Request VO")
@Data
public class FruitPayrollDetailSaveReqVO {

    @Schema(description = "计件明细编号", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "计件明细编号不能为空")
    private Long productionLaborDetailId;
    @Schema(description = "逐条覆盖实际单价（元/kg，空则取快照单价）")
    @DecimalMin(value = "0.0001", message = "单价必须大于 0")
    @Digits(integer = 8, fraction = 4, message = "单价整数位不超过 8 位、小数位不超过 4 位")
    @JsonSerialize(using = ToStringSerializer.class)
    private BigDecimal overrideUnitPrice;
    @Schema(description = "逐条覆盖实际数量（空则取快照数量）")
    @DecimalMin(value = "0", message = "数量不能为负")
    @Digits(integer = 10, fraction = 3, message = "数量整数位不超过 10 位、小数位不超过 3 位")
    @JsonSerialize(using = ToStringSerializer.class)
    private BigDecimal overrideQuantity;
    @Schema(description = "备注")
    private String remark;

}
