package cn.iocoder.yudao.module.fruit.controller.admin.sales.vo.order;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import javax.validation.constraints.*;
import java.math.BigDecimal;

@Schema(description = "管理后台 - 销售订单明细新增/修改 Request VO")
@Data
public class SalesOrderItemSaveReqVO {

    @Schema(description = "编号", example = "29009")
    private Long id;

    @Schema(description = "产品快照编号（category=FINISHED）", requiredMode = Schema.RequiredMode.REQUIRED, example = "2048")
    @NotNull(message = "产品编号不能为空")
    private Long productId;

    @Schema(description = "数量（kg，>0）", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "数量不能为空")
    @DecimalMin(value = "0.001", message = "数量必须大于 0")
    private BigDecimal quantity;

    @Schema(description = "单价（元/kg，手工录入，≥0）", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "单价不能为空")
    @DecimalMin(value = "0", message = "单价不能为负")
    private BigDecimal unitPrice;

    @Schema(description = "备注", example = "随便")
    private String remark;

}
