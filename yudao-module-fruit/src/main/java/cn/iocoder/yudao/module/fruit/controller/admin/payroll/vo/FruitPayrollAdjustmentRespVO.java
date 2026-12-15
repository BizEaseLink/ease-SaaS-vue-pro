package cn.iocoder.yudao.module.fruit.controller.admin.payroll.vo;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Schema(description = "管理后台 - 工资调整单 Response VO")
@Data
public class FruitPayrollAdjustmentRespVO {

    @Schema(description = "编号")
    private Long id;
    @Schema(description = "原结算单编号")
    private Long payrollId;
    @Schema(description = "原结算单号")
    private String payrollNo;
    @Schema(description = "类型（SUPPLEMENT 补差 / REVERSE 冲销）")
    private String type;
    @Schema(description = "调整额")
    @JsonSerialize(using = ToStringSerializer.class)
    private BigDecimal adjustAmount;
    @Schema(description = "原因")
    private String reason;
    @Schema(description = "创建人")
    private String creator;
    @Schema(description = "创建时间")
    private LocalDateTime createTime;

}
