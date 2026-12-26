package cn.iocoder.yudao.module.fruit.controller.admin.dashboard.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 管理后台 - 经营看板排名项 VO
 *
 * @author backend-dev
 */
@Schema(description = "管理后台 - 经营看板排名项 VO")
@Data
public class DashboardRankItemVO {

    @Schema(description = "排名序号（从 1 开始）", example = "1")
    private Integer rank;

    @Schema(description = "主体编号（客户 id / 产品 id / 供应商 id）", example = "1024")
    private Long targetId;

    @Schema(description = "主体名称（客户名 / 产品名 / 供应商名）", example = "成品果脯")
    private String targetName;

    @Schema(description = "金额（元）", example = "20000.00")
    private BigDecimal amount;

}
