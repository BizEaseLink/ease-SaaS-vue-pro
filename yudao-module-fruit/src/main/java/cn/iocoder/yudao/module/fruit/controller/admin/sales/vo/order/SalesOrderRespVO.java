package cn.iocoder.yudao.module.fruit.controller.admin.sales.vo.order;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Schema(description = "管理后台 - 销售订单 Response VO")
@Data
public class SalesOrderRespVO {

    @Schema(description = "编号", example = "29009")
    private Long id;

    @Schema(description = "订单号", example = "SO202612001")
    private String orderNo;

    @Schema(description = "客户编号", example = "2048")
    private Long customerId;

    @Schema(description = "下单时间")
    private LocalDateTime orderTime;

    @Schema(description = "订单总金额", example = "1250.00")
    private BigDecimal orderAmount;

    @Schema(description = "状态（DRAFT/CONFIRMED/CANCELLED）", example = "DRAFT")
    private String status;

    @Schema(description = "确认人")
    private String confirmUser;

    @Schema(description = "确认时间")
    private LocalDateTime confirmTime;

    @Schema(description = "取消原因")
    private String cancelReason;

    @Schema(description = "备注", example = "随便")
    private String remark;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "明细列表")
    private List<SalesOrderItemRespVO> items;

}
