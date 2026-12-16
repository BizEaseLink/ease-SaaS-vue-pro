package cn.iocoder.yudao.module.fruit.service.inventory;

import cn.iocoder.yudao.framework.test.core.ut.BaseDbUnitTest;
import cn.iocoder.yudao.module.fruit.controller.admin.inventory.vo.InventoryChangeReqVO;
import cn.iocoder.yudao.module.fruit.controller.admin.inventory.vo.transfer.InventoryTransferItemSaveReqVO;
import cn.iocoder.yudao.module.fruit.controller.admin.inventory.vo.transfer.InventoryTransferSaveReqVO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.inventory.InventoryBalanceDO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.inventory.transfer.InventoryTransferDO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.inventory.transfer.InventoryTransferItemDO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.location.WarehouseLocationDO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.warehouse.WarehouseDO;
import cn.iocoder.yudao.module.fruit.dal.mysql.inventory.transfer.InventoryTransferItemMapper;
import cn.iocoder.yudao.module.fruit.dal.mysql.inventory.transfer.InventoryTransferMapper;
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
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

/**
 * {@link InventoryTransferServiceImpl} 的单元测试类
 *
 * @author backend-dev
 */
@Import(InventoryTransferServiceImpl.class)
public class InventoryTransferServiceImplTest extends BaseDbUnitTest {

    @Resource
    private InventoryTransferServiceImpl transferService;

    @MockBean
    private InventoryTransferMapper transferMapper;
    @MockBean
    private InventoryTransferItemMapper itemMapper;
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

    private static final Long FROM_WAREHOUSE_ID = 100L;
    private static final Long TO_WAREHOUSE_ID = 200L;

    private InventoryTransferSaveReqVO buildValidReqVO() {
        InventoryTransferSaveReqVO reqVO = new InventoryTransferSaveReqVO();
        reqVO.setTransferNo("TEST-TRANSFER-001");
        reqVO.setFromWarehouseId(FROM_WAREHOUSE_ID);
        reqVO.setFromLocationId(0L);
        reqVO.setToWarehouseId(TO_WAREHOUSE_ID);
        reqVO.setToLocationId(0L);

        InventoryTransferItemSaveReqVO item = new InventoryTransferItemSaveReqVO();
        item.setProductId(randomLongId());
        item.setBatchId(randomLongId());
        item.setQuantity(new BigDecimal("100.000"));
        reqVO.setItems(Collections.singletonList(item));
        return reqVO;
    }

    private void mockBasicExists() {
        when(codeRuleService.createCodeUnique(any(), any())).thenReturn("TEST-TRANSFER-001");
        doNothing().when(productService).validateProductCategories(any(), any());
    }

    private void mockWarehousePair() {
        WarehouseDO from = new WarehouseDO();
        from.setId(FROM_WAREHOUSE_ID);
        from.setType("PRODUCT");
        WarehouseDO to = new WarehouseDO();
        to.setId(TO_WAREHOUSE_ID);
        to.setType("PRODUCT");
        when(warehouseMapper.selectById(eq(FROM_WAREHOUSE_ID))).thenReturn(from);
        when(warehouseMapper.selectById(eq(TO_WAREHOUSE_ID))).thenReturn(to);
        doAnswer(invocation -> {
            InventoryTransferDO transfer = invocation.getArgument(0);
            transfer.setId(500L);
            return 1;
        }).when(transferMapper).insert(any(InventoryTransferDO.class));
    }

    private InventoryTransferDO buildTransfer(String status) {
        InventoryTransferDO transfer = new InventoryTransferDO();
        transfer.setId(500L);
        transfer.setTransferNo("TEST-TRANSFER-001");
        transfer.setFromWarehouseId(FROM_WAREHOUSE_ID);
        transfer.setFromLocationId(0L);
        transfer.setToWarehouseId(TO_WAREHOUSE_ID);
        transfer.setToLocationId(0L);
        transfer.setStatus(status);
        return transfer;
    }

    private InventoryTransferItemDO buildItem() {
        InventoryTransferItemDO item = new InventoryTransferItemDO();
        item.setId(1L);
        item.setTransferId(500L);
        item.setProductId(randomLongId());
        item.setBatchId(randomLongId());
        item.setQuantity(new BigDecimal("100.000"));
        return item;
    }

    private void mockConfirmStatusUpdate() {
        doReturn(1).when(transferMapper).updateByIdAndStatus(eq(500L), eq("DRAFT"), any(InventoryTransferDO.class));
    }

    private void mockCancelStatusUpdate() {
        doReturn(1).when(transferMapper).updateByIdAndStatus(eq(500L), eq("CONFIRMED"), any(InventoryTransferDO.class));
    }

    // ==================== create 校验 ====================

    @Test
    public void testCreateTransfer_warehouseSame() {
        // 场景：调出仓库=调入仓库，预期抛 TRANSFER_WAREHOUSE_SAME (101)
        mockBasicExists();
        WarehouseDO wh = new WarehouseDO();
        wh.setId(100L);
        wh.setType("PRODUCT");
        when(warehouseMapper.selectById(eq(100L))).thenReturn(wh);

        InventoryTransferSaveReqVO reqVO = buildValidReqVO();
        reqVO.setToWarehouseId(100L); // 与调出相同

        assertServiceException(() -> transferService.createTransfer(reqVO), TRANSFER_WAREHOUSE_SAME);
    }

    @Test
    public void testCreateTransfer_fromWarehouseNotProduct() {
        // 场景：调出仓库非 PRODUCT 类型（如 RAW 原料库），预期抛 TRANSFER_WAREHOUSE_NOT_PRODUCT (114)（INV-22）
        mockBasicExists();
        WarehouseDO from = new WarehouseDO();
        from.setId(FROM_WAREHOUSE_ID);
        from.setType("RAW"); // 原料库，非产品库
        WarehouseDO to = new WarehouseDO();
        to.setId(TO_WAREHOUSE_ID);
        to.setType("PRODUCT");
        when(warehouseMapper.selectById(eq(FROM_WAREHOUSE_ID))).thenReturn(from);
        when(warehouseMapper.selectById(eq(TO_WAREHOUSE_ID))).thenReturn(to);

        assertServiceException(() -> transferService.createTransfer(buildValidReqVO()),
                TRANSFER_WAREHOUSE_NOT_PRODUCT);
    }

    @Test
    public void testCreateTransfer_toWarehouseNotProduct() {
        // 场景：调入仓库非 PRODUCT 类型（如 RAW 原料库），预期抛 TRANSFER_WAREHOUSE_NOT_PRODUCT (114)（INV-22）
        mockBasicExists();
        WarehouseDO from = new WarehouseDO();
        from.setId(FROM_WAREHOUSE_ID);
        from.setType("PRODUCT");
        WarehouseDO to = new WarehouseDO();
        to.setId(TO_WAREHOUSE_ID);
        to.setType("RAW"); // 原料库，非产品库
        when(warehouseMapper.selectById(eq(FROM_WAREHOUSE_ID))).thenReturn(from);
        when(warehouseMapper.selectById(eq(TO_WAREHOUSE_ID))).thenReturn(to);

        assertServiceException(() -> transferService.createTransfer(buildValidReqVO()),
                TRANSFER_WAREHOUSE_NOT_PRODUCT);
    }

    @Test
    public void testCreateTransfer_fromLocationMismatch() {
        // 场景：调出库位不属于调出仓库，预期抛 TRANSFER_LOCATION_WAREHOUSE_MISMATCH (102)
        mockBasicExists();
        mockWarehousePair();
        WarehouseLocationDO loc = new WarehouseLocationDO();
        loc.setId(300L);
        loc.setWarehouseId(999L); // 不属于调出仓库
        when(warehouseLocationMapper.selectById(eq(300L))).thenReturn(loc);

        InventoryTransferSaveReqVO reqVO = buildValidReqVO();
        reqVO.setFromLocationId(300L);

        assertServiceException(() -> transferService.createTransfer(reqVO), TRANSFER_LOCATION_WAREHOUSE_MISMATCH);
    }

    @Test
    public void testCreateTransfer_toLocationMismatch() {
        // 场景：调入库位不属于调入仓库，预期抛 TRANSFER_LOCATION_WAREHOUSE_MISMATCH (102)
        mockBasicExists();
        mockWarehousePair();
        WarehouseLocationDO loc = new WarehouseLocationDO();
        loc.setId(400L);
        loc.setWarehouseId(FROM_WAREHOUSE_ID); // 属于调出仓库，不属于调入仓库
        when(warehouseLocationMapper.selectById(eq(400L))).thenReturn(loc);

        InventoryTransferSaveReqVO reqVO = buildValidReqVO();
        reqVO.setToLocationId(400L);

        assertServiceException(() -> transferService.createTransfer(reqVO), TRANSFER_LOCATION_WAREHOUSE_MISMATCH);
    }

    @Test
    public void testCreateTransfer_fromLocationNotExists() {
        // 场景：调出库位不存在，预期抛 LOCATION_NOT_EXISTS (044)
        mockBasicExists();
        mockWarehousePair();
        when(warehouseLocationMapper.selectById(eq(300L))).thenReturn(null);

        InventoryTransferSaveReqVO reqVO = buildValidReqVO();
        reqVO.setFromLocationId(300L);

        assertServiceException(() -> transferService.createTransfer(reqVO), LOCATION_NOT_EXISTS);
    }

    @Test
    public void testCreateTransfer_quantityInvalid() {
        // 场景：调拨数量 <= 0，预期抛 TRANSFER_QUANTITY_INVALID (100)
        mockBasicExists();
        mockWarehousePair();

        InventoryTransferSaveReqVO reqVO = buildValidReqVO();
        reqVO.getItems().get(0).setQuantity(new BigDecimal("0"));

        assertServiceException(() -> transferService.createTransfer(reqVO), TRANSFER_QUANTITY_INVALID);
    }

    @Test
    public void testCreateTransfer_itemDuplicate() {
        // 场景：同单同产品+批次重复，预期抛 TRANSFER_ITEM_DUPLICATE (112)
        mockBasicExists();
        mockWarehousePair();

        InventoryTransferSaveReqVO reqVO = buildValidReqVO();
        InventoryTransferItemSaveReqVO dup = new InventoryTransferItemSaveReqVO();
        dup.setProductId(reqVO.getItems().get(0).getProductId());
        dup.setBatchId(reqVO.getItems().get(0).getBatchId());
        dup.setQuantity(new BigDecimal("50.000"));
        reqVO.setItems(Arrays.asList(reqVO.getItems().get(0), dup));

        assertServiceException(() -> transferService.createTransfer(reqVO), TRANSFER_ITEM_DUPLICATE);
    }

    @Test
    public void testCreateTransfer_productCategoryNotFinished() {
        // 场景：产品分类非 FINISHED，预期抛 PRODUCT_CATEGORY_NOT_ALLOWED (051)（INV-24）
        mockBasicExists();
        mockWarehousePair();
        doThrow(exception(PRODUCT_CATEGORY_NOT_ALLOWED))
                .when(productService).validateProductCategories(any(), any());

        InventoryTransferSaveReqVO reqVO = buildValidReqVO();

        assertServiceException(() -> transferService.createTransfer(reqVO), PRODUCT_CATEGORY_NOT_ALLOWED);
    }

    @Test
    public void testCreateTransfer_transferNoDuplicate() {
        // 场景：调拨单号已存在（含已删除），预期抛 TRANSFER_NO_DUPLICATE (096)
        mockBasicExists();
        mockWarehousePair();
        InventoryTransferDO exist = new InventoryTransferDO();
        exist.setId(999L);
        exist.setTransferNo("TEST-TRANSFER-001");
        when(transferMapper.selectByTransferNoIncludeDeleted("TEST-TRANSFER-001")).thenReturn(exist);

        InventoryTransferSaveReqVO reqVO = buildValidReqVO();

        assertServiceException(() -> transferService.createTransfer(reqVO), TRANSFER_NO_DUPLICATE);
    }

    @Test
    public void testCreateTransfer_success() {
        // 场景：合法创建，预期成功，头+明细落库
        mockBasicExists();
        mockWarehousePair();

        InventoryTransferSaveReqVO reqVO = buildValidReqVO();

        Long id = transferService.createTransfer(reqVO);

        assertNotNull(id);
        verify(transferMapper, times(1)).insert(any(InventoryTransferDO.class));
        verify(itemMapper, times(1)).insert(any(InventoryTransferItemDO.class));
    }

    // ==================== confirm ====================

    @Test
    public void testConfirmTransfer_success_sameTransactionBothChange() {
        // 场景：调拨确认主路径，同事务调出 TRANSFER_OUT + 调入 TRANSFER_IN，验证两组 change 均调用且符号正确
        InventoryTransferDO transfer = buildTransfer("DRAFT");
        when(transferMapper.selectById(eq(500L))).thenReturn(transfer);
        when(itemMapper.selectListByTransferId(eq(500L))).thenReturn(Collections.singletonList(buildItem()));
        mockConfirmStatusUpdate();
        InventoryBalanceDO balance = new InventoryBalanceDO();
        when(inventoryService.change(any(InventoryChangeReqVO.class))).thenReturn(balance);

        transferService.confirmTransfer(500L);

        // 验证调出 TRANSFER_OUT 负数 + 调入 TRANSFER_IN 正数，各调用一次
        ArgumentCaptor<InventoryChangeReqVO> captor = ArgumentCaptor.forClass(InventoryChangeReqVO.class);
        verify(inventoryService, times(2)).change(captor.capture());
        List<InventoryChangeReqVO> calls = captor.getAllValues();
        InventoryChangeReqVO out = calls.get(0);
        InventoryChangeReqVO in = calls.get(1);
        assertEquals(FROM_WAREHOUSE_ID, out.getWarehouseId());
        assertEquals("TRANSFER_OUT", out.getTransactionType());
        assertEquals(new BigDecimal("-100.000"), out.getQuantity());
        assertEquals(TO_WAREHOUSE_ID, in.getWarehouseId());
        assertEquals("TRANSFER_IN", in.getTransactionType());
        assertEquals(new BigDecimal("100.000"), in.getQuantity());
        // 调出先于调入（同事务顺序，INV-7 调出失败则调入不执行）
        InOrder inOrder = inOrder(inventoryService);
        inOrder.verify(inventoryService).change(out);
        inOrder.verify(inventoryService).change(in);
    }

    @Test
    public void testConfirmTransfer_statusInvalid() {
        // 场景：非草稿状态不可确认，预期抛 TRANSFER_STATUS_INVALID (097)（INV-9）
        when(transferMapper.selectById(eq(500L))).thenReturn(buildTransfer("CONFIRMED"));

        assertServiceException(() -> transferService.confirmTransfer(500L), TRANSFER_STATUS_INVALID);
    }

    @Test
    public void testConfirmTransfer_itemEmpty() {
        // 场景：明细为空，预期抛 TRANSFER_ITEM_EMPTY (099)
        when(transferMapper.selectById(eq(500L))).thenReturn(buildTransfer("DRAFT"));
        when(itemMapper.selectListByTransferId(eq(500L))).thenReturn(Collections.emptyList());

        assertServiceException(() -> transferService.confirmTransfer(500L), TRANSFER_ITEM_EMPTY);
    }

    @Test
    public void testConfirmTransfer_statusChanged() {
        // 场景：乐观并发失败（状态已被并发变更），预期抛 TRANSFER_STATUS_CHANGED (098)
        when(transferMapper.selectById(eq(500L))).thenReturn(buildTransfer("DRAFT"));
        when(itemMapper.selectListByTransferId(eq(500L))).thenReturn(Collections.singletonList(buildItem()));
        doReturn(0).when(transferMapper).updateByIdAndStatus(eq(500L), eq("DRAFT"), any(InventoryTransferDO.class));

        assertServiceException(() -> transferService.confirmTransfer(500L), TRANSFER_STATUS_CHANGED);
        // 状态更新失败，不应写任何库存变动
        verify(inventoryService, never()).change(any(InventoryChangeReqVO.class));
    }

    @Test
    public void testConfirmTransfer_inv7_inChangeFails_rollbackNoSwallow() {
        // 场景：INV-7 调拨同事务——调出 change 成功但调入 change 失败（调入侧异常），
        // 验证异常不被吞、向上传播（@Transactional 据此整体回滚，调出不留流水）
        InventoryTransferDO transfer = buildTransfer("DRAFT");
        when(transferMapper.selectById(eq(500L))).thenReturn(transfer);
        when(itemMapper.selectListByTransferId(eq(500L))).thenReturn(Collections.singletonList(buildItem()));
        mockConfirmStatusUpdate();
        InventoryBalanceDO balance = new InventoryBalanceDO();
        // 调出侧（fromWarehouse）成功，调入侧（toWarehouse）抛库存不足
        when(inventoryService.change(argThat(req -> req != null && FROM_WAREHOUSE_ID.equals(req.getWarehouseId()))))
                .thenReturn(balance);
        when(inventoryService.change(argThat(req -> req != null && TO_WAREHOUSE_ID.equals(req.getWarehouseId()))))
                .thenThrow(exception(INVENTORY_INSUFFICIENT_STOCK));

        assertServiceException(() -> transferService.confirmTransfer(500L), INVENTORY_INSUFFICIENT_STOCK);
        // 调出 change 被调用过（证明执行到调入前已发生），但异常传播未被吞，事务将回滚调出
        verify(inventoryService, times(1)).change(argThat(req -> req != null && FROM_WAREHOUSE_ID.equals(req.getWarehouseId())));
        verify(inventoryService, times(1)).change(argThat(req -> req != null && TO_WAREHOUSE_ID.equals(req.getWarehouseId())));
    }

    @Test
    public void testConfirmTransfer_outChangeFails_inChangeNotCalled() {
        // 场景：INV-7——调出 change 失败（余额不足），调入 change 不应执行（单边禁止）
        InventoryTransferDO transfer = buildTransfer("DRAFT");
        when(transferMapper.selectById(eq(500L))).thenReturn(transfer);
        when(itemMapper.selectListByTransferId(eq(500L))).thenReturn(Collections.singletonList(buildItem()));
        mockConfirmStatusUpdate();
        when(inventoryService.change(argThat(req -> req != null && FROM_WAREHOUSE_ID.equals(req.getWarehouseId()))))
                .thenThrow(exception(INVENTORY_INSUFFICIENT_STOCK));

        assertServiceException(() -> transferService.confirmTransfer(500L), INVENTORY_INSUFFICIENT_STOCK);
        // 调出失败后调入不应被调用
        verify(inventoryService, times(1)).change(any(InventoryChangeReqVO.class));
        verify(inventoryService, never()).change(argThat(req -> req != null && TO_WAREHOUSE_ID.equals(req.getWarehouseId())));
    }

    // ==================== cancel ====================

    @Test
    public void testCancelTransfer_success_adjustBothSide() {
        // 场景：反确认主路径，调出 ADJUST 正数回补 + 调入 ADJUST 负数冲回
        InventoryTransferDO transfer = buildTransfer("CONFIRMED");
        when(transferMapper.selectById(eq(500L))).thenReturn(transfer);
        when(itemMapper.selectListByTransferId(eq(500L))).thenReturn(Collections.singletonList(buildItem()));
        mockCancelStatusUpdate();
        InventoryBalanceDO balance = new InventoryBalanceDO();
        when(inventoryService.change(any(InventoryChangeReqVO.class))).thenReturn(balance);

        transferService.cancelTransfer(500L, "误操作");

        ArgumentCaptor<InventoryChangeReqVO> captor = ArgumentCaptor.forClass(InventoryChangeReqVO.class);
        verify(inventoryService, times(2)).change(captor.capture());
        List<InventoryChangeReqVO> calls = captor.getAllValues();
        // 调入侧先冲回（负数），调出侧后回补（正数）
        InventoryChangeReqVO in = calls.get(0);
        InventoryChangeReqVO out = calls.get(1);
        assertEquals(TO_WAREHOUSE_ID, in.getWarehouseId());
        assertEquals("ADJUST", in.getTransactionType());
        assertEquals(new BigDecimal("-100.000"), in.getQuantity());
        assertEquals(FROM_WAREHOUSE_ID, out.getWarehouseId());
        assertEquals("ADJUST", out.getTransactionType());
        assertEquals(new BigDecimal("100.000"), out.getQuantity());
        verify(transferMapper).updateByIdAndStatus(eq(500L), eq("CONFIRMED"), any(InventoryTransferDO.class));
    }

    @Test
    public void testCancelTransfer_statusInvalid() {
        // 场景：非已确认状态不可反确认，预期抛 TRANSFER_STATUS_INVALID (097)
        when(transferMapper.selectById(eq(500L))).thenReturn(buildTransfer("DRAFT"));

        assertServiceException(() -> transferService.cancelTransfer(500L, "x"), TRANSFER_STATUS_INVALID);
    }

    @Test
    public void testCancelTransfer_statusChanged() {
        // 场景：乐观并发失败，预期抛 TRANSFER_STATUS_CHANGED (098)
        when(transferMapper.selectById(eq(500L))).thenReturn(buildTransfer("CONFIRMED"));
        when(itemMapper.selectListByTransferId(eq(500L))).thenReturn(Collections.singletonList(buildItem()));
        doReturn(0).when(transferMapper).updateByIdAndStatus(eq(500L), eq("CONFIRMED"), any(InventoryTransferDO.class));

        assertServiceException(() -> transferService.cancelTransfer(500L, "x"), TRANSFER_STATUS_CHANGED);
        verify(inventoryService, never()).change(any(InventoryChangeReqVO.class));
    }

    // ==================== INV-9：已确认不可改/删 ====================

    @Test
    public void testUpdateTransfer_confirmedNotAllowed() {
        // 场景：已确认不可直接改，预期抛 TRANSFER_STATUS_INVALID (097)
        when(transferMapper.selectById(eq(500L))).thenReturn(buildTransfer("CONFIRMED"));

        InventoryTransferSaveReqVO reqVO = buildValidReqVO();
        reqVO.setId(500L);

        assertServiceException(() -> transferService.updateTransfer(reqVO), TRANSFER_STATUS_INVALID);
    }

    @Test
    public void testDeleteTransfer_confirmedNotAllowed() {
        // 场景：已确认不可直接删，预期抛 TRANSFER_STATUS_INVALID (097)
        when(transferMapper.selectById(eq(500L))).thenReturn(buildTransfer("CONFIRMED"));

        assertServiceException(() -> transferService.deleteTransfer(500L), TRANSFER_STATUS_INVALID);
    }

    @Test
    public void testDeleteTransfer_draftAllowed() {
        // 场景：草稿可删，头+明细删除
        when(transferMapper.selectById(eq(500L))).thenReturn(buildTransfer("DRAFT"));

        transferService.deleteTransfer(500L);

        verify(transferMapper).deleteById(500L);
        verify(itemMapper).deleteByTransferId(500L);
    }

}


