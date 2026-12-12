package cn.iocoder.yudao.module.fruit.controller.admin.price.vo;

import lombok.*;
import java.util.*;
import io.swagger.v3.oas.annotations.media.Schema;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import java.math.BigDecimal;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;

import static cn.iocoder.yudao.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

@Schema(description = "管理后台 - 计件默认单价分页 Request VO")
@Data
public class PieceworkPricePageReqVO extends PageParam {

    @Schema(description = "水果品种编号（fruit_type.id）", example = "7568")
    private Long fruitTypeId;

    @Schema(description = "工序编号（fruit_process_type.id）", example = "28287")
    private Long processTypeId;

    @Schema(description = "默认单价（元/kg，DECIMAL(12,4)）", example = "287")
    private BigDecimal unitPrice;

    @Schema(description = "状态（0开启 1停用）", example = "2")
    private Integer status;

    @Schema(description = "备注", example = "你猜")
    private String remark;

    @Schema(description = "创建时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] createTime;

}