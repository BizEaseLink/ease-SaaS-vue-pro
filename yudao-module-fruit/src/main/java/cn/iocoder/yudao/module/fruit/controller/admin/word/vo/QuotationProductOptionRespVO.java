package cn.iocoder.yudao.module.fruit.controller.admin.word.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Schema(description = "管理后台 - 报价单产品下拉选项 Response VO")
@Data
public class QuotationProductOptionRespVO {

    @Schema(description = "产品编号")
    private Long id;

    @Schema(description = "产品编码")
    private String code;

    @Schema(description = "产品名称")
    private String name;

    @Schema(description = "规格（属性值组合）")
    private String spec;

    @Schema(description = "计量单位（FRUIT_UNIT 字典值）")
    private String unit;

}
