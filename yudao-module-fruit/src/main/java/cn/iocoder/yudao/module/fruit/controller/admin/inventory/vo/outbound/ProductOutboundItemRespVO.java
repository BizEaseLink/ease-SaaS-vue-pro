package cn.iocoder.yudao.module.fruit.controller.admin.inventory.vo.outbound;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import java.math.BigDecimal;

@Schema(description = "管理后台 - 成品出库明细 Response VO")
@Data
public class ProductOutboundItemRespVO {

    @Schema(description = "编号", example = "29009")
    private Long id;

    @Schema(description = "出库单头编号", example = "29009")
    private Long outboundId;

    @Schema(description = "产品快照编号", example = "2048")
    private Long productId;

    @Schema(description = "产品名称（打印展示）")
    private String productName;

    @Schema(description = "实际出库批次编号（D25）", example = "3072")
    private Long batchId;

    @Schema(description = "出库数量（kg）", example = "100.000")
    @JsonSerialize(using = ToStringSerializer.class)
    private BigDecimal quantity;

    @Schema(description = "备注", example = "随便")
    private String remark;

}
