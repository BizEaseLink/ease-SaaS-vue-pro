package cn.iocoder.yudao.module.fruit.service.cost;

import cn.hutool.core.collection.CollUtil;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.*;

import cn.iocoder.yudao.module.fruit.controller.admin.cost.vo.BatchCostDetailRespVO;
import cn.iocoder.yudao.module.fruit.controller.admin.cost.vo.BatchCostSkuAllocationVO;
import cn.iocoder.yudao.module.fruit.controller.admin.cost.vo.BatchCostSourceRecordVO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.batch.ProductionBatchDO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.cost.FruitBatchCostRecordDO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.inventory.inbound.ProductInboundItemDO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.product.ProductDO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.receipt.RawMaterialReceiptDO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.record.ProductionLaborDetailDO;
import cn.iocoder.yudao.module.fruit.dal.mysql.batch.ProductionBatchMapper;
import cn.iocoder.yudao.module.fruit.dal.mysql.cost.FruitBatchCostRecordMapper;
import cn.iocoder.yudao.module.fruit.dal.mysql.cost.FruitSalesCostDetailMapper;
import cn.iocoder.yudao.module.fruit.dal.mysql.inventory.inbound.ProductInboundItemMapper;
import cn.iocoder.yudao.module.fruit.dal.mysql.inventory.inbound.ProductInboundMapper;
import cn.iocoder.yudao.module.fruit.dal.mysql.receipt.RawMaterialReceiptMapper;
import cn.iocoder.yudao.module.fruit.dal.mysql.record.ProductionLaborDetailMapper;
import cn.iocoder.yudao.module.fruit.service.product.ProductService;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.fruit.enums.ErrorCodeConstants.*;

/**
 * 批次成本归集 Service 实现类
 *
 * <p>原料成本全额归集（D34），计件工资取已结算明细（INV-3），单位成本按产出重量分摊（INV-16）。
 * 成本缺失标记 PENDING，不得伪造 0（INV-4）。
 *
 * @author backend-dev
 */
@Service
@Validated
public class BatchCostServiceImpl implements BatchCostService {

    /** 单位成本精度（元/kg，INV-27） */
    private static final int UNIT_COST_SCALE = 4;

    @Resource
    private FruitBatchCostRecordMapper batchCostRecordMapper;
    @Resource
    private FruitSalesCostDetailMapper salesCostDetailMapper;
    @Resource
    private RawMaterialReceiptMapper receiptMapper;
    @Resource
    private ProductionLaborDetailMapper laborDetailMapper;
    @Resource
    private ProductInboundMapper inboundMapper;
    @Resource
    private ProductInboundItemMapper inboundItemMapper;
    @Resource
    private ProductionBatchMapper batchMapper;
    @Resource
    private ProductService productService;

    @Override
    public BatchCostDetailRespVO getBatchCostDetail(Long batchId) {
        AggResult agg = aggregate(batchId);
        return buildDetailVO(batchId, agg, false);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public BatchCostDetailRespVO calculateBatchCost(Long batchId) {
        AggResult agg = aggregate(batchId);
        if (agg.calcStatus.equals(FruitBatchCostRecordDO.CALC_STATUS_ESTIMATED)) {
            writeSnapshot(batchId, agg);
            // D37：批次 PENDING→ESTIMATED，级联重算关联销售成本快照（仅更新 PENDING 行，无则 0 行）
            salesCostDetailMapper.cascadeUpdateByBatchId(batchId, agg.unitCost,
                    FruitBatchCostRecordDO.CALC_STATUS_ESTIMATED, LocalDateTime.now());
        }
        return buildDetailVO(batchId, agg, true);
    }

    @Override
    public BigDecimal getBatchUnitCost(Long batchId) {
        return aggregate(batchId).unitCost;
    }

    // ==================== 归集 ====================

    /** 归集结果暂存 */
    private static class AggResult {
        BigDecimal rawMaterialCost = BigDecimal.ZERO;
        BigDecimal laborCost = BigDecimal.ZERO;
        BigDecimal productionCost = BigDecimal.ZERO;
        BigDecimal totalOutputWeight = BigDecimal.ZERO;
        String calcStatus = FruitBatchCostRecordDO.CALC_STATUS_PENDING;
        List<String> pendingReasons = new ArrayList<>();
        BigDecimal unitCost;
        List<RawMaterialReceiptDO> receipts = new ArrayList<>();
        List<ProductionLaborDetailDO> laborDetails = new ArrayList<>();
        List<ProductInboundItemDO> inboundItems = new ArrayList<>();
    }

    private AggResult aggregate(Long batchId) {
        if (batchMapper.selectById(batchId) == null) {
            throw exception(BATCH_COST_BATCH_NOT_EXISTS);
        }
        AggResult agg = new AggResult();
        // 原料成本：Σ已确认验收单采购金额（全额，D34）
        BigDecimal raw = receiptMapper.sumConfirmedAmountByBatchId(batchId);
        agg.rawMaterialCost = raw == null ? BigDecimal.ZERO : raw;
        agg.receipts = receiptMapper.selectConfirmedListByBatchId(batchId);
        // 计件工资：Σ已结算计件明细金额（INV-3 单价快照）
        BigDecimal labor = laborDetailMapper.sumSettledAmountByBatchId(batchId);
        agg.laborCost = labor == null ? BigDecimal.ZERO : labor;
        agg.laborDetails = laborDetailMapper.selectSettledListByBatchId(batchId);
        // 批次生产成本
        agg.productionCost = agg.rawMaterialCost.add(agg.laborCost);
        // 批次成品总产出重量
        BigDecimal weight = inboundMapper.sumOutputWeightByBatchId(batchId);
        agg.totalOutputWeight = weight == null ? BigDecimal.ZERO : weight;
        agg.inboundItems = inboundItemMapper.selectConfirmedItemsByBatchId(batchId);
        // 待核算判断（INV-4，不得伪造 0）
        if (agg.rawMaterialCost.compareTo(BigDecimal.ZERO) <= 0) {
            agg.pendingReasons.add("原料采购金额缺失（无已确认验收单）");
        }
        if (agg.laborCost.compareTo(BigDecimal.ZERO) <= 0) {
            agg.pendingReasons.add("计件工资未结算（无已结算计件明细）");
        }
        if (agg.totalOutputWeight.compareTo(BigDecimal.ZERO) <= 0) {
            agg.pendingReasons.add("批次成品产出未入库（无已确认入库单）");
        }
        if (agg.pendingReasons.isEmpty()) {
            agg.calcStatus = FruitBatchCostRecordDO.CALC_STATUS_ESTIMATED;
            agg.unitCost = agg.productionCost.divide(agg.totalOutputWeight, UNIT_COST_SCALE, RoundingMode.HALF_UP);
        } else {
            agg.calcStatus = FruitBatchCostRecordDO.CALC_STATUS_PENDING;
            agg.unitCost = null;
        }
        return agg;
    }

    private BatchCostDetailRespVO buildDetailVO(Long batchId, AggResult agg, boolean calculated) {
        BatchCostDetailRespVO vo = new BatchCostDetailRespVO();
        vo.setBatchId(batchId);
        ProductionBatchDO batch = batchMapper.selectById(batchId);
        if (batch != null) {
            vo.setBatchNo(batch.getBatchNo());
        }
        vo.setRawMaterialCost(agg.rawMaterialCost);
        vo.setLaborCost(agg.laborCost);
        vo.setProductionCost(agg.productionCost);
        vo.setTotalOutputWeight(agg.totalOutputWeight);
        vo.setUnitCost(agg.unitCost);
        vo.setCalcStatus(agg.calcStatus);
        vo.setPendingReasons(agg.pendingReasons);
        vo.setSkuAllocations(buildSkuAllocations(agg));
        vo.setSourceRecords(buildSourceRecords(agg));
        vo.setRuleVersion(FruitBatchCostRecordDO.RULE_VERSION_V1);
        if (calculated) {
            vo.setCalcTime(LocalDateTime.now());
        }
        return vo;
    }

    /** 各 SKU 分摊：按产出重量 × 单位估算成本（INV-16） */
    private List<BatchCostSkuAllocationVO> buildSkuAllocations(AggResult agg) {
        if (CollUtil.isEmpty(agg.inboundItems)) {
            return Collections.emptyList();
        }
        Map<Long, BigDecimal> weightByProduct = new LinkedHashMap<>();
        for (ProductInboundItemDO item : agg.inboundItems) {
            weightByProduct.merge(item.getProductId(), item.getQuantity(), BigDecimal::add);
        }
        List<BatchCostSkuAllocationVO> list = new ArrayList<>(weightByProduct.size());
        for (Map.Entry<Long, BigDecimal> e : weightByProduct.entrySet()) {
            BatchCostSkuAllocationVO alloc = new BatchCostSkuAllocationVO();
            alloc.setProductId(e.getKey());
            ProductDO product = productService.getProduct(e.getKey());
            alloc.setProductName(product != null ? product.getName() : null);
            alloc.setOutputWeight(e.getValue());
            if (agg.unitCost != null) {
                alloc.setAllocatedCost(agg.unitCost.multiply(e.getValue()).setScale(2, RoundingMode.HALF_UP));
            }
            list.add(alloc);
        }
        return list;
    }

    /** 追溯来源：验收单（RECEIPT）+ 已结算计件明细（PAYROLL） */
    private List<BatchCostSourceRecordVO> buildSourceRecords(AggResult agg) {
        List<BatchCostSourceRecordVO> list = new ArrayList<>();
        for (RawMaterialReceiptDO r : agg.receipts) {
            BatchCostSourceRecordVO s = new BatchCostSourceRecordVO();
            s.setCostType(FruitBatchCostRecordDO.COST_TYPE_RAW_MATERIAL);
            s.setSourceType(FruitBatchCostRecordDO.SOURCE_TYPE_RECEIPT);
            s.setSourceId(r.getId());
            s.setSourceNo(r.getReceiptNo());
            s.setAmount(r.getTotalAmount());
            list.add(s);
        }
        for (ProductionLaborDetailDO d : agg.laborDetails) {
            BatchCostSourceRecordVO s = new BatchCostSourceRecordVO();
            s.setCostType(FruitBatchCostRecordDO.COST_TYPE_LABOR);
            s.setSourceType(FruitBatchCostRecordDO.SOURCE_TYPE_PAYROLL);
            s.setSourceId(d.getId());
            s.setAmount(d.getQuantity().multiply(d.getUnitPrice()).setScale(2, RoundingMode.HALF_UP));
            list.add(s);
        }
        return list;
    }

    /** 写批次成本归集快照（重算前清空旧快照，逐来源写入） */
    private void writeSnapshot(Long batchId, AggResult agg) {
        batchCostRecordMapper.physicalDeleteByBatchId(batchId);
        LocalDateTime now = LocalDateTime.now();
        for (RawMaterialReceiptDO r : agg.receipts) {
            batchCostRecordMapper.insert(FruitBatchCostRecordDO.builder()
                    .batchId(batchId)
                    .costType(FruitBatchCostRecordDO.COST_TYPE_RAW_MATERIAL)
                    .amount(r.getTotalAmount())
                    .sourceType(FruitBatchCostRecordDO.SOURCE_TYPE_RECEIPT)
                    .sourceId(r.getId())
                    .ruleVersion(FruitBatchCostRecordDO.RULE_VERSION_V1)
                    .calcTime(now)
                    .calcStatus(FruitBatchCostRecordDO.CALC_STATUS_ESTIMATED)
                    .build());
        }
        for (ProductionLaborDetailDO d : agg.laborDetails) {
            batchCostRecordMapper.insert(FruitBatchCostRecordDO.builder()
                    .batchId(batchId)
                    .costType(FruitBatchCostRecordDO.COST_TYPE_LABOR)
                    .amount(d.getQuantity().multiply(d.getUnitPrice()).setScale(2, RoundingMode.HALF_UP))
                    .sourceType(FruitBatchCostRecordDO.SOURCE_TYPE_PAYROLL)
                    .sourceId(d.getId())
                    .ruleVersion(FruitBatchCostRecordDO.RULE_VERSION_V1)
                    .calcTime(now)
                    .calcStatus(FruitBatchCostRecordDO.CALC_STATUS_ESTIMATED)
                    .build());
        }
    }

}
