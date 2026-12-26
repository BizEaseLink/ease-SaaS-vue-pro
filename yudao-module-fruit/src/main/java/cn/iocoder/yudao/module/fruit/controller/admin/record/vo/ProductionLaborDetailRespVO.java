package cn.iocoder.yudao.module.fruit.controller.admin.record.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Schema(description = "管理后台 - 生产计件明细 Response VO")
@Data
public class ProductionLaborDetailRespVO {

    @Schema(description = "编号")
    private Long id;
    @Schema(description = "生产记录编号")
    private Long productionRecordId;
    @Schema(description = "生产记录号（打印展示）")
    private String productionRecordNo;
    @Schema(description = "员工编号")
    private Long employeeId;
    @Schema(description = "员工姓名")
    private String employeeName;
    @Schema(description = "工序编号")
    private Long processTypeId;
    @Schema(description = "工序名称")
    private String processTypeName;
    @Schema(description = "计件数量")
    private BigDecimal quantity;
    @Schema(description = "单价快照（元/kg）")
    private BigDecimal unitPrice;
    @Schema(description = "结算状态（UNSETTLED/SETTLED）")
    private String settlementStatus;
    @Schema(description = "备注")
    private String remark;
    @Schema(description = "创建时间")
    private LocalDateTime createTime;

}
