package cn.iocoder.yudao.module.fruit.controller.admin.label.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;

/**
 * 标签模板保存 Request VO（BE-8.2）
 */
@Schema(description = "管理后台 - 标签模板保存 Request VO")
@Data
public class FruitLabelTemplateSaveReqVO {

    @Schema(description = "模板编号（更新时必填）")
    private Long id;

    @Schema(description = "模板名称", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "模板名称不能为空")
    @Size(max = 128, message = "模板名称长度不能超过 128")
    private String templateName;

    @Schema(description = "模板编码（唯一，D13；创建时可空，空则按 LABEL_TEMPLATE 编码规则自动生成）", example = "LT20260001")
    @Size(max = 64, message = "模板编码长度不能超过 64")
    private String templateCode;

    @Schema(description = "绑定单据类型（RAW_RECEIPT / PRODUCTION_RECORD / PRODUCT_INBOUND / PRODUCT_OUTBOUND / SALES_DELIVERY / SALES_ORDER，空表示通用）")
    @Size(max = 32, message = "单据类型长度不能超过 32")
    private String bizType;

    @Schema(description = "标签宽(mm)，默认 80")
    private String sizeWidth;

    @Schema(description = "标签高(mm)，默认 90")
    private String sizeHeight;

    @Schema(description = "打印机类型（THERMAL / TRANSFER）")
    private String printerType;

    @Schema(description = "状态（ENABLED / DISABLED）")
    private String status;

    @Schema(description = "备注")
    @Size(max = 512, message = "备注长度不能超过 512")
    private String remark;

    @Schema(description = "模板 JSON（元素坐标/尺寸/样式/字段绑定）", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "模板 JSON 不能为空")
    private String templateJson;

    @Schema(description = "变更说明（生成新版本时记录）")
    @Size(max = 512, message = "变更说明长度不能超过 512")
    private String changeLog;

    @Schema(description = "编辑时是否强制生成新版本（默认 true，仅 JSON 变化时生成）")
    private Boolean createVersion;

    @Schema(description = "复制来源模板编号（仅 copy 端点使用）")
    @NotNull(message = "复制来源模板编号不能为空", groups = Copy.class)
    private Long sourceId;

    /**
     * 复制模板校验分组
     */
    public interface Copy {
    }

}
