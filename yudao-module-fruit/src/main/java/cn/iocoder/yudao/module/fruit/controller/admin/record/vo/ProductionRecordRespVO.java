package cn.iocoder.yudao.module.fruit.controller.admin.record.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Schema(description = "管理后台 - 生产记录 Response VO")
@Data
public class ProductionRecordRespVO {

    @Schema(description = "编号")
    private Long id;
    @Schema(description = "记录号")
    private String recordNo;
    @Schema(description = "生产批次编号")
    private Long productionBatchId;
    @Schema(description = "生产批次号（打印展示）")
    private String batchNo;
    @Schema(description = "品种编号")
    private Long fruitTypeId;
    @Schema(description = "品种名称（打印展示）")
    private String fruitTypeName;
    @Schema(description = "员工编号")
    private Long employeeId;
    @Schema(description = "员工名称（打印展示）")
    private String employeeName;
    @Schema(description = "生产日期")
    private LocalDate productionDate;
    @Schema(description = "投入重量（去皮原料量，kg）")
    private BigDecimal inputWeight;
    @Schema(description = "去皮去心计件数量")
    private BigDecimal pieceworkQuantity;
    @Schema(description = "状态（DRAFT/CONFIRMED/CANCELLED）")
    private String status;
    @Schema(description = "备注")
    private String remark;
    @Schema(description = "创建时间")
    private LocalDateTime createTime;

}
