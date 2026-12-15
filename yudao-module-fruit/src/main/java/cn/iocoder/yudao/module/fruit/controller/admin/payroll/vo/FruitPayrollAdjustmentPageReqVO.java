package cn.iocoder.yudao.module.fruit.controller.admin.payroll.vo;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Schema(description = "管理后台 - 工资调整单分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
public class FruitPayrollAdjustmentPageReqVO extends PageParam {

    @Schema(description = "原结算单编号")
    private Long payrollId;
    @Schema(description = "类型（SUPPLEMENT/REVERSE）")
    private String type;

}
