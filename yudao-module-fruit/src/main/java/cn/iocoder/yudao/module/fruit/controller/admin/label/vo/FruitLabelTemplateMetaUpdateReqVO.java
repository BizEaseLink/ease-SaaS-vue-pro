package cn.iocoder.yudao.module.fruit.controller.admin.label.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;

/**
 * 标签模板基础信息更新 Request VO（一级列表内联编辑，不生成新版本）
 */
@Schema(description = "管理后台 - 标签模板基础信息更新 Request VO")
@Data
public class FruitLabelTemplateMetaUpdateReqVO {

    @Schema(description = "模板编号", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "模板编号不能为空")
    private Long id;

    @Schema(description = "模板名称", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "模板名称不能为空")
    @Size(max = 128, message = "模板名称长度不能超过 128")
    private String templateName;

    @Schema(description = "模板编码（唯一；留空则沿用原编码）")
    @Size(max = 64, message = "模板编码长度不能超过 64")
    private String templateCode;

    @Schema(description = "绑定单据类型（空表示通用）")
    @Size(max = 32, message = "单据类型长度不能超过 32")
    private String bizType;

    @Schema(description = "打印机类型（THERMAL / TRANSFER）")
    @Size(max = 32, message = "打印机类型长度不能超过 32")
    private String printerType;

    @Schema(description = "状态（ENABLED / DISABLED）")
    @Size(max = 32, message = "状态长度不能超过 32")
    private String status;

    @Schema(description = "备注")
    @Size(max = 512, message = "备注长度不能超过 512")
    private String remark;

}
