package cn.iocoder.yudao.module.fruit.controller.admin.dashboard;

import org.springframework.web.bind.annotation.*;
import javax.annotation.Resource;
import javax.validation.Valid;
import org.springframework.validation.annotation.Validated;
import org.springframework.security.access.prepost.PreAuthorize;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.module.fruit.controller.admin.dashboard.vo.DashboardDrillItemVO;
import cn.iocoder.yudao.module.fruit.controller.admin.dashboard.vo.DashboardDrillReqVO;
import cn.iocoder.yudao.module.fruit.controller.admin.dashboard.vo.DashboardRankReqVO;
import cn.iocoder.yudao.module.fruit.controller.admin.dashboard.vo.DashboardRankRespVO;
import cn.iocoder.yudao.module.fruit.controller.admin.dashboard.vo.DashboardTrendReqVO;
import cn.iocoder.yudao.module.fruit.controller.admin.dashboard.vo.DashboardTrendRespVO;
import cn.iocoder.yudao.module.fruit.controller.admin.dashboard.vo.GrossMarginRespVO;
import cn.iocoder.yudao.module.fruit.controller.admin.dashboard.vo.OverviewRespVO;
import cn.iocoder.yudao.module.fruit.service.dashboard.DashboardService;

import java.util.List;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - 经营看板")
@RestController
@RequestMapping("/fruit/dashboard")
@Validated
public class DashboardController {

    @Resource
    private DashboardService dashboardService;

    @GetMapping("/gross-margin")
    @Operation(summary = "获得估算毛利概览（净销售收入 − 已销售估算成本，含待核算批次清单）")
    @PreAuthorize("@ss.hasPermission('fruit:cost:query-amount')")
    public CommonResult<GrossMarginRespVO> getGrossMargin() {
        return success(dashboardService.getGrossMargin());
    }

    @GetMapping("/overview")
    @Operation(summary = "获得经营总览（日+月双维度：采购/生产/库存/销售/收款/售后/人工/毛利/待核算）")
    @PreAuthorize("@ss.hasPermission('fruit:dashboard:query')")
    public CommonResult<OverviewRespVO> getOverview() {
        return success(dashboardService.getOverview());
    }

    @GetMapping("/drill")
    @Operation(summary = "获得经营看板下钻明细（metric + 时间范围 → 对应单据/明细列表）")
    @PreAuthorize("@ss.hasPermission('fruit:dashboard:query')")
    public CommonResult<List<DashboardDrillItemVO>> drill(@Valid DashboardDrillReqVO reqVO) {
        return success(dashboardService.drill(reqVO));
    }

    @GetMapping("/trend")
    @Operation(summary = "获得经营看板趋势（metric + dimension → 时间序列桶列表）")
    @PreAuthorize("@ss.hasPermission('fruit:dashboard:query')")
    public CommonResult<DashboardTrendRespVO> trend(@Valid DashboardTrendReqVO reqVO) {
        return success(dashboardService.getTrend(reqVO));
    }

    @GetMapping("/rank")
    @Operation(summary = "获得经营看板排名（type + dimension → 排名列表，按金额降序含序号）")
    @PreAuthorize("@ss.hasPermission('fruit:dashboard:query')")
    public CommonResult<DashboardRankRespVO> rank(@Valid DashboardRankReqVO reqVO) {
        return success(dashboardService.getRank(reqVO));
    }

}
