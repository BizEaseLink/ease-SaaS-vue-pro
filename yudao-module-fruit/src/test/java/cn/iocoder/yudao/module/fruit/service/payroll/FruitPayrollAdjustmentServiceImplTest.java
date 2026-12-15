package cn.iocoder.yudao.module.fruit.service.payroll;

import cn.iocoder.yudao.framework.test.core.ut.BaseDbUnitTest;
import cn.iocoder.yudao.module.fruit.controller.admin.payroll.vo.FruitPayrollAdjustmentSaveReqVO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.payroll.FruitPayrollAdjustmentDO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.payroll.FruitPayrollDO;
import cn.iocoder.yudao.module.fruit.dal.mysql.payroll.FruitPayrollAdjustmentMapper;
import cn.iocoder.yudao.module.fruit.dal.mysql.payroll.FruitPayrollMapper;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;

import javax.annotation.Resource;
import java.math.BigDecimal;

import static cn.iocoder.yudao.framework.test.core.util.AssertUtils.assertServiceException;
import static cn.iocoder.yudao.framework.test.core.util.RandomUtils.randomLongId;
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
    private FruitPayrollMapper payrollMapper;

    @Test
    public void testCreateAdjustment_success() {
        // 场景：对已结算 payroll 开补差调整单，记录不改写已结数据
        FruitPayrollAdjustmentSaveReqVO reqVO = new FruitPayrollAdjustmentSaveReqVO();
        reqVO.setPayrollId(100L);
        reqVO.setType("SUPPLEMENT");
        reqVO.setAdjustAmount(new BigDecimal("10.00"));
        reqVO.setReason("单价调整补差");

        FruitPayrollDO payroll = new FruitPayrollDO();
        payroll.setId(100L);
        payroll.setStatus("CONFIRMED");
        when(payrollMapper.selectById(eq(100L))).thenReturn(payroll);
        doAnswer(inv -> {
            FruitPayrollAdjustmentDO obj = inv.getArgument(0);
            obj.setId(999L);
            return 1;
        }).when(adjustmentMapper).insert(any(FruitPayrollAdjustmentDO.class));

        Long id = adjustmentService.createAdjustment(reqVO);

        assertNotNull(id);
        verify(adjustmentMapper).insert(argThat((FruitPayrollAdjustmentDO obj) ->
                "SUPPLEMENT".equals(obj.getType())
                        && new BigDecimal("10.00").compareTo(obj.getAdjustAmount()) == 0
                        && obj.getPayrollId() == 100L));
    }

    @Test
    public void testCreateAdjustment_notConfirmed() {
        // 场景：原结算单未确认，拒绝创建调整单（D21）
        FruitPayrollAdjustmentSaveReqVO reqVO = new FruitPayrollAdjustmentSaveReqVO();
        reqVO.setPayrollId(100L);
        reqVO.setType("SUPPLEMENT");
        reqVO.setAdjustAmount(new BigDecimal("10.00"));
        reqVO.setReason("test");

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
        reqVO.setAdjustAmount(new BigDecimal("10.00"));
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

        assertServiceException(() -> adjustmentService.createAdjustment(reqVO),
                PAYROLL_ADJUSTMENT_AMOUNT_INVALID);
    }

    @Test
    public void testCreateAdjustment_reverseNegativeSuccess() {
        // 场景：冲销调整额为负，放行（对已确认 payroll）
        FruitPayrollAdjustmentSaveReqVO reqVO = new FruitPayrollAdjustmentSaveReqVO();
        reqVO.setPayrollId(100L);
        reqVO.setType("REVERSE");
        reqVO.setAdjustAmount(new BigDecimal("-10.00"));
        reqVO.setReason("冲销错账");

        FruitPayrollDO payroll = new FruitPayrollDO();
        payroll.setId(100L);
        payroll.setStatus("CONFIRMED");
        when(payrollMapper.selectById(eq(100L))).thenReturn(payroll);
        doAnswer(inv -> {
            FruitPayrollAdjustmentDO obj = inv.getArgument(0);
            obj.setId(998L);
            return 1;
        }).when(adjustmentMapper).insert(any(FruitPayrollAdjustmentDO.class));

        Long id = adjustmentService.createAdjustment(reqVO);
        assertNotNull(id);
    }

}
