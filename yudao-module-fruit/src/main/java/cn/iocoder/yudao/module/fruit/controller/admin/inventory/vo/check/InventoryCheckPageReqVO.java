package cn.iocoder.yudao.module.fruit.controller.admin.inventory.vo.check;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Schema(description = "管理后台 - 库存盘点单分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
public class InventoryCheckPageReqVO extends PageParam {

    @Schema(description = "盘点单号")
    private String checkNo;

    @Schema(description = "盘点仓库编号", example = "2048")
    private Long warehouseId;

    @Schema(description = "状态（DRAFT/CONFIRMED/CANCELLED）", example = "DRAFT")
    private String status;

    @Schema(description = "盘点时间-起")
    private LocalDateTime checkTimeStart;

    @Schema(description = "盘点时间-止")
    private LocalDateTime checkTimeEnd;

}
