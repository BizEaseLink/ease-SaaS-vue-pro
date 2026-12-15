package cn.iocoder.yudao.module.fruit.controller.admin.payroll.vo;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Schema(description = "管理后台 - 工资结算明细 Response VO")
@Data
public class FruitPayrollDetailRespVO {

    @Schema(description = "编号")
    private Long id;
    @Schema(description = "结算单编号")
    private Long payrollId;
    @Schema(description = "计件明细编号")
    private Long productionLaborDetailId;
    @Schema(description = "员工编号快照")
    private Long employeeId;
    @Schema(description = "员工姓名")
    private String employeeName;
    @Schema(description = "品种编号快照")
    private Long fruitTypeId;
    @Schema(description = "品种名称")
    private String fruitTypeName;
    @Schema(description = "工序编号快照")
    private Long processTypeId;
    @Schema(description = "工序名称")
    private String processTypeName;
    @Schema(description = "生产日期快照")
    private LocalDate productionDate;
    @Schema(description = "计件数量快照")
    @JsonSerialize(using = ToStringSerializer.class)
    private BigDecimal quantity;
    @Schema(description = "实际单价快照")
    @JsonSerialize(using = ToStringSerializer.class)
    private BigDecimal unitPrice;
    @Schema(description = "金额快照")
    @JsonSerialize(using = ToStringSerializer.class)
    private BigDecimal amount;
    @Schema(description = "备注")
    private String remark;

}
