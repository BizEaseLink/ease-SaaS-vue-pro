package cn.iocoder.yudao.module.fruit.controller.admin.location.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import javax.validation.constraints.*;

@Schema(description = "管理后台 - 库位/冰库分区新增/修改 Request VO")
@Data
public class WarehouseLocationSaveReqVO {

    @Schema(description = "编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "19370")
    private Long id;

    @Schema(description = "仓库编号（fruit_warehouse.id）", requiredMode = Schema.RequiredMode.REQUIRED, example = "19633")
    @NotNull(message = "仓库编号（fruit_warehouse.id）不能为空")
    private Long warehouseId;

    @Schema(description = "库位编码（仓库内唯一）", requiredMode = Schema.RequiredMode.REQUIRED)
    @Size(max = 32, message = "编码最长 32 字符")
    private String code;

    @Schema(description = "库位名称（如 一号冰库 A 区）", requiredMode = Schema.RequiredMode.REQUIRED, example = "赵六")
    @NotEmpty(message = "库位名称（如 一号冰库 A 区）不能为空")
    private String name;

    @Schema(description = "显示顺序", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "显示顺序不能为空")
    private Integer sort;

    @Schema(description = "状态（0开启 1停用）", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "状态（0开启 1停用）不能为空")
    private Integer status;

    @Schema(description = "备注", example = "你猜")
    private String remark;

}