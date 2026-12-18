package cn.iocoder.yudao.module.fruit.service.batch;

import cn.iocoder.yudao.framework.test.core.ut.BaseDbUnitTest;
import cn.iocoder.yudao.module.fruit.controller.admin.batch.vo.ProductionBatchCloseReqVO;
import cn.iocoder.yudao.module.fruit.controller.admin.batch.vo.ProductionBatchRecommendRespVO;
import cn.iocoder.yudao.module.fruit.controller.admin.batch.vo.ProductionBatchReopenReqVO;
import cn.iocoder.yudao.module.fruit.controller.admin.batch.vo.ProductionBatchSaveReqVO;
import cn.iocoder.yudao.module.fruit.controller.admin.batch.vo.ProductionBatchStatisticsRespVO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.batch.ProductionBatchDO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.type.FruitTypeDO;
import cn.iocoder.yudao.module.fruit.dal.mysql.batch.ProductionBatchMapper;
import cn.iocoder.yudao.module.fruit.dal.mysql.inventory.InventoryTransactionMapper;
import cn.iocoder.yudao.module.fruit.dal.mysql.record.ProductionRecordMapper;
import cn.iocoder.yudao.module.fruit.dal.mysql.type.FruitTypeMapper;
import cn.iocoder.yudao.module.fruit.service.coderule.CodeRuleService;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.function.Consumer;

import static cn.iocoder.yudao.framework.test.core.util.AssertUtils.assertServiceException;
import static cn.iocoder.yudao.framework.test.core.util.RandomUtils.randomLongId;
import static cn.iocoder.yudao.module.fruit.enums.ErrorCodeConstants.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

/**
 * {@link ProductionBatchServiceImpl} 的单元测试类（阶段 3 批次管理增强）
 *
 * @author backend-dev
 */
@Import(ProductionBatchServiceImpl.class)
public class ProductionBatchServiceImplTest extends BaseDbUnitTest {

    @Resource
    private ProductionBatchServiceImpl batchService;

    @MockBean
    private ProductionBatchMapper batchMapper;
    @MockBean
    private FruitTypeMapper fruitTypeMapper;
    @MockBean
    private CodeRuleService codeRuleService;
    @MockBean
    private ProductionRecordMapper productionRecordMapper;
    @MockBean
    private InventoryTransactionMapper inventoryTransactionMapper;

    private FruitTypeDO buildFruitType(Integer intervalDays) {
        FruitTypeDO fruitType = new FruitTypeDO();
        fruitType.setId(randomLongId());
        fruitType.setCode("PINE");
        fruitType.setName("菠萝");
        fruitType.setBatchIntervalDays(intervalDays);
        fruitType.setStatus(0);
        return fruitType;
    }

    private ProductionBatchDO buildBatch(Long fruitTypeId, LocalDate lastProductionDate, String status) {
        ProductionBatchDO batch = new ProductionBatchDO();
        batch.setId(randomLongId());
        batch.setBatchNo("PINE-20261210-001");
        batch.setFruitTypeId(fruitTypeId);
        batch.setStartDate(LocalDate.now().minusDays(10));
        batch.setLastProductionDate(lastProductionDate);
        batch.setStatus(status);
        return batch;
    }

    // ==================== create ====================

    @Test
    public void testCreateBatch_autoGenerateWithFruitNameSuffix() {
        // 场景：批次号留空时按编码规则自动生成，并在生成号后拼接水果品种名
        Long fruitTypeId = randomLongId();
        when(fruitTypeMapper.selectById(eq(fruitTypeId))).thenReturn(buildFruitType(2));
        when(codeRuleService.createCodeUnique(eq("PRODUCTION_BATCH"), eq("PINE"), any(Consumer.class)))
                .thenReturn("PINE20261217001");
        when(batchMapper.selectByBatchNoIncludeDeleted(anyString())).thenReturn(null);
        when(batchMapper.insert(any(ProductionBatchDO.class))).thenReturn(1);

        ProductionBatchSaveReqVO reqVO = new ProductionBatchSaveReqVO();
        reqVO.setFruitTypeId(fruitTypeId);
        reqVO.setBatchNo(" ");

        batchService.createBatch(reqVO);

        ArgumentCaptor<ProductionBatchDO> captor = ArgumentCaptor.forClass(ProductionBatchDO.class);
        verify(batchMapper).insert(captor.capture());
        assertEquals("PINE20261217001-菠萝", captor.getValue().getBatchNo());
        assertEquals(fruitTypeId, captor.getValue().getFruitTypeId());
    }

    // ==================== recommend ====================

    @Test
    public void testRecommendBatch_canReuse() {
        // 场景：有可复用批次（dayGap=0 ∈ [0,2]），返回推荐批次
        Long fruitTypeId = randomLongId();
        when(fruitTypeMapper.selectById(eq(fruitTypeId))).thenReturn(buildFruitType(2));

        ProductionBatchDO reusable = buildBatch(fruitTypeId, LocalDate.now(), "OPEN");
        ProductionBatchDO old = buildBatch(fruitTypeId, LocalDate.now().minusDays(5), "OPEN");
        when(batchMapper.selectList(any())).thenReturn(Arrays.asList(reusable, old));

        ProductionBatchRecommendRespVO result = batchService.recommendBatch(fruitTypeId, null);

        assertEquals(2, result.getBatchIntervalDays());
        assertNotNull(result.getRecommendedBatch());
        assertEquals(reusable.getId(), result.getRecommendedBatch().getId());
        // alternativeBatches 不含推荐批次
        assertEquals(1, result.getAlternativeBatches().size());
        assertEquals(old.getId(), result.getAlternativeBatches().get(0).getId());
    }

    @Test
    public void testRecommendBatch_noReusable() {
        // 场景：无可复用批次（dayGap=5 > 2），recommendedBatch 为 null
        Long fruitTypeId = randomLongId();
        when(fruitTypeMapper.selectById(eq(fruitTypeId))).thenReturn(buildFruitType(2));

        ProductionBatchDO old = buildBatch(fruitTypeId, LocalDate.now().minusDays(5), "OPEN");
        when(batchMapper.selectList(any())).thenReturn(Collections.singletonList(old));

        ProductionBatchRecommendRespVO result = batchService.recommendBatch(fruitTypeId, null);

        assertNull(result.getRecommendedBatch());
        assertEquals(1, result.getAlternativeBatches().size());
    }

    @Test
    public void testRecommendBatch_noOpenBatches() {
        // 场景：无 OPEN 批次
        Long fruitTypeId = randomLongId();
        when(fruitTypeMapper.selectById(eq(fruitTypeId))).thenReturn(buildFruitType(2));
        when(batchMapper.selectList(any())).thenReturn(new ArrayList<>());

        ProductionBatchRecommendRespVO result = batchService.recommendBatch(fruitTypeId, null);

        assertNull(result.getRecommendedBatch());
        assertTrue(result.getAlternativeBatches().isEmpty());
    }

    @Test
    public void testRecommendBatch_futureDateSkipped() {
        // 场景：lastProductionDate 是未来日期（dayGap<0），跳过不推荐，进 alternativeBatches（LOW-4）
        Long fruitTypeId = randomLongId();
        when(fruitTypeMapper.selectById(eq(fruitTypeId))).thenReturn(buildFruitType(2));

        ProductionBatchDO future = buildBatch(fruitTypeId, LocalDate.now().plusDays(3), "OPEN");
        when(batchMapper.selectList(any())).thenReturn(Collections.singletonList(future));

        ProductionBatchRecommendRespVO result = batchService.recommendBatch(fruitTypeId, null);

        assertNull(result.getRecommendedBatch());
        assertEquals(1, result.getAlternativeBatches().size());
        assertEquals(future.getId(), result.getAlternativeBatches().get(0).getId());
    }

    @Test
    public void testRecommendBatch_lastProductionDateNullFallbackStartDate() {
        // 场景：lastProductionDate=null 回退用 startDate 计算 dayGap（LOW-4）
        Long fruitTypeId = randomLongId();
        when(fruitTypeMapper.selectById(eq(fruitTypeId))).thenReturn(buildFruitType(2));

        // startDate=今天，lastProductionDate=null，dayGap=0 ∈ [0,2] → 可复用
        ProductionBatchDO batch = buildBatch(fruitTypeId, null, "OPEN");
        batch.setStartDate(LocalDate.now());
        when(batchMapper.selectList(any())).thenReturn(Collections.singletonList(batch));

        ProductionBatchRecommendRespVO result = batchService.recommendBatch(fruitTypeId, null);

        assertNotNull(result.getRecommendedBatch());
        assertEquals(batch.getId(), result.getRecommendedBatch().getId());
    }

    @Test
    public void testRecommendBatch_intervalDaysNullDefault2() {
        // 场景：batchIntervalDays=null，默认 2 天（LOW-1）
        Long fruitTypeId = randomLongId();
        when(fruitTypeMapper.selectById(eq(fruitTypeId))).thenReturn(buildFruitType(null));

        ProductionBatchDO reusable = buildBatch(fruitTypeId, LocalDate.now(), "OPEN");
        when(batchMapper.selectList(any())).thenReturn(Collections.singletonList(reusable));

        ProductionBatchRecommendRespVO result = batchService.recommendBatch(fruitTypeId, null);

        assertEquals(2, result.getBatchIntervalDays());
        assertNotNull(result.getRecommendedBatch());
    }

    // ==================== close ====================

    @Test
    public void testCloseBatch_success() {
        // 场景：OPEN 批次、无 DRAFT 生产单，关闭成功
        ProductionBatchDO batch = buildBatch(randomLongId(), LocalDate.now(), "OPEN");
        when(batchMapper.selectById(eq(batch.getId()))).thenReturn(batch);
        when(productionRecordMapper.selectCountByBatchIdAndStatus(eq(batch.getId()), eq("DRAFT"))).thenReturn(0L);

        ProductionBatchCloseReqVO reqVO = new ProductionBatchCloseReqVO();
        reqVO.setId(batch.getId());
        reqVO.setCloseReason("本批原料已用完");
        when(batchMapper.updateByIdAndStatus(eq(batch.getId()), eq("OPEN"), any(ProductionBatchDO.class))).thenReturn(1);
        batchService.closeBatch(reqVO);

        verify(batchMapper).updateByIdAndStatus(eq(batch.getId()), eq("OPEN"),
                argThat((ProductionBatchDO obj) ->
                        "CLOSED".equals(obj.getStatus()) && "本批原料已用完".equals(obj.getCloseReason())));
    }

    @Test
    public void testCloseBatch_alreadyClosed() {
        // 场景：批次已 CLOSED，拒绝重复关闭
        ProductionBatchDO batch = buildBatch(randomLongId(), LocalDate.now(), "CLOSED");
        when(batchMapper.selectById(eq(batch.getId()))).thenReturn(batch);

        ProductionBatchCloseReqVO reqVO = new ProductionBatchCloseReqVO();
        reqVO.setId(batch.getId());

        assertServiceException(() -> batchService.closeBatch(reqVO), BATCH_ALREADY_CLOSED);
    }

    @Test
    public void testCloseBatch_hasDraftProduction() {
        // 场景：批次有 DRAFT 生产单，拒绝关闭
        ProductionBatchDO batch = buildBatch(randomLongId(), LocalDate.now(), "OPEN");
        when(batchMapper.selectById(eq(batch.getId()))).thenReturn(batch);
        when(productionRecordMapper.selectCountByBatchIdAndStatus(eq(batch.getId()), eq("DRAFT"))).thenReturn(1L);

        ProductionBatchCloseReqVO reqVO = new ProductionBatchCloseReqVO();
        reqVO.setId(batch.getId());

        assertServiceException(() -> batchService.closeBatch(reqVO), BATCH_HAS_DRAFT_PRODUCTION);
    }

    @Test
    public void testCloseBatch_statusChangedConcurrently() {
        // 场景：校验通过但条件更新影响行数=0，状态已被并发变更（MEDIUM-1）
        ProductionBatchDO batch = buildBatch(randomLongId(), LocalDate.now(), "OPEN");
        when(batchMapper.selectById(eq(batch.getId()))).thenReturn(batch);
        when(productionRecordMapper.selectCountByBatchIdAndStatus(eq(batch.getId()), eq("DRAFT"))).thenReturn(0L);
        when(batchMapper.updateByIdAndStatus(eq(batch.getId()), eq("OPEN"), any(ProductionBatchDO.class))).thenReturn(0);

        ProductionBatchCloseReqVO reqVO = new ProductionBatchCloseReqVO();
        reqVO.setId(batch.getId());

        assertServiceException(() -> batchService.closeBatch(reqVO), BATCH_STATUS_CHANGED);
    }

    // ==================== reopen ====================

    @Test
    public void testReopenBatch_success() {
        // 场景：CLOSED 批次，重开成功
        ProductionBatchDO batch = buildBatch(randomLongId(), LocalDate.now(), "CLOSED");
        when(batchMapper.selectById(eq(batch.getId()))).thenReturn(batch);
        when(batchMapper.updateByIdAndStatus(eq(batch.getId()), eq("CLOSED"), any(ProductionBatchDO.class))).thenReturn(1);

        ProductionBatchReopenReqVO reqVO = new ProductionBatchReopenReqVO();
        reqVO.setId(batch.getId());
        reqVO.setReopenReason("原料未用完");
        batchService.reopenBatch(reqVO);

        verify(batchMapper).updateByIdAndStatus(eq(batch.getId()), eq("CLOSED"),
                argThat((ProductionBatchDO obj) ->
                        "OPEN".equals(obj.getStatus()) && "原料未用完".equals(obj.getReopenReason())));
    }

    @Test
    public void testReopenBatch_alreadyOpen() {
        // 场景：批次已 OPEN，拒绝重开
        ProductionBatchDO batch = buildBatch(randomLongId(), LocalDate.now(), "OPEN");
        when(batchMapper.selectById(eq(batch.getId()))).thenReturn(batch);

        ProductionBatchReopenReqVO reqVO = new ProductionBatchReopenReqVO();
        reqVO.setId(batch.getId());

        assertServiceException(() -> batchService.reopenBatch(reqVO), BATCH_ALREADY_OPEN);
    }

    @Test
    public void testReopenBatch_statusChangedConcurrently() {
        // 场景：校验通过但条件更新影响行数=0，状态已被并发变更（MEDIUM-1）
        ProductionBatchDO batch = buildBatch(randomLongId(), LocalDate.now(), "CLOSED");
        when(batchMapper.selectById(eq(batch.getId()))).thenReturn(batch);
        when(batchMapper.updateByIdAndStatus(eq(batch.getId()), eq("CLOSED"), any(ProductionBatchDO.class))).thenReturn(0);

        ProductionBatchReopenReqVO reqVO = new ProductionBatchReopenReqVO();
        reqVO.setId(batch.getId());

        assertServiceException(() -> batchService.reopenBatch(reqVO), BATCH_STATUS_CHANGED);
    }

    // ==================== statistics ====================

    @Test
    public void testGetBatchStatistics() {
        // 场景：累计1=100、累计2=30，初加工去皮损耗=70
        ProductionBatchDO batch = buildBatch(randomLongId(), LocalDate.now(), "OPEN");
        when(batchMapper.selectById(eq(batch.getId()))).thenReturn(batch);
        // 累计1：验收入库流水 SUM = 100.000
        when(inventoryTransactionMapper.sumQuantityByBatch(eq(batch.getId()), eq("IN"), eq("RECEIPT")))
                .thenReturn(new BigDecimal("100.000"));
        // 累计2：生产投入流水 SUM = -30.000（出库负数，取绝对值=30）
        when(inventoryTransactionMapper.sumQuantityByBatch(eq(batch.getId()), eq("OUT"), eq("PRODUCTION_INPUT")))
                .thenReturn(new BigDecimal("-30.000"));

        ProductionBatchStatisticsRespVO result = batchService.getBatchStatistics(batch.getId());

        assertEquals(batch.getId(), result.getBatchId());
        assertEquals(new BigDecimal("100.000"), result.getTotalInputWeight());
        assertEquals(new BigDecimal("30.000"), result.getTotalPeeledInputWeight());
        assertEquals(BigDecimal.ZERO, result.getTotalOutputWeight());
        assertEquals(new BigDecimal("70.000"), result.getPeelingLoss());
        assertEquals(BigDecimal.ZERO, result.getProcessingLoss());
    }

    @Test
    public void testGetBatchStatistics_noTransactions() {
        // 场景：无流水，累计量全 0，损耗 0
        ProductionBatchDO batch = buildBatch(randomLongId(), LocalDate.now(), "OPEN");
        when(batchMapper.selectById(eq(batch.getId()))).thenReturn(batch);
        when(inventoryTransactionMapper.sumQuantityByBatch(any(), any(), any())).thenReturn(BigDecimal.ZERO);

        ProductionBatchStatisticsRespVO result = batchService.getBatchStatistics(batch.getId());

        assertEquals(BigDecimal.ZERO, result.getTotalInputWeight());
        assertEquals(BigDecimal.ZERO, result.getTotalPeeledInputWeight());
        assertEquals(BigDecimal.ZERO, result.getPeelingLoss());
    }

    @Test
    public void testGetBatchStatistics_cumulative1LessThan2LossZero() {
        // 场景：累计1=10 < 累计2=30，损耗负数取 0（LOW-4）
        ProductionBatchDO batch = buildBatch(randomLongId(), LocalDate.now(), "OPEN");
        when(batchMapper.selectById(eq(batch.getId()))).thenReturn(batch);
        // 累计1：验收入库流水 SUM = 10.000
        when(inventoryTransactionMapper.sumQuantityByBatch(eq(batch.getId()), eq("IN"), eq("RECEIPT")))
                .thenReturn(new BigDecimal("10.000"));
        // 累计2：生产投入流水 SUM = -30.000（取绝对值=30）
        when(inventoryTransactionMapper.sumQuantityByBatch(eq(batch.getId()), eq("OUT"), eq("PRODUCTION_INPUT")))
                .thenReturn(new BigDecimal("-30.000"));

        ProductionBatchStatisticsRespVO result = batchService.getBatchStatistics(batch.getId());

        assertEquals(new BigDecimal("10.000"), result.getTotalInputWeight());
        assertEquals(new BigDecimal("30.000"), result.getTotalPeeledInputWeight());
        assertEquals(BigDecimal.ZERO, result.getPeelingLoss());
    }

    // ==================== autoCloseExpiredBatches ====================

    @Test
    public void testAutoCloseExpiredBatches_closesExpired() {
        // 场景：lastProductionDate=8 天前（>7）的 OPEN 批次被关闭
        ProductionBatchDO expired = buildBatch(randomLongId(), LocalDate.now().minusDays(8), "OPEN");
        when(batchMapper.selectList(any())).thenReturn(Collections.singletonList(expired));
        when(batchMapper.selectById(eq(expired.getId()))).thenReturn(expired);
        when(productionRecordMapper.selectCountByBatchIdAndStatus(eq(expired.getId()), eq("DRAFT"))).thenReturn(0L);
        when(batchMapper.updateByIdAndStatus(eq(expired.getId()), eq("OPEN"), any(ProductionBatchDO.class))).thenReturn(1);

        int closed = batchService.autoCloseExpiredBatches();

        assertEquals(1, closed);
        verify(batchMapper).updateByIdAndStatus(eq(expired.getId()), eq("OPEN"),
                argThat((ProductionBatchDO obj) -> "CLOSED".equals(obj.getStatus())));
    }

    @Test
    public void testAutoCloseExpiredBatches_skipsRecent() {
        // 场景：lastProductionDate=3 天前（<=7），不关闭
        ProductionBatchDO recent = buildBatch(randomLongId(), LocalDate.now().minusDays(3), "OPEN");
        when(batchMapper.selectList(any())).thenReturn(Collections.singletonList(recent));

        int closed = batchService.autoCloseExpiredBatches();

        assertEquals(0, closed);
        verify(batchMapper, never()).updateByIdAndStatus(any(), any(), any());
    }

    @Test
    public void testAutoCloseExpiredBatches_skipsNullLastProductionDate() {
        // 场景：lastProductionDate=null，跳过不关闭（无法判定过期）
        ProductionBatchDO noDate = buildBatch(randomLongId(), null, "OPEN");
        when(batchMapper.selectList(any())).thenReturn(Collections.singletonList(noDate));

        int closed = batchService.autoCloseExpiredBatches();

        assertEquals(0, closed);
        verify(batchMapper, never()).updateByIdAndStatus(any(), any(), any());
    }

    @Test
    public void testAutoCloseExpiredBatches_skipsConcurrentChange() {
        // 场景：过期批次但条件更新影响行数=0（并发已变更），跳过不中断，返回实际关闭数
        ProductionBatchDO concurrent = buildBatch(randomLongId(), LocalDate.now().minusDays(8), "OPEN");
        when(batchMapper.selectList(any())).thenReturn(Collections.singletonList(concurrent));
        when(batchMapper.selectById(eq(concurrent.getId()))).thenReturn(concurrent);
        when(productionRecordMapper.selectCountByBatchIdAndStatus(eq(concurrent.getId()), eq("DRAFT"))).thenReturn(0L);
        when(batchMapper.updateByIdAndStatus(eq(concurrent.getId()), eq("OPEN"), any(ProductionBatchDO.class))).thenReturn(0);

        int closed = batchService.autoCloseExpiredBatches();

        assertEquals(0, closed);
    }

}
