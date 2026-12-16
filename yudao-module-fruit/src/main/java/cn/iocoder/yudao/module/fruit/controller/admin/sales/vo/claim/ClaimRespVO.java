package cn.iocoder.yudao.module.fruit.controller.admin.sales.vo.claim;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Schema(description = "管理后台 - 索赔单 Response VO")
@Data
public class ClaimRespVO {

    @Schema(description = "编号", example = "29009")
    private Long id;

    @Schema(description = "索赔单号", example = "CL202612001")
    private String claimNo;

    @Schema(description = "客户编号", example = "2048")
    private Long customerId;

    @Schema(description = "关联订单编号")
    private Long orderId;

    @Schema(description = "关联发货单编号")
    private Long deliveryId;

    @Schema(description = "产品编号")
    private Long productId;

    @Schema(description = "批次编号")
    private Long batchId;

    @Schema(description = "问题原因")
    private String reason;

    @Schema(description = "索赔金额", example = "100.00")
    @JsonSerialize(using = ToStringSerializer.class)
    private BigDecimal claimAmount;

    @Schema(description = "处理方式")
    private String handleType;

    @Schema(description = "状态（DRAFT/CONFIRMED/CANCELLED）", example = "DRAFT")
    private String status;

    @Schema(description = "确认人")
    private String confirmUser;

    @Schema(description = "确认时间")
    private LocalDateTime confirmTime;

    @Schema(description = "证据附件")
    private String evidenceUrl;

    @Schema(description = "备注", example = "随便")
    private String remark;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "赔偿付款列表")
    private List<ClaimPaymentRespVO> payments;

}
