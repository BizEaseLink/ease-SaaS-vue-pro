package cn.iocoder.yudao.module.fruit.controller.admin.price.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import javax.validation.constraints.*;
import java.math.BigDecimal;

@Schema(description = "管理后台 - 计件默认单价新增/修改 Request VO")
@Data
public class PieceworkPriceSaveReqVO {

    @Schema(description = "编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "24536")
    private Long id;

    @Schema(description = "水果品种编号（fruit_type.id）", requiredMode = Schema.RequiredMode.REQUIRED, example = "7568")
    @NotNull(message = "水果品种编号（fruit_type.id）不能为空")
    private Long fruitTypeId;

    @Schema(description = "工序编号（fruit_process_type.id）", requiredMode = Schema.RequiredMode.REQUIRED, example = "28287")
    @NotNull(message = "工序编号（fruit_process_type.id）不能为空")
    private Long processTypeId;

    @Schema(description = "默认单价（元/kg，DECIMAL(12,4)）", requiredMode = Schema.RequiredMode.REQUIRED, example = "287")
    @NotNull(message = "默认单价不能为空")
    @DecimalMin(value = "0", message = "默认单价必须大于等于 0")
    @Digits(integer = 8, fraction = 4, message = "默认单价超出 DECIMAL(12,4) 精度")
    private BigDecimal unitPrice;

    @Schema(description = "状态（0开启 1停用）", requiredMode = Schema.RequiredMode.REQUIRED, example = "2")
    @NotNull(message = "状态（0开启 1停用）不能为空")
    private Integer status;

    @Schema(description = "备注", example = "你猜")
    private String remark;

}