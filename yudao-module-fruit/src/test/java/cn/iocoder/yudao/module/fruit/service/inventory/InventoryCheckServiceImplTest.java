package cn.iocoder.yudao.module.fruit.service.inventory;

import cn.iocoder.yudao.framework.test.core.ut.BaseDbUnitTest;
import cn.iocoder.yudao.framework.tenant.core.context.TenantContextHolder;
import cn.iocoder.yudao.module.fruit.controller.admin.inventory.vo.InventoryChangeReqVO;
import cn.iocoder.yudao.module.fruit.controller.admin.inventory.vo.check.InventoryCheckItemSaveReqVO;
import cn.iocoder.yudao.module.fruit.controller.admin.inventory.vo.check.InventoryCheckSaveReqVO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.inventory.InventoryBalanceDO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.inventory.check.InventoryCheckDO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.inventory.check.InventoryCheckItemDO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.location.WarehouseLocationDO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.warehouse.WarehouseDO;
import cn.iocoder.yudao.module.fruit.dal.mysql.inventory.InventoryBalanceMapper;
import cn.iocoder.yudao.module.fruit.dal.mysql.inventory.check.InventoryCheckItemMapper;
import cn.iocoder.yudao.module.fruit.dal.mysql.inventory.check.InventoryCheckMapper;
import cn.iocoder.yudao.module.fruit.dal.mysql.location.WarehouseLocationMapper;
import cn.iocoder.yudao.module.fruit.dal.mysql.warehouse.WarehouseMapper;
import cn.iocoder.yudao.module.fruit.service.coderule.CodeRuleService;
import cn.iocoder.yudao.module.fruit.service.product.ProductService;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.InOrder;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.framework.test.core.util.AssertUtils.assertServiceException;
import static cn.iocoder.yudao.framework.test.core.util.RandomUtils.randomLongId;
import static cn.iocoder.yudao.module.fruit.enums.ErrorCodeConstants.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

/**
 * {@link InventoryCheckServiceImpl} 的单元测试类
 *
 * @author backend-dev
 */
@Import(InventoryCheckServiceImpl.class)
public class InventoryCheckServiceImplTest extends BaseDbUnitTest {

    @Resource
    private InventoryCheckServiceImpl checkService;

    @MockBean
    private InventoryCheckMapper checkMapper;
    @MockBean
    private InventoryCheckItemMapper itemMapper;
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

    private static final Long WAREHOUSE_ID = 100L;

    @org.junit.jupiter.api.BeforeEach
    public void setUpTenant() {
        // confirmCheck 直接调用 TenantContextHolder.getRequiredTenantId() 快照余额，需设置租户上下文
        TenantContextHolder.setTenantId(1L);
    }

    @org.junit.jupiter.api.AfterEach
    public void tearDownTenant() {
        TenantContextHolder.clear();
    }

    private InventoryCheckSaveReqVO buildValidReqVO() {
        InventoryCheckSaveReqVO reqVO = new InventoryCheckSaveReqVO();
        reqVO.setCheckNo("TEST-CHECK-001");
        reqVO.setWarehouseId(WAREHOUSE_ID);
        reqVO.setCheckTime(java.time.LocalDateTime.now());

        InventoryCheckItemSaveReqVO item = new InventoryCheckItemSaveReqVO();
        item.setProductId(randomLongId());
        item.setBatchId(randomLongId());
        item.setLocationId(0L);
        item.setActualQuantity(new BigDecimal("98.000"));
        reqVO.setItems(Collections.singletonList(item));
        return reqVO;
    }

    private void mockBasicExists() {
        when(codeRuleService.createCodeUnique(any(), any())).thenReturn("TEST-CHECK-001");
        doNothing().when(productService).validateProductCategories(any(), any());
    }

    private void mockWarehouseProduct() {
        WarehouseDO wh = new WarehouseDO();
        wh.setId(WAREHOUSE_ID);
        wh.setType("PRODUCT");
        when(warehouseMapper.selectById(eq(WAREHOUSE_ID))).thenReturn(wh);
        doAnswer(invocation -> {
            InventoryCheckDO check = invocation.getArgument(0);
            check.setId(500L);
            return 1;
        }).when(checkMapper).insert(any(InventoryCheckDO.class));
    }

    private InventoryCheckDO buildCheck(String status) {
        InventoryCheckDO check = new InventoryCheckDO();
        check.setId(500L);
        check.setCheckNo("TEST-CHECK-001");
        check.setWarehouseId(WAREHOUSE_ID);
        check.setStatus(status);
        return check;
    }

    private InventoryCheckItemDO buildItem(BigDecimal actualQty) {
        InventoryCheckItemDO item = new InventoryCheckItemDO();
        item.setId(1L);
        item.setCheckId(500L);
        item.setProductId(randomLongId());
        item.setBatchId(randomLongId());
        item.setLocationId(0L);
        item.setActualQuantity(actualQty);
        return item;
    }

    private void mockConfirmStatusUpdate() {
        doReturn(1).when(checkMapper).updateByIdAndStatus(eq(500L), eq("DRAFT"), any(InventoryCheckDO.class));
    }

    private void mockCancelStatusUpdate() {
        doReturn(1).when(checkMapper).updateByIdAndStatus(eq(500L), eq("CONFIRMED"), any(InventoryCheckDO.class));
    }

    // ==================== create 校验 ====================

    @Test
    public void testCreateCheck_warehouseNotProduct() {
        // 场景：盘点仓库非 PRODUCT，预期抛 CHECK_WAREHOUSE_NOT_PRODUCT (109)
        mockBasicExists();
        WarehouseDO wh = new WarehouseDO();
        wh.setId(WAREHOUSE_ID);
        wh.setType("RAW");
        when(warehouseMapper.selectById(eq(WAREHOUSE_ID))).thenReturn(wh);

        InventoryCheckSaveReqVO reqVO = buildValidReqVO();

        assertServiceException(() -> checkService.createCheck(reqVO), CHECK_WAREHOUSE_NOT_PRODUCT);
    }

    @Test
    public void testCreateCheck_warehouseNotExists() {
        // 场景：盘点仓库不存在，预期抛 WAREHOUSE_NOT_EXISTS (009)
        mockBasicExists();
        when(warehouseMapper.selectById(eq(WAREHOUSE_ID))).thenReturn(null);

        InventoryCheckSaveReqVO reqVO = buildValidReqVO();

        assertServiceException(() -> checkService.createCheck(reqVO), WAREHOUSE_NOT_EXISTS);
    }

    @Test
    public void testCreateCheck_locationMismatch() {
        // 场景：库位不属于盘点仓库，预期抛 LOCATION_WAREHOUSE_MISMATCH (045)
        mockBasicExists();
        mockWarehouseProduct();
        WarehouseLocationDO loc = new WarehouseLocationDO();
        loc.setId(300L);
        loc.setWarehouseId(999L);
        when(warehouseLocationMapper.selectById(eq(300L))).thenReturn(loc);

        InventoryCheckSaveReqVO reqVO = buildValidReqVO();
        reqVO.getItems().get(0).setLocationId(300L);

        assertServiceException(() -> checkService.createCheck(reqVO), LOCATION_WAREHOUSE_MISMATCH);
    }

    @Test
    public void testCreateCheck_locationNotExists() {
        // 场景：库位不存在，预期抛 LOCATION_NOT_EXISTS (044)
        mockBasicExists();
        mockWarehouseProduct();
        when(warehouseLocationMapper.selectById(eq(300L))).thenReturn(null);

        InventoryCheckSaveReqVO reqVO = buildValidReqVO();
        reqVO.getItems().get(0).setLocationId(300L);

        assertServiceException(() -> checkService.createCheck(reqVO), LOCATION_NOT_EXISTS);
    }

    @Test
    public void testCreateCheck_actualQuantityNegative() {
        // 场景：实盘数量为负，预期抛 CHECK_ACTUAL_QUANTITY_INVALID (108)
        mockBasicExists();
        mockWarehouseProduct();

        InventoryCheckSaveReqVO reqVO = buildValidReqVO();
        reqVO.getItems().get(0).setActualQuantity(new BigDecimal("-1"));

        assertServiceException(() -> checkService.createCheck(reqVO), CHECK_ACTUAL_QUANTITY_INVALID);
    }

    @Test
    public void testCreateCheck_itemDuplicate() {
        // 场景：同单同产品+批次+库位重复，预期抛 CHECK_ITEM_DUPLICATE (113)
        mockBasicExists();
        mockWarehouseProduct();

        InventoryCheckSaveReqVO reqVO = buildValidReqVO();
        InventoryCheckItemSaveReqVO dup = new InventoryCheckItemSaveReqVO();
        dup.setProductId(reqVO.getItems().get(0).getProductId());
        dup.setBatchId(reqVO.getItems().get(0).getBatchId());
        dup.setLocationId(0L);
        dup.setActualQuantity(new BigDecimal("50.000"));
        reqVO.setItems(Arrays.asList(reqVO.getItems().get(0), dup));

        assertServiceException(() -> checkService.createCheck(reqVO), CHECK_ITEM_DUPLICATE);
    }

    @Test
    public void testCreateCheck_productCategoryNotFinished() {
        // 场景：产品分类非 FINISHED，预期抛 PRODUCT_CATEGORY_NOT_ALLOWED (051)（INV-24）
        mockBasicExists();
        mockWarehouseProduct();
        doThrow(exception(PRODUCT_CATEGORY_NOT_ALLOWED))
                .when(productService).validateProductCategories(any(), any());

        InventoryCheckSaveReqVO reqVO = buildValidReqVO();

        assertServiceException(() -> checkService.createCheck(reqVO), PRODUCT_CATEGORY_NOT_ALLOWED);
    }

    @Test
    public void testCreateCheck_checkNoDuplicate() {
        // 场景：盘点单号已存在（含已删除），预期抛 CHECK_NO_DUPLICATE (104)
        mockBasicExists();
        mockWarehouseProduct();
        InventoryCheckDO exist = new InventoryCheckDO();
        exist.setId(999L);
        exist.setCheckNo("TEST-CHECK-001");
        when(checkMapper.selectByCheckNoIncludeDeleted("TEST-CHECK-001")).thenReturn(exist);

        InventoryCheckSaveReqVO reqVO = buildValidReqVO();

        assertServiceException(() -> checkService.createCheck(reqVO), CHECK_NO_DUPLICATE);
    }

    @Test
    public void testCreateCheck_success() {
        // 场景：合法创建，预期成功，头+明细落库
        mockBasicExists();
        mockWarehouseProduct();

        InventoryCheckSaveReqVO reqVO = buildValidReqVO();

        Long id = checkService.createCheck(reqVO);

        assertNotNull(id);
        verify(checkMapper, times(1)).insert(any(InventoryCheckDO.class));
        verify(itemMapper, times(1)).insert(any(InventoryCheckItemDO.class));
    }

    // ==================== confirm：差异调整主路径 ====================

    @Test
    public void testConfirmCheck_success_positiveDiff_adjustAdd() {
        // 场景：正差异（实盘>账面），ADJUST 正数增加，快照 system_quantity + diff 回写
        InventoryCheckDO check = buildCheck("DRAFT");
        when(checkMapper.selectById(eq(500L))).thenReturn(check);
        InventoryCheckItemDO item = buildItem(new BigDecimal("105.000")); // 实盘 105
        when(itemMapper.selectListByCheckId(eq(500L))).thenReturn(Collections.singletonList(item));
        mockConfirmStatusUpdate();
        // 账面 100，diff=+5
        InventoryBalanceDO balance = new InventoryBalanceDO();
        balance.setQuantity(new BigDecimal("100.000"));
        when(inventoryBalanceMapper.selectByDims(any(), eq(item.getProductId()), eq(item.getBatchId()),
                eq(WAREHOUSE_ID), eq(0L))).thenReturn(balance);
        InventoryBalanceDO balanceAfter = new InventoryBalanceDO();
        when(inventoryService.change(any(InventoryChangeReqVO.class))).thenReturn(balanceAfter);

        checkService.confirmCheck(500L);

        // 验证快照与差异回写
        ArgumentCaptor<InventoryCheckItemDO> itemCaptor = ArgumentCaptor.forClass(InventoryCheckItemDO.class);
        verify(itemMapper).updateById(itemCaptor.capture());
        InventoryCheckItemDO updated = itemCaptor.getValue();
        assertEquals(new BigDecimal("100.000"), updated.getSystemQuantity());
        assertEquals(new BigDecimal("5.000"), updated.getDiffQuantity());
        // 验证 ADJUST 正数增加
        ArgumentCaptor<InventoryChangeReqVO> captor = ArgumentCaptor.forClass(InventoryChangeReqVO.class);
        verify(inventoryService, times(1)).change(captor.capture());
        InventoryChangeReqVO change = captor.getValue();
        assertEquals("ADJUST", change.getTransactionType());
        assertEquals(new BigDecimal("5.000"), change.getQuantity());
        assertEquals(WAREHOUSE_ID, change.getWarehouseId());
        assertEquals("INVENTORY_CHECK", change.getBizType());
        assertEquals(500L, change.getSourceId());
    }

    @Test
    public void testConfirmCheck_success_negativeDiff_adjustDeduct() {
        // 场景：负差异（实盘<账面），ADJUST 负数行锁扣减，快照 + diff 回写
        InventoryCheckDO check = buildCheck("DRAFT");
        when(checkMapper.selectById(eq(500L))).thenReturn(check);
        InventoryCheckItemDO item = buildItem(new BigDecimal("95.000")); // 实盘 95
        when(itemMapper.selectListByCheckId(eq(500L))).thenReturn(Collections.singletonList(item));
        mockConfirmStatusUpdate();
        // 账面 100，diff=-5
        InventoryBalanceDO balance = new InventoryBalanceDO();
        balance.setQuantity(new BigDecimal("100.000"));
        when(inventoryBalanceMapper.selectByDims(any(), eq(item.getProductId()), eq(item.getBatchId()),
                eq(WAREHOUSE_ID), eq(0L))).thenReturn(balance);
        InventoryBalanceDO balanceAfter = new InventoryBalanceDO();
        when(inventoryService.change(any(InventoryChangeReqVO.class))).thenReturn(balanceAfter);

        checkService.confirmCheck(500L);

        // 验证快照与差异回写
        ArgumentCaptor<InventoryCheckItemDO> itemCaptor = ArgumentCaptor.forClass(InventoryCheckItemDO.class);
        verify(itemMapper).updateById(itemCaptor.capture());
        InventoryCheckItemDO updated = itemCaptor.getValue();
        assertEquals(new BigDecimal("100.000"), updated.getSystemQuantity());
        assertEquals(new BigDecimal("-5.000"), updated.getDiffQuantity());
        // 验证 ADJUST 负数扣减
        ArgumentCaptor<InventoryChangeReqVO> captor = ArgumentCaptor.forClass(InventoryChangeReqVO.class);
        verify(inventoryService, times(1)).change(captor.capture());
        InventoryChangeReqVO change = captor.getValue();
        assertEquals("ADJUST", change.getTransactionType());
        assertEquals(new BigDecimal("-5.000"), change.getQuantity());
    }

    @Test
    public void testConfirmCheck_noDiff_noChange() {
        // 场景：实盘=账面，diff=0，不产生 ADJUST 流水，仅回写快照
        InventoryCheckDO check = buildCheck("DRAFT");
        when(checkMapper.selectById(eq(500L))).thenReturn(check);
        InventoryCheckItemDO item = buildItem(new BigDecimal("100.000")); // 实盘=账面
        when(itemMapper.selectListByCheckId(eq(500L))).thenReturn(Collections.singletonList(item));
        mockConfirmStatusUpdate();
        InventoryBalanceDO balance = new InventoryBalanceDO();
        balance.setQuantity(new BigDecimal("100.000"));
        when(inventoryBalanceMapper.selectByDims(any(), eq(item.getProductId()), eq(item.getBatchId()),
                eq(WAREHOUSE_ID), eq(0L))).thenReturn(balance);

        checkService.confirmCheck(500L);

        // 验证快照回写，diff=0
        ArgumentCaptor<InventoryCheckItemDO> itemCaptor = ArgumentCaptor.forClass(InventoryCheckItemDO.class);
        verify(itemMapper).updateById(itemCaptor.capture());
        assertEquals(new BigDecimal("0.000"), itemCaptor.getValue().getDiffQuantity());
        // diff=0 不调 change
        verify(inventoryService, never()).change(any(InventoryChangeReqVO.class));
    }

    @Test
    public void testConfirmCheck_balanceNotExists_systemZero() {
        // 场景：余额行不存在（无库存），system_quantity=0，实盘>0 则 diff=实盘（正差异增加）
        InventoryCheckDO check = buildCheck("DRAFT");
        when(checkMapper.selectById(eq(500L))).thenReturn(check);
        InventoryCheckItemDO item = buildItem(new BigDecimal("10.000"));
        when(itemMapper.selectListByCheckId(eq(500L))).thenReturn(Collections.singletonList(item));
        mockConfirmStatusUpdate();
        when(inventoryBalanceMapper.selectByDims(any(), eq(item.getProductId()), eq(item.getBatchId()),
                eq(WAREHOUSE_ID), eq(0L))).thenReturn(null);
        InventoryBalanceDO balanceAfter = new InventoryBalanceDO();
        when(inventoryService.change(any(InventoryChangeReqVO.class))).thenReturn(balanceAfter);

        checkService.confirmCheck(500L);

        ArgumentCaptor<InventoryCheckItemDO> itemCaptor = ArgumentCaptor.forClass(InventoryCheckItemDO.class);
        verify(itemMapper).updateById(itemCaptor.capture());
        assertEquals(BigDecimal.ZERO, itemCaptor.getValue().getSystemQuantity());
        assertEquals(new BigDecimal("10.000"), itemCaptor.getValue().getDiffQuantity());
        verify(inventoryService, times(1)).change(any(InventoryChangeReqVO.class));
    }

    @Test
    public void testConfirmCheck_statusInvalid() {
        // 场景：非草稿状态不可确认，预期抛 CHECK_STATUS_INVALID (105)（INV-9）
        when(checkMapper.selectById(eq(500L))).thenReturn(buildCheck("CONFIRMED"));

        assertServiceException(() -> checkService.confirmCheck(500L), CHECK_STATUS_INVALID);
    }

    @Test
    public void testConfirmCheck_itemEmpty() {
        // 场景：明细为空，预期抛 CHECK_ITEM_EMPTY (107)
        when(checkMapper.selectById(eq(500L))).thenReturn(buildCheck("DRAFT"));
        when(itemMapper.selectListByCheckId(eq(500L))).thenReturn(Collections.emptyList());

        assertServiceException(() -> checkService.confirmCheck(500L), CHECK_ITEM_EMPTY);
    }

    @Test
    public void testConfirmCheck_statusChanged() {
        // 场景：乐观并发失败（状态已被并发变更），预期抛 CHECK_STATUS_CHANGED (106)
        when(checkMapper.selectById(eq(500L))).thenReturn(buildCheck("DRAFT"));
        when(itemMapper.selectListByCheckId(eq(500L))).thenReturn(Collections.singletonList(buildItem(new BigDecimal("10.000"))));
        doReturn(0).when(checkMapper).updateByIdAndStatus(eq(500L), eq("DRAFT"), any(InventoryCheckDO.class));

        assertServiceException(() -> checkService.confirmCheck(500L), CHECK_STATUS_CHANGED);
        // 状态更新失败，不应写任何库存变动
        verify(inventoryService, never()).change(any(InventoryChangeReqVO.class));
    }

    @Test
    public void testConfirmCheck_inv9_negativeDiffInsufficient_rollbackNoSwallow() {
        // 场景：INV-9 盘点差异调整——负差异 change 失败（余额不足），
        // 验证异常不被吞、向上传播（@Transactional 据此整体回滚，已调整明细不留流水）
        InventoryCheckDO check = buildCheck("DRAFT");
        when(checkMapper.selectById(eq(500L))).thenReturn(check);
        InventoryCheckItemDO item = buildItem(new BigDecimal("95.000")); // 实盘 95，账面 100，diff=-5
        when(itemMapper.selectListByCheckId(eq(500L))).thenReturn(Collections.singletonList(item));
        mockConfirmStatusUpdate();
        InventoryBalanceDO balance = new InventoryBalanceDO();
        balance.setQuantity(new BigDecimal("100.000"));
        when(inventoryBalanceMapper.selectByDims(any(), eq(item.getProductId()), eq(item.getBatchId()),
                eq(WAREHOUSE_ID), eq(0L))).thenReturn(balance);
        // 负差异 change 抛库存不足（行锁条件扣减失败）
        when(inventoryService.change(any(InventoryChangeReqVO.class)))
                .thenThrow(exception(INVENTORY_INSUFFICIENT_STOCK));

        assertServiceException(() -> checkService.confirmCheck(500L), INVENTORY_INSUFFICIENT_STOCK);
        // change 被调用过（证明执行到调整），但异常传播未被吞，事务将回滚
        verify(inventoryService, times(1)).change(any(InventoryChangeReqVO.class));
    }

    // ==================== cancel：反向冲回 ====================

    @Test
    public void testCancelCheck_success_positiveDiff_reverseDeduct() {
        // 场景：正差异（diff=+5，confirm 时增加），cancel 反向 ADJUST -5 冲回
        InventoryCheckDO check = buildCheck("CONFIRMED");
        when(checkMapper.selectById(eq(500L))).thenReturn(check);
        InventoryCheckItemDO item = buildItem(new BigDecimal("105.000"));
        item.setSystemQuantity(new BigDecimal("100.000"));
        item.setDiffQuantity(new BigDecimal("5.000"));
        when(itemMapper.selectListByCheckId(eq(500L))).thenReturn(Collections.singletonList(item));
        mockCancelStatusUpdate();
        InventoryBalanceDO balanceAfter = new InventoryBalanceDO();
        when(inventoryService.change(any(InventoryChangeReqVO.class))).thenReturn(balanceAfter);

        checkService.cancelCheck(500L, "误操作");

        ArgumentCaptor<InventoryChangeReqVO> captor = ArgumentCaptor.forClass(InventoryChangeReqVO.class);
        verify(inventoryService, times(1)).change(captor.capture());
        InventoryChangeReqVO change = captor.getValue();
        assertEquals("ADJUST", change.getTransactionType());
        assertEquals(new BigDecimal("-5.000"), change.getQuantity()); // 反向 -diff
        assertEquals("INVENTORY_CHECK_CANCEL", change.getBizType());
        verify(checkMapper).updateByIdAndStatus(eq(500L), eq("CONFIRMED"), any(InventoryCheckDO.class));
    }

    @Test
    public void testCancelCheck_success_negativeDiff_reverseAdd() {
        // 场景：负差异（diff=-5，confirm 时扣减），cancel 反向 ADJUST +5 回补
        InventoryCheckDO check = buildCheck("CONFIRMED");
        when(checkMapper.selectById(eq(500L))).thenReturn(check);
        InventoryCheckItemDO item = buildItem(new BigDecimal("95.000"));
        item.setSystemQuantity(new BigDecimal("100.000"));
        item.setDiffQuantity(new BigDecimal("-5.000"));
        when(itemMapper.selectListByCheckId(eq(500L))).thenReturn(Collections.singletonList(item));
        mockCancelStatusUpdate();
        InventoryBalanceDO balanceAfter = new InventoryBalanceDO();
        when(inventoryService.change(any(InventoryChangeReqVO.class))).thenReturn(balanceAfter);

        checkService.cancelCheck(500L, "误操作");

        ArgumentCaptor<InventoryChangeReqVO> captor = ArgumentCaptor.forClass(InventoryChangeReqVO.class);
        verify(inventoryService, times(1)).change(captor.capture());
        assertEquals("ADJUST", captor.getValue().getTransactionType());
        assertEquals(new BigDecimal("5.000"), captor.getValue().getQuantity()); // 反向 -(-5)=+5
    }

    @Test
    public void testCancelCheck_noDiff_noChange() {
        // 场景：diff=0，cancel 不产生 ADJUST 流水
        InventoryCheckDO check = buildCheck("CONFIRMED");
        when(checkMapper.selectById(eq(500L))).thenReturn(check);
        InventoryCheckItemDO item = buildItem(new BigDecimal("100.000"));
        item.setDiffQuantity(BigDecimal.ZERO);
        when(itemMapper.selectListByCheckId(eq(500L))).thenReturn(Collections.singletonList(item));
        mockCancelStatusUpdate();

        checkService.cancelCheck(500L, "误操作");

        verify(inventoryService, never()).change(any(InventoryChangeReqVO.class));
    }

    @Test
    public void testCancelCheck_statusInvalid() {
        // 场景：非已确认状态不可反确认，预期抛 CHECK_STATUS_INVALID (105)
        when(checkMapper.selectById(eq(500L))).thenReturn(buildCheck("DRAFT"));

        assertServiceException(() -> checkService.cancelCheck(500L, "x"), CHECK_STATUS_INVALID);
    }

    @Test
    public void testCancelCheck_statusChanged() {
        // 场景：乐观并发失败，预期抛 CHECK_STATUS_CHANGED (106)
        when(checkMapper.selectById(eq(500L))).thenReturn(buildCheck("CONFIRMED"));
        when(itemMapper.selectListByCheckId(eq(500L))).thenReturn(Collections.singletonList(buildItem(new BigDecimal("10.000"))));
        doReturn(0).when(checkMapper).updateByIdAndStatus(eq(500L), eq("CONFIRMED"), any(InventoryCheckDO.class));

        assertServiceException(() -> checkService.cancelCheck(500L, "x"), CHECK_STATUS_CHANGED);
        verify(inventoryService, never()).change(any(InventoryChangeReqVO.class));
    }

    // ==================== INV-9：已确认不可改/删 ====================

    @Test
    public void testUpdateCheck_confirmedNotAllowed() {
        // 场景：已确认不可直接改，预期抛 CHECK_STATUS_INVALID (105)
        when(checkMapper.selectById(eq(500L))).thenReturn(buildCheck("CONFIRMED"));

        InventoryCheckSaveReqVO reqVO = buildValidReqVO();
        reqVO.setId(500L);

        assertServiceException(() -> checkService.updateCheck(reqVO), CHECK_STATUS_INVALID);
    }

    @Test
    public void testDeleteCheck_confirmedNotAllowed() {
        // 场景：已确认不可直接删，预期抛 CHECK_STATUS_INVALID (105)
        when(checkMapper.selectById(eq(500L))).thenReturn(buildCheck("CONFIRMED"));

        assertServiceException(() -> checkService.deleteCheck(500L), CHECK_STATUS_INVALID);
    }

    @Test
    public void testDeleteCheck_draftAllowed() {
        // 场景：草稿可删，头+明细删除
        when(checkMapper.selectById(eq(500L))).thenReturn(buildCheck("DRAFT"));

        checkService.deleteCheck(500L);

        verify(checkMapper).deleteById(500L);
        verify(itemMapper).deleteByCheckId(500L);
    }

}
