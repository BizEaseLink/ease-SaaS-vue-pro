package cn.iocoder.yudao.module.fruit.controller.admin.inventory.vo.transfer;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import java.time.LocalDateTime;
import java.util.List;

@Schema(description = "管理后台 - 库存调拨单 Response VO")
@Data
public class InventoryTransferRespVO {

    @Schema(description = "编号", example = "29009")
    private Long id;

    @Schema(description = "调拨单号", example = "IT202612001")
    private String transferNo;

    @Schema(description = "调出仓库编号", example = "2048")
    private Long fromWarehouseId;

    @Schema(description = "调出库位编号（0=无库位哨兵）", example = "0")
    private Long fromLocationId;

    @Schema(description = "调入仓库编号", example = "2049")
    private Long toWarehouseId;

    @Schema(description = "调入库位编号（0=无库位哨兵）", example = "0")
    private Long toLocationId;

    @Schema(description = "状态（DRAFT/CONFIRMED/CANCELLED）", example = "DRAFT")
    private String status;

    @Schema(description = "确认人")
    private String confirmUser;

    @Schema(description = "确认时间")
    private LocalDateTime confirmTime;

    @Schema(description = "反确认原因")
    private String cancelReason;

    @Schema(description = "备注", example = "随便")
    private String remark;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "明细列表")
    private List<InventoryTransferItemRespVO> items;

}
