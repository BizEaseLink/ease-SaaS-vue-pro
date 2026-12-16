package cn.iocoder.yudao.module.fruit.controller.admin.sales.vo.order;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import java.math.BigDecimal;

@Schema(description = "管理后台 - 销售订单明细 Response VO")
@Data
public class SalesOrderItemRespVO {

    @Schema(description = "编号", example = "29009")
    private Long id;

    @Schema(description = "订单头编号", example = "29008")
    private Long orderId;

    @Schema(description = "产品快照编号", example = "2048")
    private Long productId;

    @Schema(description = "数量（kg）", example = "100.000")
    private BigDecimal quantity;

    @Schema(description = "单价（元/kg）", example = "12.5000")
    private BigDecimal unitPrice;

    @Schema(description = "金额", example = "1250.00")
    private BigDecimal amount;

    @Schema(description = "已发货数量（kg）", example = "0.000")
    private BigDecimal deliveredQuantity;

    @Schema(description = "备注", example = "随便")
    private String remark;

}
