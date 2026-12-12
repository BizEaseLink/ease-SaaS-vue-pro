package cn.iocoder.yudao.module.fruit.controller.admin.type.vo;

import lombok.*;
import java.util.*;
import io.swagger.v3.oas.annotations.media.Schema;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;

import static cn.iocoder.yudao.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

@Schema(description = "管理后台 - 水果品种分页 Request VO")
@Data
public class FruitTypePageReqVO extends PageParam {

    @Schema(description = "品种编码")
    private String code;

    @Schema(description = "品种名称（如 菠萝/芒果）", example = "赵六")
    private String name;

    @Schema(description = "批次推荐间隔天数（自然日，INV-12 可配置）")
    private Integer batchIntervalDays;

    @Schema(description = "状态（0开启 1停用）", example = "2")
    private Integer status;

    @Schema(description = "备注", example = "随便")
    private String remark;

    @Schema(description = "创建时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] createTime;

}