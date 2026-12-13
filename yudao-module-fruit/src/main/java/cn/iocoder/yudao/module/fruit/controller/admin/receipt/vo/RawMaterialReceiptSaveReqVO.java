package cn.iocoder.yudao.module.fruit.controller.admin.receipt.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import javax.validation.Valid;
import javax.validation.constraints.*;
import java.time.LocalDate;
import java.util.List;

@Schema(description = "管理后台 - 原料验收单新增/修改 Request VO")
@Data
public class RawMaterialReceiptSaveReqVO {

    @Schema(description = "编号", example = "29009")
    private Long id;

    @Schema(description = "验收单号（空则按 RAW_RECEIPT 编码规则自动生成）", example = "RC202612001")
    private String receiptNo;

    @Schema(description = "供应商编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1024")
    @NotNull(message = "供应商编号不能为空")
    private Long supplierId;

    @Schema(description = "生产批次编号（必填，D-07）", requiredMode = Schema.RequiredMode.REQUIRED, example = "3072")
    @NotNull(message = "生产批次编号不能为空")
    private Long productionBatchId;

    @Schema(description = "入库仓库编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "2048")
    @NotNull(message = "入库仓库编号不能为空")
    private Long warehouseId;

    @Schema(description = "入库库位编号（0=无库位哨兵）", requiredMode = Schema.RequiredMode.REQUIRED, example = "0")
    @NotNull(message = "入库库位编号不能为空")
    private Long locationId;

    @Schema(description = "验收日期", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "验收日期不能为空")
    private LocalDate receiptDate;

    @Schema(description = "备注", example = "随便")
    private String remark;

    @Schema(description = "明细列表", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "验收明细不能为空")
    @Valid
    private List<RawMaterialReceiptItemSaveReqVO> items;

}
