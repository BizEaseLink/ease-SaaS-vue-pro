package cn.iocoder.yudao.module.fruit.controller.admin.record.vo;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Schema(description = "管理后台 - 生产计件明细汇总 Response VO")
@Data
public class ProductionLaborDetailSummaryRespVO {

    @Schema(description = "员工编号")
    private Long employeeId;
    @Schema(description = "员工姓名")
    private String employeeName;
    @Schema(description = "品种编号（批次维度）")
    private Long fruitTypeId;
    @Schema(description = "品种名称")
    private String fruitTypeName;
    @Schema(description = "工序编号")
    private Long processTypeId;
    @Schema(description = "工序名称")
    private String processTypeName;
    @Schema(description = "生产日期")
    private LocalDate productionDate;
    @Schema(description = "计件数量合计")
    @JsonSerialize(using = ToStringSerializer.class)
    private BigDecimal quantity;
    @Schema(description = "金额合计 = Σ(quantity × unit_price)")
    @JsonSerialize(using = ToStringSerializer.class)
    private BigDecimal amount;

}
