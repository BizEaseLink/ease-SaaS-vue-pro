package cn.iocoder.yudao.module.fruit.controller.admin.inventory.vo.transfer;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Schema(description = "管理后台 - 库存调拨单分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
public class InventoryTransferPageReqVO extends PageParam {

    @Schema(description = "调拨单号")
    private String transferNo;

    @Schema(description = "调出仓库编号", example = "2048")
    private Long fromWarehouseId;

    @Schema(description = "调入仓库编号", example = "2049")
    private Long toWarehouseId;

    @Schema(description = "状态（DRAFT/CONFIRMED/CANCELLED）", example = "DRAFT")
    private String status;

}
