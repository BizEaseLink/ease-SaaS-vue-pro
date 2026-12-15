package cn.iocoder.yudao.module.fruit.controller.admin.inventory.vo.check;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import java.time.LocalDateTime;
import java.util.List;

@Schema(description = "管理后台 - 库存盘点单 Response VO")
@Data
public class InventoryCheckRespVO {

    @Schema(description = "编号", example = "29009")
    private Long id;

    @Schema(description = "盘点单号", example = "IC202612001")
    private String checkNo;

    @Schema(description = "盘点仓库编号", example = "2048")
    private Long warehouseId;

    @Schema(description = "盘点时间")
    private LocalDateTime checkTime;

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
    private List<InventoryCheckItemRespVO> items;

}
