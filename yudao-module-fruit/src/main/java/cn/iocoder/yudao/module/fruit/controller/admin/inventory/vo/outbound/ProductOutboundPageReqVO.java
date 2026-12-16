package cn.iocoder.yudao.module.fruit.controller.admin.inventory.vo.outbound;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

import static cn.iocoder.yudao.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

@Schema(description = "管理后台 - 成品出库单分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
public class ProductOutboundPageReqVO extends PageParam {

    @Schema(description = "出库单号")
    private String outboundNo;

    @Schema(description = "出库仓库编号", example = "2048")
    private Long warehouseId;

    @Schema(description = "状态（DRAFT/CONFIRMED/CANCELLED）", example = "DRAFT")
    private String status;

    @Schema(description = "出库时间-起")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime outboundTimeStart;

    @Schema(description = "出库时间-止")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime outboundTimeEnd;

}
