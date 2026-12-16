package cn.iocoder.yudao.module.fruit.service.sales;

import cn.iocoder.yudao.framework.test.core.ut.BaseDbUnitTest;
import cn.iocoder.yudao.module.fruit.controller.admin.inventory.vo.InventoryChangeReqVO;
import cn.iocoder.yudao.module.fruit.controller.admin.sales.vo.returns.SalesReturnItemSaveReqVO;
import cn.iocoder.yudao.module.fruit.controller.admin.sales.vo.returns.SalesReturnSaveReqVO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.customer.CustomerDO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.sales.AccountsReceivableDO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.sales.SalesDeliveryDO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.sales.SalesDeliveryItemDO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.sales.SalesReturnDO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.sales.SalesReturnItemDO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.warehouse.WarehouseDO;
import cn.iocoder.yudao.module.fruit.dal.mysql.customer.CustomerMapper;
import cn.iocoder.yudao.module.fruit.dal.mysql.sales.AccountsReceivableMapper;
import cn.iocoder.yudao.module.fruit.dal.mysql.sales.SalesDeliveryItemMapper;
import cn.iocoder.yudao.module.fruit.dal.mysql.sales.SalesDeliveryMapper;
import cn.iocoder.yudao.module.fruit.dal.mysql.sales.SalesReturnItemMapper;
import cn.iocoder.yudao.module.fruit.dal.mysql.sales.SalesReturnMapper;
import cn.iocoder.yudao.module.fruit.dal.mysql.warehouse.WarehouseMapper;
import cn.iocoder.yudao.module.fruit.service.coderule.CodeRuleService;
import cn.iocoder.yudao.module.fruit.service.inventory.InventoryService;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import static cn.iocoder.yudao.framework.test.core.util.AssertUtils.assertServiceException;
import static cn.iocoder.yudao.framework.test.core.util.RandomUtils.randomLongId;
import static cn.iocoder.yudao.module.fruit.enums.ErrorCodeConstants.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

/**
 * {@link SalesReturnServiceImpl} 的单元测试类（BE-6.6）
 *
 * <p>覆盖 INV-11：退货库存回流 IN 流水 + 应收 adjusted_amount 调整，不改原发货单。
 *
 * @author backend-dev
 */
@Import(SalesReturnServiceImpl.class)
public class SalesReturnServiceImplTest extends BaseDbUnitTest {

    @Resource
    private SalesReturnServiceImpl returnService;

    @MockBean
    private SalesReturnMapper returnMapper;
    @MockBean
    private SalesReturnItemMapper itemMapper;
    @MockBean
    private SalesDeliveryMapper deliveryMapper;
    @MockBean
    private SalesDeliveryItemMapper deliveryItemMapper;
    @MockBean
    private AccountsReceivableMapper arMapper;
    @MockBean
    private CustomerMapper customerMapper;
    @MockBean
    private CodeRuleService codeRuleService;
    @MockBean
    private WarehouseMapper warehouseMapper;
    @MockBean
    private InventoryService inventoryService;

    private final Long returnId = 800L;
    private final Long deliveryId = 700L;
    private final Long productId = randomLongId();
    private final Long warehouseId = 100L;
    private final Long customerId = randomLongId();

    private SalesReturnSaveReqVO buildValidReqVO() {
        SalesReturnSaveReqVO reqVO = new SalesReturnSaveReqVO();
        reqVO.setReturnNo("RT-TEST-001");
        reqVO.setCustomerId(customerId);
        reqVO.setDeliveryId(deliveryId);
        reqVO.setWarehouseId(warehouseId);
        reqVO.setLocationId(0L);
        reqVO.setReturnTime(LocalDateTime.now());

        SalesReturnItemSaveReqVO item = new SalesReturnItemSaveReqVO();
        item.setProductId(productId);
        item.setBatchId(3072L);
        item.setQuantity(new BigDecimal("50.000"));
        reqVO.setItems(Collections.singletonList(item));
        return reqVO;
    }

    private void mockConfirmedDelivery() {
        SalesDeliveryDO delivery = new SalesDeliveryDO();
        delivery.setId(deliveryId);
        delivery.setCustomerId(customerId); // M-3：与退货单客户对齐
        delivery.setStatus("CONFIRMED");
        when(deliveryMapper.selectById(deliveryId)).thenReturn(delivery);
    }

    private void mockProductWarehouse() {
        when(warehouseMapper.selectById(warehouseId)).thenReturn(new WarehouseDO() {{ setType("PRODUCT"); }});
        when(customerMapper.selectById(any())).thenReturn(new CustomerDO());
        when(codeRuleService.createCodeUnique(any(), any())).thenReturn("RT-TEST-001");
        when(returnMapper.selectByReturnNoIncludeDeleted(any())).thenReturn(null);
    }

    // ==================== create 校验 ====================

    @Test
    public void testCreateReturn_deliveryNotConfirmed() {
        SalesDeliveryDO delivery = new SalesDeliveryDO();
        delivery.setId(deliveryId);
        delivery.setStatus("DRAFT");
        when(deliveryMapper.selectById(deliveryId)).thenReturn(delivery);

        assertServiceException(() -> returnService.createReturn(buildValidReqVO()),
                SALES_RETURN_DELIVERY_NOT_CONFIRMED);
    }

    @Test
    public void testCreateReturn_warehouseNotProduct() {
        mockConfirmedDelivery();
        WarehouseDO raw = new WarehouseDO();
        raw.setType("RAW");
        when(warehouseMapper.selectById(warehouseId)).thenReturn(raw);
        when(customerMapper.selectById(any())).thenReturn(new CustomerDO());
        when(codeRuleService.createCodeUnique(any(), any())).thenReturn("RT-TEST-001");
        when(returnMapper.selectByReturnNoIncludeDeleted(any())).thenReturn(null);

        assertServiceException(() -> returnService.createReturn(buildValidReqVO()),
                SALES_RETURN_WAREHOUSE_NOT_PRODUCT);
    }

    // ==================== confirm 核心（INV-11） ====================

    private void mockConfirmReturn(BigDecimal deliveredQty) {
        SalesReturnDO returnDO = new SalesReturnDO();
        returnDO.setId(returnId);
        returnDO.setDeliveryId(deliveryId);
        returnDO.setWarehouseId(warehouseId);
        returnDO.setLocationId(0L);
        returnDO.setStatus("DRAFT");
        when(returnMapper.selectById(returnId)).thenReturn(returnDO);

        SalesDeliveryDO delivery = new SalesDeliveryDO();
        delivery.setId(deliveryId);
        delivery.setCustomerId(customerId); // M-3：客户对齐
        delivery.setStatus("CONFIRMED");
        when(deliveryMapper.selectById(deliveryId)).thenReturn(delivery);

        SalesReturnItemDO item = new SalesReturnItemDO();
        item.setId(1L);
        item.setProductId(productId);
        item.setBatchId(3072L);
        item.setQuantity(new BigDecimal("50.000"));
        item.setUnitPrice(new BigDecimal("12.5000"));
        item.setAmount(new BigDecimal("625.00"));
        when(itemMapper.selectListByReturnId(returnId)).thenReturn(Collections.singletonList(item));

        // 原发货明细：已发数量
        SalesDeliveryItemDO di = new SalesDeliveryItemDO();
        di.setProductId(productId);
        di.setQuantity(deliveredQty);
        when(deliveryItemMapper.selectListByDeliveryId(deliveryId)).thenReturn(Collections.singletonList(di));

        // 已确认退货累计（默认空）
        when(itemMapper.sumConfirmedReturnedQuantityByDeliveryId(deliveryId)).thenReturn(Collections.emptyList());

        when(returnMapper.updateByIdAndStatus(eq(returnId), eq("DRAFT"), any())).thenReturn(1);
    }

    @Test
    public void testConfirmReturn_success() {
        mockConfirmReturn(new BigDecimal("100.000"));
        AccountsReceivableDO ar = new AccountsReceivableDO();
        ar.setId(900L);
        when(arMapper.selectByDeliveryId(deliveryId)).thenReturn(ar);
        // M-2：条件 UPDATE 影响行数 1（累计调整不超 original）
        when(arMapper.increaseAdjustedAmount(eq(900L), any())).thenReturn(1);

        returnService.confirmReturn(returnId);

        // 验证库存回流 change(IN 正数)（INV-11）
        ArgumentCaptor<InventoryChangeReqVO> changeCaptor = ArgumentCaptor.forClass(InventoryChangeReqVO.class);
        verify(inventoryService).change(changeCaptor.capture());
        assertEquals("IN", changeCaptor.getValue().getTransactionType());
        assertEquals("SALES_RETURN_IN", changeCaptor.getValue().getBizType());
        assertEquals("SALES_RETURN", changeCaptor.getValue().getSourceType());
        assertEquals(0, new BigDecimal("50.000").compareTo(changeCaptor.getValue().getQuantity()));

        // 验证应收 adjusted_amount 调整 + 重算 balance
        verify(arMapper).increaseAdjustedAmount(eq(900L), eq(new BigDecimal("625.00")));
        verify(arMapper).recalcBalanceAndStatus(900L);
    }

    @Test
    public void testConfirmReturn_overDelivered() {
        // 防超退：退货 50 > 原发货已发 30
        mockConfirmReturn(new BigDecimal("30.000"));

        assertServiceException(() -> returnService.confirmReturn(returnId),
                SALES_RETURN_OVER_DELIVERED);
    }

    @Test
    public void testConfirmReturn_cumulativeOverDelivered() {
        // H-3：已确认退货累计 60 + 本次 50 > 原发货已发 100，累计超退拒绝
        mockConfirmReturn(new BigDecimal("100.000"));
        Map<String, Object> confirmedRow = new HashMap<>();
        confirmedRow.put("productId", productId);
        confirmedRow.put("totalQuantity", new BigDecimal("60.000"));
        when(itemMapper.sumConfirmedReturnedQuantityByDeliveryId(deliveryId))
                .thenReturn(Collections.singletonList(confirmedRow));

        assertServiceException(() -> returnService.confirmReturn(returnId),
                SALES_RETURN_OVER_DELIVERED);
    }

    @Test
    public void testConfirmReturn_deliveryNotConfirmed() {
        mockConfirmReturn(new BigDecimal("100.000"));
        SalesDeliveryDO delivery = new SalesDeliveryDO();
        delivery.setId(deliveryId);
        delivery.setStatus("CANCELLED");
        when(deliveryMapper.selectById(deliveryId)).thenReturn(delivery);

        assertServiceException(() -> returnService.confirmReturn(returnId),
                SALES_RETURN_DELIVERY_NOT_CONFIRMED);
    }

    // ==================== cancel 核心 ====================

    @Test
    public void testCancelReturn_success() {
        SalesReturnDO returnDO = new SalesReturnDO();
        returnDO.setId(returnId);
        returnDO.setDeliveryId(deliveryId);
        returnDO.setWarehouseId(warehouseId);
        returnDO.setLocationId(0L);
        returnDO.setStatus("CONFIRMED");
        when(returnMapper.selectById(returnId)).thenReturn(returnDO);

        SalesReturnItemDO item = new SalesReturnItemDO();
        item.setId(1L);
        item.setProductId(productId);
        item.setBatchId(3072L);
        item.setQuantity(new BigDecimal("50.000"));
        item.setAmount(new BigDecimal("625.00"));
        when(itemMapper.selectListByReturnId(returnId)).thenReturn(Collections.singletonList(item));

        AccountsReceivableDO ar = new AccountsReceivableDO();
        ar.setId(900L);
        when(arMapper.selectByDeliveryId(deliveryId)).thenReturn(ar);

        when(returnMapper.updateByIdAndStatus(eq(returnId), eq("CONFIRMED"), any())).thenReturn(1);

        returnService.cancelReturn(returnId, "取消原因");

        // 冲回库存 change(ADJUST 负数)
        ArgumentCaptor<InventoryChangeReqVO> changeCaptor = ArgumentCaptor.forClass(InventoryChangeReqVO.class);
        verify(inventoryService).change(changeCaptor.capture());
        assertEquals("ADJUST", changeCaptor.getValue().getTransactionType());
        assertEquals(0, new BigDecimal("-50.000").compareTo(changeCaptor.getValue().getQuantity()));

        // 应收 adjusted_amount 负数冲回 + 重算
        verify(arMapper).increaseAdjustedAmount(eq(900L), eq(new BigDecimal("-625.00")));
        verify(arMapper).recalcBalanceAndStatus(900L);
    }

}
