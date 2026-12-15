package cn.iocoder.yudao.module.fruit.controller.admin.payroll.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.time.LocalDate;
import java.util.List;

@Schema(description = "管理后台 - 工资结算预览 Request VO")
@Data
public class FruitPayrollPreviewReqVO {

    @Schema(description = "结算区间起", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "结算区间起不能为空")
    private LocalDate periodStart;
    @Schema(description = "结算区间止", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "结算区间止不能为空")
    private LocalDate periodEnd;
    @Schema(description = "员工编号列表（可选，空=全部）")
    private List<Long> employeeIds;

}
