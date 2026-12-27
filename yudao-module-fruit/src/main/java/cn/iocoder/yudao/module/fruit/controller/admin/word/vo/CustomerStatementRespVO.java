package cn.iocoder.yudao.module.fruit.controller.admin.word.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Schema(description = "管理后台 - 客户对账表数据 Response VO")
@Data
public class CustomerStatementRespVO {

    @Schema(description = "客户名称")
    private String customerName;
    @Schema(description = "客户编码")
    private String customerCode;
    @Schema(description = "联系人")
    private String contactName;
    @Schema(description = "联系电话")
    private String contactMobile;
    @Schema(description = "客户地址")
    private String address;
    @Schema(description = "对账开始日期")
    private LocalDate startDate;
    @Schema(description = "对账结束日期")
    private LocalDate endDate;

    @Schema(description = "期初应收余额")
    private BigDecimal openingBalance;
    @Schema(description = "本期发货金额")
    private BigDecimal deliveryAmount;
    @Schema(description = "本期退货冲减")
    private BigDecimal returnAmount;
    @Schema(description = "本期折让冲减")
    private BigDecimal discountAmount;
    @Schema(description = "本期已收（核销）金额")
    private BigDecimal paidAmount;
    @Schema(description = "期末欠款余额")
    private BigDecimal closingBalance;
    @Schema(description = "本期发货总重量(kg)")
    private BigDecimal totalWeight;
    @Schema(description = "本期发货明细已付款合计")
    private BigDecimal totalPaidAmount;
    @Schema(description = "本期发货明细欠款合计")
    private BigDecimal totalUnpaidAmount;

    @Schema(description = "发货明细")
    private List<DeliveryLine> deliveryLines;
    @Schema(description = "退货/折让明细")
    private List<AdjustmentLine> adjustmentLines;
    @Schema(description = "收款明细")
    private List<PaymentLine> paymentLines;

    @Schema(description = "对账发货明细行")
    @Data
    public static class DeliveryLine {
        private LocalDate deliveryDate;
        private String deliveryNo;
        private String orderNo;
        private String productName;
        private String productCode;
        private String spec;
        private String unit;
        private BigDecimal quantity;
        private BigDecimal unitPrice;
        private BigDecimal amount;
        /** 该明细行对应已付款（按发货单应收核销金额占比分摊） */
        private BigDecimal paidAmount;
        /** 该明细行对应欠款（按发货单应收未结余额占比分摊） */
        private BigDecimal unpaidAmount;
        /** 备注（默认为空） */
        private String remark;
    }

    @Schema(description = "对账调整明细行（退货/折让）")
    @Data
    public static class AdjustmentLine {
        private LocalDate bizDate;
        private String bizNo;
        private String type;
        private String reason;
        private BigDecimal amount;
    }

    @Schema(description = "对账收款明细行")
    @Data
    public static class PaymentLine {
        private LocalDate receiptDate;
        private String receiptNo;
        private BigDecimal receiptAmount;
        private BigDecimal allocatedAmount;
        private String remark;
    }

}
