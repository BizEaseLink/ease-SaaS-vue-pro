package cn.iocoder.yudao.module.fruit.controller.admin.inventory.vo.outbound;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Schema(description = "管理后台 - 成品出库 FIFO 候选批次 Response VO")
@Data
public class ProductOutboundCandidateBatchRespVO {

    @Schema(description = "批次编号", example = "3072")
    private Long batchId;

    @Schema(description = "批次号", example = "B202612001")
    private String batchNo;

    @Schema(description = "该批次最早入库时间（FIFO 排序键，升序=最久在前）")
    private LocalDateTime inboundTime;

    @Schema(description = "当前可用余额（kg）", example = "100.000")
    private BigDecimal quantity;

}
