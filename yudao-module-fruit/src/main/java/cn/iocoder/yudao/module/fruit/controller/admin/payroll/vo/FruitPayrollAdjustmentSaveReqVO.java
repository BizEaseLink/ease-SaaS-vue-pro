package cn.iocoder.yudao.module.fruit.controller.admin.payroll.vo;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.Valid;
import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.List;

@Schema(description = "管理后台 - 工资调整单创建 Request VO")
@Data
public class FruitPayrollAdjustmentSaveReqVO {

    @Schema(description = "原结算单编号", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "原结算单编号不能为空")
    private Long payrollId;
    @Schema(description = "类型（SUPPLEMENT 补差 / REVERSE 冲销）", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "调整类型不能为空")
    private String type;
    @Schema(description = "调整额（冲销必填负数；补差由明细合计计算，可不传）")
    @DecimalMin(value = "-99999999.99", message = "调整额超出范围")
    @JsonSerialize(using = ToStringSerializer.class)
    private BigDecimal adjustAmount;
    @Schema(description = "原因", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "调整原因不能为空")
    private String reason;
    @Schema(description = "补差明细（SUPPLEMENT 必填，REVERSE 忽略）")
    @Valid
    private List<FruitPayrollAdjustmentItemSaveReqVO> items;

}
