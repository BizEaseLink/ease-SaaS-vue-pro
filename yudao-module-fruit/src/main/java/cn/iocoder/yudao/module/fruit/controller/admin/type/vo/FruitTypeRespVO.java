package cn.iocoder.yudao.module.fruit.controller.admin.type.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;
import org.apache.fesod.sheet.annotation.*;
import cn.iocoder.yudao.framework.excel.core.annotations.DictFormat;
import cn.iocoder.yudao.framework.excel.core.convert.DictConvert;

@Schema(description = "管理后台 - 水果品种 Response VO")
@Data
@ExcelIgnoreUnannotated
public class FruitTypeRespVO {

    @Schema(description = "编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "29009")
    @ExcelProperty("编号")
    private Long id;

    @Schema(description = "品种编码", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("品种编码")
    private String code;

    @Schema(description = "品种名称（如 菠萝/芒果）", requiredMode = Schema.RequiredMode.REQUIRED, example = "赵六")
    @ExcelProperty("品种名称（如 菠萝/芒果）")
    private String name;

    @Schema(description = "批次推荐间隔天数（自然日，INV-12 可配置）", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("批次推荐间隔天数（自然日，INV-12 可配置）")
    private Integer batchIntervalDays;

    @Schema(description = "状态（0开启 1停用）", requiredMode = Schema.RequiredMode.REQUIRED, example = "2")
    @ExcelProperty(value = "状态（0开启 1停用）", converter = DictConvert.class)
    @DictFormat("common_status") // TODO 代码优化：建议设置到对应的 DictTypeConstants 枚举类中
    private Integer status;

    @Schema(description = "备注", example = "随便")
    @ExcelProperty("备注")
    private String remark;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("创建时间")
    private LocalDateTime createTime;

}