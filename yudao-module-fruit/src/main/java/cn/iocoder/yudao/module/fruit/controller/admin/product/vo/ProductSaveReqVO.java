package cn.iocoder.yudao.module.fruit.controller.admin.product.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.math.BigDecimal;
import java.util.*;
import javax.validation.constraints.*;

@Schema(description = "管理后台 - 产品 SKU新增/修改 Request VO")
@Data
public class ProductSaveReqVO {

    @Schema(description = "编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "20236")
    private Long id;

    @Schema(description = "产品编码", requiredMode = Schema.RequiredMode.REQUIRED)
    @Size(max = 32, message = "编码最长 32 字符")
    private String code;

    @Schema(description = "产品名称（实际经营组合）", requiredMode = Schema.RequiredMode.REQUIRED, example = "李四")
    @NotEmpty(message = "产品名称（实际经营组合）不能为空")
    private String name;

    @Schema(description = "水果品种编号（fruit_type.id）", requiredMode = Schema.RequiredMode.REQUIRED, example = "23381")
    @NotNull(message = "水果品种编号（fruit_type.id）不能为空")
    private Long fruitTypeId;

    @Schema(description = "属性值组合（逗号分隔属性值 id，管理员手工组合）")
    private String attrValueIds;

    @Schema(description = "计量单位（FRUIT_UNIT 字典：kg/jin/ton/box_12_5/box_10/bag_20/piece/basket）", requiredMode = Schema.RequiredMode.REQUIRED, example = "kg")
    @NotEmpty(message = "计量单位不能为空")
    private String unit;

    @Schema(description = "产品分类（FRUIT_PRODUCT_CATEGORY 字典）", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "产品分类不能为空")
    private String category;

    @Schema(description = "状态（0开启 1停用）", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "状态（0开启 1停用）不能为空")
    private Integer status;

    @Schema(description = "安全库存阈值（kg，低于此值触发低库存预警；留空不预警）", example = "1000.000")
    @DecimalMin(value = "0", message = "安全库存不能为负数")
    private BigDecimal safeStock;

    @Schema(description = "备注", example = "随便")
    private String remark;

}