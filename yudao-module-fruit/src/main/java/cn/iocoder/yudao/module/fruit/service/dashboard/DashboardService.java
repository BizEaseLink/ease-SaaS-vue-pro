package cn.iocoder.yudao.module.fruit.service.dashboard;

import cn.iocoder.yudao.module.fruit.controller.admin.dashboard.vo.DashboardDrillItemVO;
import cn.iocoder.yudao.module.fruit.controller.admin.dashboard.vo.DashboardDrillReqVO;
import cn.iocoder.yudao.module.fruit.controller.admin.dashboard.vo.DashboardRankReqVO;
import cn.iocoder.yudao.module.fruit.controller.admin.dashboard.vo.DashboardRankRespVO;
import cn.iocoder.yudao.module.fruit.controller.admin.dashboard.vo.DashboardTrendReqVO;
import cn.iocoder.yudao.module.fruit.controller.admin.dashboard.vo.DashboardTrendRespVO;
import cn.iocoder.yudao.module.fruit.controller.admin.dashboard.vo.GrossMarginRespVO;
import cn.iocoder.yudao.module.fruit.controller.admin.dashboard.vo.OverviewRespVO;

import java.util.List;

/**
 * 经营看板 Service（阶段 7，BE-7.4/7.5）
 *
 * @author backend-dev
 */
public interface DashboardService {

    /**
     * 估算毛利概览（INV-16）
     *
     * <p>净销售收入 = 已确认发货金额 − 已确认折让 − 已确认冲减应收的索赔；
     * 估算毛利 = 净销售收入 − 已销售估算成本；待核算批次清单不得为 0（INV-4）。
     *
     * @return 估算毛利概览（含待核算批次清单）
     */
    GrossMarginRespVO getGrossMargin();

    /**
     * 经营总览（日+月双维度，D36）
     *
     * @return 经营总览（采购/生产/库存/销售/收款/售后/人工 + 毛利 + 待核算）
     */
    OverviewRespVO getOverview();

    /**
     * 下钻查询（metric + 时间范围 → 对应单据/明细列表，D36）
     *
     * @param reqVO 下钻条件
     * @return 下钻明细列表
     */
    List<DashboardDrillItemVO> drill(DashboardDrillReqVO reqVO);

    /**
     * 趋势查询（阶段A trend 端点，按 metric + dimension 返回时间序列）
     *
     * <p>时间范围由 dimension 自动确定：day → 当月按天分桶，month → 近 12 月按月分桶。
     * 金额为 null（待核算）时对应桶留空，不伪造 0（INV-4）。
     *
     * @param reqVO 趋势条件（metric + dimension）
     * @return 趋势时间桶列表（按时间升序）
     */
    DashboardTrendRespVO getTrend(DashboardTrendReqVO reqVO);

    /**
     * 排名查询（阶段A rank 端点，按 type + dimension 返回排名列表）
     *
     * <p>type：CUSTOMER（按客户汇总已确认发货金额）/ PRODUCT（按产品汇总已确认发货明细金额）
     * / SUPPLIER（按供应商汇总已确认验收采购金额）。dimension：day → 今日，month → 本月。
     * 按金额降序返回，含排名序号（从 1 开始）。
     *
     * @param reqVO 排名条件（type + dimension + limit）
     * @return 排名列表（按金额降序）
     */
    DashboardRankRespVO getRank(DashboardRankReqVO reqVO);

}
