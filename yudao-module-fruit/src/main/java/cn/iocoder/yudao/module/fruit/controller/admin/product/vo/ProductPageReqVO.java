package cn.iocoder.yudao.module.fruit.controller.admin.product.vo;

import lombok.*;
import java.util.*;
import io.swagger.v3.oas.annotations.media.Schema;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;

import static cn.iocoder.yudao.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

@Schema(description = "管理后台 - 产品 SKU分页 Request VO")
@Data
public class ProductPageReqVO extends PageParam {

    @Schema(description = "产品编码")
    private String code;

    @Schema(description = "产品名称（实际经营组合）", example = "李四")
    private String name;

    @Schema(description = "水果品种编号（fruit_type.id）", example = "23381")
    private Long fruitTypeId;

    @Schema(description = "属性值组合（逗号分隔属性值 id，管理员手工组合）")
    private String attrValueIds;

    @Schema(description = "计量单位（如 kg）")
    private String unit;

    @Schema(description = "产品分类（FRUIT_PRODUCT_CATEGORY 字典）")
    private String category;

    @Schema(description = "状态（0开启 1停用）", example = "1")
    private Integer status;

    @Schema(description = "备注", example = "随便")
    private String remark;

    @Schema(description = "创建时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] createTime;

}