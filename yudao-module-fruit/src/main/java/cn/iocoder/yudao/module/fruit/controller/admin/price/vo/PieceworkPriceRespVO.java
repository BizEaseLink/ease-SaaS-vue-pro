package cn.iocoder.yudao.module.fruit.controller.admin.price.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import java.math.BigDecimal;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;
import org.apache.fesod.sheet.annotation.*;
import cn.iocoder.yudao.framework.excel.core.annotations.DictFormat;
import cn.iocoder.yudao.framework.excel.core.convert.DictConvert;

@Schema(description = "管理后台 - 计件默认单价 Response VO")
@Data
@ExcelIgnoreUnannotated
public class PieceworkPriceRespVO {

    @Schema(description = "编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "24536")
    @ExcelProperty("编号")
    private Long id;

    @Schema(description = "水果品种编号（fruit_type.id）", requiredMode = Schema.RequiredMode.REQUIRED, example = "7568")
    @ExcelProperty("水果品种编号（fruit_type.id）")
    private Long fruitTypeId;

    @Schema(description = "工序编号（fruit_process_type.id）", requiredMode = Schema.RequiredMode.REQUIRED, example = "28287")
    @ExcelProperty("工序编号（fruit_process_type.id）")
    private Long processTypeId;

    @Schema(description = "默认单价（元/kg，DECIMAL(12,4)）", requiredMode = Schema.RequiredMode.REQUIRED, example = "287")
    @ExcelProperty("默认单价（元/kg，DECIMAL(12,4)）")
    @JsonSerialize(using = ToStringSerializer.class) // [REVIEW-FIX INV-1] 单价按字符串序列化，禁浮点
    private BigDecimal unitPrice;

    @Schema(description = "状态（0开启 1停用）", requiredMode = Schema.RequiredMode.REQUIRED, example = "2")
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