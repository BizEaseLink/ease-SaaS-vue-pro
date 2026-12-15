package cn.iocoder.yudao.module.fruit.service.inventory;

import cn.iocoder.yudao.framework.test.core.ut.BaseDbUnitTest;
import cn.iocoder.yudao.module.fruit.controller.admin.inventory.vo.InventoryChangeReqVO;
import cn.iocoder.yudao.module.fruit.controller.admin.inventory.vo.inbound.ProductInboundItemSaveReqVO;
import cn.iocoder.yudao.module.fruit.controller.admin.inventory.vo.inbound.ProductInboundPageReqVO;
import cn.iocoder.yudao.module.fruit.controller.admin.inventory.vo.inbound.ProductInboundSaveReqVO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.inventory.inbound.ProductInboundDO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.inventory.inbound.ProductInboundItemDO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.location.WarehouseLocationDO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.warehouse.WarehouseDO;
import cn.iocoder.yudao.module.fruit.dal.mysql.batch.ProductionBatchMapper;
import cn.iocoder.yudao.module.fruit.dal.mysql.inventory.inbound.ProductInboundItemMapper;
import cn.iocoder.yudao.module.fruit.dal.mysql.inventory.inbound.ProductInboundMapper;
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
import java.util.Arrays;
import java.util.Collections;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;
import static cn.iocoder.yudao.framework.test.core.util.AssertUtils.assertServiceException;
import static cn.iocoder.yudao.framework.test.core.util.RandomUtils.randomLongId;
import static cn.iocoder.yudao.module.fruit.enums.ErrorCodeConstants.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

/**
 * {@link ProductInboundServiceImpl} 的单元测试类
 *
 * @author backend-dev
 */
@Import(ProductInboundServiceImpl.class)
public class ProductInboundServiceImplTest extends BaseDbUnitTest {

    @Resource
    private ProductInboundServiceImpl inboundService;

    @MockBean
    private ProductInboundMapper inboundMapper;
    @MockBean
    private ProductInboundItemMapper itemMapper;
    @MockBean
    private CodeRuleService codeRuleService;
    @MockBean
    private ProductionBatchMapper batchMapper;
    @MockBean
    private WarehouseMapper warehouseMapper;
    @MockBean
    private WarehouseLocationMapper warehouseLocationMapper;
    @MockBean
    private ProductService productService;
    @MockBean
    private InventoryService inventoryService;

    private ProductInboundSaveReqVO buildValidReqVO(Long warehouseId, Long locationId) {
        ProductInboundSaveReqVO reqVO = new ProductInboundSaveReqVO();
        reqVO.setInboundNo("TEST-INBOUND-001");
        reqVO.setBatchId(randomLongId());
        reqVO.setWarehouseId(warehouseId);
        reqVO.setLocationId(locationId);
        reqVO.setInboundTime(java.time.LocalDateTime.now());

        ProductInboundItemSaveReqVO item = new ProductInboundItemSaveReqVO();
        item.setProductId(randomLongId());
        item.setQuantity(new BigDecimal("100.000"));
        reqVO.setItems(Collections.singletonList(item));
        return reqVO;
    }

    private void mockBasicExists() {
        // mock 批次存在
        when(batchMapper.selectById(any())).thenReturn(mock(cn.iocoder.yudao.module.fruit.dal.dataobject.batch.ProductionBatchDO.class));
        // mock 编码规则（入库单号已指定，不触发自动生成，但保留兜底）
        when(codeRuleService.createCodeUnique(any(), any())).thenReturn("TEST-INBOUND-001");
        // mock 产品分类校验放行（FINISHED）
        doNothing().when(productService).validateProductCategories(any(), any());
    }

    private void mockProductWarehouse(Long warehouseId) {
        WarehouseDO productWarehouse = new WarehouseDO();
        productWarehouse.setId(warehouseId);
        productWarehouse.setType("PRODUCT");
        when(warehouseMapper.selectById(eq(warehouseId))).thenReturn(productWarehouse);
        doAnswer(invocation -> {
            ProductInboundDO inbound = invocation.getArgument(0);
            inbound.setId(500L);
            return 1;
        }).when(inboundMapper).insert(any(ProductInboundDO.class));
    }

    // ==================== create 校验 ====================

    @Test
    public void testCreateInbound_warehouseNotProduct() {
        // 场景：仓库类型为 RAW（非产品库），预期抛 INBOUND_WAREHOUSE_NOT_PRODUCT (086)（INV-22）
        mockBasicExists();
        WarehouseDO rawWarehouse = new WarehouseDO();
        rawWarehouse.setId(100L);
        rawWarehouse.setType("RAW");
        when(warehouseMapper.selectById(eq(100L))).thenReturn(rawWarehouse);

        ProductInboundSaveReqVO reqVO = buildValidReqVO(100L, 0L);

        assertServiceException(() -> inboundService.createInbound(reqVO), INBOUND_WAREHOUSE_NOT_PRODUCT);
    }

    @Test
    public void testCreateInbound_locationNotExists() {
        // 场景：库位不存在，预期抛 LOCATION_NOT_EXISTS (044)
        mockBasicExists();
        mockProductWarehouse(100L);
        when(warehouseLocationMapper.selectById(eq(200L))).thenReturn(null);

        ProductInboundSaveReqVO reqVO = buildValidReqVO(100L, 200L);

        assertServiceException(() -> inboundService.createInbound(reqVO), LOCATION_NOT_EXISTS);
    }

    @Test
    public void testCreateInbound_locationWarehouseMismatch() {
        // 场景：库位不属于所选仓库，预期抛 LOCATION_WAREHOUSE_MISMATCH (045)
        mockBasicExists();
        mockProductWarehouse(100L);
        WarehouseLocationDO location = new WarehouseLocationDO();
        location.setId(300L);
        location.setWarehouseId(200L);
        when(warehouseLocationMapper.selectById(eq(300L))).thenReturn(location);

        ProductInboundSaveReqVO reqVO = buildValidReqVO(100L, 300L);

        assertServiceException(() -> inboundService.createInbound(reqVO), LOCATION_WAREHOUSE_MISMATCH);
    }

    @Test
    public void testCreateInbound_quantityInvalid() {
        // 场景：入库数量 <= 0，预期抛 INBOUND_QUANTITY_INVALID (087)
        mockBasicExists();
        mockProductWarehouse(100L);

        ProductInboundSaveReqVO reqVO = buildValidReqVO(100L, 0L);
        reqVO.getItems().get(0).setQuantity(new BigDecimal("0"));

        assertServiceException(() -> inboundService.createInbound(reqVO), INBOUND_QUANTITY_INVALID);
    }

    @Test
    public void testCreateInbound_productDuplicate() {
        // 场景：同单同产品重复，预期抛 INBOUND_PRODUCT_DUPLICATE (085)
        mockBasicExists();
        mockProductWarehouse(100L);

        ProductInboundSaveReqVO reqVO = buildValidReqVO(100L, 0L);
        ProductInboundItemSaveReqVO dup = new ProductInboundItemSaveReqVO();
        dup.setProductId(reqVO.getItems().get(0).getProductId()); // 同产品
        dup.setQuantity(new BigDecimal("50.000"));
        reqVO.setItems(Arrays.asList(reqVO.getItems().get(0), dup));

        assertServiceException(() -> inboundService.createInbound(reqVO), INBOUND_PRODUCT_DUPLICATE);
    }

    @Test
    public void testCreateInbound_productCategoryNotFinished() {
        // 场景：产品分类非 FINISHED，预期抛 PRODUCT_CATEGORY_NOT_ALLOWED (051)（INV-24）
        mockBasicExists();
        mockProductWarehouse(100L);
        // 产品分类校验拒绝
        doThrow(exception(PRODUCT_CATEGORY_NOT_ALLOWED))
                .when(productService).validateProductCategories(any(), any());

        ProductInboundSaveReqVO reqVO = buildValidReqVO(100L, 0L);

        assertServiceException(() -> inboundService.createInbound(reqVO), PRODUCT_CATEGORY_NOT_ALLOWED);
    }

    @Test
    public void testCreateInbound_inboundNoDuplicate() {
        // 场景：入库单号已存在（含已删除），预期抛 INBOUND_NO_DUPLICATE (081)
        mockBasicExists();
        mockProductWarehouse(100L);
        ProductInboundDO exist = new ProductInboundDO();
        exist.setId(999L);
        exist.setInboundNo("TEST-INBOUND-001");
        when(inboundMapper.selectByInboundNoIncludeDeleted("TEST-INBOUND-001")).thenReturn(exist);

        ProductInboundSaveReqVO reqVO = buildValidReqVO(100L, 0L);

        assertServiceException(() -> inboundService.createInbound(reqVO), INBOUND_NO_DUPLICATE);
    }

    @Test
    public void testCreateInbound_success() {
        // 场景：合法创建，预期成功，头+明细落库
        mockBasicExists();
        mockProductWarehouse(100L);

        ProductInboundSaveReqVO reqVO = buildValidReqVO(100L, 0L);

        Long id = inboundService.createInbound(reqVO);

        assertNotNull(id);
        verify(inboundMapper, times(1)).insert(any(ProductInboundDO.class));
        verify(itemMapper, times(1)).insert(any(ProductInboundItemDO.class));
    }

    // ==================== confirm ====================

    @Test
    public void testConfirmInbound_success() {
        // 场景：DRAFT 单据确认，状态→CONFIRMED，逐明细 change(IN 正数) 写余额+流水
        ProductInboundDO inbound = buildInbound("DRAFT");
        when(inboundMapper.selectById(eq(inbound.getId()))).thenReturn(inbound);
        when(itemMapper.selectListByInboundId(inbound.getId()))
                .thenReturn(Collections.singletonList(buildItem(inbound)));
        when(inboundMapper.updateByIdAndStatus(eq(inbound.getId()), eq("DRAFT"), any()))
                .thenReturn(1);
        doNothing().when(productService).validateProductCategories(any(), any());

        inboundService.confirmInbound(inbound.getId());

        // 验证状态更新被调用
        verify(inboundMapper).updateByIdAndStatus(eq(inbound.getId()), eq("DRAFT"), any());
        // 验证 change(IN 正数)
        ArgumentCaptor<InventoryChangeReqVO> captor = ArgumentCaptor.forClass(InventoryChangeReqVO.class);
        verify(inventoryService).change(captor.capture());
        InventoryChangeReqVO change = captor.getValue();
        assertEquals("IN", change.getTransactionType());
        assertEquals("PRODUCT_INBOUND", change.getBizType());
        assertEquals("PRODUCT_INBOUND", change.getSourceType());
        assertEquals(inbound.getBatchId(), change.getBatchId());
        assertEquals(0, new BigDecimal("100.000").compareTo(change.getQuantity())); // 正数入库
        assertEquals(inbound.getId(), change.getSourceId());
    }

    @Test
    public void testConfirmInbound_statusNotDraft() {
        // 场景：状态非 DRAFT，预期抛 INBOUND_STATUS_INVALID (082)
        ProductInboundDO inbound = buildInbound("CONFIRMED");
        when(inboundMapper.selectById(eq(inbound.getId()))).thenReturn(inbound);

        assertServiceException(() -> inboundService.confirmInbound(inbound.getId()), INBOUND_STATUS_INVALID);
        verify(inboundMapper, never()).updateByIdAndStatus(any(), any(), any());
    }

    @Test
    public void testConfirmInbound_itemEmpty() {
        // 场景：明细为空，预期抛 INBOUND_ITEM_EMPTY (084)
        ProductInboundDO inbound = buildInbound("DRAFT");
        when(inboundMapper.selectById(eq(inbound.getId()))).thenReturn(inbound);
        when(itemMapper.selectListByInboundId(inbound.getId())).thenReturn(Collections.emptyList());

        assertServiceException(() -> inboundService.confirmInbound(inbound.getId()), INBOUND_ITEM_EMPTY);
    }

    @Test
    public void testConfirmInbound_optimisticConcurrencyFail() {
        // 场景：条件 UPDATE 影响行数=0（并发已变更），预期抛 INBOUND_STATUS_CHANGED (083)
        ProductInboundDO inbound = buildInbound("DRAFT");
        when(inboundMapper.selectById(eq(inbound.getId()))).thenReturn(inbound);
        when(itemMapper.selectListByInboundId(inbound.getId()))
                .thenReturn(Collections.singletonList(buildItem(inbound)));
        doNothing().when(productService).validateProductCategories(any(), any());
        when(inboundMapper.updateByIdAndStatus(eq(inbound.getId()), eq("DRAFT"), any()))
                .thenReturn(0);

        assertServiceException(() -> inboundService.confirmInbound(inbound.getId()), INBOUND_STATUS_CHANGED);
        verify(inventoryService, never()).change(any());
    }

    // ==================== cancel ====================

    @Test
    public void testCancelInbound_success() {
        // 场景：CONFIRMED 单据反确认，状态→CANCELLED，逐明细 change(ADJUST 负数) 冲回
        ProductInboundDO inbound = buildInbound("CONFIRMED");
        when(inboundMapper.selectById(eq(inbound.getId()))).thenReturn(inbound);
        when(itemMapper.selectListByInboundId(inbound.getId()))
                .thenReturn(Collections.singletonList(buildItem(inbound)));
        when(inboundMapper.updateByIdAndStatus(eq(inbound.getId()), eq("CONFIRMED"), any()))
                .thenReturn(1);

        inboundService.cancelInbound(inbound.getId(), "测试反确认");

        verify(inboundMapper).updateByIdAndStatus(eq(inbound.getId()), eq("CONFIRMED"), any());
        ArgumentCaptor<InventoryChangeReqVO> captor = ArgumentCaptor.forClass(InventoryChangeReqVO.class);
        verify(inventoryService).change(captor.capture());
        InventoryChangeReqVO change = captor.getValue();
        assertEquals("ADJUST", change.getTransactionType());
        assertEquals("PRODUCT_INBOUND_CANCEL", change.getBizType());
        assertEquals(0, new BigDecimal("-100.000").compareTo(change.getQuantity())); // 负数冲回
    }

    @Test
    public void testCancelInbound_statusNotConfirmed() {
        // 场景：状态非 CONFIRMED，预期抛 INBOUND_STATUS_INVALID (082)
        ProductInboundDO inbound = buildInbound("DRAFT");
        when(inboundMapper.selectById(eq(inbound.getId()))).thenReturn(inbound);

        assertServiceException(() -> inboundService.cancelInbound(inbound.getId(), "x"),
                INBOUND_STATUS_INVALID);
        verify(inboundMapper, never()).updateByIdAndStatus(any(), any(), any());
    }

    @Test
    public void testCancelInbound_optimisticConcurrencyFail() {
        // 场景：条件 UPDATE 影响行数=0（并发已变更），预期抛 INBOUND_STATUS_CHANGED (083)
        ProductInboundDO inbound = buildInbound("CONFIRMED");
        when(inboundMapper.selectById(eq(inbound.getId()))).thenReturn(inbound);
        when(itemMapper.selectListByInboundId(inbound.getId()))
                .thenReturn(Collections.singletonList(buildItem(inbound)));
        when(inboundMapper.updateByIdAndStatus(eq(inbound.getId()), eq("CONFIRMED"), any()))
                .thenReturn(0);

        assertServiceException(() -> inboundService.cancelInbound(inbound.getId(), "x"),
                INBOUND_STATUS_CHANGED);
        verify(inventoryService, never()).change(any());
    }

    @Test
    public void testCancelInbound_insufficientStock_propagates() {
        // 场景：冲回时库存已被消耗不足，change 抛 INVENTORY_INSUFFICIENT_STOCK，异常传播（防负库存兜底，事务回滚）
        ProductInboundDO inbound = buildInbound("CONFIRMED");
        when(inboundMapper.selectById(eq(inbound.getId()))).thenReturn(inbound);
        when(itemMapper.selectListByInboundId(inbound.getId()))
                .thenReturn(Collections.singletonList(buildItem(inbound)));
        when(inboundMapper.updateByIdAndStatus(eq(inbound.getId()), eq("CONFIRMED"), any()))
                .thenReturn(1);
        doThrow(exception(INVENTORY_INSUFFICIENT_STOCK)).when(inventoryService).change(any());

        // 异常传播，不被吞（INV-6 防负库存）
        assertServiceException(() -> inboundService.cancelInbound(inbound.getId(), "x"),
                INVENTORY_INSUFFICIENT_STOCK);
    }

    // ==================== INV-9：已确认不可直接改/删 ====================

    @Test
    public void testUpdateInbound_confirmed_rejected() {
        // 场景：已确认单据直接改，预期抛 INBOUND_STATUS_INVALID (082)（INV-9）
        ProductInboundDO inbound = buildInbound("CONFIRMED");
        when(inboundMapper.selectById(eq(inbound.getId()))).thenReturn(inbound);

        ProductInboundSaveReqVO reqVO = buildValidReqVO(inbound.getWarehouseId(), 0L);
        reqVO.setId(inbound.getId());

        assertServiceException(() -> inboundService.updateInbound(reqVO), INBOUND_STATUS_INVALID);
        verify(inboundMapper, never()).updateById(any(ProductInboundDO.class));
    }

    @Test
    public void testUpdateInbound_success_physicalDeleteItems() {
        // 场景：草稿单据更新，明细物理删除后重新插入（不撞 uk(tenant_id,inbound_id,product_id)），验证走 physicalDeleteByInboundId 而非软删（Bug 1/KP-6）
        ProductInboundDO inbound = buildInbound("DRAFT");
        when(inboundMapper.selectById(eq(inbound.getId()))).thenReturn(inbound);
        when(inboundMapper.selectByInboundNoIncludeDeleted("TEST-INBOUND-001")).thenReturn(null);
        mockBasicExists();
        mockProductWarehouse(inbound.getWarehouseId());
        doReturn(1).when(inboundMapper).updateById(any(ProductInboundDO.class));

        ProductInboundSaveReqVO reqVO = buildValidReqVO(inbound.getWarehouseId(), 0L);
        reqVO.setId(inbound.getId());

        inboundService.updateInbound(reqVO);

        // 验证物理删除明细（非软删 deleteByInboundId）
        verify(itemMapper).physicalDeleteByInboundId(inbound.getId());
        verify(itemMapper, never()).deleteByInboundId(any());
        // 验证新明细插入 + 主表更新
        verify(itemMapper, times(1)).insert(any(ProductInboundItemDO.class));
        verify(inboundMapper).updateById(any(ProductInboundDO.class));
    }

    @Test
    public void testPageReqVO_dateFormatAnnotation() throws Exception {
        // 场景：page 日期过滤字段须带 @DateTimeFormat，否则 String→LocalDateTime 转换 400（Bug 2）
        Class<?> clazz = ProductInboundPageReqVO.class;
        org.springframework.format.annotation.DateTimeFormat startFmt =
                clazz.getDeclaredField("inboundTimeStart").getAnnotation(org.springframework.format.annotation.DateTimeFormat.class);
        org.springframework.format.annotation.DateTimeFormat endFmt =
                clazz.getDeclaredField("inboundTimeEnd").getAnnotation(org.springframework.format.annotation.DateTimeFormat.class);
        assertNotNull(startFmt, "inboundTimeStart 缺 @DateTimeFormat");
        assertNotNull(endFmt, "inboundTimeEnd 缺 @DateTimeFormat");
        assertEquals(FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND, startFmt.pattern());
        assertEquals(FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND, endFmt.pattern());
    }

    @Test
    public void testDeleteInbound_confirmed_rejected() {
        // 场景：已确认单据直接删，预期抛 INBOUND_STATUS_INVALID (082)（INV-9）
        ProductInboundDO inbound = buildInbound("CONFIRMED");
        when(inboundMapper.selectById(eq(inbound.getId()))).thenReturn(inbound);

        assertServiceException(() -> inboundService.deleteInbound(inbound.getId()), INBOUND_STATUS_INVALID);
        verify(inboundMapper, never()).deleteById(any());
    }

    @Test
    public void testDeleteInbound_draft_success() {
        // 场景：草稿单据删除成功
        ProductInboundDO inbound = buildInbound("DRAFT");
        when(inboundMapper.selectById(eq(inbound.getId()))).thenReturn(inbound);

        inboundService.deleteInbound(inbound.getId());

        verify(inboundMapper).deleteById(inbound.getId());
        verify(itemMapper).deleteByInboundId(inbound.getId());
    }

    // ==================== helpers ====================

    private ProductInboundDO buildInbound(String status) {
        ProductInboundDO inbound = new ProductInboundDO();
        inbound.setId(randomLongId());
        inbound.setInboundNo("TEST-INBOUND-001");
        inbound.setBatchId(randomLongId());
        inbound.setWarehouseId(100L);
        inbound.setLocationId(0L);
        inbound.setStatus(status);
        return inbound;
    }

    private ProductInboundItemDO buildItem(ProductInboundDO inbound) {
        ProductInboundItemDO item = new ProductInboundItemDO();
        item.setId(randomLongId());
        item.setInboundId(inbound.getId());
        item.setProductId(randomLongId());
        item.setQuantity(new BigDecimal("100.000"));
        return item;
    }

}
