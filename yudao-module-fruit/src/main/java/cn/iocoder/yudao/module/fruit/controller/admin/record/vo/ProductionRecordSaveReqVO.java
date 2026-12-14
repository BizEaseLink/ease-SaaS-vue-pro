package cn.iocoder.yudao.module.fruit.controller.admin.record.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;

@Schema(description = "管理后台 - 生产记录创建/更新 Request VO")
@Data
public class ProductionRecordSaveReqVO {

    @Schema(description = "编号（更新时必填）")
    private Long id;

    @Schema(description = "记录号（创建时可空，空则按编码规则生成）")
    private String recordNo;

    @Schema(description = "生产批次编号", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "生产批次不能为空")
    private Long productionBatchId;

    @Schema(description = "品种编号", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "品种不能为空")
    private Long fruitTypeId;

    @Schema(description = "员工编号", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "员工不能为空")
    private Long employeeId;

    @Schema(description = "生产日期", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "生产日期不能为空")
    private LocalDate productionDate;

    @Schema(description = "投入重量（去皮原料量，kg，INV-21）", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "投入重量不能为空")
    private BigDecimal inputWeight;

    @Schema(description = "去皮去心计件数量（INV-14 PEEL_CORE）", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "计件数量不能为空")
    private BigDecimal pieceworkQuantity;

    @Schema(description = "备注")
    private String remark;

}
