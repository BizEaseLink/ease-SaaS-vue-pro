package cn.iocoder.yudao.module.fruit.controller.admin.print.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.util.Map;

/**
 * 单条待打印任务创建 Request VO（进入当前任务列表，暂不冻结快照）
 */
@Schema(description = "管理后台 - 待打印任务创建 Request VO")
@Data
public class FruitPrintJobDraftCreateReqVO {

    @Schema(description = "业务类型")
    private String bizType;

    @Schema(description = "来源单据 ID")
    private Long bizId;

    @Schema(description = "标签/明细标题")
    private String labelTitle;

    @Schema(description = "标签模板 ID", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "标签模板 ID 不能为空")
    private Long templateId;

    @Schema(description = "模板版本号（空=当前版本）")
    private Integer templateVersion;

    @Schema(description = "打印份数（1-1000），默认 1")
    private Integer printCount;

    @Schema(description = "表单值 + 选中单据带出的动态字段")
    private Map<String, Object> data;

}
