package cn.iocoder.yudao.module.fruit.controller.admin.sales.vo.delivery;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Schema(description = "管理后台 - 销售发货单 Response VO")
@Data
public class SalesDeliveryRespVO {

    @Schema(description = "编号", example = "29009")
    private Long id;

    @Schema(description = "发货单号", example = "SD202612001")
    private String deliveryNo;

    @Schema(description = "关联订单编号", example = "29008")
    private Long orderId;

    @Schema(description = "客户快照编号", example = "2048")
    private Long customerId;

    @Schema(description = "客户名称（打印展示）")
    private String customerName;

    @Schema(description = "出库仓库编号", example = "2048")
    private Long warehouseId;

    @Schema(description = "出库仓库名称（打印展示）")
    private String warehouseName;

    @Schema(description = "出库库位编号（0=无库位哨兵）", example = "0")
    private Long locationId;

    @Schema(description = "发货时间")
    private LocalDateTime deliveryTime;

    @Schema(description = "本次发货金额", example = "1250.00")
    private BigDecimal totalAmount;

    @Schema(description = "状态（DRAFT/CONFIRMED/CANCELLED）", example = "DRAFT")
    private String status;

    @Schema(description = "确认人")
    private String confirmUser;

    @Schema(description = "确认时间")
    private LocalDateTime confirmTime;

    @Schema(description = "反确认原因")
    private String cancelReason;

    @Schema(description = "司机姓名")
    private String driverName;

    @Schema(description = "司机电话")
    private String driverPhone;

    @Schema(description = "车牌号")
    private String vehicleNo;

    @Schema(description = "备注", example = "随便")
    private String remark;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "明细列表")
    private List<SalesDeliveryItemRespVO> items;

}
