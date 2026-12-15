package cn.iocoder.yudao.module.fruit.service.inventory;

import cn.iocoder.yudao.framework.test.core.ut.BaseDbUnitTest;
import cn.iocoder.yudao.module.fruit.controller.admin.inventory.vo.InventoryChangeReqVO;
import cn.iocoder.yudao.module.fruit.controller.admin.inventory.vo.outbound.ProductOutboundCandidateBatchReqVO;
import cn.iocoder.yudao.module.fruit.controller.admin.inventory.vo.outbound.ProductOutboundCandidateBatchRespVO;
import cn.iocoder.yudao.module.fruit.controller.admin.inventory.vo.outbound.ProductOutboundItemSaveReqVO;
import cn.iocoder.yudao.module.fruit.controller.admin.inventory.vo.outbound.ProductOutboundSaveReqVO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.batch.ProductionBatchDO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.inventory.InventoryBalanceDO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.inventory.outbound.BatchInboundTimeDO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.inventory.outbound.ProductOutboundDO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.inventory.outbound.ProductOutboundItemDO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.location.WarehouseLocationDO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.warehouse.WarehouseDO;
import cn.iocoder.yudao.module.fruit.dal.mysql.batch.ProductionBatchMapper;
import cn.iocoder.yudao.module.fruit.dal.mysql.inventory.InventoryBalanceMapper;
import cn.iocoder.yudao.module.fruit.dal.mysql.inventory.inbound.ProductInboundMapper;
import cn.iocoder.yudao.module.fruit.dal.mysql.inventory.outbound.ProductOutboundItemMapper;
import cn.iocoder.yudao.module.fruit.dal.mysql.inventory.outbound.ProductOutboundMapper;
import cn.iocoder.yudao.module.fruit.dal.mysql.location.WarehouseLocationMapper;
import cn.iocoder.yudao.module.fruit.dal.mysql.warehouse.WarehouseMapper;
import cn.iocoder.yudao.module.fruit.service.coderule.CodeRuleService;
import cn.iocoder.yudao.module.fruit.service.product.ProductService;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.framework.test.core.util.AssertUtils.assertServiceException;
import static cn.iocoder.yudao.framework.test.core.util.RandomUtils.randomLongId;
import static cn.iocoder.yudao.module.fruit.enums.ErrorCodeConstants.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

/**
 * {@link ProductOutboundServiceImpl} 的单元测试类
 *
 * @author backend-dev
 */
@Import(ProductOutboundServiceImpl.class)
public class ProductOutboundServiceImplTest extends BaseDbUnitTest {

    @Resource
    private ProductOutboundServiceImpl outboundService;

    @MockBean
    private ProductOutboundMapper outboundMapper;
    @MockBean
    private ProductOutboundItemMapper itemMapper;
    @MockBean
    private CodeRuleService codeRuleService;
    @MockBean
    private WarehouseMapper warehouseMapper;
    @MockBean
    private WarehouseLocationMapper warehouseLocationMapper;
    @MockBean
    private ProductService productService;
    @MockBean
    private InventoryService inventoryService;
    @MockBean
    private InventoryBalanceMapper inventoryBalanceMapper;
    @MockBean
    private ProductInboundMapper productInboundMapper;
    @MockBean
    private ProductionBatchMapper productionBatchMapper;

    private ProductOutboundSaveReqVO buildValidReqVO(Long warehouseId, Long locationId) {
        ProductOutboundSaveReqVO reqVO = new ProductOutboundSaveReqVO();
        reqVO.setOutboundNo("TEST-OUTBOUND-001");
        reqVO.setWarehouseId(warehouseId);
        reqVO.setLocationId(locationId);
        reqVO.setOutboundTime(LocalDateTime.now());

        ProductOutboundItemSaveReqVO item = new ProductOutboundItemSaveReqVO();
        item.setProductId(randomLongId());
        item.setQuantity(new BigDecimal("100.000"));
        reqVO.setItems(Collections.singletonList(item));
        return reqVO;
    }

    private void mockBasicExists() {
        // mock 编码规则（出库单号已指定，不触发自动生成，但保留兜底）
        when(codeRuleService.createCodeUnique(any(), any())).thenReturn("TEST-OUTBOUND-001");
        // mock 产品分类校验放行（FINISHED）
        doNothing().when(productService).validateProductCategories(any(), any());
    }

    private void mockProductWarehouse(Long warehouseId) {
        WarehouseDO productWarehouse = new WarehouseDO();
        productWarehouse.setId(warehouseId);
        productWarehouse.setType("PRODUCT");
        when(warehouseMapper.selectById(eq(warehouseId))).thenReturn(productWarehouse);
        doAnswer(invocation -> {
            ProductOutboundDO outbound = invocation.getArgument(0);
            outbound.setId(500L);
            return 1;
        }).when(outboundMapper).insert(any(ProductOutboundDO.class));
    }

    /** mock 完整 FIFO 候选链：单个候选批次 */
    private void mockSingleCandidate(Long batchId, BigDecimal quantity, LocalDateTime inboundTime) {
        InventoryBalanceDO balance = new InventoryBalanceDO();
        balance.setBatchId(batchId);
        balance.setQuantity(quantity);
        when(inventoryBalanceMapper.selectPositiveBalanceByProduct(any(), any(), any()))
                .thenReturn(Collections.singletonList(balance));
        BatchInboundTimeDO t = new BatchInboundTimeDO();
        t.setBatchId(batchId);
        t.setInboundTime(inboundTime);
        when(productInboundMapper.selectEarliestInboundTimeByBatchIds(any()))
                .thenReturn(Collections.singletonList(t));
        ProductionBatchDO batch = new ProductionBatchDO();
        batch.setId(batchId);
        batch.setBatchNo("B-" + batchId);
        when(productionBatchMapper.selectById(eq(batchId))).thenReturn(batch);
    }

    // ==================== create 校验 ====================

    @Test
    public void testCreateOutbound_warehouseNotProduct() {
        // 场景：仓库类型为 RAW（非产品库），预期抛 OUTBOUND_WAREHOUSE_NOT_PRODUCT (110)（INV-22）
        mockBasicExists();
        WarehouseDO rawWarehouse = new WarehouseDO();
        rawWarehouse.setId(100L);
        rawWarehouse.setType("RAW");
        when(warehouseMapper.selectById(eq(100L))).thenReturn(rawWarehouse);

        ProductOutboundSaveReqVO reqVO = buildValidReqVO(100L, 0L);

        assertServiceException(() -> outboundService.createOutbound(reqVO), OUTBOUND_WAREHOUSE_NOT_PRODUCT);
    }

    @Test
    public void testCreateOutbound_locationNotExists() {
        // 场景：库位不存在，预期抛 LOCATION_NOT_EXISTS (044)
        mockBasicExists();
        mockProductWarehouse(100L);
        when(warehouseLocationMapper.selectById(eq(200L))).thenReturn(null);

        ProductOutboundSaveReqVO reqVO = buildValidReqVO(100L, 200L);

        assertServiceException(() -> outboundService.createOutbound(reqVO), LOCATION_NOT_EXISTS);
    }

    @Test
    public void testCreateOutbound_locationWarehouseMismatch() {
        // 场景：库位不属于所选仓库，预期抛 LOCATION_WAREHOUSE_MISMATCH (045)
        mockBasicExists();
        mockProductWarehouse(100L);
        WarehouseLocationDO location = new WarehouseLocationDO();
        location.setId(300L);
        location.setWarehouseId(200L);
        when(warehouseLocationMapper.selectById(eq(300L))).thenReturn(location);

        ProductOutboundSaveReqVO reqVO = buildValidReqVO(100L, 300L);

        assertServiceException(() -> outboundService.createOutbound(reqVO), LOCATION_WAREHOUSE_MISMATCH);
    }

    @Test
    public void testCreateOutbound_quantityInvalid() {
        // 场景：出库数量 <= 0，预期抛 OUTBOUND_QUANTITY_INVALID (093)
        mockBasicExists();
        mockProductWarehouse(100L);

        ProductOutboundSaveReqVO reqVO = buildValidReqVO(100L, 0L);
        reqVO.getItems().get(0).setQuantity(new BigDecimal("0"));

        assertServiceException(() -> outboundService.createOutbound(reqVO), OUTBOUND_QUANTITY_INVALID);
    }

    @Test
    public void testCreateOutbound_itemDuplicate() {
        // 场景：同单同产品+批次重复（batchId 非空），预期抛 OUTBOUND_ITEM_DUPLICATE (111)
        mockBasicExists();
        mockProductWarehouse(100L);

        ProductOutboundSaveReqVO reqVO = buildValidReqVO(100L, 0L);
        ProductOutboundItemSaveReqVO dup = new ProductOutboundItemSaveReqVO();
        dup.setProductId(reqVO.getItems().get(0).getProductId()); // 同产品
        dup.setBatchId(888L);
        dup.setQuantity(new BigDecimal("50.000"));
        reqVO.getItems().get(0).setBatchId(888L);
        reqVO.setItems(Arrays.asList(reqVO.getItems().get(0), dup));

        assertServiceException(() -> outboundService.createOutbound(reqVO), OUTBOUND_ITEM_DUPLICATE);
    }

    @Test
    public void testCreateOutbound_productCategoryNotFinished() {
        // 场景：产品分类非 FINISHED，预期抛 PRODUCT_CATEGORY_NOT_ALLOWED (051)（INV-24）
        mockBasicExists();
        mockProductWarehouse(100L);
        doThrow(exception(PRODUCT_CATEGORY_NOT_ALLOWED))
                .when(productService).validateProductCategories(any(), any());

        ProductOutboundSaveReqVO reqVO = buildValidReqVO(100L, 0L);

        assertServiceException(() -> outboundService.createOutbound(reqVO), PRODUCT_CATEGORY_NOT_ALLOWED);
    }

    @Test
    public void testCreateOutbound_outboundNoDuplicate() {
        // 场景：出库单号已存在（含已删除），预期抛 OUTBOUND_NO_DUPLICATE (089)
        mockBasicExists();
        mockProductWarehouse(100L);
        ProductOutboundDO exist = new ProductOutboundDO();
        exist.setId(999L);
        exist.setOutboundNo("TEST-OUTBOUND-001");
        when(outboundMapper.selectByOutboundNoIncludeDeleted("TEST-OUTBOUND-001")).thenReturn(exist);

        ProductOutboundSaveReqVO reqVO = buildValidReqVO(100L, 0L);

        assertServiceException(() -> outboundService.createOutbound(reqVO), OUTBOUND_NO_DUPLICATE);
    }

    @Test
    public void testCreateOutbound_success() {
        // 场景：合法创建，预期成功，头+明细落库
        mockBasicExists();
        mockProductWarehouse(100L);

        ProductOutboundSaveReqVO reqVO = buildValidReqVO(100L, 0L);

        Long id = outboundService.createOutbound(reqVO);

        assertNotNull(id);
        verify(outboundMapper, times(1)).insert(any(ProductOutboundDO.class));
        verify(itemMapper, times(1)).insert(any(ProductOutboundItemDO.class));
    }

    // ==================== candidate-batches ====================

    @Test
    public void testGetCandidateBatches_fifoOrder() {
        // 场景：返回候选批次按入库时间升序（最久在前）
        InventoryBalanceDO b1 = new InventoryBalanceDO();
        b1.setBatchId(1L);
        b1.setQuantity(new BigDecimal("100.000"));
        InventoryBalanceDO b2 = new InventoryBalanceDO();
        b2.setBatchId(2L);
        b2.setQuantity(new BigDecimal("50.000"));
        when(inventoryBalanceMapper.selectPositiveBalanceByProduct(eq(100L), any(), any()))
                .thenReturn(Arrays.asList(b2, b1)); // 故意乱序返回
        BatchInboundTimeDO t1 = new BatchInboundTimeDO();
        t1.setBatchId(1L);
        t1.setInboundTime(LocalDateTime.now().minusDays(5)); // 更久
        BatchInboundTimeDO t2 = new BatchInboundTimeDO();
        t2.setBatchId(2L);
        t2.setInboundTime(LocalDateTime.now().minusDays(1));
        when(productInboundMapper.selectEarliestInboundTimeByBatchIds(any())).thenReturn(Arrays.asList(t2, t1));
        ProductionBatchDO pb1 = new ProductionBatchDO();
        pb1.setId(1L);
        pb1.setBatchNo("B1");
        ProductionBatchDO pb2 = new ProductionBatchDO();
        pb2.setId(2L);
        pb2.setBatchNo("B2");
        when(productionBatchMapper.selectById(eq(1L))).thenReturn(pb1);
        when(productionBatchMapper.selectById(eq(2L))).thenReturn(pb2);

        ProductOutboundCandidateBatchReqVO reqVO = new ProductOutboundCandidateBatchReqVO();
        reqVO.setProductId(100L);

        List<ProductOutboundCandidateBatchRespVO> result = outboundService.getCandidateBatches(reqVO);

        assertEquals(2, result.size());
        assertEquals(1L, result.get(0).getBatchId().longValue()); // 最久在前
        assertEquals("B1", result.get(0).getBatchNo());
        assertEquals(2L, result.get(1).getBatchId().longValue());
    }

    @Test
    public void testGetCandidateBatches_empty() {
        // 场景：无可用批次，返回空列表（端点不抛错）
        when(inventoryBalanceMapper.selectPositiveBalanceByProduct(any(), any(), any()))
                .thenReturn(Collections.emptyList());

        ProductOutboundCandidateBatchReqVO reqVO = new ProductOutboundCandidateBatchReqVO();
        reqVO.setProductId(100L);

        List<ProductOutboundCandidateBatchRespVO> result = outboundService.getCandidateBatches(reqVO);

        assertEquals(0, result.size());
    }

    // ==================== confirm ====================

    @Test
    public void testConfirmOutbound_success_fifoDefault() {
        // 场景：DRAFT 单据确认，FIFO 默认出最久批次，状态→CONFIRMED，回写 batch_id，change(OUT 负数)
        ProductOutboundDO outbound = buildOutbound("DRAFT");
        when(outboundMapper.selectById(eq(outbound.getId()))).thenReturn(outbound);
        ProductOutboundItemDO item = buildItem(outbound);
        item.setBatchId(null); // 走 FIFO 默认
        when(itemMapper.selectListByOutboundId(outbound.getId()))
                .thenReturn(Collections.singletonList(item));
        when(outboundMapper.updateByIdAndStatus(eq(outbound.getId()), eq("DRAFT"), any())).thenReturn(1);
        doNothing().when(productService).validateProductCategories(any(), any());
        mockSingleCandidate(100L, new BigDecimal("200.000"), LocalDateTime.now().minusDays(10));

        outboundService.confirmOutbound(outbound.getId());

        // 验证回写 batch_id
        verify(itemMapper).updateBatchId(eq(item.getId()), eq(100L));
        // 验证 change(OUT 负数)
        ArgumentCaptor<InventoryChangeReqVO> captor = ArgumentCaptor.forClass(InventoryChangeReqVO.class);
        verify(inventoryService).change(captor.capture());
        InventoryChangeReqVO change = captor.getValue();
        assertEquals("OUT", change.getTransactionType());
        assertEquals("PRODUCT_OUTBOUND", change.getBizType());
        assertEquals("PRODUCT_OUTBOUND", change.getSourceType());
        assertEquals(100L, change.getBatchId().longValue());
        assertEquals(0, new BigDecimal("-100.000").compareTo(change.getQuantity())); // 负数出库
        assertEquals(outbound.getId(), change.getSourceId());
    }

    @Test
    public void testConfirmOutbound_manualBatchId() {
        // 场景：明细人工指定 batch_id 改选，confirm 用指定批次
        ProductOutboundDO outbound = buildOutbound("DRAFT");
        when(outboundMapper.selectById(eq(outbound.getId()))).thenReturn(outbound);
        ProductOutboundItemDO item = buildItem(outbound);
        item.setBatchId(100L); // 人工指定
        when(itemMapper.selectListByOutboundId(outbound.getId()))
                .thenReturn(Collections.singletonList(item));
        when(outboundMapper.updateByIdAndStatus(eq(outbound.getId()), eq("DRAFT"), any())).thenReturn(1);
        doNothing().when(productService).validateProductCategories(any(), any());
        mockSingleCandidate(100L, new BigDecimal("200.000"), LocalDateTime.now());

        outboundService.confirmOutbound(outbound.getId());

        verify(itemMapper).updateBatchId(eq(item.getId()), eq(100L));
        ArgumentCaptor<InventoryChangeReqVO> captor = ArgumentCaptor.forClass(InventoryChangeReqVO.class);
        verify(inventoryService).change(captor.capture());
        assertEquals(100L, captor.getValue().getBatchId().longValue());
    }

    @Test
    public void testConfirmOutbound_manualBatchId_notFound() {
        // 场景：人工指定批次不在候选中，预期抛 OUTBOUND_BATCH_NOT_FOUND (094)
        ProductOutboundDO outbound = buildOutbound("DRAFT");
        when(outboundMapper.selectById(eq(outbound.getId()))).thenReturn(outbound);
        ProductOutboundItemDO item = buildItem(outbound);
        item.setBatchId(100L);
        when(itemMapper.selectListByOutboundId(outbound.getId()))
                .thenReturn(Collections.singletonList(item));
        when(outboundMapper.updateByIdAndStatus(eq(outbound.getId()), eq("DRAFT"), any())).thenReturn(1);
        doNothing().when(productService).validateProductCategories(any(), any());
        mockSingleCandidate(200L, new BigDecimal("200.000"), LocalDateTime.now()); // 候选只有 200

        assertServiceException(() -> outboundService.confirmOutbound(outbound.getId()), OUTBOUND_BATCH_NOT_FOUND);
        verify(inventoryService, never()).change(any());
    }

    @Test
    public void testConfirmOutbound_manualBatchId_insufficient() {
        // 场景：人工指定批次余额不足，预期抛 OUTBOUND_BATCH_NOT_FOUND (094)
        ProductOutboundDO outbound = buildOutbound("DRAFT");
        when(outboundMapper.selectById(eq(outbound.getId()))).thenReturn(outbound);
        ProductOutboundItemDO item = buildItem(outbound);
        item.setBatchId(100L);
        item.setQuantity(new BigDecimal("100.000"));
        when(itemMapper.selectListByOutboundId(outbound.getId()))
                .thenReturn(Collections.singletonList(item));
        when(outboundMapper.updateByIdAndStatus(eq(outbound.getId()), eq("DRAFT"), any())).thenReturn(1);
        doNothing().when(productService).validateProductCategories(any(), any());
        mockSingleCandidate(100L, new BigDecimal("50.000"), LocalDateTime.now()); // 余额 50 < 100

        assertServiceException(() -> outboundService.confirmOutbound(outbound.getId()), OUTBOUND_BATCH_NOT_FOUND);
        verify(inventoryService, never()).change(any());
    }

    @Test
    public void testConfirmOutbound_fifoNoBatchFound() {
        // 场景：无任何可用候选批次，预期抛 OUTBOUND_BATCH_NOT_FOUND (094)
        ProductOutboundDO outbound = buildOutbound("DRAFT");
        when(outboundMapper.selectById(eq(outbound.getId()))).thenReturn(outbound);
        ProductOutboundItemDO item = buildItem(outbound);
        when(itemMapper.selectListByOutboundId(outbound.getId()))
                .thenReturn(Collections.singletonList(item));
        when(outboundMapper.updateByIdAndStatus(eq(outbound.getId()), eq("DRAFT"), any())).thenReturn(1);
        doNothing().when(productService).validateProductCategories(any(), any());
        when(inventoryBalanceMapper.selectPositiveBalanceByProduct(any(), any(), any()))
                .thenReturn(Collections.emptyList());

        assertServiceException(() -> outboundService.confirmOutbound(outbound.getId()), OUTBOUND_BATCH_NOT_FOUND);
        verify(inventoryService, never()).change(any());
    }

    @Test
    public void testConfirmOutbound_statusNotDraft() {
        // 场景：状态非 DRAFT，预期抛 OUTBOUND_STATUS_INVALID (090)
        ProductOutboundDO outbound = buildOutbound("CONFIRMED");
        when(outboundMapper.selectById(eq(outbound.getId()))).thenReturn(outbound);

        assertServiceException(() -> outboundService.confirmOutbound(outbound.getId()), OUTBOUND_STATUS_INVALID);
        verify(outboundMapper, never()).updateByIdAndStatus(any(), any(), any());
    }

    @Test
    public void testConfirmOutbound_itemEmpty() {
        // 场景：明细为空，预期抛 OUTBOUND_ITEM_EMPTY (092)
        ProductOutboundDO outbound = buildOutbound("DRAFT");
        when(outboundMapper.selectById(eq(outbound.getId()))).thenReturn(outbound);
        when(itemMapper.selectListByOutboundId(outbound.getId())).thenReturn(Collections.emptyList());

        assertServiceException(() -> outboundService.confirmOutbound(outbound.getId()), OUTBOUND_ITEM_EMPTY);
    }

    @Test
    public void testConfirmOutbound_optimisticConcurrencyFail() {
        // 场景：条件 UPDATE 影响行数=0（并发已变更），预期抛 OUTBOUND_STATUS_CHANGED (091)
        ProductOutboundDO outbound = buildOutbound("DRAFT");
        when(outboundMapper.selectById(eq(outbound.getId()))).thenReturn(outbound);
        when(itemMapper.selectListByOutboundId(outbound.getId()))
                .thenReturn(Collections.singletonList(buildItem(outbound)));
        doNothing().when(productService).validateProductCategories(any(), any());
        when(outboundMapper.updateByIdAndStatus(eq(outbound.getId()), eq("DRAFT"), any())).thenReturn(0);

        assertServiceException(() -> outboundService.confirmOutbound(outbound.getId()), OUTBOUND_STATUS_CHANGED);
        verify(inventoryService, never()).change(any());
    }

    @Test
    public void testConfirmOutbound_insufficientStock_propagates() {
        // 场景：候选余额足够但 change 行锁扣减失败（并发超卖），INVENTORY_INSUFFICIENT_STOCK 传播（INV-6 兜底，事务回滚）
        ProductOutboundDO outbound = buildOutbound("DRAFT");
        when(outboundMapper.selectById(eq(outbound.getId()))).thenReturn(outbound);
        ProductOutboundItemDO item = buildItem(outbound);
        when(itemMapper.selectListByOutboundId(outbound.getId()))
                .thenReturn(Collections.singletonList(item));
        when(outboundMapper.updateByIdAndStatus(eq(outbound.getId()), eq("DRAFT"), any())).thenReturn(1);
        doNothing().when(productService).validateProductCategories(any(), any());
        mockSingleCandidate(100L, new BigDecimal("200.000"), LocalDateTime.now());
        doThrow(exception(INVENTORY_INSUFFICIENT_STOCK)).when(inventoryService).change(any());

        assertServiceException(() -> outboundService.confirmOutbound(outbound.getId()),
                INVENTORY_INSUFFICIENT_STOCK);
    }

    // ==================== cancel ====================

    @Test
    public void testCancelOutbound_success() {
        // 场景：CONFIRMED 单据反确认，状态→CANCELLED，逐明细 change(ADJUST 正数) 冲回
        ProductOutboundDO outbound = buildOutbound("CONFIRMED");
        when(outboundMapper.selectById(eq(outbound.getId()))).thenReturn(outbound);
        ProductOutboundItemDO item = buildItem(outbound);
        item.setBatchId(100L); // confirm 已回写
        when(itemMapper.selectListByOutboundId(outbound.getId()))
                .thenReturn(Collections.singletonList(item));
        when(outboundMapper.updateByIdAndStatus(eq(outbound.getId()), eq("CONFIRMED"), any())).thenReturn(1);

        outboundService.cancelOutbound(outbound.getId(), "测试反确认");

        verify(outboundMapper).updateByIdAndStatus(eq(outbound.getId()), eq("CONFIRMED"), any());
        ArgumentCaptor<InventoryChangeReqVO> captor = ArgumentCaptor.forClass(InventoryChangeReqVO.class);
        verify(inventoryService).change(captor.capture());
        InventoryChangeReqVO change = captor.getValue();
        assertEquals("ADJUST", change.getTransactionType());
        assertEquals("PRODUCT_OUTBOUND_CANCEL", change.getBizType());
        assertEquals(100L, change.getBatchId().longValue());
        assertEquals(0, new BigDecimal("100.000").compareTo(change.getQuantity())); // 正数冲回
    }

    @Test
    public void testCancelOutbound_statusNotConfirmed() {
        // 场景：状态非 CONFIRMED，预期抛 OUTBOUND_STATUS_INVALID (090)
        ProductOutboundDO outbound = buildOutbound("DRAFT");
        when(outboundMapper.selectById(eq(outbound.getId()))).thenReturn(outbound);

        assertServiceException(() -> outboundService.cancelOutbound(outbound.getId(), "x"),
                OUTBOUND_STATUS_INVALID);
        verify(outboundMapper, never()).updateByIdAndStatus(any(), any(), any());
    }

    @Test
    public void testCancelOutbound_optimisticConcurrencyFail() {
        // 场景：条件 UPDATE 影响行数=0（并发已变更），预期抛 OUTBOUND_STATUS_CHANGED (091)
        ProductOutboundDO outbound = buildOutbound("CONFIRMED");
        when(outboundMapper.selectById(eq(outbound.getId()))).thenReturn(outbound);
        when(itemMapper.selectListByOutboundId(outbound.getId()))
                .thenReturn(Collections.singletonList(buildItem(outbound)));
        when(outboundMapper.updateByIdAndStatus(eq(outbound.getId()), eq("CONFIRMED"), any())).thenReturn(0);

        assertServiceException(() -> outboundService.cancelOutbound(outbound.getId(), "x"),
                OUTBOUND_STATUS_CHANGED);
        verify(inventoryService, never()).change(any());
    }

    @Test
    public void testCancelOutbound_insufficientStock_propagates() {
        // 场景：冲回时 change 抛 INVENTORY_INSUFFICIENT_STOCK，异常传播（事务回滚）
        ProductOutboundDO outbound = buildOutbound("CONFIRMED");
        when(outboundMapper.selectById(eq(outbound.getId()))).thenReturn(outbound);
        ProductOutboundItemDO item = buildItem(outbound);
        item.setBatchId(100L);
        when(itemMapper.selectListByOutboundId(outbound.getId()))
                .thenReturn(Collections.singletonList(item));
        when(outboundMapper.updateByIdAndStatus(eq(outbound.getId()), eq("CONFIRMED"), any())).thenReturn(1);
        doThrow(exception(INVENTORY_INSUFFICIENT_STOCK)).when(inventoryService).change(any());

        assertServiceException(() -> outboundService.cancelOutbound(outbound.getId(), "x"),
                INVENTORY_INSUFFICIENT_STOCK);
    }

    // ==================== INV-9：已确认不可直接改/删 ====================

    @Test
    public void testUpdateOutbound_confirmed_rejected() {
        // 场景：已确认单据直接改，预期抛 OUTBOUND_STATUS_INVALID (090)（INV-9）
        ProductOutboundDO outbound = buildOutbound("CONFIRMED");
        when(outboundMapper.selectById(eq(outbound.getId()))).thenReturn(outbound);

        ProductOutboundSaveReqVO reqVO = buildValidReqVO(outbound.getWarehouseId(), 0L);
        reqVO.setId(outbound.getId());

        assertServiceException(() -> outboundService.updateOutbound(reqVO), OUTBOUND_STATUS_INVALID);
        verify(outboundMapper, never()).updateById(any(ProductOutboundDO.class));
    }

    @Test
    public void testDeleteOutbound_confirmed_rejected() {
        // 场景：已确认单据直接删，预期抛 OUTBOUND_STATUS_INVALID (090)（INV-9）
        ProductOutboundDO outbound = buildOutbound("CONFIRMED");
        when(outboundMapper.selectById(eq(outbound.getId()))).thenReturn(outbound);

        assertServiceException(() -> outboundService.deleteOutbound(outbound.getId()), OUTBOUND_STATUS_INVALID);
        verify(outboundMapper, never()).deleteById(any());
    }

    @Test
    public void testDeleteOutbound_draft_success() {
        // 场景：草稿单据删除成功
        ProductOutboundDO outbound = buildOutbound("DRAFT");
        when(outboundMapper.selectById(eq(outbound.getId()))).thenReturn(outbound);

        outboundService.deleteOutbound(outbound.getId());

        verify(outboundMapper).deleteById(outbound.getId());
        verify(itemMapper).deleteByOutboundId(outbound.getId());
    }

    // ==================== helpers ====================

    private ProductOutboundDO buildOutbound(String status) {
        ProductOutboundDO outbound = new ProductOutboundDO();
        outbound.setId(randomLongId());
        outbound.setOutboundNo("TEST-OUTBOUND-001");
        outbound.setWarehouseId(100L);
        outbound.setLocationId(0L);
        outbound.setStatus(status);
        return outbound;
    }

    private ProductOutboundItemDO buildItem(ProductOutboundDO outbound) {
        ProductOutboundItemDO item = new ProductOutboundItemDO();
        item.setId(randomLongId());
        item.setOutboundId(outbound.getId());
        item.setProductId(randomLongId());
        item.setBatchId(null);
        item.setQuantity(new BigDecimal("100.000"));
        return item;
    }

}
