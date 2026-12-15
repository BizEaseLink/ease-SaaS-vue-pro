package cn.iocoder.yudao.module.fruit.controller.admin.payroll.vo;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Schema(description = "管理后台 - 工资结算单 Response VO")
@Data
public class FruitPayrollRespVO {

    @Schema(description = "编号")
    private Long id;
    @Schema(description = "结算单号")
    private String payrollNo;
    @Schema(description = "结算区间起")
    private LocalDate periodStart;
    @Schema(description = "结算区间止")
    private LocalDate periodEnd;
    @Schema(description = "状态（DRAFT/CONFIRMED/CANCELLED）")
    private String status;
    @Schema(description = "计件总额")
    @JsonSerialize(using = ToStringSerializer.class)
    private BigDecimal totalAmount;
    @Schema(description = "扣款合计")
    @JsonSerialize(using = ToStringSerializer.class)
    private BigDecimal deductionAmount;
    @Schema(description = "补助合计")
    @JsonSerialize(using = ToStringSerializer.class)
    private BigDecimal subsidyAmount;
    @Schema(description = "实发")
    @JsonSerialize(using = ToStringSerializer.class)
    private BigDecimal netAmount;
    @Schema(description = "员工范围描述")
    private String employeeScope;
    @Schema(description = "确认人")
    private String confirmUser;
    @Schema(description = "确认时间")
    private LocalDateTime confirmTime;
    @Schema(description = "反确认原因")
    private String cancelReason;
    @Schema(description = "备注")
    private String remark;
    @Schema(description = "创建时间")
    private LocalDateTime createTime;

}
