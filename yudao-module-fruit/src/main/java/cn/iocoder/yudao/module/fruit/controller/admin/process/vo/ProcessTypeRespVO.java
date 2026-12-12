package cn.iocoder.yudao.module.fruit.controller.admin.process.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;
import org.apache.fesod.sheet.annotation.*;
import cn.iocoder.yudao.framework.excel.core.annotations.DictFormat;
import cn.iocoder.yudao.framework.excel.core.convert.DictConvert;

@Schema(description = "管理后台 - 工序字典 Response VO")
@Data
@ExcelIgnoreUnannotated
public class ProcessTypeRespVO {

    @Schema(description = "编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "20655")
    @ExcelProperty("编号")
    private Long id;

    @Schema(description = "工序编码（如 PEEL_CORE）", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("工序编码（如 PEEL_CORE）")
    private String code;

    @Schema(description = "工序名称（如 去皮去心）", requiredMode = Schema.RequiredMode.REQUIRED, example = "张三")
    @ExcelProperty("工序名称（如 去皮去心）")
    private String name;

    @Schema(description = "显示顺序", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("显示顺序")
    private Integer sort;

    @Schema(description = "状态（0开启 1停用）", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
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