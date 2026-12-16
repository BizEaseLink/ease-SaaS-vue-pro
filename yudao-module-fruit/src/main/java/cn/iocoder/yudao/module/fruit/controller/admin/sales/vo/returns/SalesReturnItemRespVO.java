package cn.iocoder.yudao.module.fruit.controller.admin.sales.vo.returns;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import java.math.BigDecimal;

@Schema(description = "管理后台 - 销售退货明细 Response VO")
@Data
public class SalesReturnItemRespVO {

    @Schema(description = "编号", example = "29009")
    private Long id;

    @Schema(description = "退货单头编号", example = "29008")
    private Long returnId;

    @Schema(description = "产品快照编号", example = "2048")
    private Long productId;

    @Schema(description = "退货回库批次编号", example = "3072")
    private Long batchId;

    @Schema(description = "退货数量（kg）", example = "10.000")
    private BigDecimal quantity;

    @Schema(description = "单价快照（元/kg）", example = "12.5000")
    private BigDecimal unitPrice;

    @Schema(description = "金额", example = "125.00")
    @JsonSerialize(using = ToStringSerializer.class)
    private BigDecimal amount;

}
