package cn.iocoder.yudao.module.fruit.controller.admin.dashboard.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 经营看板下钻明细项 VO（对应单据/明细，D36）
 *
 * @author backend-dev
 */
@Schema(description = "管理后台 - 经营看板下钻明细项 VO")
@Data
public class DashboardDrillItemVO {

    @Schema(description = "业务类型（单据类型）", example = "SALES_DELIVERY")
    private String bizType;

    @Schema(description = "单据编号", example = "SD20261218001")
    private String bizNo;

    @Schema(description = "业务时间（确认/业务时间）")
    private LocalDateTime bizTime;

    @Schema(description = "金额（元）", example = "10000.00")
    private BigDecimal amount;

    @Schema(description = "重量（kg，部分指标有）", example = "100.000")
    private BigDecimal weight;

}
