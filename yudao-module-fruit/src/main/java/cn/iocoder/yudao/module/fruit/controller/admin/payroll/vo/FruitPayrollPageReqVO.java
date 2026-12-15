package cn.iocoder.yudao.module.fruit.controller.admin.payroll.vo;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;

@Schema(description = "管理后台 - 工资结算单分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
public class FruitPayrollPageReqVO extends PageParam {

    @Schema(description = "结算单号")
    private String payrollNo;
    @Schema(description = "状态（DRAFT/CONFIRMED/CANCELLED）")
    private String status;
    @Schema(description = "结算区间起")
    private LocalDate periodStart;
    @Schema(description = "结算区间止")
    private LocalDate periodEnd;

}
