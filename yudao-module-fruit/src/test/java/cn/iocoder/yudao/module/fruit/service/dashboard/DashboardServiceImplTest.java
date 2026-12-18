package cn.iocoder.yudao.module.fruit.service.dashboard;

import cn.iocoder.yudao.framework.test.core.ut.BaseDbUnitTest;
import cn.iocoder.yudao.module.fruit.controller.admin.dashboard.vo.DashboardDrillItemVO;
import cn.iocoder.yudao.module.fruit.controller.admin.dashboard.vo.DashboardDrillReqVO;
import cn.iocoder.yudao.module.fruit.controller.admin.dashboard.vo.DashboardTrendReqVO;
import cn.iocoder.yudao.module.fruit.controller.admin.dashboard.vo.DashboardTrendRespVO;
import cn.iocoder.yudao.module.fruit.controller.admin.dashboard.vo.GrossMarginRespVO;
import cn.iocoder.yudao.module.fruit.controller.admin.dashboard.vo.OverviewRespVO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.batch.ProductionBatchDO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.cost.FruitSalesCostDetailDO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.receipt.RawMaterialReceiptDO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.inventory.inbound.ProductInboundItemDO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.product.ProductDO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.sales.SalesDeliveryDO;
import cn.iocoder.yudao.module.fruit.dal.mysql.batch.ProductionBatchMapper;
import cn.iocoder.yudao.module.fruit.dal.mysql.cost.FruitSalesCostDetailMapper;
import cn.iocoder.yudao.module.fruit.dal.mysql.inventory.InventoryBalanceMapper;
import cn.iocoder.yudao.module.fruit.dal.mysql.inventory.inbound.ProductInboundItemMapper;
import cn.iocoder.yudao.module.fruit.dal.mysql.inventory.inbound.ProductInboundMapper;
import cn.iocoder.yudao.module.fruit.dal.mysql.payroll.FruitPayrollDetailMapper;
import cn.iocoder.yudao.module.fruit.dal.mysql.receipt.RawMaterialReceiptMapper;
import cn.iocoder.yudao.module.fruit.dal.mysql.sales.AccountsReceivableMapper;
import cn.iocoder.yudao.module.fruit.dal.mysql.sales.ClaimMapper;
import cn.iocoder.yudao.module.fruit.dal.mysql.sales.CustomerReceiptMapper;
import cn.iocoder.yudao.module.fruit.dal.mysql.sales.SalesDeliveryMapper;
import cn.iocoder.yudao.module.fruit.dal.mysql.sales.SalesDiscountMapper;
import cn.iocoder.yudao.module.fruit.service.product.ProductService;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.Collections;

import static cn.iocoder.yudao.framework.test.core.util.AssertUtils.assertServiceException;
import static cn.iocoder.yudao.module.fruit.enums.ErrorCodeConstants.DASHBOARD_QUERY_PARAM_INVALID;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

/**
 * {@link DashboardServiceImpl} 单元测试类（BE-7.4/7.5）
 *
 * <p>覆盖：估算毛利口径（INV-16 净销售收入 = 发货 − 折让 − 冲减应收索赔）、待核算批次清单（INV-4）、
 * 经营总览日+月维度、下钻查询。
 *
 * @author backend-dev
 */
@Import(DashboardServiceImpl.class)
public class DashboardServiceImplTest extends BaseDbUnitTest {

    @Resource
    private DashboardServiceImpl dashboardService;

    @MockBean
    private SalesDeliveryMapper deliveryMapper;
    @MockBean
    private SalesDiscountMapper discountMapper;
    @MockBean
    private FruitSalesCostDetailMapper salesCostDetailMapper;
    @MockBean
    private ProductionBatchMapper batchMapper;
    @MockBean
    private RawMaterialReceiptMapper receiptMapper;
    @MockBean
    private ProductInboundMapper productInboundMapper;
    @MockBean
    private ProductInboundItemMapper inboundItemMapper;
    @MockBean
    private InventoryBalanceMapper inventoryBalanceMapper;
    @MockBean
    private CustomerReceiptMapper customerReceiptMapper;
    @MockBean
    private ClaimMapper claimMapper;
    @MockBean
    private FruitPayrollDetailMapper payrollDetailMapper;
    @MockBean
    private AccountsReceivableMapper arMapper;
    @MockBean
    private ProductService productService;

    @Test
    void testGetGrossMargin_normal() {
        // 发货 10000，折让 2000，冲减应收索赔 0，成本 6000
        when(deliveryMapper.sumConfirmedTotalAmount()).thenReturn(new BigDecimal("10000.00"));
        when(discountMapper.sumConfirmedAmount()).thenReturn(new BigDecimal("2000.00"));
        when(salesCostDetailMapper.sumEstimatedCostAmount()).thenReturn(new BigDecimal("6000.00"));
        when(salesCostDetailMapper.selectPendingList()).thenReturn(Collections.emptyList());

        GrossMarginRespVO vo = dashboardService.getGrossMargin();

        assertEquals(new BigDecimal("10000.00"), vo.getDeliveryAmount());
        assertEquals(new BigDecimal("2000.00"), vo.getDiscountAmount());
        assertEquals(BigDecimal.ZERO, vo.getClaimOffsetAmount());
        assertEquals(new BigDecimal("8000.00"), vo.getNetSalesAmount());
        assertEquals(new BigDecimal("6000.00"), vo.getEstimatedCostAmount());
        assertEquals(new BigDecimal("2000.00"), vo.getGrossMargin());
        // 毛利率 = 2000 / 8000 × 100 = 25.00
        assertEquals(new BigDecimal("25.00"), vo.getGrossMarginRate());
        assertTrue(vo.getPendingBatches().isEmpty());
    }

    @Test
    void testGetGrossMargin_pendingBatches_listedNotZero() {
        // 有待核算批次：如实列出，不得伪造 0（INV-4）
        when(deliveryMapper.sumConfirmedTotalAmount()).thenReturn(new BigDecimal("10000.00"));
        when(discountMapper.sumConfirmedAmount()).thenReturn(BigDecimal.ZERO);
        when(salesCostDetailMapper.sumEstimatedCostAmount()).thenReturn(new BigDecimal("6000.00"));
        FruitSalesCostDetailDO pending = FruitSalesCostDetailDO.builder()
                .batchId(2048L).soldWeight(new BigDecimal("100.000"))
                .calcStatus(FruitSalesCostDetailDO.CALC_STATUS_PENDING).build();
        when(salesCostDetailMapper.selectPendingList()).thenReturn(Collections.singletonList(pending));
        when(batchMapper.selectById(2048L)).thenReturn(new ProductionBatchDO().setId(2048L).setBatchNo("PC001"));

        GrossMarginRespVO vo = dashboardService.getGrossMargin();

        assertEquals(1, vo.getPendingBatches().size());
        assertEquals(2048L, vo.getPendingBatches().get(0).getBatchId());
        assertEquals("PC001", vo.getPendingBatches().get(0).getBatchNo());
        assertEquals(new BigDecimal("100.000"), vo.getPendingBatches().get(0).getPendingWeight());
    }

    @Test
    void testGetGrossMargin_zeroNetSales_rateNull() {
        // 净销售收入为 0 时毛利率为 null（避免除 0）
        when(deliveryMapper.sumConfirmedTotalAmount()).thenReturn(BigDecimal.ZERO);
        when(discountMapper.sumConfirmedAmount()).thenReturn(BigDecimal.ZERO);
        when(salesCostDetailMapper.sumEstimatedCostAmount()).thenReturn(BigDecimal.ZERO);
        when(salesCostDetailMapper.selectPendingList()).thenReturn(Collections.emptyList());

        GrossMarginRespVO vo = dashboardService.getGrossMargin();

        assertEquals(BigDecimal.ZERO, vo.getNetSalesAmount());
        assertNull(vo.getGrossMarginRate());
    }

    @Test
    void testGetOverview() {
        // 日/月指标 + 库存 + 毛利 + 待核算
        when(receiptMapper.sumConfirmedWeightByDateRange(any(), any())).thenReturn(new BigDecimal("500.000"));
        when(receiptMapper.sumConfirmedAmountByDateRange(any(), any())).thenReturn(new BigDecimal("15000.00"));
        when(productInboundMapper.sumConfirmedWeightByTimeRange(any(), any())).thenReturn(new BigDecimal("400.000"));
        when(deliveryMapper.sumConfirmedAmountByTimeRange(any(), any())).thenReturn(new BigDecimal("20000.00"));
        when(deliveryMapper.sumConfirmedTotalAmount()).thenReturn(new BigDecimal("20000.00"));
        when(customerReceiptMapper.sumConfirmedAmountByTimeRange(any(), any())).thenReturn(new BigDecimal("12000.00"));
        when(claimMapper.sumConfirmedAmountByTimeRange(any(), any())).thenReturn(new BigDecimal("500.00"));
        when(discountMapper.sumConfirmedAmountByTimeRange(any(), any())).thenReturn(new BigDecimal("1000.00"));
        when(discountMapper.sumConfirmedAmount()).thenReturn(new BigDecimal("1000.00"));
        when(payrollDetailMapper.sumAmountByDateRange(any(), any())).thenReturn(new BigDecimal("3000.00"));
        when(arMapper.sumBalanceAmount()).thenReturn(new BigDecimal("8000.00"));
        when(salesCostDetailMapper.sumEstimatedCostAmount()).thenReturn(new BigDecimal("6000.00"));
        when(salesCostDetailMapper.selectPendingList()).thenReturn(Collections.emptyList());
        // 库存 SKU
        ProductInboundItemDO output = ProductInboundItemDO.builder().productId(4096L).quantity(new BigDecimal("1000.000")).build();
        when(inboundItemMapper.sumOutputWeightGroupByProduct()).thenReturn(Collections.singletonList(output));
        when(inventoryBalanceMapper.sumStockGroupByProduct()).thenReturn(Collections.emptyList());
        when(productService.getProduct(4096L)).thenReturn(new ProductDO().setId(4096L).setName("成品果脯"));

        OverviewRespVO vo = dashboardService.getOverview();

        assertNotNull(vo.getDay());
        assertNotNull(vo.getMonth());
        assertEquals(new BigDecimal("500.000"), vo.getDay().getPurchaseWeight());
        assertEquals(new BigDecimal("20000.00"), vo.getDay().getSalesAmount());
        assertEquals(new BigDecimal("8000.00"), vo.getDay().getPendingReceiveAmount());
        assertEquals(1, vo.getInventory().size());
        assertEquals("成品果脯", vo.getInventory().get(0).getProductName());
        assertEquals(new BigDecimal("1000.000"), vo.getInventory().get(0).getOutputWeight());
        assertEquals(0, vo.getPendingBatchCount());
        // 毛利概览复用
        assertEquals(new BigDecimal("20000.00"), vo.getGrossMargin().getDeliveryAmount());
    }

    @Test
    void testDrill_sales() {
        SalesDeliveryDO d = new SalesDeliveryDO().setId(1L).setDeliveryNo("SD001")
                .setStatus("CONFIRMED").setTotalAmount(new BigDecimal("10000.00"));
        when(deliveryMapper.selectList(any())).thenReturn(Collections.singletonList(d));

        DashboardDrillReqVO reqVO = new DashboardDrillReqVO();
        reqVO.setMetric("SALES");
        reqVO.setLimit(10);
        java.util.List<DashboardDrillItemVO> list = dashboardService.drill(reqVO);

        assertEquals(1, list.size());
        assertEquals("SALES_DELIVERY", list.get(0).getBizType());
        assertEquals("SD001", list.get(0).getBizNo());
        assertEquals(new BigDecimal("10000.00"), list.get(0).getAmount());
    }

    @Test
    void testDrill_invalidMetric() {
        DashboardDrillReqVO reqVO = new DashboardDrillReqVO();
        reqVO.setMetric("UNKNOWN");
        assertServiceException(() -> dashboardService.drill(reqVO), DASHBOARD_QUERY_PARAM_INVALID);
    }

    @Test
    void testDrill_netSales_reuseSales() {
        // NET_SALES 复用 SALES 下钻逻辑（前端净销售收入下钻）
        SalesDeliveryDO d = new SalesDeliveryDO().setId(1L).setDeliveryNo("SD002")
                .setStatus("CONFIRMED").setTotalAmount(new BigDecimal("8800.00"));
        when(deliveryMapper.selectList(any())).thenReturn(Collections.singletonList(d));

        DashboardDrillReqVO reqVO = new DashboardDrillReqVO();
        reqVO.setMetric("NET_SALES");
        java.util.List<DashboardDrillItemVO> list = dashboardService.drill(reqVO);

        assertEquals(1, list.size());
        assertEquals("SALES_DELIVERY", list.get(0).getBizType());
        assertEquals("SD002", list.get(0).getBizNo());
        assertEquals(new BigDecimal("8800.00"), list.get(0).getAmount());
    }

    @Test
    void testGetTrend_purchase_month() {
        // 采购趋势 month 维度：近 12 月分桶，已确认验收单按月归桶求和
        RawMaterialReceiptDO r = new RawMaterialReceiptDO();
        r.setReceiptDate(java.time.LocalDate.now());
        r.setTotalAmount(new BigDecimal("15000.00"));
        when(receiptMapper.selectList(any())).thenReturn(Collections.singletonList(r));

        DashboardTrendReqVO reqVO = new DashboardTrendReqVO();
        reqVO.setMetric("PURCHASE");
        reqVO.setDimension("month");
        DashboardTrendRespVO vo = dashboardService.getTrend(reqVO);

        // 近 12 月连续桶
        assertEquals(12, vo.getList().size());
        // 当月桶应累加 15000，其余为 0
        BigDecimal curMonth = vo.getList().get(11).getAmount();
        assertEquals(new BigDecimal("15000.00"), curMonth);
        assertEquals(new BigDecimal("0.00"), vo.getList().get(0).getAmount());
    }

    @Test
    void testGetTrend_invalidDimension() {
        DashboardTrendReqVO reqVO = new DashboardTrendReqVO();
        reqVO.setMetric("PURCHASE");
        reqVO.setDimension("week");
        assertServiceException(() -> dashboardService.getTrend(reqVO), DASHBOARD_QUERY_PARAM_INVALID);
    }

    @Test
    void testGetTrend_invalidMetric() {
        DashboardTrendReqVO reqVO = new DashboardTrendReqVO();
        reqVO.setMetric("UNKNOWN");
        reqVO.setDimension("month");
        assertServiceException(() -> dashboardService.getTrend(reqVO), DASHBOARD_QUERY_PARAM_INVALID);
    }

}
