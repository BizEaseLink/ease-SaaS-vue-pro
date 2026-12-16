package cn.iocoder.yudao.module.fruit.service.sales;

import cn.iocoder.yudao.framework.test.core.ut.BaseDbUnitTest;
import cn.iocoder.yudao.module.fruit.controller.admin.sales.vo.receipt.CustomerReceiptSaveReqVO;
import cn.iocoder.yudao.module.fruit.controller.admin.sales.vo.receipt.ReceiptAllocationSaveReqVO;
import cn.iocoder.yudao.module.fruit.controller.admin.sales.vo.receipt.ReceiptAllocateReqVO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.customer.CustomerDO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.sales.AccountsReceivableDO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.sales.CustomerReceiptDO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.sales.ReceiptAllocationDO;
import cn.iocoder.yudao.module.fruit.dal.mysql.customer.CustomerMapper;
import cn.iocoder.yudao.module.fruit.dal.mysql.sales.AccountsReceivableMapper;
import cn.iocoder.yudao.module.fruit.dal.mysql.sales.CustomerReceiptMapper;
import cn.iocoder.yudao.module.fruit.dal.mysql.sales.ReceiptAllocationMapper;
import cn.iocoder.yudao.module.fruit.service.coderule.CodeRuleService;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

import static cn.iocoder.yudao.framework.test.core.util.AssertUtils.assertServiceException;
import static cn.iocoder.yudao.framework.test.core.util.RandomUtils.randomLongId;
import static cn.iocoder.yudao.module.fruit.enums.ErrorCodeConstants.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

/**
 * {@link CustomerReceiptServiceImpl} 的单元测试类（BE-6.4）
 *
 * @author backend-dev
 */
@Import(CustomerReceiptServiceImpl.class)
public class CustomerReceiptServiceImplTest extends BaseDbUnitTest {

    @Resource
    private CustomerReceiptServiceImpl receiptService;

    @MockBean
    private CustomerReceiptMapper receiptMapper;
    @MockBean
    private ReceiptAllocationMapper allocationMapper;
    @MockBean
    private AccountsReceivableMapper arMapper;
    @MockBean
    private CustomerMapper customerMapper;
    @MockBean
    private CodeRuleService codeRuleService;

    private final Long receiptId = 700L;
    private final Long customerId = randomLongId();

    private void mockConfirmedReceipt(BigDecimal receiptAmount, BigDecimal allocated) {
        CustomerReceiptDO receipt = new CustomerReceiptDO();
        receipt.setId(receiptId);
        receipt.setCustomerId(customerId);
        receipt.setReceiptAmount(receiptAmount);
        receipt.setAllocatedAmount(allocated);
        receipt.setStatus("CONFIRMED");
        when(receiptMapper.selectById(receiptId)).thenReturn(receipt);
    }

    private AccountsReceivableDO buildAr(BigDecimal original, BigDecimal allocated, String status) {
        return buildAr(customerId, original, allocated, status);
    }

    private AccountsReceivableDO buildAr(Long arCustomerId, BigDecimal original, BigDecimal allocated, String status) {
        AccountsReceivableDO ar = new AccountsReceivableDO();
        ar.setId(randomLongId());
        ar.setCustomerId(arCustomerId);
        ar.setOriginalAmount(original);
        ar.setDiscountedAmount(BigDecimal.ZERO);
        ar.setAdjustedAmount(BigDecimal.ZERO);
        ar.setAllocatedAmount(allocated);
        ar.setStatus(status);
        return ar;
    }

    // ==================== 手工核销 ====================

    @Test
    public void testAllocate_success() {
        mockConfirmedReceipt(new BigDecimal("1250.00"), BigDecimal.ZERO);
        AccountsReceivableDO ar = buildAr(new BigDecimal("1000.00"), BigDecimal.ZERO, "OPEN");
        when(arMapper.selectById(ar.getId())).thenReturn(ar);

        ReceiptAllocationSaveReqVO alloc = new ReceiptAllocationSaveReqVO();
        alloc.setReceivableId(ar.getId());
        alloc.setAllocatedAmount(new BigDecimal("500.00"));
        ReceiptAllocateReqVO reqVO = new ReceiptAllocateReqVO();
        reqVO.setReceiptId(receiptId);
        reqVO.setAllocations(Collections.singletonList(alloc));

        receiptService.allocate(reqVO);

        verify(allocationMapper).insert(any(ReceiptAllocationDO.class));
        verify(arMapper).increaseAllocatedAmount(eq(ar.getId()), eq(new BigDecimal("500.00")));
        verify(arMapper).recalcBalanceAndStatus(ar.getId());
        // 收款单已核销合计更新
        ArgumentCaptor<CustomerReceiptDO> captor = ArgumentCaptor.forClass(CustomerReceiptDO.class);
        verify(receiptMapper).updateById(captor.capture());
        assertEquals(0, new BigDecimal("500.00").compareTo(captor.getValue().getAllocatedAmount()));
    }

    @Test
    public void testAllocate_exceedReceipt() {
        // 核销合计 > 实收金额
        mockConfirmedReceipt(new BigDecimal("100.00"), BigDecimal.ZERO);
        AccountsReceivableDO ar = buildAr(new BigDecimal("1000.00"), BigDecimal.ZERO, "OPEN");
        when(arMapper.selectById(ar.getId())).thenReturn(ar);

        ReceiptAllocationSaveReqVO alloc = new ReceiptAllocationSaveReqVO();
        alloc.setReceivableId(ar.getId());
        alloc.setAllocatedAmount(new BigDecimal("200.00"));
        ReceiptAllocateReqVO reqVO = new ReceiptAllocateReqVO();
        reqVO.setReceiptId(receiptId);
        reqVO.setAllocations(Collections.singletonList(alloc));

        assertServiceException(() -> receiptService.allocate(reqVO), CUSTOMER_RECEIPT_ALLOCATE_EXCEED);
    }

    @Test
    public void testAllocate_exceedAllocatable() {
        // 单条 > 该应收可核销余额（original 1000，已核销 900，可核销 100，核 200）
        mockConfirmedReceipt(new BigDecimal("500.00"), BigDecimal.ZERO);
        AccountsReceivableDO ar = buildAr(new BigDecimal("1000.00"), new BigDecimal("900.00"), "PARTIAL");
        when(arMapper.selectById(ar.getId())).thenReturn(ar);

        ReceiptAllocationSaveReqVO alloc = new ReceiptAllocationSaveReqVO();
        alloc.setReceivableId(ar.getId());
        alloc.setAllocatedAmount(new BigDecimal("200.00"));
        ReceiptAllocateReqVO reqVO = new ReceiptAllocateReqVO();
        reqVO.setReceiptId(receiptId);
        reqVO.setAllocations(Collections.singletonList(alloc));

        assertServiceException(() -> receiptService.allocate(reqVO), ACCOUNTS_RECEIVABLE_ALLOCATE_EXCEED);
    }

    @Test
    public void testAllocate_customerMismatch() {
        // H-1：应收客户与收款单客户不一致，禁止跨客户核销
        mockConfirmedReceipt(new BigDecimal("1250.00"), BigDecimal.ZERO);
        Long otherCustomerId = randomLongId();
        AccountsReceivableDO ar = buildAr(otherCustomerId, new BigDecimal("1000.00"), BigDecimal.ZERO, "OPEN");
        when(arMapper.selectById(ar.getId())).thenReturn(ar);

        ReceiptAllocationSaveReqVO alloc = new ReceiptAllocationSaveReqVO();
        alloc.setReceivableId(ar.getId());
        alloc.setAllocatedAmount(new BigDecimal("500.00"));
        ReceiptAllocateReqVO reqVO = new ReceiptAllocateReqVO();
        reqVO.setReceiptId(receiptId);
        reqVO.setAllocations(Collections.singletonList(alloc));

        assertServiceException(() -> receiptService.allocate(reqVO),
                CUSTOMER_RECEIPT_ALLOCATE_CUSTOMER_MISMATCH);
    }

    @Test
    public void testAllocate_arAlreadySettled() {
        mockConfirmedReceipt(new BigDecimal("100.00"), BigDecimal.ZERO);
        AccountsReceivableDO ar = buildAr(new BigDecimal("1000.00"), new BigDecimal("1000.00"), "FULLY_SETTLED");
        when(arMapper.selectById(ar.getId())).thenReturn(ar);

        ReceiptAllocationSaveReqVO alloc = new ReceiptAllocationSaveReqVO();
        alloc.setReceivableId(ar.getId());
        alloc.setAllocatedAmount(new BigDecimal("100.00"));
        ReceiptAllocateReqVO reqVO = new ReceiptAllocateReqVO();
        reqVO.setReceiptId(receiptId);
        reqVO.setAllocations(Collections.singletonList(alloc));

        assertServiceException(() -> receiptService.allocate(reqVO), ACCOUNTS_RECEIVABLE_ALREADY_SETTLED);
    }

    // ==================== 自动分配 ====================

    @Test
    public void testAutoAllocate_earliestFirst() {
        mockConfirmedReceipt(new BigDecimal("150.00"), BigDecimal.ZERO);
        // 两单应收，最早优先：AR1 余额 100，AR2 余额 200
        AccountsReceivableDO ar1 = buildAr(new BigDecimal("100.00"), BigDecimal.ZERO, "OPEN");
        AccountsReceivableDO ar2 = buildAr(new BigDecimal("200.00"), BigDecimal.ZERO, "OPEN");
        when(arMapper.selectOpenListByCustomerId(customerId)).thenReturn(Arrays.asList(ar1, ar2));

        Map<Long, BigDecimal> result = receiptService.autoAllocate(receiptId);

        // 150 全部分完：AR1 拿 100，AR2 拿 50
        assertEquals(2, result.size());
        assertEquals(0, new BigDecimal("100.00").compareTo(result.get(ar1.getId())));
        assertEquals(0, new BigDecimal("50.00").compareTo(result.get(ar2.getId())));
    }

    @Test
    public void testAutoAllocate_remainZero() {
        // 已核销满，无剩余
        mockConfirmedReceipt(new BigDecimal("100.00"), new BigDecimal("100.00"));

        Map<Long, BigDecimal> result = receiptService.autoAllocate(receiptId);

        assertEquals(0, result.size());
    }

    // ==================== create / cancel ====================

    @Test
    public void testCreateReceipt_amountInvalid() {
        when(codeRuleService.createCodeUnique(any(), any())).thenReturn("CR-TEST-001");
        when(receiptMapper.selectByReceiptNoIncludeDeleted(any())).thenReturn(null);
        when(customerMapper.selectById(any())).thenReturn(new CustomerDO());

        CustomerReceiptSaveReqVO reqVO = new CustomerReceiptSaveReqVO();
        reqVO.setReceiptNo("CR-TEST-001");
        reqVO.setCustomerId(customerId);
        reqVO.setReceiptAmount(BigDecimal.ZERO);
        reqVO.setReceiptTime(LocalDateTime.now());

        assertServiceException(() -> receiptService.createReceipt(reqVO), CUSTOMER_RECEIPT_AMOUNT_INVALID);
    }

    @Test
    public void testCancelReceipt_allocatedCannotCancel() {
        // 已核销的收款单不可直接反确认（INV-9）
        mockConfirmedReceipt(new BigDecimal("1000.00"), new BigDecimal("500.00"));

        assertServiceException(() -> receiptService.cancelReceipt(receiptId, "x"),
                CUSTOMER_RECEIPT_STATUS_INVALID);
    }

}
