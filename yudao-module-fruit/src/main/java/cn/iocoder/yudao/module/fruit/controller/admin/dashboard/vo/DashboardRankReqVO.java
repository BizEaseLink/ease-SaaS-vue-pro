package cn.iocoder.yudao.module.fruit.controller.admin.dashboard.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 管理后台 - 经营看板排名 Request VO
 *
 * <p>阶段A rank 端点：按 type + dimension 返回排名列表。
 *
 * @author backend-dev
 */
@Schema(description = "管理后台 - 经营看板排名 Request VO")
@Data
public class DashboardRankReqVO {

    @Schema(description = "排名类型：CUSTOMER/PRODUCT/SUPPLIER", example = "CUSTOMER")
    private String type;

    @Schema(description = "统计维度：day/month", example = "month")
    private String dimension;

    @Schema(description = "返回条数上限，默认 10", example = "10")
    private Integer limit;

}
