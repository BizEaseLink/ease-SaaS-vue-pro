package cn.iocoder.yudao.module.fruit.controller.admin.record.vo;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Schema(description = "管理后台 - 生产记录分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
public class ProductionRecordPageReqVO extends PageParam {

    @Schema(description = "生产批次编号")
    private Long productionBatchId;
    @Schema(description = "品种编号")
    private Long fruitTypeId;
    @Schema(description = "员工编号")
    private Long employeeId;
    @Schema(description = "状态（DRAFT/CONFIRMED/CANCELLED）")
    private String status;

}
