package cn.iocoder.yudao.module.fruit.controller.admin.sales.vo.delivery;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import java.math.BigDecimal;

@Schema(description = "管理后台 - 销售发货明细 Response VO")
@Data
public class SalesDeliveryItemRespVO {

    @Schema(description = "编号", example = "29009")
    private Long id;

    @Schema(description = "发货单头编号", example = "29008")
    private Long deliveryId;

    @Schema(description = "产品快照编号", example = "2048")
    private Long productId;

    @Schema(description = "产品名称（打印展示）")
    private String productName;

    @Schema(description = "实际出库批次编号", example = "3072")
    private Long batchId;

    @Schema(description = "发货数量（kg）", example = "100.000")
    private BigDecimal quantity;

    @Schema(description = "单价快照（元/kg）", example = "12.5000")
    private BigDecimal unitPrice;

    @Schema(description = "金额", example = "1250.00")
    private BigDecimal amount;

}
