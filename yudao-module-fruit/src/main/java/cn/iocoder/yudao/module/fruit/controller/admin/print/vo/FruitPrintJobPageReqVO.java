package cn.iocoder.yudao.module.fruit.controller.admin.print.vo;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

import static cn.iocoder.yudao.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

/**
 * 打印任务分页 Request VO（BE-8.3）
 */
@Schema(description = "管理后台 - 打印任务分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
public class FruitPrintJobPageReqVO extends PageParam {

    @Schema(description = "业务类型（LABEL / DOCUMENT / WORD）")
    private String bizType;

    @Schema(description = "来源单据 ID")
    private Long bizId;

    @Schema(description = "标签模板 ID")
    private Long templateId;

    @Schema(description = "打印状态（PENDING / PRINTING / SUCCESS / FAILED）")
    private String status;

    @Schema(description = "操作人（模糊）")
    private String operator;

    @Schema(description = "创建时间-起")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime createTimeStart;

    @Schema(description = "创建时间-止")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime createTimeEnd;

    @Schema(description = "打印时间-起")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime printTimeStart;

    @Schema(description = "打印时间-止")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime printTimeEnd;

}
