package cn.iocoder.yudao.module.fruit.controller.admin.location.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;
import org.apache.fesod.sheet.annotation.*;
import cn.iocoder.yudao.framework.excel.core.annotations.DictFormat;
import cn.iocoder.yudao.framework.excel.core.convert.DictConvert;

@Schema(description = "管理后台 - 库位/冰库分区 Response VO")
@Data
@ExcelIgnoreUnannotated
public class WarehouseLocationRespVO {

    @Schema(description = "编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "19370")
    @ExcelProperty("编号")
    private Long id;

    @Schema(description = "仓库编号（fruit_warehouse.id）", requiredMode = Schema.RequiredMode.REQUIRED, example = "19633")
    @ExcelProperty("仓库编号（fruit_warehouse.id）")
    private Long warehouseId;

    @Schema(description = "库位编码（仓库内唯一）", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("库位编码（仓库内唯一）")
    private String code;

    @Schema(description = "库位名称（如 一号冰库 A 区）", requiredMode = Schema.RequiredMode.REQUIRED, example = "赵六")
    @ExcelProperty("库位名称（如 一号冰库 A 区）")
    private String name;

    @Schema(description = "显示顺序", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("显示顺序")
    private Integer sort;

    @Schema(description = "状态（0开启 1停用）", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @ExcelProperty(value = "状态（0开启 1停用）", converter = DictConvert.class)
    @DictFormat("common_status") // TODO 代码优化：建议设置到对应的 DictTypeConstants 枚举类中
    private Integer status;

    @Schema(description = "备注", example = "你猜")
    @ExcelProperty("备注")
    private String remark;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("创建时间")
    private LocalDateTime createTime;

}