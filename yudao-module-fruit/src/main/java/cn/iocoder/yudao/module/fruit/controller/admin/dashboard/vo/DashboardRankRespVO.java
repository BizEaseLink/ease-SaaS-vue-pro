package cn.iocoder.yudao.module.fruit.controller.admin.dashboard.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * 管理后台 - 经营看板排名 Response VO
 *
 * @author backend-dev
 */
@Schema(description = "管理后台 - 经营看板排名 Response VO")
@Data
public class DashboardRankRespVO {

    @Schema(description = "排名类型")
    private String type;

    @Schema(description = "排名项列表（按金额降序，含排名序号）")
    private List<DashboardRankItemVO> list = new ArrayList<>();

}
