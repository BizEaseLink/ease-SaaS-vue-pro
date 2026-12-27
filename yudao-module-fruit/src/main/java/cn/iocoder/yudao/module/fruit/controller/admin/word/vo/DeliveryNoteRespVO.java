package cn.iocoder.yudao.module.fruit.controller.admin.word.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Schema(description = "管理后台 - 出货单数据 Response VO")
@Data
public class DeliveryNoteRespVO {

    @Schema(description = "发货单号")
    private String deliveryNo;
    @Schema(description = "发货时间")
    private LocalDateTime deliveryTime;
    @Schema(description = "关联订单号")
    private String orderNo;
    @Schema(description = "客户名称")
    private String customerName;
    @Schema(description = "客户联系人")
    private String contactName;
    @Schema(description = "客户电话")
    private String contactMobile;
    @Schema(description = "客户地址")
    private String address;
    @Schema(description = "发货仓库")
    private String warehouseName;
    @Schema(description = "司机姓名")
    private String driverName;
    @Schema(description = "司机电话")
    private String driverPhone;
    @Schema(description = "车牌号")
    private String vehicleNo;
    @Schema(description = "备注")
    private String remark;
    @Schema(description = "总金额")
    private BigDecimal totalAmount;
    @Schema(description = "总重量(kg)")
    private BigDecimal totalWeight;
    @Schema(description = "总数量(件数)")
    private BigDecimal totalQuantity;
    @Schema(description = "明细")
    private List<DeliveryLine> lines;

    @Schema(description = "出货明细行")
    @Data
    public static class DeliveryLine {
        private String productCode;
        private String productName;
        private String spec;
        private String unit;
        /** 数量短单位名（箱/袋/件/筐/kg 等） */
        private String unitName;
        private String batchNo;
        /** 系统基准重量(kg) */
        private BigDecimal quantity;
        /** 数量（按包装单位折算的件数；计数单位直接等于 quantity） */
        private BigDecimal packCount;
        private BigDecimal unitPrice;
        private BigDecimal amount;
    }

}
