package cn.iocoder.yudao.module.fruit.controller.admin.warehouse.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import javax.validation.constraints.*;

@Schema(description = "管理后台 - 仓库新增/修改 Request VO")
@Data
public class WarehouseSaveReqVO {

    @Schema(description = "编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "5860")
    private Long id;

    @Schema(description = "仓库编码", requiredMode = Schema.RequiredMode.REQUIRED)
    @Size(max = 32, message = "编码最长 32 字符")
    private String code;

    @Schema(description = "仓库名称（如 成品仓/原料仓）", requiredMode = Schema.RequiredMode.REQUIRED, example = "芋艿")
    @NotEmpty(message = "仓库名称（如 成品仓/原料仓）不能为空")
    private String name;

    @Schema(description = "仓库类型（RAW=原料库、PRODUCT=产品库）", requiredMode = Schema.RequiredMode.REQUIRED, example = "RAW")
    @NotEmpty(message = "仓库类型不能为空")
    private String type;

    @Schema(description = "显示顺序", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "显示顺序不能为空")
    private Integer sort;

    @Schema(description = "状态（0开启 1停用）", requiredMode = Schema.RequiredMode.REQUIRED, example = "2")
    @NotNull(message = "状态（0开启 1停用）不能为空")
    private Integer status;

    @Schema(description = "备注", example = "你说的对")
    private String remark;

}