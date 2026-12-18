package cn.iocoder.yudao.module.fruit.controller.admin.dashboard.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 管理后台 - 经营看板趋势 Request VO
 *
 * <p>阶段A trend 端点：按 metric + dimension 返回时间序列（采购/销售/收款趋势）。
 * 时间范围由 dimension 自动确定（day → 当月按天，month → 近 12 月按月），暂不接收自定义时段。
 *
 * @author backend-dev
 */
@Schema(description = "管理后台 - 经营看板趋势 Request VO")
@Data
public class DashboardTrendReqVO {

    @Schema(description = "趋势指标：PURCHASE/SALES/RECEIPT", example = "PURCHASE")
    private String metric;

    @Schema(description = "统计维度：day/month", example = "month")
    private String dimension;

}
