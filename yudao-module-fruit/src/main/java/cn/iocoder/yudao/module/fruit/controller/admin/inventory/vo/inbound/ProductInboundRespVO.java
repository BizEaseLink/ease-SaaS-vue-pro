package cn.iocoder.yudao.module.fruit.controller.admin.inventory.vo.inbound;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import java.time.LocalDateTime;
import java.util.List;

@Schema(description = "管理后台 - 成品入库单 Response VO")
@Data
public class ProductInboundRespVO {

    @Schema(description = "编号", example = "29009")
    private Long id;

    @Schema(description = "入库单号", example = "PI202612001")
    private String inboundNo;

    @Schema(description = "生产批次编号", example = "3072")
    private Long batchId;

    @Schema(description = "入库仓库编号", example = "2048")
    private Long warehouseId;

    @Schema(description = "入库仓库名称（打印展示）")
    private String warehouseName;

    @Schema(description = "入库库位编号（0=无库位哨兵）", example = "0")
    private Long locationId;

    @Schema(description = "入库时间")
    private LocalDateTime inboundTime;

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
    private List<ProductInboundItemRespVO> items;

}
