package cn.iocoder.yudao.module.fruit.controller.admin.payroll.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import java.time.LocalDate;
import java.util.List;

@Schema(description = "管理后台 - 工资结算单创建 Request VO")
@Data
public class FruitPayrollSaveReqVO {

    @Schema(description = "结算区间起", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "结算区间起不能为空")
    private LocalDate periodStart;
    @Schema(description = "结算区间止", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "结算区间止不能为空")
    private LocalDate periodEnd;
    @Schema(description = "员工范围描述")
    private String employeeScope;
    @Schema(description = "备注")
    private String remark;
    @Schema(description = "结算明细列表", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "结算明细不能为空")
    @Valid
    private List<FruitPayrollDetailSaveReqVO> details;
    @Schema(description = "扣款/补助列表")
    @Valid
    private List<FruitPayrollDeductionSaveReqVO> deductions;

}
