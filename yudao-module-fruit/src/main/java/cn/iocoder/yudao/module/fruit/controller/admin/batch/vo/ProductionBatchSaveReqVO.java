package cn.iocoder.yudao.module.fruit.controller.admin.batch.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import javax.validation.constraints.*;
import java.time.LocalDate;

@Schema(description = "管理后台 - 生产批次新增/修改 Request VO")
@Data
public class ProductionBatchSaveReqVO {

    @Schema(description = "编号", example = "29009")
    private Long id;

    @Schema(description = "批次号（空则按 PRODUCTION_BATCH 编码规则自动生成）", example = "20261213001")
    @Size(max = 32, message = "批次号最长 32 字符")
    private String batchNo;

    @Schema(description = "品种编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1024")
    @NotNull(message = "品种编号不能为空")
    private Long fruitTypeId;

    @Schema(description = "创建日", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "创建日不能为空")
    private LocalDate startDate;

    @Schema(description = "备注", example = "随便")
    private String remark;

}
