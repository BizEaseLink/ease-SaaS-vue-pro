package cn.iocoder.yudao.module.fruit.controller.admin.print.vo;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

import static cn.iocoder.yudao.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

/**
 * 打印记录快照分页 Request VO（BE-8.3）
 */
@Schema(description = "管理后台 - 打印记录快照分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
public class FruitPrintRecordPageReqVO extends PageParam {

    @Schema(description = "打印任务 ID")
    private Long printJobId;

    @Schema(description = "操作人（模糊）")
    private String operator;

    @Schema(description = "打印时间-起")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime printTimeStart;

    @Schema(description = "打印时间-止")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime printTimeEnd;

}
