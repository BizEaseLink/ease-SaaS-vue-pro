package cn.iocoder.yudao.module.fruit.controller.admin.inventory.vo.inbound;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import java.math.BigDecimal;

@Schema(description = "管理后台 - 成品入库明细 Response VO")
@Data
public class ProductInboundItemRespVO {

    @Schema(description = "编号", example = "29009")
    private Long id;

    @Schema(description = "入库单头编号", example = "29009")
    private Long inboundId;

    @Schema(description = "产品快照编号", example = "2048")
    private Long productId;

    @Schema(description = "产品名称（打印展示）")
    private String productName;

    @Schema(description = "入库数量（kg）", example = "100.000")
    @JsonSerialize(using = ToStringSerializer.class)
    private BigDecimal quantity;

    @Schema(description = "备注", example = "随便")
    private String remark;

}
