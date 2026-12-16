package cn.iocoder.yudao.module.fruit.service.sales;

import cn.iocoder.yudao.framework.test.core.ut.BaseDbUnitTest;
import cn.iocoder.yudao.module.fruit.controller.admin.sales.vo.claim.ClaimPaymentSaveReqVO;
import cn.iocoder.yudao.module.fruit.controller.admin.sales.vo.claim.ClaimSaveReqVO;
import cn.iocoder.yudao.module.fruit.controller.admin.sales.vo.discount.SalesDiscountSaveReqVO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.customer.CustomerDO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.sales.AccountsReceivableDO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.sales.ClaimDO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.sales.ReceiptAllocationDO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.sales.SalesDiscountDO;
import cn.iocoder.yudao.module.fruit.dal.mysql.customer.CustomerMapper;
import cn.iocoder.yudao.module.fruit.dal.mysql.sales.AccountsReceivableMapper;
import cn.iocoder.yudao.module.fruit.dal.mysql.sales.ClaimMapper;
import cn.iocoder.yudao.module.fruit.dal.mysql.sales.SalesDiscountMapper;
import cn.iocoder.yudao.module.fruit.service.coderule.CodeRuleService;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.time.LocalDateTime;

import static cn.iocoder.yudao.framework.test.core.util.AssertUtils.assertServiceException;
import static cn.iocoder.yudao.framework.test.core.util.RandomUtils.randomLongId;
import static cn.iocoder.yudao.module.fruit.enums.ErrorCodeConstants.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

/**
 * {@link ClaimServiceImpl} 与 {@link SalesDiscountServiceImpl} 的单元测试类（BE-6.5）
 *
 * <p>覆盖 INV-10：索赔赔偿付款独立记录不冲应收；折让调减应收 discounted_amount 不改原发货金额。
 *
 * @author backend-dev
 */
@Import({ClaimServiceImpl.class, ClaimPaymentServiceImpl.class, SalesDiscountServiceImpl.class})
public class ClaimDiscountServiceImplTest extends BaseDbUnitTest {

    @Resource
    private ClaimServiceImpl claimService;
    @Resource
    private SalesDiscountServiceImpl discountService;

    @MockBean
    private ClaimMapper claimMapper;
    @MockBean
    private SalesDiscountMapper discountMapper;
    @MockBean
    private AccountsReceivableMapper arMapper;
    @MockBean
    private CustomerMapper customerMapper;
    @MockBean
    private CodeRuleService codeRuleService;

    // ==================== 索赔单 ====================

    @Test
    public void testCreateClaim_amountInvalid() {
        when(codeRuleService.createCodeUnique(any(), any())).thenReturn("CL-TEST-001");
        when(claimMapper.selectByClaimNoIncludeDeleted(any())).thenReturn(null);
        when(customerMapper.selectById(any())).thenReturn(new CustomerDO());

        ClaimSaveReqVO reqVO = new ClaimSaveReqVO();
        reqVO.setClaimNo("CL-TEST-001");
        reqVO.setCustomerId(randomLongId());
        reqVO.setClaimAmount(BigDecimal.ZERO);
        reqVO.setHandleType("SEPARATE_COMPENSATION");

        assertServiceException(() -> claimService.createClaim(reqVO), CLAIM_AMOUNT_INVALID);
    }

    @Test
    public void testCreateClaim_success() {
        when(codeRuleService.createCodeUnique(any(), any())).thenReturn("CL-TEST-001");
        when(claimMapper.selectByClaimNoIncludeDeleted(any())).thenReturn(null);
        when(customerMapper.selectById(any())).thenReturn(new CustomerDO());
        doAnswer(inv -> {
            ClaimDO claim = inv.getArgument(0);
            claim.setId(900L);
            return 1;
        }).when(claimMapper).insert(any(ClaimDO.class));

        ClaimSaveReqVO reqVO = new ClaimSaveReqVO();
        reqVO.setClaimNo("CL-TEST-001");
        reqVO.setCustomerId(randomLongId());
        reqVO.setClaimAmount(new BigDecimal("100.00"));
        reqVO.setHandleType("SEPARATE_COMPENSATION");

        Long id = claimService.createClaim(reqVO);
        assertEquals(900L, id);
    }

    // ==================== 赔偿付款（INV-10：独立记录不冲应收） ====================

    @Test
    public void testCreatePayment_notTouchReceivable() {
        // 索赔单存在
        ClaimDO claim = new ClaimDO();
        claim.setId(900L);
        when(claimMapper.selectById(900L)).thenReturn(claim);
        when(codeRuleService.createCodeUnique(any(), any())).thenReturn("CP-TEST-001");

        ClaimPaymentSaveReqVO reqVO = new ClaimPaymentSaveReqVO();
        reqVO.setClaimId(900L);
        reqVO.setPaymentAmount(new BigDecimal("100.00"));
        reqVO.setPaymentTime(LocalDateTime.now());

        claimPaymentService.createPayment(reqVO);

        // 赔偿付款独立记录：不写核销分配、不改应收余额（INV-10）
        verify(allocationMapper, never()).insert(any(ReceiptAllocationDO.class));
        verify(arMapper, never()).increaseAllocatedAmount(any(), any());
        verify(arMapper, never()).increaseAdjustedAmount(any(), any());
        verify(arMapper, never()).recalcBalanceAndStatus(any());
    }

    @Resource
    private ClaimPaymentService claimPaymentService;
    @MockBean
    private cn.iocoder.yudao.module.fruit.dal.mysql.sales.ClaimPaymentMapper claimPaymentMapper;
    @MockBean
    private cn.iocoder.yudao.module.fruit.dal.mysql.sales.ReceiptAllocationMapper allocationMapper;

    @Test
    public void testCreatePayment_amountInvalid() {
        ClaimDO claim = new ClaimDO();
        claim.setId(900L);
        when(claimMapper.selectById(900L)).thenReturn(claim);

        ClaimPaymentSaveReqVO reqVO = new ClaimPaymentSaveReqVO();
        reqVO.setClaimId(900L);
        reqVO.setPaymentAmount(BigDecimal.ZERO);
        reqVO.setPaymentTime(LocalDateTime.now());

        assertServiceException(() -> claimPaymentService.createPayment(reqVO), CLAIM_PAYMENT_AMOUNT_INVALID);
    }

    // ==================== 折让单（INV-10：调减应收 discounted_amount） ====================

    @Test
    public void testConfirmDiscount_success() {
        SalesDiscountDO discount = new SalesDiscountDO();
        discount.setId(950L);
        discount.setDeliveryId(700L);
        discount.setDiscountAmount(new BigDecimal("100.00"));
        discount.setStatus("DRAFT");
        when(discountMapper.selectById(950L)).thenReturn(discount);

        AccountsReceivableDO ar = new AccountsReceivableDO();
        ar.setId(800L);
        ar.setOriginalAmount(new BigDecimal("1250.00"));
        when(arMapper.selectByDeliveryId(700L)).thenReturn(ar);

        when(discountMapper.updateByIdAndStatus(eq(950L), eq("DRAFT"), any())).thenReturn(1);
        // M-2：条件 UPDATE 影响行数 1（累计折让不超 original）
        when(arMapper.increaseDiscountedAmount(eq(800L), any())).thenReturn(1);

        discountService.confirmDiscount(950L);

        // 折让调减应收 discounted_amount + 重算 balance（INV-10，不改原发货金额）
        verify(arMapper).increaseDiscountedAmount(eq(800L), eq(new BigDecimal("100.00")));
        verify(arMapper).recalcBalanceAndStatus(800L);
        // 未改 original_amount
        verify(arMapper, never()).increaseAdjustedAmount(any(), any());
    }

    @Test
    public void testConfirmDiscount_exceedOriginal() {
        SalesDiscountDO discount = new SalesDiscountDO();
        discount.setId(950L);
        discount.setDeliveryId(700L);
        discount.setDiscountAmount(new BigDecimal("2000.00")); // 超过应收原始金额
        discount.setStatus("DRAFT");
        when(discountMapper.selectById(950L)).thenReturn(discount);

        AccountsReceivableDO ar = new AccountsReceivableDO();
        ar.setId(800L);
        ar.setOriginalAmount(new BigDecimal("1250.00"));
        when(arMapper.selectByDeliveryId(700L)).thenReturn(ar);

        assertServiceException(() -> discountService.confirmDiscount(950L),
                ACCOUNTS_RECEIVABLE_ALLOCATE_EXCEED);
    }

    @Test
    public void testConfirmDiscount_statusInvalid() {
        // 已确认折让不可再确认（INV-9）
        SalesDiscountDO discount = new SalesDiscountDO();
        discount.setId(950L);
        discount.setStatus("CONFIRMED");
        when(discountMapper.selectById(950L)).thenReturn(discount);

        assertServiceException(() -> discountService.confirmDiscount(950L),
                SALES_DISCOUNT_STATUS_INVALID);
    }

}
