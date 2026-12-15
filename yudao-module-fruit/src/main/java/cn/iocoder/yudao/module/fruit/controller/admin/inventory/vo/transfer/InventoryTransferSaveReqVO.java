package cn.iocoder.yudao.module.fruit.controller.admin.inventory.vo.transfer;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import javax.validation.Valid;
import javax.validation.constraints.*;
import java.util.List;

@Schema(description = "管理后台 - 库存调拨单新增/修改 Request VO")
@Data
public class InventoryTransferSaveReqVO {

    @Schema(description = "编号", example = "29009")
    private Long id;

    @Schema(description = "调拨单号（空则按 INVENTORY_TRANSFER 编码规则自动生成）", example = "IT202612001")
    private String transferNo;

    @Schema(description = "调出仓库编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "2048")
    @NotNull(message = "调出仓库编号不能为空")
    private Long fromWarehouseId;

    @Schema(description = "调出库位编号（属于调出仓库，0=无库位哨兵）", requiredMode = Schema.RequiredMode.REQUIRED, example = "0")
    @NotNull(message = "调出库位编号不能为空")
    private Long fromLocationId;

    @Schema(description = "调入仓库编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "2049")
    @NotNull(message = "调入仓库编号不能为空")
    private Long toWarehouseId;

    @Schema(description = "调入库位编号（属于调入仓库，0=无库位哨兵）", requiredMode = Schema.RequiredMode.REQUIRED, example = "0")
    @NotNull(message = "调入库位编号不能为空")
    private Long toLocationId;

    @Schema(description = "备注", example = "随便")
    private String remark;

    @Schema(description = "明细列表", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "调拨明细不能为空")
    @Valid
    private List<InventoryTransferItemSaveReqVO> items;

}
