package cn.iocoder.yudao.module.fruit.controller.admin.sales.vo.claim;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Schema(description = "管理后台 - 索赔赔偿付款 Response VO")
@Data
public class ClaimPaymentRespVO {

    @Schema(description = "编号", example = "29009")
    private Long id;

    @Schema(description = "付款单号", example = "CP202612001")
    private String paymentNo;

    @Schema(description = "关联索赔单编号", example = "29008")
    private Long claimId;

    @Schema(description = "实际付款金额", example = "100.00")
    @JsonSerialize(using = ToStringSerializer.class)
    private BigDecimal paymentAmount;

    @Schema(description = "付款时间")
    private LocalDateTime paymentTime;

    @Schema(description = "付款方式")
    private String payMethod;

    @Schema(description = "备注", example = "随便")
    private String remark;

}
