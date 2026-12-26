package cn.iocoder.yudao.module.fruit.controller.admin.print.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.List;
import java.util.Map;

/**
 * 批量打印任务创建 Request VO（BE-8.3）
 */
@Schema(description = "管理后台 - 批量打印任务创建 Request VO")
@Data
public class FruitPrintJobBatchCreateReqVO {

    @Schema(description = "业务类型（默认 LABEL）")
    private String bizType;

    @Schema(description = "来源单据/批次 ID 列表", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "来源单据列表不能为空")
    private List<Long> bizIds;

    @Schema(description = "标签模板 ID", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "标签模板 ID 不能为空")
    private Long templateId;

    @Schema(description = "模板版本号（空=当前版本）")
    private Integer templateVersion;

    @Schema(description = "每个单据打印份数（1-1000），默认 1")
    private Integer printCount;

    @Schema(description = "动态字段数据（可按 bizId 注入公共字段）")
    private Map<String, Object> data;

}
