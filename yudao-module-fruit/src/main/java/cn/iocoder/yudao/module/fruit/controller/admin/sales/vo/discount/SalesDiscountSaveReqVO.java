package cn.iocoder.yudao.module.fruit.controller.admin.sales.vo.discount;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import javax.validation.constraints.*;
import java.math.BigDecimal;

@Schema(description = "管理后台 - 销售折让单新增/修改 Request VO")
@Data
public class SalesDiscountSaveReqVO {

    @Schema(description = "编号", example = "29009")
    private Long id;

    @Schema(description = "折让单号（空则按 SALES_DISCOUNT 编码规则自动生成）", example = "DK202612001")
    private String discountNo;

    @Schema(description = "客户编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "2048")
    @NotNull(message = "客户不能为空")
    private Long customerId;

    @Schema(description = "关联发货单编号（→ 应收）", requiredMode = Schema.RequiredMode.REQUIRED, example = "29007")
    @NotNull(message = "关联发货单不能为空")
    private Long deliveryId;

    @Schema(description = "折让金额（>0）", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "折让金额不能为空")
    @DecimalMin(value = "0.01", message = "折让金额必须大于 0")
    private BigDecimal discountAmount;

    @Schema(description = "折让原因")
    private String reason;

}
