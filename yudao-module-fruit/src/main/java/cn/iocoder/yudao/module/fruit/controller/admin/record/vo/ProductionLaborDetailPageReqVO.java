package cn.iocoder.yudao.module.fruit.controller.admin.record.vo;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Schema(description = "管理后台 - 生产计件明细分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
public class ProductionLaborDetailPageReqVO extends PageParam {

    @Schema(description = "生产记录编号")
    private Long productionRecordId;
    @Schema(description = "员工编号")
    private Long employeeId;
    @Schema(description = "工序编号")
    private Long processTypeId;
    @Schema(description = "结算状态（UNSETTLED/SETTLED）")
    private String settlementStatus;

}
