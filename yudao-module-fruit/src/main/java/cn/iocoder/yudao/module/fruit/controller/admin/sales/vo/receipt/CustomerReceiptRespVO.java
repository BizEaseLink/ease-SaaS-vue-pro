package cn.iocoder.yudao.module.fruit.controller.admin.sales.vo.receipt;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Schema(description = "管理后台 - 客户收款单 Response VO")
@Data
public class CustomerReceiptRespVO {

    @Schema(description = "编号", example = "29009")
    private Long id;

    @Schema(description = "收款单号", example = "CR202612001")
    private String receiptNo;

    @Schema(description = "客户编号", example = "2048")
    private Long customerId;

    @Schema(description = "实收金额", example = "1250.00")
    @JsonSerialize(using = ToStringSerializer.class)
    private BigDecimal receiptAmount;

    @Schema(description = "收款时间")
    private LocalDateTime receiptTime;

    @Schema(description = "已核销分配合计", example = "0.00")
    @JsonSerialize(using = ToStringSerializer.class)
    private BigDecimal allocatedAmount;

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

    @Schema(description = "核销分配列表")
    private List<ReceiptAllocationRespVO> allocations;

}
