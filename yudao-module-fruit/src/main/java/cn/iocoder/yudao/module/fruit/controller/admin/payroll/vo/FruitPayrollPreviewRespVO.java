package cn.iocoder.yudao.module.fruit.controller.admin.payroll.vo;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Schema(description = "管理后台 - 工资结算预览项 Response VO")
@Data
public class FruitPayrollPreviewRespVO {

    @Schema(description = "计件明细编号")
    private Long productionLaborDetailId;
    @Schema(description = "生产记录编号")
    private Long productionRecordId;
    @Schema(description = "员工编号")
    private Long employeeId;
    @Schema(description = "员工姓名")
    private String employeeName;
    @Schema(description = "品种编号")
    private Long fruitTypeId;
    @Schema(description = "品种名称")
    private String fruitTypeName;
    @Schema(description = "工序编号")
    private Long processTypeId;
    @Schema(description = "工序名称")
    private String processTypeName;
    @Schema(description = "生产日期")
    private LocalDate productionDate;
    @Schema(description = "计件数量")
    @JsonSerialize(using = ToStringSerializer.class)
    private BigDecimal quantity;
    @Schema(description = "单价快照（元/kg，INV-3）")
    @JsonSerialize(using = ToStringSerializer.class)
    private BigDecimal unitPrice;
    @Schema(description = "金额 = quantity × unitPrice")
    @JsonSerialize(using = ToStringSerializer.class)
    private BigDecimal amount;
    @Schema(description = "备注")
    private String remark;

}
