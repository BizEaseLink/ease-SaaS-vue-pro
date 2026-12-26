package cn.iocoder.yudao.module.fruit.controller.admin.backup.vo;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

import static cn.iocoder.yudao.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

/**
 * 备份记录分页 Request VO（BE-8.7）
 */
@Schema(description = "管理后台 - 备份记录分页 Request VO")
@Data
public class FruitBackupPageReqVO extends PageParam {

    @Schema(description = "备份状态（SUCCESS / FAILED）")
    private String status;

    @Schema(description = "触发方式（MANUAL / SCHEDULER）")
    private String triggerType;

    @Schema(description = "开始时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] startTime;

}
