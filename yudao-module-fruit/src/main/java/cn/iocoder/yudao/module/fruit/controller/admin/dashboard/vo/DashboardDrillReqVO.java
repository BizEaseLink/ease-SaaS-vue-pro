package cn.iocoder.yudao.module.fruit.controller.admin.dashboard.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import java.time.LocalDateTime;

/**
 * 经营看板下钻查询 Request VO（D36）
 *
 * @author backend-dev
 */
@Schema(description = "管理后台 - 经营看板下钻查询 Request VO")
@Data
public class DashboardDrillReqVO {

    @Schema(description = "下钻指标：PURCHASE/SALES/RECEIPT/CLAIM/DISCOUNT/LABOR", required = true, example = "SALES")
    @NotBlank(message = "下钻指标不能为空")
    private String metric;

    @Schema(description = "起始时间（按单据确认/业务时间过滤，可空）")
    private LocalDateTime startTime;

    @Schema(description = "结束时间（按单据确认/业务时间过滤，可空）")
    private LocalDateTime endTime;

    @Schema(description = "返回条数上限，默认 50", example = "50")
    private Integer limit;

}
