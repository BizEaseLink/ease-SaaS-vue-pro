package cn.iocoder.yudao.module.fruit.controller.admin.batch.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import javax.validation.constraints.NotNull;

@Schema(description = "管理后台 - 重开生产批次 Request VO")
@Data
public class ProductionBatchReopenReqVO {

    @Schema(description = "批次编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1024")
    @NotNull(message = "批次编号不能为空")
    private Long id;

    @Schema(description = "重开原因", example = "原料未用完需继续使用")
    private String reopenReason;

}
