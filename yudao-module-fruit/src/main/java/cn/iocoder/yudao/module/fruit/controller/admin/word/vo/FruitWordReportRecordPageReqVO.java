package cn.iocoder.yudao.module.fruit.controller.admin.word.vo;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

import static cn.iocoder.yudao.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

@Schema(description = "管理后台 - Word 报告生成记录分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
public class FruitWordReportRecordPageReqVO extends PageParam {

    @Schema(description = "报告类型：STATEMENT/DELIVERY/INSPECTION/QUOTATION")
    private String reportType;

    @Schema(description = "业务单号（模糊）")
    private String bizNo;

    @Schema(description = "关键字（单号 / 客户名称 / 标题模糊）")
    private String keyword;

    @Schema(description = "记录标题（模糊）")
    private String title;

    @Schema(description = "生成时间-起")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime createTimeStart;

    @Schema(description = "生成时间-止")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime createTimeEnd;

}
