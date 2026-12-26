package cn.iocoder.yudao.module.fruit.controller.admin.product.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.math.BigDecimal;
import java.util.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;
import org.apache.fesod.sheet.annotation.*;
import cn.iocoder.yudao.framework.excel.core.annotations.DictFormat;
import cn.iocoder.yudao.framework.excel.core.convert.DictConvert;

@Schema(description = "管理后台 - 产品 SKU Response VO")
@Data
@ExcelIgnoreUnannotated
public class ProductRespVO {

    @Schema(description = "编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "20236")
    @ExcelProperty("编号")
    private Long id;

    @Schema(description = "产品编码", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("产品编码")
    private String code;

    @Schema(description = "产品名称（实际经营组合）", requiredMode = Schema.RequiredMode.REQUIRED, example = "李四")
    @ExcelProperty("产品名称（实际经营组合）")
    private String name;

    @Schema(description = "水果品种编号（fruit_type.id）", requiredMode = Schema.RequiredMode.REQUIRED, example = "23381")
    @ExcelProperty("水果品种编号（fruit_type.id）")
    private Long fruitTypeId;

    @Schema(description = "属性值组合（逗号分隔属性值 id，管理员手工组合）")
    @ExcelProperty("属性值组合（逗号分隔属性值 id，管理员手工组合）")
    private String attrValueIds;

    @Schema(description = "计量单位（如 kg）")
    @ExcelProperty("计量单位（如 kg）")
    private String unit;

    @Schema(description = "产品分类（FRUIT_PRODUCT_CATEGORY 字典）", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty(value = "产品分类", converter = DictConvert.class)
    @DictFormat("FRUIT_PRODUCT_CATEGORY")
    private String category;

    @Schema(description = "状态（0开启 1停用）", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @ExcelProperty(value = "状态（0开启 1停用）", converter = DictConvert.class)
    @DictFormat("common_status") // TODO 代码优化：建议设置到对应的 DictTypeConstants 枚举类中
    private Integer status;

    @Schema(description = "安全库存阈值（kg）", example = "1000.000")
    @ExcelProperty("安全库存(kg)")
    private BigDecimal safeStock;

    @Schema(description = "备注", example = "随便")
    @ExcelProperty("备注")
    private String remark;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("创建时间")
    private LocalDateTime createTime;

}