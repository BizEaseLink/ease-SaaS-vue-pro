package cn.iocoder.yudao.module.fruit.controller.admin.attribute.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 管理后台 - 产品属性值精简 VO（供前端按 attributeId 分组多选）
 *
 * @author backend-dev
 */
@Schema(description = "管理后台 - 产品属性值精简 Response VO")
@Data
public class ProductAttributeValueSimpleRespVO {

    @Schema(description = "属性值编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "100")
    private Long id;

    @Schema(description = "属性编号（按此字段分组）", requiredMode = Schema.RequiredMode.REQUIRED, example = "10")
    private Long attributeId;

    @Schema(description = "属性名称（如 形态/规格/等级/包装）", example = "形态")
    private String attributeName;

    @Schema(description = "属性值（如 果丁/8mm/AAA/10kg）", example = "果丁")
    private String value;

    @Schema(description = "显示顺序", example = "1")
    private Integer sort;

}
