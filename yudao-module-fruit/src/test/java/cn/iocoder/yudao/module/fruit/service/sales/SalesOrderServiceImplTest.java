package cn.iocoder.yudao.module.fruit.service.sales;

import cn.iocoder.yudao.framework.test.core.ut.BaseDbUnitTest;
import cn.iocoder.yudao.module.fruit.controller.admin.sales.vo.order.SalesOrderItemSaveReqVO;
import cn.iocoder.yudao.module.fruit.controller.admin.sales.vo.order.SalesOrderSaveReqVO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.sales.SalesOrderDO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.sales.SalesOrderItemDO;
import cn.iocoder.yudao.module.fruit.dal.mysql.sales.SalesOrderItemMapper;
import cn.iocoder.yudao.module.fruit.dal.mysql.sales.SalesOrderMapper;
import cn.iocoder.yudao.module.fruit.dal.mysql.customer.CustomerMapper;
import cn.iocoder.yudao.module.fruit.dal.dataobject.customer.CustomerDO;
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

import static cn.iocoder.yudao.framework.test.core.util.AssertUtils.assertServiceException;
import static cn.iocoder.yudao.framework.test.core.util.RandomUtils.randomLongId;
import static cn.iocoder.yudao.module.fruit.enums.ErrorCodeConstants.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

/**
 * {@link SalesOrderServiceImpl} 的单元测试类（BE-6.2）
 *
 * @author backend-dev
 */
@Import(SalesOrderServiceImpl.class)
public class SalesOrderServiceImplTest extends BaseDbUnitTest {

    @Resource
    private SalesOrderServiceImpl orderService;

    @MockBean
    private SalesOrderMapper orderMapper;
    @MockBean
    private SalesOrderItemMapper itemMapper;
    @MockBean
    private CustomerMapper customerMapper;
    @MockBean
    private CodeRuleService codeRuleService;
    @MockBean
    private ProductService productService;

    private SalesOrderSaveReqVO buildValidReqVO() {
        SalesOrderSaveReqVO reqVO = new SalesOrderSaveReqVO();
        reqVO.setOrderNo("SO-TEST-001");
        reqVO.setCustomerId(randomLongId());
        reqVO.setOrderTime(LocalDateTime.now());

        SalesOrderItemSaveReqVO item = new SalesOrderItemSaveReqVO();
        item.setProductId(randomLongId());
        item.setQuantity(new BigDecimal("100.000"));
        item.setUnitPrice(new BigDecimal("12.5000"));
        reqVO.setItems(Collections.singletonList(item));
        return reqVO;
    }

    private void mockBasic() {
        when(codeRuleService.createCodeUnique(any(), any())).thenReturn("SO-TEST-001");
        when(customerMapper.selectById(any())).thenReturn(new CustomerDO());
        doNothing().when(productService).validateProductCategories(any(), any());
        when(orderMapper.selectByOrderNoIncludeDeleted(any())).thenReturn(null);
    }

    // ==================== create 校验 ====================

    @Test
    public void testCreateOrder_success() {
        mockBasic();
        doAnswer(invocation -> {
            SalesOrderDO order = invocation.getArgument(0);
            order.setId(600L);
            return 1;
        }).when(orderMapper).insert(any(SalesOrderDO.class));

        Long id = orderService.createOrder(buildValidReqVO());

        assertNotNull(id);
        ArgumentCaptor<SalesOrderDO> captor = ArgumentCaptor.forClass(SalesOrderDO.class);
        verify(orderMapper).insert(captor.capture());
        // 金额 = 100 × 12.5 = 1250.00，状态 DRAFT
        assertEquals(0, new BigDecimal("1250.00").compareTo(captor.getValue().getOrderAmount()));
        assertEquals("DRAFT", captor.getValue().getStatus());
    }

    @Test
    public void testCreateOrder_quantityInvalid() {
        mockBasic();
        SalesOrderSaveReqVO reqVO = buildValidReqVO();
        reqVO.getItems().get(0).setQuantity(BigDecimal.ZERO);

        assertServiceException(() -> orderService.createOrder(reqVO), SALES_ORDER_QUANTITY_INVALID);
    }

    @Test
    public void testCreateOrder_unitPriceNegative() {
        mockBasic();
        SalesOrderSaveReqVO reqVO = buildValidReqVO();
        reqVO.getItems().get(0).setUnitPrice(new BigDecimal("-1"));

        assertServiceException(() -> orderService.createOrder(reqVO), SALES_ORDER_UNIT_PRICE_INVALID);
    }

    @Test
    public void testCreateOrder_productDuplicate() {
        mockBasic();
        SalesOrderSaveReqVO reqVO = buildValidReqVO();
        SalesOrderItemSaveReqVO item2 = new SalesOrderItemSaveReqVO();
        item2.setProductId(reqVO.getItems().get(0).getProductId());
        item2.setQuantity(new BigDecimal("50"));
        item2.setUnitPrice(new BigDecimal("1"));
        reqVO.setItems(Arrays.asList(reqVO.getItems().get(0), item2));

        assertServiceException(() -> orderService.createOrder(reqVO), SALES_ORDER_PRODUCT_DUPLICATE);
    }

    // ==================== confirm 校验 ====================

    private void mockConfirmBase(String status) {
        SalesOrderDO order = new SalesOrderDO();
        order.setId(600L);
        order.setStatus(status);
        when(orderMapper.selectById(600L)).thenReturn(order);
    }

    @Test
    public void testConfirmOrder_success() {
        mockConfirmBase("DRAFT");
        SalesOrderItemDO item = new SalesOrderItemDO();
        item.setId(1L);
        item.setProductId(randomLongId());
        item.setQuantity(new BigDecimal("100.000"));
        item.setUnitPrice(new BigDecimal("12.5000"));
        item.setAmount(new BigDecimal("1250.00"));
        when(itemMapper.selectListByOrderId(600L)).thenReturn(Collections.singletonList(item));
        doNothing().when(productService).validateProductCategories(any(), any());
        when(orderMapper.updateByIdAndStatus(eq(600L), eq("DRAFT"), any())).thenReturn(1);

        orderService.confirmOrder(600L);

        ArgumentCaptor<SalesOrderDO> captor = ArgumentCaptor.forClass(SalesOrderDO.class);
        verify(orderMapper).updateByIdAndStatus(eq(600L), eq("DRAFT"), captor.capture());
        assertEquals("CONFIRMED", captor.getValue().getStatus());
        assertEquals(0, new BigDecimal("1250.00").compareTo(captor.getValue().getOrderAmount()));
    }

    @Test
    public void testConfirmOrder_statusInvalid() {
        // 已确认订单不能再 confirm（INV-9）
        mockConfirmBase("CONFIRMED");

        assertServiceException(() -> orderService.confirmOrder(600L), SALES_ORDER_STATUS_INVALID);
    }

    @Test
    public void testConfirmOrder_statusChangedConcurrent() {
        mockConfirmBase("DRAFT");
        SalesOrderItemDO item = new SalesOrderItemDO();
        item.setQuantity(new BigDecimal("100.000"));
        item.setUnitPrice(new BigDecimal("12.5000"));
        item.setAmount(new BigDecimal("1250.00"));
        when(itemMapper.selectListByOrderId(600L)).thenReturn(
                Collections.singletonList(item));
        doNothing().when(productService).validateProductCategories(any(), any());
        when(orderMapper.updateByIdAndStatus(eq(600L), eq("DRAFT"), any())).thenReturn(0);

        assertServiceException(() -> orderService.confirmOrder(600L), SALES_ORDER_STATUS_CHANGED);
    }

    @Test
    public void testCancelOrder_onlyDraft() {
        mockConfirmBase("CONFIRMED");
        assertServiceException(() -> orderService.cancelOrder(600L, "x"), SALES_ORDER_STATUS_INVALID);

        mockConfirmBase("DRAFT");
        when(orderMapper.updateByIdAndStatus(eq(600L), eq("DRAFT"), any())).thenReturn(1);
        orderService.cancelOrder(600L, "取消原因");
        verify(orderMapper).updateByIdAndStatus(eq(600L), eq("DRAFT"), any());
    }

}
