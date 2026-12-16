package cn.iocoder.yudao.module.fruit.controller.admin.sales.vo.receivable;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Schema(description = "管理后台 - 应收记录 Response VO")
@Data
public class AccountsReceivableRespVO {

    @Schema(description = "编号", example = "29009")
    private Long id;

    @Schema(description = "应收单号", example = "AR202612001")
    private String arNo;

    @Schema(description = "来源发货单编号", example = "29008")
    private Long deliveryId;

    @Schema(description = "客户快照编号", example = "2048")
    private Long customerId;

    @Schema(description = "原始应收金额", example = "1250.00")
    @JsonSerialize(using = ToStringSerializer.class)
    private BigDecimal originalAmount;

    @Schema(description = "已确认折让合计", example = "0.00")
    @JsonSerialize(using = ToStringSerializer.class)
    private BigDecimal discountedAmount;

    @Schema(description = "已确认应收调整合计", example = "0.00")
    @JsonSerialize(using = ToStringSerializer.class)
    private BigDecimal adjustedAmount;

    @Schema(description = "已核销收款合计", example = "0.00")
    @JsonSerialize(using = ToStringSerializer.class)
    private BigDecimal allocatedAmount;

    @Schema(description = "应收余额", example = "1250.00")
    @JsonSerialize(using = ToStringSerializer.class)
    private BigDecimal balanceAmount;

    @Schema(description = "状态（OPEN/PARTIAL/FULLY_SETTLED）", example = "OPEN")
    private String status;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

}
