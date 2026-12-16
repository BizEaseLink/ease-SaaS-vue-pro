package cn.iocoder.yudao.module.fruit.controller.admin.sales.vo.receipt;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

import static cn.iocoder.yudao.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

@Schema(description = "管理后台 - 客户收款单分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
public class CustomerReceiptPageReqVO extends PageParam {

    @Schema(description = "收款单号")
    private String receiptNo;

    @Schema(description = "客户编号", example = "2048")
    private Long customerId;

    @Schema(description = "状态（DRAFT/CONFIRMED/CANCELLED）", example = "DRAFT")
    private String status;

    @Schema(description = "收款时间-起")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime receiptTimeStart;

    @Schema(description = "收款时间-止")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime receiptTimeEnd;

}
