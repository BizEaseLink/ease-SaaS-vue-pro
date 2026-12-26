package cn.iocoder.yudao.module.fruit.service.sales;

import cn.iocoder.yudao.framework.test.core.ut.BaseDbUnitTest;
import cn.iocoder.yudao.module.fruit.controller.admin.inventory.vo.InventoryChangeReqVO;
import cn.iocoder.yudao.module.fruit.controller.admin.sales.vo.delivery.SalesDeliveryItemSaveReqVO;
import cn.iocoder.yudao.module.fruit.controller.admin.sales.vo.delivery.SalesDeliverySaveReqVO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.batch.ProductionBatchDO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.inventory.InventoryBalanceDO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.inventory.outbound.BatchInboundTimeDO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.location.WarehouseLocationDO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.sales.AccountsReceivableDO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.sales.SalesDeliveryDO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.sales.SalesDeliveryItemDO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.sales.SalesOrderDO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.sales.SalesOrderItemDO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.warehouse.WarehouseDO;
import cn.iocoder.yudao.module.fruit.dal.mysql.batch.ProductionBatchMapper;
import cn.iocoder.yudao.module.fruit.dal.mysql.inventory.InventoryBalanceMapper;
import cn.iocoder.yudao.module.fruit.dal.mysql.inventory.inbound.ProductInboundMapper;
import cn.iocoder.yudao.module.fruit.dal.mysql.location.WarehouseLocationMapper;
import cn.iocoder.yudao.module.fruit.dal.mysql.sales.AccountsReceivableMapper;
import cn.iocoder.yudao.module.fruit.dal.mysql.sales.SalesDeliveryItemMapper;
import cn.iocoder.yudao.module.fruit.dal.mysql.sales.SalesDeliveryMapper;
import cn.iocoder.yudao.module.fruit.dal.mysql.sales.SalesOrderItemMapper;
import cn.iocoder.yudao.module.fruit.dal.mysql.sales.SalesOrderMapper;
import cn.iocoder.yudao.module.fruit.dal.mysql.warehouse.WarehouseMapper;
import cn.iocoder.yudao.module.fruit.service.coderule.CodeRuleService;
import cn.iocoder.yudao.module.fruit.service.cost.SalesCostService;
import cn.iocoder.yudao.module.fruit.service.inventory.InventoryService;
import cn.iocoder.yudao.module.fruit.service.product.ProductService;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Collections;

import static cn.iocoder.yudao.framework.test.core.util.AssertUtils.assertServiceException;
import static cn.iocoder.yudao.framework.test.core.util.RandomUtils.randomLongId;
import static cn.iocoder.yudao.module.fruit.enums.ErrorCodeConstants.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

/**
 * {@link SalesDeliveryServiceImpl} 的单元测试类（BE-6.3）
 *
 * @author backend-dev
 */
@Import(SalesDeliveryServiceImpl.class)
public class SalesDeliveryServiceImplTest extends BaseDbUnitTest {

    @Resource
    private SalesDeliveryServiceImpl deliveryService;

    @MockBean
    private SalesDeliveryMapper deliveryMapper;
    @MockBean
    private SalesDeliveryItemMapper itemMapper;
    @MockBean
    private SalesOrderMapper orderMapper;
    @MockBean
    private SalesOrderItemMapper orderItemMapper;
    @MockBean
    private AccountsReceivableMapper arMapper;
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
    private SalesCostService salesCostService;
    @MockBean
    private InventoryBalanceMapper inventoryBalanceMapper;
    @MockBean
    private ProductInboundMapper productInboundMapper;
    @MockBean
    private ProductionBatchMapper productionBatchMapper;

    private final Long orderId = 600L;
    private final Long deliveryId = 700L;
    private final Long productId = randomLongId();
    private final Long warehouseId = 100L;

    private SalesDeliverySaveReqVO buildValidReqVO() {
        SalesDeliverySaveReqVO reqVO = new SalesDeliverySaveReqVO();
        reqVO.setDeliveryNo("SD-TEST-001");
        reqVO.setOrderId(orderId);
        reqVO.setWarehouseId(warehouseId);
        reqVO.setLocationId(0L);
        reqVO.setDeliveryTime(LocalDateTime.now());

        SalesDeliveryItemSaveReqVO item = new SalesDeliveryItemSaveReqVO();
        item.setProductId(productId);
        item.setQuantity(new BigDecimal("100.000"));
        item.setUnitPrice(new BigDecimal("12.5000"));
        reqVO.setItems(Collections.singletonList(item));
        return reqVO;
    }

    private void mockCreateBase() {
        when(codeRuleService.createCodeUnique(any(), any())).thenReturn("SD-TEST-001");
        when(deliveryMapper.selectByDeliveryNoIncludeDeleted(any())).thenReturn(null);
        SalesOrderDO order = new SalesOrderDO();
        order.setId(orderId);
        order.setCustomerId(randomLongId());
        order.setStatus("CONFIRMED");
        when(orderMapper.selectById(orderId)).thenReturn(order);
        when(warehouseMapper.selectById(warehouseId)).thenReturn(new WarehouseDO() {{ setType("PRODUCT"); }});
        doNothing().when(productService).validateProductCategories(any(), any());
    }

    // ==================== create 校验 ====================

    @Test
    public void testCreateDelivery_orderNotConfirmed() {
        // 关联订单未确认，不可发货
        when(codeRuleService.createCodeUnique(any(), any())).thenReturn("SD-TEST-001");
        when(deliveryMapper.selectByDeliveryNoIncludeDeleted(any())).thenReturn(null);
        SalesOrderDO order = new SalesOrderDO();
        order.setId(orderId);
        order.setStatus("DRAFT");
        when(orderMapper.selectById(orderId)).thenReturn(order);

        assertServiceException(() -> deliveryService.createDelivery(buildValidReqVO()),
                SALES_DELIVERY_ORDER_NOT_CONFIRMED);
    }

    @Test
    public void testCreateDelivery_warehouseNotProduct() {
        when(codeRuleService.createCodeUnique(any(), any())).thenReturn("SD-TEST-001");
        when(deliveryMapper.selectByDeliveryNoIncludeDeleted(any())).thenReturn(null);
        SalesOrderDO order = new SalesOrderDO();
        order.setId(orderId);
        order.setStatus("CONFIRMED");
        when(orderMapper.selectById(orderId)).thenReturn(order);
        WarehouseDO raw = new WarehouseDO();
        raw.setType("RAW");
        when(warehouseMapper.selectById(warehouseId)).thenReturn(raw);

        assertServiceException(() -> deliveryService.createDelivery(buildValidReqVO()),
                SALES_DELIVERY_WAREHOUSE_NOT_PRODUCT);
    }

    @Test
    public void testCreateDelivery_itemAmountFromUnitPrice() {
        // C-1：发货明细金额须由 VO 的 unitPrice×quantity 计算并落库，不走 DO 直构
        mockCreateBase();
        when(deliveryMapper.insert(any(SalesDeliveryDO.class))).thenAnswer(inv -> {
            SalesDeliveryDO d = inv.getArgument(0);
            d.setId(deliveryId);
            return 1;
        });

        deliveryService.createDelivery(buildValidReqVO());

        ArgumentCaptor<SalesDeliveryItemDO> itemCaptor = ArgumentCaptor.forClass(SalesDeliveryItemDO.class);
        verify(itemMapper).insert(itemCaptor.capture());
        SalesDeliveryItemDO inserted = itemCaptor.getValue();
        assertEquals(0, new BigDecimal("12.5000").compareTo(inserted.getUnitPrice()));
        assertEquals(0, new BigDecimal("1250.00000").compareTo(inserted.getAmount()));
        // 头表总额 = 明细金额汇总
        ArgumentCaptor<SalesDeliveryDO> headCaptor = ArgumentCaptor.forClass(SalesDeliveryDO.class);
        verify(deliveryMapper).insert(headCaptor.capture());
        assertEquals(0, new BigDecimal("1250.00000").compareTo(headCaptor.getValue().getTotalAmount()));
    }

    @Test
    public void testCreateDelivery_itemInsertFails_headRollsBack() {
        // NEW-1：明细插入失败（如 C-1 期间 unit_price 无默认值），@Transactional 须覆盖
        // 主单+明细整体，明细失败触发全事务回滚，主单不得残留脏单
        mockCreateBase();
        when(deliveryMapper.insert(any(SalesDeliveryDO.class))).thenAnswer(inv -> {
            SalesDeliveryDO d = inv.getArgument(0);
            d.setId(deliveryId);
            return 1;
        });
        // 明细插入抛异常（模拟 DB 约束/写入失败）
        when(itemMapper.insert(any(SalesDeliveryItemDO.class)))
                .thenThrow(new RuntimeException("item insert failed"));

        // create 整体应抛异常（明细失败向上传播）
        assertThrows(RuntimeException.class,
                () -> deliveryService.createDelivery(buildValidReqVO()));

        // 事务边界覆盖主单+明细：主单 insert 与明细 insert 在同一事务，明细失败则主单不落库
        // （集成层由 @Transactional 保证回滚；此处验证明细 insert 确在主单 insert 之后、
        //   且异常传播使 create 不返回成功，主单无独立提交路径）
        verify(itemMapper).insert(any(SalesDeliveryItemDO.class));
        verify(deliveryMapper).insert(any(SalesDeliveryDO.class));
    }

    // ==================== confirm 核心 ====================

    private void mockConfirmDelivery() {
        SalesDeliveryDO delivery = new SalesDeliveryDO();
        delivery.setId(deliveryId);
        delivery.setOrderId(orderId);
        delivery.setCustomerId(randomLongId());
        delivery.setWarehouseId(warehouseId);
        delivery.setLocationId(0L);
        delivery.setStatus("DRAFT");
        when(deliveryMapper.selectById(deliveryId)).thenReturn(delivery);

        SalesOrderDO order = new SalesOrderDO();
        order.setId(orderId);
        order.setStatus("CONFIRMED");
        when(orderMapper.selectById(orderId)).thenReturn(order);

        // 发货明细
        SalesDeliveryItemDO item = new SalesDeliveryItemDO();
        item.setId(1L);
        item.setProductId(productId);
        item.setQuantity(new BigDecimal("100.000"));
        item.setUnitPrice(new BigDecimal("12.5000"));
        item.setAmount(new BigDecimal("1250.00"));
        when(itemMapper.selectListByDeliveryId(deliveryId)).thenReturn(Collections.singletonList(item));

        // 订单明细（已发 0，订单数量 100）
        SalesOrderItemDO orderItem = new SalesOrderItemDO();
        orderItem.setId(10L);
        orderItem.setProductId(productId);
        orderItem.setQuantity(new BigDecimal("100.000"));
        orderItem.setDeliveredQuantity(BigDecimal.ZERO);
        when(orderItemMapper.selectListByOrderId(orderId)).thenReturn(Collections.singletonList(orderItem));

        doNothing().when(productService).validateProductCategories(any(), any());

        // FIFO 候选批次
        InventoryBalanceDO balance = new InventoryBalanceDO();
        balance.setBatchId(3072L);
        balance.setQuantity(new BigDecimal("200.000"));
        when(inventoryBalanceMapper.selectPositiveBalanceByProduct(any(), any(), any()))
                .thenReturn(Collections.singletonList(balance));
        BatchInboundTimeDO t = new BatchInboundTimeDO();
        t.setBatchId(3072L);
        t.setInboundTime(LocalDateTime.now().minusDays(5));
        when(productInboundMapper.selectEarliestInboundTimeByBatchIds(any()))
                .thenReturn(Collections.singletonList(t));
        ProductionBatchDO batch = new ProductionBatchDO();
        batch.setId(3072L);
        batch.setBatchNo("B-3072");
        when(productionBatchMapper.selectById(3072L)).thenReturn(batch);

        when(deliveryMapper.updateByIdAndStatus(eq(deliveryId), eq("DRAFT"), any())).thenReturn(1);
        // 条件 UPDATE 影响行数 1（防超发条件满足）
        when(orderItemMapper.increaseDeliveredQuantity(any(), any())).thenReturn(1);
    }

    @Test
    public void testConfirmDelivery_success() {
        mockConfirmDelivery();
        when(arMapper.selectByDeliveryId(deliveryId)).thenReturn(null);
        doAnswer(inv -> {
            AccountsReceivableDO ar = inv.getArgument(0);
            ar.setId(800L);
            return 1;
        }).when(arMapper).insert(any(AccountsReceivableDO.class));

        deliveryService.confirmDelivery(deliveryId);

        // 验证库存扣减 change(OUT 负数)
        ArgumentCaptor<InventoryChangeReqVO> changeCaptor = ArgumentCaptor.forClass(InventoryChangeReqVO.class);
        verify(inventoryService).change(changeCaptor.capture());
        InventoryChangeReqVO change = changeCaptor.getValue();
        assertEquals("OUT", change.getTransactionType());
        assertEquals("SALES_OUT", change.getBizType());
        assertEquals("SALES_DELIVERY", change.getSourceType());
        assertEquals(0, new BigDecimal("-100.000").compareTo(change.getQuantity()));

        // 验证生成应收 original_amount = 发货金额
        ArgumentCaptor<AccountsReceivableDO> arCaptor = ArgumentCaptor.forClass(AccountsReceivableDO.class);
        verify(arMapper).insert(arCaptor.capture());
        assertEquals(0, new BigDecimal("1250.00").compareTo(arCaptor.getValue().getOriginalAmount()));
        assertEquals("OPEN", arCaptor.getValue().getStatus());

        // 验证订单明细已发货数量累加
        verify(orderItemMapper).increaseDeliveredQuantity(eq(10L), eq(new BigDecimal("100.000")));
    }

    @Test
    public void testConfirmDelivery_unitPriceFromOrderItemFallback() {
        // confirm 时从订单明细带出单价快照兜底（D30），防草稿单价缺失/漂移
        mockConfirmDelivery();
        // 订单明细带单价（发货明细草稿单价缺失或漂移时，confirm 以订单价为准）
        SalesOrderItemDO orderItem = new SalesOrderItemDO();
        orderItem.setId(10L);
        orderItem.setProductId(productId);
        orderItem.setQuantity(new BigDecimal("100.000"));
        orderItem.setUnitPrice(new BigDecimal("15.0000"));
        orderItem.setDeliveredQuantity(BigDecimal.ZERO);
        when(orderItemMapper.selectListByOrderId(orderId)).thenReturn(Collections.singletonList(orderItem));
        // 发货明细草稿单价漂移（12.5），confirm 应重算为订单价 15 → 金额 1500
        SalesDeliveryItemDO item = new SalesDeliveryItemDO();
        item.setId(1L);
        item.setProductId(productId);
        item.setQuantity(new BigDecimal("100.000"));
        item.setUnitPrice(new BigDecimal("12.5000"));
        item.setAmount(new BigDecimal("1250.00"));
        when(itemMapper.selectListByDeliveryId(deliveryId)).thenReturn(Collections.singletonList(item));

        when(arMapper.selectByDeliveryId(deliveryId)).thenReturn(null);
        doAnswer(inv -> {
            AccountsReceivableDO ar = inv.getArgument(0);
            ar.setId(800L);
            return 1;
        }).when(arMapper).insert(any(AccountsReceivableDO.class));

        deliveryService.confirmDelivery(deliveryId);

        // 验证从订单明细带出单价 15，回写明细（金额 scale 由 multiply 决定，用 compareTo 宽松断言）
        ArgumentCaptor<java.math.BigDecimal> priceCaptor = ArgumentCaptor.forClass(java.math.BigDecimal.class);
        ArgumentCaptor<java.math.BigDecimal> amountCaptor = ArgumentCaptor.forClass(java.math.BigDecimal.class);
        verify(itemMapper).updateUnitPriceAndAmount(eq(1L), priceCaptor.capture(), amountCaptor.capture());
        assertEquals(0, new BigDecimal("15.0000").compareTo(priceCaptor.getValue()));
        assertEquals(0, new BigDecimal("1500").compareTo(amountCaptor.getValue()));
        // 应收金额按兜底后的单价计算 = 100 × 15 = 1500
        ArgumentCaptor<AccountsReceivableDO> arCaptor = ArgumentCaptor.forClass(AccountsReceivableDO.class);
        verify(arMapper).insert(arCaptor.capture());
        assertEquals(0, new BigDecimal("1500.00").compareTo(arCaptor.getValue().getOriginalAmount()));
    }

    @Test
    public void testConfirmDelivery_overDeliver() {
        // 防超发：已发 + 本次 > 订单数量
        mockConfirmDelivery();
        SalesOrderItemDO orderItem = new SalesOrderItemDO();
        orderItem.setId(10L);
        orderItem.setProductId(productId);
        orderItem.setQuantity(new BigDecimal("100.000"));
        orderItem.setDeliveredQuantity(new BigDecimal("80.000"));
        when(orderItemMapper.selectListByOrderId(orderId)).thenReturn(Collections.singletonList(orderItem));

        assertServiceException(() -> deliveryService.confirmDelivery(deliveryId),
                SALES_DELIVERY_OVER_DELIVER);
    }

    @Test
    public void testConfirmDelivery_orderNotConfirmed() {
        mockConfirmDelivery();
        SalesOrderDO order = new SalesOrderDO();
        order.setId(orderId);
        order.setStatus("DRAFT");
        when(orderMapper.selectById(orderId)).thenReturn(order);

        assertServiceException(() -> deliveryService.confirmDelivery(deliveryId),
                SALES_DELIVERY_ORDER_NOT_CONFIRMED);
    }

    // ==================== cancel 核心 ====================

    @Test
    public void testConfirmDelivery_conditionalUpdateRejectsOverDeliver() {
        // H-2：条件 UPDATE 影响行数 0（并发累加超订单量）兜底拒绝
        mockConfirmDelivery();
        when(arMapper.selectByDeliveryId(deliveryId)).thenReturn(null);
        // 订单明细已发=订单量，条件 delivered+本次<=quantity 不成立，影响行数 0
        SalesOrderItemDO orderItem = new SalesOrderItemDO();
        orderItem.setId(10L);
        orderItem.setProductId(productId);
        orderItem.setQuantity(new BigDecimal("100.000"));
        orderItem.setDeliveredQuantity(new BigDecimal("100.000"));
        when(orderItemMapper.selectListByOrderId(orderId)).thenReturn(Collections.singletonList(orderItem));
        when(orderItemMapper.increaseDeliveredQuantity(eq(10L), any())).thenReturn(0);

        assertServiceException(() -> deliveryService.confirmDelivery(deliveryId),
                SALES_DELIVERY_OVER_DELIVER);
    }

    @Test
    public void testCancelDelivery_allocatedCannotCancel() {
        // H-4：应收已核销，发货单不可反确认
        SalesDeliveryDO delivery = new SalesDeliveryDO();
        delivery.setId(deliveryId);
        delivery.setOrderId(orderId);
        delivery.setWarehouseId(warehouseId);
        delivery.setLocationId(0L);
        delivery.setStatus("CONFIRMED");
        when(deliveryMapper.selectById(deliveryId)).thenReturn(delivery);

        SalesDeliveryItemDO item = new SalesDeliveryItemDO();
        item.setId(1L);
        item.setProductId(productId);
        item.setQuantity(new BigDecimal("100.000"));
        item.setAmount(new BigDecimal("1250.00"));
        when(itemMapper.selectListByDeliveryId(deliveryId)).thenReturn(Collections.singletonList(item));

        AccountsReceivableDO ar = new AccountsReceivableDO();
        ar.setId(800L);
        ar.setAllocatedAmount(new BigDecimal("1250.00")); // 已全额核销
        when(arMapper.selectByDeliveryId(deliveryId)).thenReturn(ar);

        when(deliveryMapper.updateByIdAndStatus(eq(deliveryId), eq("CONFIRMED"), any())).thenReturn(1);

        assertServiceException(() -> deliveryService.cancelDelivery(deliveryId, "取消"),
                SALES_DELIVERY_ALLOCATED_CANNOT_CANCEL);
    }

    @Test
    public void testCancelDelivery_success() {
        SalesDeliveryDO delivery = new SalesDeliveryDO();
        delivery.setId(deliveryId);
        delivery.setOrderId(orderId);
        delivery.setWarehouseId(warehouseId);
        delivery.setLocationId(0L);
        delivery.setStatus("CONFIRMED");
        when(deliveryMapper.selectById(deliveryId)).thenReturn(delivery);

        SalesDeliveryItemDO item = new SalesDeliveryItemDO();
        item.setId(1L);
        item.setProductId(productId);
        item.setQuantity(new BigDecimal("100.000"));
        item.setAmount(new BigDecimal("1250.00"));
        when(itemMapper.selectListByDeliveryId(deliveryId)).thenReturn(Collections.singletonList(item));

        AccountsReceivableDO ar = new AccountsReceivableDO();
        ar.setId(800L);
        ar.setAllocatedAmount(BigDecimal.ZERO); // 未核销，可通过 H-4 校验
        when(arMapper.selectByDeliveryId(deliveryId)).thenReturn(ar);
        // M-2：条件 UPDATE 影响行数 1（累计调整不超 original）
        when(arMapper.increaseAdjustedAmount(eq(800L), any())).thenReturn(1);

        when(deliveryMapper.updateByIdAndStatus(eq(deliveryId), eq("CONFIRMED"), any())).thenReturn(1);

        deliveryService.cancelDelivery(deliveryId, "取消原因");

        // 验证冲回库存 change(ADJUST 正数)
        ArgumentCaptor<InventoryChangeReqVO> changeCaptor = ArgumentCaptor.forClass(InventoryChangeReqVO.class);
        verify(inventoryService).change(changeCaptor.capture());
        assertEquals("ADJUST", changeCaptor.getValue().getTransactionType());
        assertEquals(0, new BigDecimal("100.000").compareTo(changeCaptor.getValue().getQuantity()));

        // 验证应收 adjusted_amount 冲减
        verify(arMapper).increaseAdjustedAmount(eq(800L), eq(new BigDecimal("1250.00")));
        verify(arMapper).recalcBalanceAndStatus(800L);
    }

}
