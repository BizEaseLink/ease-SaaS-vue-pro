package cn.iocoder.yudao.module.fruit.service.dashboard;

import cn.hutool.core.collection.CollUtil;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.temporal.ChronoUnit;
import java.util.*;

import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.framework.security.core.service.SecurityFrameworkService;
import cn.iocoder.yudao.module.fruit.controller.admin.dashboard.vo.DashboardDrillItemVO;
import cn.iocoder.yudao.module.fruit.controller.admin.dashboard.vo.DashboardDrillReqVO;
import cn.iocoder.yudao.module.fruit.controller.admin.dashboard.vo.DashboardRankItemVO;
import cn.iocoder.yudao.module.fruit.controller.admin.dashboard.vo.DashboardRankReqVO;
import cn.iocoder.yudao.module.fruit.controller.admin.dashboard.vo.DashboardRankRespVO;
import cn.iocoder.yudao.module.fruit.controller.admin.dashboard.vo.DashboardTrendReqVO;
import cn.iocoder.yudao.module.fruit.controller.admin.dashboard.vo.DashboardTrendRespVO;
import cn.iocoder.yudao.module.fruit.controller.admin.dashboard.vo.GrossMarginRespVO;
import cn.iocoder.yudao.module.fruit.controller.admin.dashboard.vo.InventorySkuVO;
import cn.iocoder.yudao.module.fruit.controller.admin.dashboard.vo.LowStockVO;
import cn.iocoder.yudao.module.fruit.controller.admin.dashboard.vo.OverviewMetricsVO;
import cn.iocoder.yudao.module.fruit.controller.admin.dashboard.vo.OverviewRespVO;
import cn.iocoder.yudao.module.fruit.controller.admin.dashboard.vo.PendingBatchItemVO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.batch.ProductionBatchDO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.cost.FruitSalesCostDetailDO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.customer.CustomerDO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.inventory.InventoryBalanceDO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.inventory.inbound.ProductInboundItemDO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.payroll.FruitPayrollDetailDO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.product.ProductDO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.receipt.RawMaterialReceiptDO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.sales.ClaimDO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.sales.CustomerReceiptDO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.sales.SalesDeliveryDO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.sales.SalesDiscountDO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.supplier.SupplierDO;
import cn.iocoder.yudao.module.fruit.dal.mysql.batch.ProductionBatchMapper;
import cn.iocoder.yudao.module.fruit.dal.mysql.cost.FruitSalesCostDetailMapper;
import cn.iocoder.yudao.module.fruit.dal.mysql.customer.CustomerMapper;
import cn.iocoder.yudao.module.fruit.dal.mysql.inventory.InventoryBalanceMapper;
import cn.iocoder.yudao.module.fruit.dal.mysql.inventory.inbound.ProductInboundMapper;
import cn.iocoder.yudao.module.fruit.dal.mysql.inventory.inbound.ProductInboundItemMapper;
import cn.iocoder.yudao.module.fruit.dal.mysql.payroll.FruitPayrollDetailMapper;
import cn.iocoder.yudao.module.fruit.dal.mysql.receipt.RawMaterialReceiptMapper;
import cn.iocoder.yudao.module.fruit.dal.mysql.sales.AccountsReceivableMapper;
import cn.iocoder.yudao.module.fruit.dal.mysql.sales.ClaimMapper;
import cn.iocoder.yudao.module.fruit.dal.mysql.sales.CustomerReceiptMapper;
import cn.iocoder.yudao.module.fruit.dal.mysql.sales.SalesDeliveryItemMapper;
import cn.iocoder.yudao.module.fruit.dal.mysql.sales.SalesDeliveryMapper;
import cn.iocoder.yudao.module.fruit.dal.mysql.sales.SalesDiscountMapper;
import cn.iocoder.yudao.module.fruit.dal.mysql.supplier.SupplierMapper;
import cn.iocoder.yudao.module.fruit.service.product.ProductService;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.fruit.enums.ErrorCodeConstants.DASHBOARD_QUERY_PARAM_INVALID;

/**
 * 经营看板 Service 实现类
 *
 * <p>估算毛利口径（INV-16）：净销售收入 = 已确认发货金额 − 已确认折让 − 已确认冲减应收的索赔；
 * 估算毛利 = 净销售收入 − 已销售估算成本。待核算批次如实列出，不得伪造 0（INV-4）。
 * 统计口径日+月（D36）：销售额按发货日、收款按核销日。
 *
 * @author backend-dev
 */
@Service
@Validated
public class DashboardServiceImpl implements DashboardService {

    /** 金额精度（元，2 位） */
    private static final int AMOUNT_SCALE = 2;
    /** 比率精度（百分数，2 位） */
    private static final int RATE_SCALE = 2;
    private static final BigDecimal ONE_HUNDRED = new BigDecimal("100");
    /** 下钻默认条数 */
    private static final int DEFAULT_DRILL_LIMIT = 50;
    /** 状态常量 */
    private static final String STATUS_CONFIRMED = "CONFIRMED";

    @Resource
    private SecurityFrameworkService securityFrameworkService;

    @Resource
    private SalesDeliveryMapper deliveryMapper;
    @Resource
    private SalesDeliveryItemMapper deliveryItemMapper;
    @Resource
    private SalesDiscountMapper discountMapper;
    @Resource
    private FruitSalesCostDetailMapper salesCostDetailMapper;
    @Resource
    private ProductionBatchMapper batchMapper;
    @Resource
    private RawMaterialReceiptMapper receiptMapper;
    @Resource
    private CustomerMapper customerMapper;
    @Resource
    private SupplierMapper supplierMapper;
    @Resource
    private ProductInboundMapper productInboundMapper;
    @Resource
    private ProductInboundItemMapper inboundItemMapper;
    @Resource
    private InventoryBalanceMapper inventoryBalanceMapper;
    @Resource
    private CustomerReceiptMapper customerReceiptMapper;
    @Resource
    private ClaimMapper claimMapper;
    @Resource
    private FruitPayrollDetailMapper payrollDetailMapper;
    @Resource
    private AccountsReceivableMapper arMapper;
    @Resource
    private ProductService productService;

    @Override
    public GrossMarginRespVO getGrossMargin() {
        // 已确认发货金额（净销售收入基数）
        BigDecimal deliveryAmount = deliveryMapper.sumConfirmedTotalAmount();
        if (deliveryAmount == null) {
            deliveryAmount = BigDecimal.ZERO;
        }
        // 已确认折让金额（减项）
        BigDecimal discountAmount = discountMapper.sumConfirmedAmount();
        if (discountAmount == null) {
            discountAmount = BigDecimal.ZERO;
        }
        // 已确认冲减应收的索赔：INV-10 规定索赔不冲应收，当前恒为 0，预留口径
        BigDecimal claimOffsetAmount = BigDecimal.ZERO;

        // 净销售收入 = 发货金额 − 折让 − 冲减应收索赔
        BigDecimal netSalesAmount = deliveryAmount.subtract(discountAmount).subtract(claimOffsetAmount);

        // 已销售估算成本（仅 ESTIMATED 行，PENDING 不计入）
        BigDecimal estimatedCostAmount = salesCostDetailMapper.sumEstimatedCostAmount();
        if (estimatedCostAmount == null) {
            estimatedCostAmount = BigDecimal.ZERO;
        }

        // 估算毛利 = 净销售收入 − 已销售估算成本
        BigDecimal grossMargin = netSalesAmount.subtract(estimatedCostAmount);

        GrossMarginRespVO vo = new GrossMarginRespVO();
        vo.setDeliveryAmount(deliveryAmount);
        vo.setDiscountAmount(discountAmount);
        vo.setClaimOffsetAmount(claimOffsetAmount);
        vo.setNetSalesAmount(netSalesAmount);
        vo.setEstimatedCostAmount(estimatedCostAmount);
        vo.setGrossMargin(grossMargin);
        // 毛利率：净销售收入 > 0 时计算，否则为 null（避免除 0）
        if (netSalesAmount.compareTo(BigDecimal.ZERO) > 0) {
            vo.setGrossMarginRate(grossMargin.multiply(ONE_HUNDRED)
                    .divide(netSalesAmount, RATE_SCALE, RoundingMode.HALF_UP));
        }
        vo.setPendingBatches(buildPendingBatches());
        return vo;
    }

    @Override
    public OverviewRespVO getOverview() {
        LocalDate today = LocalDate.now();
        YearMonth thisMonth = YearMonth.now();

        OverviewRespVO vo = new OverviewRespVO();
        vo.setDay(buildMetrics(today, today));
        vo.setMonth(buildMetrics(thisMonth.atDay(1), thisMonth.atEndOfMonth()));
        vo.setInventory(buildInventory());
        vo.setLowStock(buildLowStock());
        vo.setGrossMargin(getGrossMargin());
        // 待核算：从毛利概览的待核算批次清单取数量与原因
        List<PendingBatchItemVO> pending = vo.getGrossMargin().getPendingBatches();
        vo.setPendingBatchCount(pending == null ? 0 : pending.size());
        vo.setPendingReasons(buildPendingReasons(pending));
        stripAmountFields(vo);
        return vo;
    }

    private static final String[] AMOUNT_PERMISSIONS = {
            "fruit:accounts-receivable:query-amount",
            "fruit:cost:query-amount",
            "fruit:payroll:query-amount",
            "fruit:production-labor-detail:query-amount",
            "fruit:raw-receipt:query-amount",
            "fruit:sales-delivery:query-amount"
    };

    private boolean hasPerm(String permission) {
        return securityFrameworkService.hasPermission(permission);
    }

    private boolean hasAnyAmountPermission() {
        for (String permission : AMOUNT_PERMISSIONS) {
            if (hasPerm(permission)) {
                return true;
            }
        }
        return false;
    }

    /** INV-17：按具体金额权限逐项剥离总览金额字段，仅保留对应角色可见的金额与重量/库存数据 */
    private void stripAmountFields(OverviewRespVO vo) {
        if (!hasPerm("fruit:cost:query-amount")) {
            vo.setGrossMargin(null);
        }
        stripMetricAmounts(vo.getDay());
        stripMetricAmounts(vo.getMonth());
    }

    private void stripMetricAmounts(OverviewMetricsVO m) {
        if (m == null) {
            return;
        }
        if (!hasPerm("fruit:raw-receipt:query-amount")) {
            m.setPurchaseAmount(null);
        }
        if (!hasPerm("fruit:payroll:query-amount")) {
            m.setLaborAmount(null);
        }
        if (!hasPerm("fruit:sales-delivery:query-amount") && !hasPerm("fruit:accounts-receivable:query-amount")) {
            m.setSalesAmount(null);
            m.setReceivedAmount(null);
            m.setPendingReceiveAmount(null);
            m.setClaimAmount(null);
            m.setDiscountAmount(null);
        }
    }

    private boolean canViewTrend(String metric) {
        if ("PURCHASE".equals(metric)) {
            return hasPerm("fruit:raw-receipt:query-amount");
        }
        if ("RECEIPT".equals(metric)) {
            return hasPerm("fruit:sales-delivery:query-amount") || hasPerm("fruit:accounts-receivable:query-amount");
        }
        return hasAnyAmountPermission();
    }

    /** 构建日/月维度指标（D36） */
    private OverviewMetricsVO buildMetrics(LocalDate start, LocalDate end) {
        OverviewMetricsVO m = new OverviewMetricsVO();
        // 采购：按验收日，已确认验收单
        m.setPurchaseWeight(nullToZero(receiptMapper.sumConfirmedWeightByDateRange(start, end)));
        m.setPurchaseAmount(nullToZero(receiptMapper.sumConfirmedAmountByDateRange(start, end)));
        // 生产：按入库时间，已确认成品入库重量
        m.setProductionInputWeight(nullToZero(productInboundMapper.sumConfirmedWeightByTimeRange(
                start.atStartOfDay(), end.atTime(23, 59, 59))));
        // 销售：按发货确认时间，已确认发货金额
        m.setSalesAmount(nullToZero(deliveryMapper.sumConfirmedAmountByTimeRange(
                start.atStartOfDay(), end.atTime(23, 59, 59))));
        // 收款：按确认时间，已确认收款金额
        m.setReceivedAmount(nullToZero(customerReceiptMapper.sumConfirmedAmountByTimeRange(
                start.atStartOfDay(), end.atTime(23, 59, 59))));
        // 售后：索赔 + 折让，按确认时间
        m.setClaimAmount(nullToZero(claimMapper.sumConfirmedAmountByTimeRange(
                start.atStartOfDay(), end.atTime(23, 59, 59))));
        m.setDiscountAmount(nullToZero(discountMapper.sumConfirmedAmountByTimeRange(
                start.atStartOfDay(), end.atTime(23, 59, 59))));
        // 人工：计件工资，按生产日期
        m.setLaborAmount(nullToZero(payrollDetailMapper.sumAmountByDateRange(start, end)));
        // 待收款：应收余额全量（不按时间，展示当前待收）
        m.setPendingReceiveAmount(nullToZero(arMapper.sumBalanceAmount()));
        return m;
    }

    /** 各 SKU 成品产量与库存 */
    private List<InventorySkuVO> buildInventory() {
        List<ProductInboundItemDO> outputs = inboundItemMapper.sumOutputWeightGroupByProduct();
        Map<Long, BigDecimal> outputByProduct = new HashMap<>();
        if (CollUtil.isNotEmpty(outputs)) {
            for (ProductInboundItemDO o : outputs) {
                if (o.getProductId() != null) {
                    outputByProduct.merge(o.getProductId(), o.getQuantity(), BigDecimal::add);
                }
            }
        }
        Map<Long, BigDecimal> stockByProduct = new HashMap<>();
        List<InventoryBalanceDO> stocks = inventoryBalanceMapper.sumStockGroupByProduct();
        if (CollUtil.isNotEmpty(stocks)) {
            for (InventoryBalanceDO s : stocks) {
                if (s.getProductId() != null) {
                    stockByProduct.merge(s.getProductId(), s.getQuantity(), BigDecimal::add);
                }
            }
        }
        // 合并：以有产量的 SKU 为主，库存为辅
        Set<Long> productIds = new LinkedHashSet<>();
        productIds.addAll(outputByProduct.keySet());
        productIds.addAll(stockByProduct.keySet());
        List<InventorySkuVO> list = new ArrayList<>(productIds.size());
        for (Long productId : productIds) {
            InventorySkuVO sku = new InventorySkuVO();
            sku.setProductId(productId);
            ProductDO product = productService.getProduct(productId);
            sku.setProductName(product != null ? product.getName() : null);
            sku.setOutputWeight(outputByProduct.getOrDefault(productId, BigDecimal.ZERO));
            sku.setStockWeight(stockByProduct.getOrDefault(productId, BigDecimal.ZERO));
            list.add(sku);
        }
        return list;
    }

    /** 低库存预警：库存 < 安全库存阈值的 SKU，按缺额升序（最紧急在前） */
    private List<LowStockVO> buildLowStock() {
        Map<Long, BigDecimal> stockByProduct = new HashMap<>();
        List<InventoryBalanceDO> stocks = inventoryBalanceMapper.sumStockGroupByProduct();
        if (CollUtil.isNotEmpty(stocks)) {
            for (InventoryBalanceDO s : stocks) {
                if (s.getProductId() != null) {
                    stockByProduct.merge(s.getProductId(), s.getQuantity(), BigDecimal::add);
                }
            }
        }
        List<LowStockVO> list = new ArrayList<>();
        // 遍历所有配置安全库存的产品，含尚无库存余额行（库存 0）的产品，避免漏报最紧急缺口
        for (ProductDO product : productService.getProductList()) {
            if (product == null || product.getSafeStock() == null) continue;
            BigDecimal stock = stockByProduct.getOrDefault(product.getId(), BigDecimal.ZERO);
            if (stock.compareTo(product.getSafeStock()) < 0) {
                LowStockVO vo = new LowStockVO();
                vo.setProductId(product.getId());
                vo.setProductName(product.getName());
                vo.setStockWeight(stock);
                vo.setSafeStock(product.getSafeStock());
                vo.setShortage(product.getSafeStock().subtract(stock));
                list.add(vo);
            }
        }
        list.sort(Comparator.comparing(LowStockVO::getShortage));
        return list;
    }

    /** 待核算原因文案 */
    private List<String> buildPendingReasons(List<PendingBatchItemVO> pending) {
        if (CollUtil.isEmpty(pending)) {
            return Collections.emptyList();
        }
        List<String> reasons = new ArrayList<>(pending.size());
        for (PendingBatchItemVO p : pending) {
            reasons.add("批次 " + (p.getBatchNo() != null ? p.getBatchNo() : p.getBatchId())
                    + " 销售成本待核算（待核算出库 " + p.getPendingWeight() + " kg，需先补批次成本）");
        }
        return reasons;
    }

    /** 待核算批次清单：PENDING 行按批次聚合出库重量，关联批次号（INV-4 如实列出，不得伪造 0） */
    private List<PendingBatchItemVO> buildPendingBatches() {
        List<FruitSalesCostDetailDO> pendingList = salesCostDetailMapper.selectPendingList();
        if (CollUtil.isEmpty(pendingList)) {
            return Collections.emptyList();
        }
        // 按 batchId 聚合待核算出库重量（保持批次顺序）
        Map<Long, BigDecimal> weightByBatch = new LinkedHashMap<>();
        for (FruitSalesCostDetailDO row : pendingList) {
            if (row.getBatchId() == null) {
                continue;
            }
            weightByBatch.merge(row.getBatchId(), row.getSoldWeight(), BigDecimal::add);
        }
        List<PendingBatchItemVO> list = new ArrayList<>(weightByBatch.size());
        for (Map.Entry<Long, BigDecimal> e : weightByBatch.entrySet()) {
            PendingBatchItemVO item = new PendingBatchItemVO();
            item.setBatchId(e.getKey());
            ProductionBatchDO batch = batchMapper.selectById(e.getKey());
            item.setBatchNo(batch != null ? batch.getBatchNo() : null);
            item.setPendingWeight(e.getValue());
            list.add(item);
        }
        return list;
    }

    @Override
    public List<DashboardDrillItemVO> drill(DashboardDrillReqVO reqVO) {
        if (!hasAnyAmountPermission()) {
            return java.util.Collections.emptyList();
        }
        int limit = reqVO.getLimit() == null || reqVO.getLimit() <= 0 ? DEFAULT_DRILL_LIMIT : reqVO.getLimit();
        String metric = reqVO.getMetric() == null ? "" : reqVO.getMetric().toUpperCase();
        switch (metric) {
            case "PURCHASE":
                return drillPurchase(reqVO, limit);
            case "SALES":
            case "NET_SALES":
                return drillSales(reqVO, limit);
            case "RECEIPT":
                return drillReceipt(reqVO, limit);
            case "CLAIM":
                return drillClaim(reqVO, limit);
            case "DISCOUNT":
                return drillDiscount(reqVO, limit);
            case "LABOR":
                return drillLabor(reqVO, limit);
            default:
                throw exception(DASHBOARD_QUERY_PARAM_INVALID);
        }
    }

    private List<DashboardDrillItemVO> drillPurchase(DashboardDrillReqVO reqVO, int limit) {
        LocalDate start = toLocalDate(reqVO.getStartTime(), true);
        LocalDate end = toLocalDate(reqVO.getEndTime(), false);
        List<RawMaterialReceiptDO> list = receiptMapper.selectList(new LambdaQueryWrapperX<RawMaterialReceiptDO>()
                .eq(RawMaterialReceiptDO::getStatus, STATUS_CONFIRMED)
                .geIfPresent(RawMaterialReceiptDO::getReceiptDate, start)
                .leIfPresent(RawMaterialReceiptDO::getReceiptDate, end)
                .orderByDesc(RawMaterialReceiptDO::getId));
        List<DashboardDrillItemVO> result = new ArrayList<>();
        for (RawMaterialReceiptDO r : list) {
            if (result.size() >= limit) break;
            DashboardDrillItemVO d = new DashboardDrillItemVO();
            d.setBizType("RAW_RECEIPT");
            d.setBizNo(r.getReceiptNo());
            d.setBizTime(r.getCreateTime());
            d.setAmount(r.getTotalAmount());
            d.setWeight(r.getTotalAcceptedWeight());
            result.add(d);
        }
        return result;
    }

    private List<DashboardDrillItemVO> drillSales(DashboardDrillReqVO reqVO, int limit) {
        List<SalesDeliveryDO> list = deliveryMapper.selectList(new LambdaQueryWrapperX<SalesDeliveryDO>()
                .eq(SalesDeliveryDO::getStatus, STATUS_CONFIRMED)
                .geIfPresent(SalesDeliveryDO::getConfirmTime, reqVO.getStartTime())
                .leIfPresent(SalesDeliveryDO::getConfirmTime, reqVO.getEndTime())
                .orderByDesc(SalesDeliveryDO::getId));
        List<DashboardDrillItemVO> result = new ArrayList<>();
        for (SalesDeliveryDO s : list) {
            if (result.size() >= limit) break;
            DashboardDrillItemVO d = new DashboardDrillItemVO();
            d.setBizType("SALES_DELIVERY");
            d.setBizNo(s.getDeliveryNo());
            d.setBizTime(s.getConfirmTime());
            d.setAmount(s.getTotalAmount());
            result.add(d);
        }
        return result;
    }

    private List<DashboardDrillItemVO> drillReceipt(DashboardDrillReqVO reqVO, int limit) {
        List<CustomerReceiptDO> list = customerReceiptMapper.selectList(new LambdaQueryWrapperX<CustomerReceiptDO>()
                .eq(CustomerReceiptDO::getStatus, STATUS_CONFIRMED)
                .geIfPresent(CustomerReceiptDO::getConfirmTime, reqVO.getStartTime())
                .leIfPresent(CustomerReceiptDO::getConfirmTime, reqVO.getEndTime())
                .orderByDesc(CustomerReceiptDO::getId));
        List<DashboardDrillItemVO> result = new ArrayList<>();
        for (CustomerReceiptDO c : list) {
            if (result.size() >= limit) break;
            DashboardDrillItemVO d = new DashboardDrillItemVO();
            d.setBizType("CUSTOMER_RECEIPT");
            d.setBizNo(c.getReceiptNo());
            d.setBizTime(c.getConfirmTime());
            d.setAmount(c.getReceiptAmount());
            result.add(d);
        }
        return result;
    }

    private List<DashboardDrillItemVO> drillClaim(DashboardDrillReqVO reqVO, int limit) {
        List<ClaimDO> list = claimMapper.selectList(new LambdaQueryWrapperX<ClaimDO>()
                .eq(ClaimDO::getStatus, STATUS_CONFIRMED)
                .geIfPresent(ClaimDO::getConfirmTime, reqVO.getStartTime())
                .leIfPresent(ClaimDO::getConfirmTime, reqVO.getEndTime())
                .orderByDesc(ClaimDO::getId));
        List<DashboardDrillItemVO> result = new ArrayList<>();
        for (ClaimDO c : list) {
            if (result.size() >= limit) break;
            DashboardDrillItemVO d = new DashboardDrillItemVO();
            d.setBizType("CLAIM");
            d.setBizNo(c.getClaimNo());
            d.setBizTime(c.getConfirmTime());
            d.setAmount(c.getClaimAmount());
            result.add(d);
        }
        return result;
    }

    private List<DashboardDrillItemVO> drillDiscount(DashboardDrillReqVO reqVO, int limit) {
        List<SalesDiscountDO> list = discountMapper.selectList(new LambdaQueryWrapperX<SalesDiscountDO>()
                .eq(SalesDiscountDO::getStatus, STATUS_CONFIRMED)
                .geIfPresent(SalesDiscountDO::getConfirmTime, reqVO.getStartTime())
                .leIfPresent(SalesDiscountDO::getConfirmTime, reqVO.getEndTime())
                .orderByDesc(SalesDiscountDO::getId));
        List<DashboardDrillItemVO> result = new ArrayList<>();
        for (SalesDiscountDO c : list) {
            if (result.size() >= limit) break;
            DashboardDrillItemVO d = new DashboardDrillItemVO();
            d.setBizType("SALES_DISCOUNT");
            d.setBizNo(c.getDiscountNo());
            d.setBizTime(c.getConfirmTime());
            d.setAmount(c.getDiscountAmount());
            result.add(d);
        }
        return result;
    }

    private List<DashboardDrillItemVO> drillLabor(DashboardDrillReqVO reqVO, int limit) {
        LocalDate start = toLocalDate(reqVO.getStartTime(), true);
        LocalDate end = toLocalDate(reqVO.getEndTime(), false);
        List<FruitPayrollDetailDO> list = payrollDetailMapper.selectList(new LambdaQueryWrapperX<FruitPayrollDetailDO>()
                .geIfPresent(FruitPayrollDetailDO::getProductionDate, start)
                .leIfPresent(FruitPayrollDetailDO::getProductionDate, end)
                .orderByDesc(FruitPayrollDetailDO::getId));
        List<DashboardDrillItemVO> result = new ArrayList<>();
        for (FruitPayrollDetailDO c : list) {
            if (result.size() >= limit) break;
            DashboardDrillItemVO d = new DashboardDrillItemVO();
            d.setBizType("PAYROLL_DETAIL");
            d.setBizNo(String.valueOf(c.getPayrollId()));
            d.setBizTime(c.getCreateTime());
            d.setAmount(c.getAmount());
            d.setWeight(c.getQuantity());
            result.add(d);
        }
        return result;
    }

    @Override
    public DashboardTrendRespVO getTrend(DashboardTrendReqVO reqVO) {
        String metric = reqVO.getMetric() == null ? "" : reqVO.getMetric().toUpperCase();
        String dimension = reqVO.getDimension() == null ? "month" : reqVO.getDimension().toLowerCase();
        if (!"day".equals(dimension) && !"month".equals(dimension)) {
            throw exception(DASHBOARD_QUERY_PARAM_INVALID);
        }
        if (!canViewTrend(metric)) {
            return new DashboardTrendRespVO();
        }
        LocalDate today = LocalDate.now();

        // 按维度生成连续时间桶（升序），保证 x 轴连续
        Map<String, BigDecimal> amountByBucket = new HashMap<>();
        List<String> buckets = new ArrayList<>();
        if ("day".equals(dimension)) {
            LocalDate start = today.withDayOfMonth(1);
            for (LocalDate d = start; !d.isAfter(today); d = d.plusDays(1)) {
                buckets.add(d.toString());
                amountByBucket.put(d.toString(), BigDecimal.ZERO);
            }
        } else {
            YearMonth cur = YearMonth.from(today);
            for (int i = 11; i >= 0; i--) {
                YearMonth ym = cur.minusMonths(i);
                buckets.add(ym.toString());
                amountByBucket.put(ym.toString(), BigDecimal.ZERO);
            }
        }

        // 按 metric 查询区间内单据，按时间字段归桶求和
        switch (metric) {
            case "PURCHASE": {
                LocalDate start = "day".equals(dimension) ? today.withDayOfMonth(1) : today.minusMonths(11).withDayOfMonth(1);
                List<RawMaterialReceiptDO> list = receiptMapper.selectList(new LambdaQueryWrapperX<RawMaterialReceiptDO>()
                        .eq(RawMaterialReceiptDO::getStatus, STATUS_CONFIRMED)
                        .geIfPresent(RawMaterialReceiptDO::getReceiptDate, start)
                        .leIfPresent(RawMaterialReceiptDO::getReceiptDate, today));
                for (RawMaterialReceiptDO r : list) {
                    if (r.getReceiptDate() == null || r.getTotalAmount() == null) continue;
                    String key = "day".equals(dimension)
                            ? r.getReceiptDate().toString()
                            : YearMonth.from(r.getReceiptDate()).toString();
                    if (!amountByBucket.containsKey(key)) continue;
                    amountByBucket.merge(key, r.getTotalAmount(), BigDecimal::add);
                }
                break;
            }
            case "SALES": {
                LocalDateTime start = "day".equals(dimension)
                        ? today.withDayOfMonth(1).atStartOfDay()
                        : today.minusMonths(11).withDayOfMonth(1).atStartOfDay();
                List<SalesDeliveryDO> list = deliveryMapper.selectList(new LambdaQueryWrapperX<SalesDeliveryDO>()
                        .eq(SalesDeliveryDO::getStatus, STATUS_CONFIRMED)
                        .geIfPresent(SalesDeliveryDO::getConfirmTime, start)
                        .leIfPresent(SalesDeliveryDO::getConfirmTime, today.plusDays(1).atStartOfDay()));
                for (SalesDeliveryDO s : list) {
                    if (s.getConfirmTime() == null || s.getTotalAmount() == null) continue;
                    String key = "day".equals(dimension)
                            ? s.getConfirmTime().toLocalDate().toString()
                            : YearMonth.from(s.getConfirmTime()).toString();
                    if (!amountByBucket.containsKey(key)) continue;
                    amountByBucket.merge(key, s.getTotalAmount(), BigDecimal::add);
                }
                break;
            }
            case "RECEIPT": {
                LocalDateTime start = "day".equals(dimension)
                        ? today.withDayOfMonth(1).atStartOfDay()
                        : today.minusMonths(11).withDayOfMonth(1).atStartOfDay();
                List<CustomerReceiptDO> list = customerReceiptMapper.selectList(new LambdaQueryWrapperX<CustomerReceiptDO>()
                        .eq(CustomerReceiptDO::getStatus, STATUS_CONFIRMED)
                        .geIfPresent(CustomerReceiptDO::getConfirmTime, start)
                        .leIfPresent(CustomerReceiptDO::getConfirmTime, today.plusDays(1).atStartOfDay()));
                for (CustomerReceiptDO c : list) {
                    if (c.getConfirmTime() == null || c.getReceiptAmount() == null) continue;
                    String key = "day".equals(dimension)
                            ? c.getConfirmTime().toLocalDate().toString()
                            : YearMonth.from(c.getConfirmTime()).toString();
                    if (!amountByBucket.containsKey(key)) continue;
                    amountByBucket.merge(key, c.getReceiptAmount(), BigDecimal::add);
                }
                break;
            }
            default:
                throw exception(DASHBOARD_QUERY_PARAM_INVALID);
        }

        DashboardTrendRespVO resp = new DashboardTrendRespVO();
        for (String key : buckets) {
            resp.getList().add(new DashboardTrendRespVO.Bucket(key, key,
                    amountByBucket.get(key).setScale(AMOUNT_SCALE, RoundingMode.HALF_UP)));
        }
        return resp;
    }

    @Override
    public DashboardRankRespVO getRank(DashboardRankReqVO reqVO) {
        if (!hasAnyAmountPermission()) {
            return new DashboardRankRespVO();
        }
        String type = reqVO.getType() == null ? "" : reqVO.getType().toUpperCase();
        String dimension = reqVO.getDimension() == null ? "month" : reqVO.getDimension().toLowerCase();
        if (!"CUSTOMER".equals(type) && !"PRODUCT".equals(type) && !"SUPPLIER".equals(type)) {
            throw exception(DASHBOARD_QUERY_PARAM_INVALID);
        }
        if (!"day".equals(dimension) && !"month".equals(dimension)) {
            throw exception(DASHBOARD_QUERY_PARAM_INVALID);
        }
        int limit = reqVO.getLimit() == null || reqVO.getLimit() <= 0 ? 10 : reqVO.getLimit();

        LocalDate today = LocalDate.now();
        LocalDate start = "day".equals(dimension) ? today : today.withDayOfMonth(1);
        LocalDate end = "day".equals(dimension) ? today : today.withDayOfMonth(today.lengthOfMonth());

        // 按 type 查询聚合结果（SQL 已按金额降序）
        List<Map<String, Object>> rows;
        if ("CUSTOMER".equals(type)) {
            rows = deliveryMapper.selectCustomerRank(start.atStartOfDay(), end.atTime(23, 59, 59));
        } else if ("PRODUCT".equals(type)) {
            rows = deliveryItemMapper.selectProductRank(start.atStartOfDay(), end.atTime(23, 59, 59));
        } else {
            rows = receiptMapper.selectSupplierRank(start, end);
        }

        DashboardRankRespVO resp = new DashboardRankRespVO();
        resp.setType(type);
        if (CollUtil.isEmpty(rows)) {
            return resp;
        }
        int rank = 0;
        for (Map<String, Object> row : rows) {
            if (rank >= limit) break;
            rank++;
            Long targetId = toLong(row.get("targetId"));
            if (targetId == null) continue;
            BigDecimal amount = toBigDecimal(row.get("amount"));
            DashboardRankItemVO item = new DashboardRankItemVO();
            item.setRank(rank);
            item.setTargetId(targetId);
            item.setTargetName(resolveName(type, targetId));
            item.setAmount(amount);
            resp.getList().add(item);
        }
        return resp;
    }

    /** 查询主体名称（客户名 / 产品名 / 供应商名） */
    private String resolveName(String type, Long targetId) {
        if ("CUSTOMER".equals(type)) {
            CustomerDO c = customerMapper.selectById(targetId);
            return c != null ? c.getName() : null;
        }
        if ("PRODUCT".equals(type)) {
            ProductDO p = productService.getProduct(targetId);
            return p != null ? p.getName() : null;
        }
        SupplierDO s = supplierMapper.selectById(targetId);
        return s != null ? s.getName() : null;
    }

    private Long toLong(Object v) {
        if (v == null) return null;
        if (v instanceof Number) return ((Number) v).longValue();
        try {
            return Long.valueOf(v.toString());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private BigDecimal toBigDecimal(Object v) {
        if (v == null) return BigDecimal.ZERO;
        if (v instanceof BigDecimal) return (BigDecimal) v;
        if (v instanceof Number) return new BigDecimal(v.toString());
        try {
            return new BigDecimal(v.toString());
        } catch (NumberFormatException e) {
            return BigDecimal.ZERO;
        }
    }

    /** LocalDateTime → LocalDate（startTime 取当日，endTime 取当日） */
    private LocalDate toLocalDate(LocalDateTime time, boolean startOfDay) {
        return time == null ? null : time.toLocalDate();
    }

    private BigDecimal nullToZero(BigDecimal v) {
        return v == null ? BigDecimal.ZERO : v;
    }

}
