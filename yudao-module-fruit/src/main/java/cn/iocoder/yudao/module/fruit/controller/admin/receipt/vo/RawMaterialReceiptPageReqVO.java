package cn.iocoder.yudao.module.fruit.controller.admin.receipt.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

import cn.iocoder.yudao.framework.common.pojo.PageParam;

import static cn.iocoder.yudao.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY;

@Schema(description = "管理后台 - 原料验收单分页 Request VO")
@Data
public class RawMaterialReceiptPageReqVO extends PageParam {

    @Schema(description = "验收单号")
    private String receiptNo;

    @Schema(description = "供应商编号", example = "1024")
    private Long supplierId;

    @Schema(description = "生产批次编号", example = "3072")
    private Long productionBatchId;

    @Schema(description = "状态（DRAFT/CONFIRMED/CANCELLED）", example = "DRAFT")
    private String status;

    @Schema(description = "验收日期")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY)
    private LocalDate[] receiptDate;

}
