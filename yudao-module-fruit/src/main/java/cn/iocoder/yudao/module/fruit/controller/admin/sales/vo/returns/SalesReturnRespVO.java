package cn.iocoder.yudao.module.fruit.controller.admin.sales.vo.returns;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Schema(description = "管理后台 - 销售退货单 Response VO")
@Data
public class SalesReturnRespVO {

    @Schema(description = "编号", example = "29009")
    private Long id;

    @Schema(description = "退货单号", example = "RT202612001")
    private String returnNo;

    @Schema(description = "客户编号", example = "2048")
    private Long customerId;

    @Schema(description = "关联原发货单编号", example = "29007")
    private Long deliveryId;

    @Schema(description = "退货入库仓库编号", example = "2048")
    private Long warehouseId;

    @Schema(description = "退货入库库位编号（0=无库位哨兵）", example = "0")
    private Long locationId;

    @Schema(description = "退货金额", example = "125.00")
    @JsonSerialize(using = ToStringSerializer.class)
    private BigDecimal returnAmount;

    @Schema(description = "退货时间")
    private LocalDateTime returnTime;

    @Schema(description = "状态（DRAFT/CONFIRMED/CANCELLED）", example = "DRAFT")
    private String status;

    @Schema(description = "确认人")
    private String confirmUser;

    @Schema(description = "确认时间")
    private LocalDateTime confirmTime;

    @Schema(description = "反确认原因")
    private String cancelReason;

    @Schema(description = "备注", example = "随便")
    private String remark;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "明细列表")
    private List<SalesReturnItemRespVO> items;

}
