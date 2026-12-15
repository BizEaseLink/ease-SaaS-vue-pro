package cn.iocoder.yudao.module.fruit.service.payroll;

import cn.iocoder.yudao.framework.test.core.ut.BaseDbUnitTest;
import cn.iocoder.yudao.module.fruit.controller.admin.payroll.vo.FruitPayrollAdjustmentItemSaveReqVO;
import cn.iocoder.yudao.module.fruit.controller.admin.payroll.vo.FruitPayrollAdjustmentSaveReqVO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.payroll.FruitPayrollAdjustmentDO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.payroll.FruitPayrollAdjustmentItemDO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.payroll.FruitPayrollDO;
import cn.iocoder.yudao.module.fruit.dal.mysql.payroll.FruitPayrollAdjustmentItemMapper;
import cn.iocoder.yudao.module.fruit.dal.mysql.payroll.FruitPayrollAdjustmentMapper;
import cn.iocoder.yudao.module.fruit.dal.mysql.payroll.FruitPayrollMapper;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static cn.iocoder.yudao.framework.test.core.util.AssertUtils.assertServiceException;
import static cn.iocoder.yudao.module.fruit.enums.ErrorCodeConstants.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * {@link FruitPayrollAdjustmentServiceImpl} 的单元测试类（阶段 4 BE-4.2）
 *
 * @author backend-dev
 */
@Import(FruitPayrollAdjustmentServiceImpl.class)
public class FruitPayrollAdjustmentServiceImplTest extends BaseDbUnitTest {

    @Resource
    private FruitPayrollAdjustmentServiceImpl adjustmentService;

    @MockBean
    private FruitPayrollAdjustmentMapper adjustmentMapper;
    @MockBean
    private FruitPayrollAdjustmentItemMapper adjustmentItemMapper;
    @MockBean
    private FruitPayrollMapper payrollMapper;

    private FruitPayrollDO confirmedPayroll(Long id) {
        FruitPayrollDO payroll = new FruitPayrollDO();
        payroll.setId(id);
        payroll.setStatus("CONFIRMED");
        return payroll;
    }

    @Test
    public void testCreateAdjustment_supplementSuccess() {
        // 场景：补差明细式，调整额 = 补助合计 - 扣款合计，明细落库
        FruitPayrollAdjustmentSaveReqVO reqVO = new FruitPayrollAdjustmentSaveReqVO();
        reqVO.setPayrollId(100L);
        reqVO.setType("SUPPLEMENT");
        reqVO.setReason("单价调整补差");

        FruitPayrollAdjustmentItemSaveReqVO deduction = new FruitPayrollAdjustmentItemSaveReqVO();
        deduction.setType("DEDUCTION");
        deduction.setItemName("社保代扣");
        deduction.setAmount(new BigDecimal("20.00"));
        FruitPayrollAdjustmentItemSaveReqVO subsidy = new FruitPayrollAdjustmentItemSaveReqVO();
        subsidy.setType("SUBSIDY");
        subsidy.setItemName("高温补贴");
        subsidy.setAmount(new BigDecimal("50.00"));
        reqVO.setItems(Arrays.asList(deduction, subsidy));

        when(payrollMapper.selectById(eq(100L))).thenReturn(confirmedPayroll(100L));
        doAnswer(inv -> {
            FruitPayrollAdjustmentDO obj = inv.getArgument(0);
            obj.setId(999L);
            return 1;
        }).when(adjustmentMapper).insert(any(FruitPayrollAdjustmentDO.class));

        Long id = adjustmentService.createAdjustment(reqVO);

        assertNotNull(id);
        // 调整额 = 50 - 20 = 30
        verify(adjustmentMapper).insert(argThat((FruitPayrollAdjustmentDO obj) ->
                "SUPPLEMENT".equals(obj.getType())
                        && new BigDecimal("30.00").compareTo(obj.getAdjustAmount()) == 0
                        && obj.getPayrollId() == 100L));
        // 明细落库，回写 adjustmentId / payrollId
        verify(adjustmentItemMapper).insertBatch(argThat((List<FruitPayrollAdjustmentItemDO> items) ->
                items.size() == 2
                        && items.get(0).getAdjustmentId() == 999L
                        && items.get(0).getPayrollId() == 100L));
    }

    @Test
    public void testCreateAdjustment_supplementEmptyItems() {
        // 场景：补差必须填写明细，空明细拒绝
        FruitPayrollAdjustmentSaveReqVO reqVO = new FruitPayrollAdjustmentSaveReqVO();
        reqVO.setPayrollId(100L);
        reqVO.setType("SUPPLEMENT");
        reqVO.setReason("test");
        reqVO.setItems(Collections.emptyList());

        when(payrollMapper.selectById(eq(100L))).thenReturn(confirmedPayroll(100L));

        assertServiceException(() -> adjustmentService.createAdjustment(reqVO),
                PAYROLL_ADJUSTMENT_ITEMS_EMPTY);
    }

    @Test
    public void testCreateAdjustment_supplementInvalidItemType() {
        // 场景：补差明细类型非法，拒绝
        FruitPayrollAdjustmentSaveReqVO reqVO = new FruitPayrollAdjustmentSaveReqVO();
        reqVO.setPayrollId(100L);
        reqVO.setType("SUPPLEMENT");
        reqVO.setReason("test");
        FruitPayrollAdjustmentItemSaveReqVO bad = new FruitPayrollAdjustmentItemSaveReqVO();
        bad.setType("INVALID");
        bad.setItemName("x");
        bad.setAmount(new BigDecimal("1.00"));
        reqVO.setItems(Collections.singletonList(bad));

        when(payrollMapper.selectById(eq(100L))).thenReturn(confirmedPayroll(100L));

        assertServiceException(() -> adjustmentService.createAdjustment(reqVO),
                PAYROLL_ADJUSTMENT_ITEM_TYPE_INVALID);
    }

    @Test
    public void testCreateAdjustment_notConfirmed() {
        // 场景：原结算单未确认，拒绝创建调整单（D21）
        FruitPayrollAdjustmentSaveReqVO reqVO = new FruitPayrollAdjustmentSaveReqVO();
        reqVO.setPayrollId(100L);
        reqVO.setType("SUPPLEMENT");
        reqVO.setReason("test");
        FruitPayrollAdjustmentItemSaveReqVO item = new FruitPayrollAdjustmentItemSaveReqVO();
        item.setType("SUBSIDY");
        item.setItemName("x");
        item.setAmount(new BigDecimal("1.00"));
        reqVO.setItems(Collections.singletonList(item));

        FruitPayrollDO payroll = new FruitPayrollDO();
        payroll.setId(100L);
        payroll.setStatus("DRAFT");
        when(payrollMapper.selectById(eq(100L))).thenReturn(payroll);

        assertServiceException(() -> adjustmentService.createAdjustment(reqVO),
                PAYROLL_ADJUSTMENT_NOT_CONFIRMED);
    }

    @Test
    public void testCreateAdjustment_invalidType() {
        // 场景：调整类型非法，拒绝
        FruitPayrollAdjustmentSaveReqVO reqVO = new FruitPayrollAdjustmentSaveReqVO();
        reqVO.setPayrollId(100L);
        reqVO.setType("INVALID");
        reqVO.setReason("test");

        assertServiceException(() -> adjustmentService.createAdjustment(reqVO),
                PAYROLL_ADJUSTMENT_TYPE_INVALID);
    }

    @Test
    public void testCreateAdjustment_reversePositiveAmount() {
        // M3 收口：冲销调整额必须为负，正数冲销拒绝（D21）
        FruitPayrollAdjustmentSaveReqVO reqVO = new FruitPayrollAdjustmentSaveReqVO();
        reqVO.setPayrollId(100L);
        reqVO.setType("REVERSE");
        reqVO.setAdjustAmount(new BigDecimal("10.00"));
        reqVO.setReason("test");

        when(payrollMapper.selectById(eq(100L))).thenReturn(confirmedPayroll(100L));

        assertServiceException(() -> adjustmentService.createAdjustment(reqVO),
                PAYROLL_ADJUSTMENT_AMOUNT_INVALID);
    }

    @Test
    public void testCreateAdjustment_reverseNegativeSuccess() {
        // 场景：冲销调整额为负，放行（对已确认 payroll），不落明细
        FruitPayrollAdjustmentSaveReqVO reqVO = new FruitPayrollAdjustmentSaveReqVO();
        reqVO.setPayrollId(100L);
        reqVO.setType("REVERSE");
        reqVO.setAdjustAmount(new BigDecimal("-10.00"));
        reqVO.setReason("冲销错账");

        when(payrollMapper.selectById(eq(100L))).thenReturn(confirmedPayroll(100L));
        doAnswer(inv -> {
            FruitPayrollAdjustmentDO obj = inv.getArgument(0);
            obj.setId(998L);
            return 1;
        }).when(adjustmentMapper).insert(any(FruitPayrollAdjustmentDO.class));

        Long id = adjustmentService.createAdjustment(reqVO);
        assertNotNull(id);
        verify(adjustmentItemMapper, never()).insertBatch(any());
    }

    @Test
    public void testCreateAdjustment_supplementItemInsertFailsRollsBack() {
        // 场景：补差明细批量写入异常，事务回滚，异常向上抛出，主单不落库（H1 事务性）
        FruitPayrollAdjustmentSaveReqVO reqVO = new FruitPayrollAdjustmentSaveReqVO();
        reqVO.setPayrollId(100L);
        reqVO.setType("SUPPLEMENT");
        reqVO.setReason("test");
        FruitPayrollAdjustmentItemSaveReqVO item = new FruitPayrollAdjustmentItemSaveReqVO();
        item.setType("SUBSIDY");
        item.setItemName("x");
        item.setAmount(new BigDecimal("1.00"));
        reqVO.setItems(Collections.singletonList(item));

        when(payrollMapper.selectById(eq(100L))).thenReturn(confirmedPayroll(100L));
        doAnswer(inv -> {
            FruitPayrollAdjustmentDO obj = inv.getArgument(0);
            obj.setId(999L);
            return 1;
        }).when(adjustmentMapper).insert(any(FruitPayrollAdjustmentDO.class));
        doThrow(new RuntimeException("明细写入失败")).when(adjustmentItemMapper).insertBatch(any());

        // 明细写入异常应向上抛出，触发事务回滚，主单不落库
        assertThrows(RuntimeException.class, () -> adjustmentService.createAdjustment(reqVO));
    }

    @Test
    public void testGetAdjustmentItemsByPayroll() {
        // 场景：按结算单查补差明细，委派 mapper
        List<FruitPayrollAdjustmentItemDO> items = Arrays.asList(
                new FruitPayrollAdjustmentItemDO(), new FruitPayrollAdjustmentItemDO());
        when(adjustmentItemMapper.selectListByPayrollId(eq(100L))).thenReturn(items);

        List<FruitPayrollAdjustmentItemDO> result = adjustmentService.getAdjustmentItemsByPayroll(100L);

        assertEquals(2, result.size());
        verify(adjustmentItemMapper).selectListByPayrollId(100L);
    }

}
