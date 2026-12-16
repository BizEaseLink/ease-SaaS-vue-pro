package cn.iocoder.yudao.module.fruit.controller.admin.sales.vo.receipt;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import javax.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Schema(description = "管理后台 - 客户收款单新增/修改 Request VO")
@Data
public class CustomerReceiptSaveReqVO {

    @Schema(description = "编号", example = "29009")
    private Long id;

    @Schema(description = "收款单号（空则按 CUSTOMER_RECEIPT 编码规则自动生成）", example = "CR202612001")
    private String receiptNo;

    @Schema(description = "客户编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "2048")
    @NotNull(message = "客户不能为空")
    private Long customerId;

    @Schema(description = "实收金额（>0）", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "实收金额不能为空")
    @DecimalMin(value = "0.01", message = "实收金额必须大于 0")
    private BigDecimal receiptAmount;

    @Schema(description = "收款时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "收款时间不能为空")
    private LocalDateTime receiptTime;

    @Schema(description = "备注", example = "随便")
    private String remark;

}
