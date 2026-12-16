package cn.iocoder.yudao.module.fruit.controller.admin.sales.vo.discount;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Schema(description = "管理后台 - 销售折让单 Response VO")
@Data
public class SalesDiscountRespVO {

    @Schema(description = "编号", example = "29009")
    private Long id;

    @Schema(description = "折让单号", example = "DK202612001")
    private String discountNo;

    @Schema(description = "客户编号", example = "2048")
    private Long customerId;

    @Schema(description = "关联发货单编号", example = "29007")
    private Long deliveryId;

    @Schema(description = "折让金额", example = "100.00")
    @JsonSerialize(using = ToStringSerializer.class)
    private BigDecimal discountAmount;

    @Schema(description = "折让原因")
    private String reason;

    @Schema(description = "状态（DRAFT/CONFIRMED/CANCELLED）", example = "DRAFT")
    private String status;

    @Schema(description = "确认人")
    private String confirmUser;

    @Schema(description = "确认时间")
    private LocalDateTime confirmTime;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

}
