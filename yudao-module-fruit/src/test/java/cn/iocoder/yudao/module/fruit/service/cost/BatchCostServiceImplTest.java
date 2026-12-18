package cn.iocoder.yudao.module.fruit.service.cost;

import cn.iocoder.yudao.framework.test.core.ut.BaseDbUnitTest;
import cn.iocoder.yudao.module.fruit.controller.admin.cost.vo.BatchCostDetailRespVO;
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
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Collections;

import static cn.iocoder.yudao.framework.test.core.util.AssertUtils.assertServiceException;
import static cn.iocoder.yudao.module.fruit.enums.ErrorCodeConstants.BATCH_COST_BATCH_NOT_EXISTS;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

/**
 * {@link BatchCostServiceImpl} 单元测试类（BE-7.2）
 *
 * <p>覆盖：原料全额归集（D34）、计件已结算归集、单位成本分摊（INV-16）、待核算处理（INV-4）、
 * 重算写快照 + 级联重算销售成本（D37）。
 *
 * @author backend-dev
 */
@Import(BatchCostServiceImpl.class)
public class BatchCostServiceImplTest extends BaseDbUnitTest {

    @Resource
    private BatchCostServiceImpl batchCostService;

    @MockBean
    private FruitBatchCostRecordMapper batchCostRecordMapper;
    @MockBean
    private FruitSalesCostDetailMapper salesCostDetailMapper;
    @MockBean
    private RawMaterialReceiptMapper receiptMapper;
    @MockBean
    private ProductionLaborDetailMapper laborDetailMapper;
    @MockBean
    private ProductInboundMapper inboundMapper;
    @MockBean
    private ProductInboundItemMapper inboundItemMapper;
    @MockBean
    private ProductionBatchMapper batchMapper;
    @MockBean
    private ProductService productService;

    private final Long batchId = 2048L;

    @Test
    void testGetBatchCostDetail_estimated() {
        // 批次存在
        when(batchMapper.selectById(batchId)).thenReturn(new ProductionBatchDO().setId(batchId).setBatchNo("PC20261201001"));
        // 原料全额归集 1000，计件已结算 500
        when(receiptMapper.sumConfirmedAmountByBatchId(batchId)).thenReturn(new BigDecimal("1000.00"));
        when(laborDetailMapper.sumSettledAmountByBatchId(batchId)).thenReturn(new BigDecimal("500.00"));
        // 产出重量 100
        when(inboundMapper.sumOutputWeightByBatchId(batchId)).thenReturn(new BigDecimal("100.000"));
        when(receiptMapper.selectConfirmedListByBatchId(batchId)).thenReturn(Collections.emptyList());
        when(laborDetailMapper.selectSettledListByBatchId(batchId)).thenReturn(Collections.emptyList());
        when(inboundItemMapper.selectConfirmedItemsByBatchId(batchId)).thenReturn(Collections.emptyList());

        BatchCostDetailRespVO vo = batchCostService.getBatchCostDetail(batchId);

        assertEquals(new BigDecimal("1000.00"), vo.getRawMaterialCost());
        assertEquals(new BigDecimal("500.00"), vo.getLaborCost());
        assertEquals(new BigDecimal("1500.00"), vo.getProductionCost());
        assertEquals(new BigDecimal("100.000"), vo.getTotalOutputWeight());
        // 单位成本 = 1500 / 100 = 15.0000
        assertEquals(new BigDecimal("15.0000"), vo.getUnitCost());
        assertEquals("ESTIMATED", vo.getCalcStatus());
        assertTrue(vo.getPendingReasons().isEmpty());
    }

    @Test
    void testGetBatchCostDetail_pending_noRawMaterial() {
        // 原料缺失 → PENDING，不得伪造 0（INV-4）
        when(batchMapper.selectById(batchId)).thenReturn(new ProductionBatchDO().setId(batchId));
        when(receiptMapper.sumConfirmedAmountByBatchId(batchId)).thenReturn(BigDecimal.ZERO);
        when(laborDetailMapper.sumSettledAmountByBatchId(batchId)).thenReturn(new BigDecimal("500.00"));
        when(inboundMapper.sumOutputWeightByBatchId(batchId)).thenReturn(new BigDecimal("100.000"));
        when(receiptMapper.selectConfirmedListByBatchId(batchId)).thenReturn(Collections.emptyList());
        when(laborDetailMapper.selectSettledListByBatchId(batchId)).thenReturn(Collections.emptyList());
        when(inboundItemMapper.selectConfirmedItemsByBatchId(batchId)).thenReturn(Collections.emptyList());

        BatchCostDetailRespVO vo = batchCostService.getBatchCostDetail(batchId);

        assertEquals("PENDING", vo.getCalcStatus());
        assertNull(vo.getUnitCost());
        assertEquals(1, vo.getPendingReasons().size());
        assertTrue(vo.getPendingReasons().get(0).contains("原料"));
    }

    @Test
    void testGetBatchCostDetail_pending_noOutputWeight() {
        // 产出未入库 → PENDING
        when(batchMapper.selectById(batchId)).thenReturn(new ProductionBatchDO().setId(batchId));
        when(receiptMapper.sumConfirmedAmountByBatchId(batchId)).thenReturn(new BigDecimal("1000.00"));
        when(laborDetailMapper.sumSettledAmountByBatchId(batchId)).thenReturn(new BigDecimal("500.00"));
        when(inboundMapper.sumOutputWeightByBatchId(batchId)).thenReturn(BigDecimal.ZERO);
        when(receiptMapper.selectConfirmedListByBatchId(batchId)).thenReturn(Collections.emptyList());
        when(laborDetailMapper.selectSettledListByBatchId(batchId)).thenReturn(Collections.emptyList());
        when(inboundItemMapper.selectConfirmedItemsByBatchId(batchId)).thenReturn(Collections.emptyList());

        BatchCostDetailRespVO vo = batchCostService.getBatchCostDetail(batchId);

        assertEquals("PENDING", vo.getCalcStatus());
        assertNull(vo.getUnitCost());
        assertTrue(vo.getPendingReasons().stream().anyMatch(r -> r.contains("产出")));
    }

    @Test
    void testGetBatchCostDetail_batchNotExists() {
        when(batchMapper.selectById(batchId)).thenReturn(null);
        assertServiceException(() -> batchCostService.getBatchCostDetail(batchId), BATCH_COST_BATCH_NOT_EXISTS);
    }

    @Test
    void testCalculateBatchCost_estimated_writeSnapshotAndCascade() {
        // ESTIMATED 场景：写快照 + 级联重算 PENDING 销售成本
        when(batchMapper.selectById(batchId)).thenReturn(new ProductionBatchDO().setId(batchId).setBatchNo("PC001"));
        when(receiptMapper.sumConfirmedAmountByBatchId(batchId)).thenReturn(new BigDecimal("1000.00"));
        when(laborDetailMapper.sumSettledAmountByBatchId(batchId)).thenReturn(new BigDecimal("500.00"));
        when(inboundMapper.sumOutputWeightByBatchId(batchId)).thenReturn(new BigDecimal("100.000"));
        when(receiptMapper.selectConfirmedListByBatchId(batchId)).thenReturn(Collections.emptyList());
        when(laborDetailMapper.selectSettledListByBatchId(batchId)).thenReturn(Collections.emptyList());
        when(inboundItemMapper.selectConfirmedItemsByBatchId(batchId)).thenReturn(Collections.emptyList());

        BatchCostDetailRespVO vo = batchCostService.calculateBatchCost(batchId);

        assertEquals("ESTIMATED", vo.getCalcStatus());
        assertEquals(new BigDecimal("15.0000"), vo.getUnitCost());
        // 写快照前清空旧快照
        verify(batchCostRecordMapper).physicalDeleteByBatchId(batchId);
        // 级联重算 PENDING 销售成本（D37）
        verify(salesCostDetailMapper).cascadeUpdateByBatchId(eq(batchId), eq(new BigDecimal("15.0000")),
                eq(FruitBatchCostRecordDO.CALC_STATUS_ESTIMATED), any(LocalDateTime.class));
    }

    @Test
    void testCalculateBatchCost_pending_noCascade() {
        // PENDING 场景：不写快照、不级联重算
        when(batchMapper.selectById(batchId)).thenReturn(new ProductionBatchDO().setId(batchId));
        when(receiptMapper.sumConfirmedAmountByBatchId(batchId)).thenReturn(BigDecimal.ZERO);
        when(laborDetailMapper.sumSettledAmountByBatchId(batchId)).thenReturn(BigDecimal.ZERO);
        when(inboundMapper.sumOutputWeightByBatchId(batchId)).thenReturn(BigDecimal.ZERO);
        when(receiptMapper.selectConfirmedListByBatchId(batchId)).thenReturn(Collections.emptyList());
        when(laborDetailMapper.selectSettledListByBatchId(batchId)).thenReturn(Collections.emptyList());
        when(inboundItemMapper.selectConfirmedItemsByBatchId(batchId)).thenReturn(Collections.emptyList());

        BatchCostDetailRespVO vo = batchCostService.calculateBatchCost(batchId);

        assertEquals("PENDING", vo.getCalcStatus());
        // PENDING 不写快照、不级联
        verify(batchCostRecordMapper, never()).physicalDeleteByBatchId(any());
        verify(salesCostDetailMapper, never()).cascadeUpdateByBatchId(any(), any(), any(), any());
    }

    @Test
    void testGetBatchUnitCost_pending_returnsNull() {
        // PENDING 时单位成本为 null（INV-4）
        when(batchMapper.selectById(batchId)).thenReturn(new ProductionBatchDO().setId(batchId));
        when(receiptMapper.sumConfirmedAmountByBatchId(batchId)).thenReturn(BigDecimal.ZERO);
        when(laborDetailMapper.sumSettledAmountByBatchId(batchId)).thenReturn(BigDecimal.ZERO);
        when(inboundMapper.sumOutputWeightByBatchId(batchId)).thenReturn(BigDecimal.ZERO);
        when(receiptMapper.selectConfirmedListByBatchId(batchId)).thenReturn(Collections.emptyList());
        when(laborDetailMapper.selectSettledListByBatchId(batchId)).thenReturn(Collections.emptyList());
        when(inboundItemMapper.selectConfirmedItemsByBatchId(batchId)).thenReturn(Collections.emptyList());

        assertNull(batchCostService.getBatchUnitCost(batchId));
    }

    @Test
    void testGetBatchUnitCost_estimated_returnsValue() {
        when(batchMapper.selectById(batchId)).thenReturn(new ProductionBatchDO().setId(batchId));
        when(receiptMapper.sumConfirmedAmountByBatchId(batchId)).thenReturn(new BigDecimal("1000.00"));
        when(laborDetailMapper.sumSettledAmountByBatchId(batchId)).thenReturn(new BigDecimal("500.00"));
        when(inboundMapper.sumOutputWeightByBatchId(batchId)).thenReturn(new BigDecimal("100.000"));
        when(receiptMapper.selectConfirmedListByBatchId(batchId)).thenReturn(Collections.emptyList());
        when(laborDetailMapper.selectSettledListByBatchId(batchId)).thenReturn(Collections.emptyList());
        when(inboundItemMapper.selectConfirmedItemsByBatchId(batchId)).thenReturn(Collections.emptyList());

        assertEquals(new BigDecimal("15.0000"), batchCostService.getBatchUnitCost(batchId));
    }

}
