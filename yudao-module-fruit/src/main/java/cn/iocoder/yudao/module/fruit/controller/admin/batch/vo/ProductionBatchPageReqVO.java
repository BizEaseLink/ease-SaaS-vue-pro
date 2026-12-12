package cn.iocoder.yudao.module.fruit.controller.admin.batch.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

import cn.iocoder.yudao.framework.common.pojo.PageParam;

import static cn.iocoder.yudao.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY;

@Schema(description = "管理后台 - 生产批次分页 Request VO")
@Data
public class ProductionBatchPageReqVO extends PageParam {

    @Schema(description = "批次号")
    private String batchNo;

    @Schema(description = "品种编号", example = "1024")
    private Long fruitTypeId;

    @Schema(description = "状态（OPEN/CLOSED/ARCHIVED）", example = "OPEN")
    private String status;

    @Schema(description = "创建日")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY)
    private LocalDate[] startDate;

}
