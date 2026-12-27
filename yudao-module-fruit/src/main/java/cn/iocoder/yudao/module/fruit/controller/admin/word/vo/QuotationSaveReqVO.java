package cn.iocoder.yudao.module.fruit.controller.admin.word.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.Valid;
import javax.validation.constraints.NotEmpty;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Schema(description = "管理后台 - 报价单生成 Request VO（系统暂无报价单数据表，按录入内容生成）")
@Data
public class QuotationSaveReqVO {

    @Schema(description = "报价单号", example = "Q-20261226-001")
    private String quotationNo;

    @Schema(description = "报价日期")
    private LocalDate quotationDate;

    @Schema(description = "有效期至")
    private LocalDate validUntil;

    @Schema(description = "客户编号")
    private Long customerId;

    @Schema(description = "客户名称")
    private String customerName;

    @Schema(description = "客户联系人")
    private String contactName;

    @Schema(description = "客户电话")
    private String contactMobile;

    @Schema(description = "客户地址")
    private String address;

    @Schema(description = "报价人")
    private String quoter;

    @Schema(description = "报价明细")
    @Valid
    @NotEmpty(message = "报价明细不能为空")
    private List<QuotationItemVO> items;

    @Schema(description = "报价条款/备注")
    private String terms;

    @Schema(description = "报价明细行")
    @Data
    public static class QuotationItemVO {

        @Schema(description = "产品名称")
        private String productName;

        @Schema(description = "规格")
        private String spec;

        @Schema(description = "单位", example = "kg")
        private String unit;

        @Schema(description = "数量（件数/包装数）")
        private BigDecimal quantity;

        @Schema(description = "重量(kg)")
        private BigDecimal weight;

        @Schema(description = "单价(元/kg)")
        private BigDecimal unitPrice;

        @Schema(description = "金额(元)")
        private BigDecimal amount;

        @Schema(description = "备注")
        private String remark;

    }

}
