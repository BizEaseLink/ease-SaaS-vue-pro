package cn.iocoder.yudao.module.fruit.service.payroll;

import cn.iocoder.yudao.framework.test.core.ut.BaseDbUnitTest;
import cn.iocoder.yudao.module.fruit.controller.admin.payroll.vo.FruitPayrollDeductionSaveReqVO;
import cn.iocoder.yudao.module.fruit.controller.admin.payroll.vo.FruitPayrollDetailSaveReqVO;
import cn.iocoder.yudao.module.fruit.controller.admin.payroll.vo.FruitPayrollPreviewReqVO;
import cn.iocoder.yudao.module.fruit.controller.admin.payroll.vo.FruitPayrollPreviewRespVO;
import cn.iocoder.yudao.module.fruit.controller.admin.payroll.vo.FruitPayrollSaveReqVO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.payroll.FruitPayrollDO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.payroll.FruitPayrollDetailDO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.record.ProductionLaborDetailDO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.record.ProductionRecordDO;
import cn.iocoder.yudao.module.fruit.dal.mysql.payroll.FruitPayrollDeductionMapper;
import cn.iocoder.yudao.module.fruit.dal.mysql.payroll.FruitPayrollDetailMapper;
import cn.iocoder.yudao.module.fruit.dal.mysql.payroll.FruitPayrollMapper;
import cn.iocoder.yudao.module.fruit.dal.mysql.record.ProductionLaborDetailMapper;
import cn.iocoder.yudao.module.fruit.dal.mysql.record.ProductionRecordMapper;
import cn.iocoder.yudao.module.fruit.enums.coderule.CodeRuleBizTypeEnum;
import cn.iocoder.yudao.module.fruit.service.coderule.CodeRuleService;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static cn.iocoder.yudao.framework.test.core.util.AssertUtils.assertServiceException;
import static cn.iocoder.yudao.framework.test.core.util.RandomUtils.randomLongId;
import static cn.iocoder.yudao.module.fruit.enums.ErrorCodeConstants.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * {@link FruitPayrollServiceImpl} 的单元测试类（阶段 4 BE-4.2）
 *
 * @author backend-dev
 */
@Import(FruitPayrollServiceImpl.class)
public class FruitPayrollServiceImplTest extends BaseDbUnitTest {

    @Resource
    private FruitPayrollServiceImpl payrollService;

    @MockBean
    private FruitPayrollMapper payrollMapper;
    @MockBean
    private FruitPayrollDetailMapper detailMapper;
    @MockBean
    private FruitPayrollDeductionMapper deductionMapper;
    @MockBean
    private ProductionLaborDetailMapper laborDetailMapper;
    @MockBean
    private ProductionRecordMapper recordMapper;
    @MockBean
    private CodeRuleService codeRuleService;

    // ==================== preview ====================

    @Test
    public void testPreviewPayroll_success() {
        // 场景：按区间带出 UNSETTLED 计件明细，默认单价填充，不锁定
        FruitPayrollPreviewReqVO reqVO = new FruitPayrollPreviewReqVO();
        reqVO.setPeriodStart(LocalDate.of(2026, 12, 1));
        reqVO.setPeriodEnd(LocalDate.of(2026, 12, 15));

        ProductionLaborDetailMapper.ProductionLaborDetailPreviewRow row =
                new ProductionLaborDetailMapper.ProductionLaborDetailPreviewRow();
        row.setProductionLaborDetailId(100L);
        row.setProductionRecordId(200L);
        row.setEmployeeId(300L);
        row.setFruitTypeId(400L);
        row.setProcessTypeId(500L);
        row.setProductionDate(LocalDate.of(2026, 12, 10));
        row.setQuantity(new BigDecimal("10.000"));
        row.setUnitPrice(new BigDecimal("5.0000"));
        row.setRemark("test");
        when(laborDetailMapper.selectPreviewList(any(), any(), any()))
                .thenReturn(Collections.singletonList(row));

        List<FruitPayrollPreviewRespVO> result = payrollService.previewPayroll(reqVO);

        assertEquals(1, result.size());
        assertEquals(100L, result.get(0).getProductionLaborDetailId());
        assertEquals(new BigDecimal("50.00"), result.get(0).getAmount());
    }

    @Test
    public void testPreviewPayroll_periodInvalid() {
        // L1 收口：结算区间起晚于止，抛 PAYROLL_PERIOD_INVALID
        FruitPayrollPreviewReqVO reqVO = new FruitPayrollPreviewReqVO();
        reqVO.setPeriodStart(LocalDate.of(2026, 12, 15));
        reqVO.setPeriodEnd(LocalDate.of(2026, 12, 1));

        assertServiceException(() -> payrollService.previewPayroll(reqVO), PAYROLL_PERIOD_INVALID);
    }

    // ==================== create ====================

    @Test
    public void testCreatePayroll_success() {
        // 场景：创建草稿，明细未结算，金额后端重算，状态 DRAFT
        FruitPayrollSaveReqVO reqVO = buildSaveReqVO();

        ProductionLaborDetailDO laborDetail = buildLaborDetail(100L, 200L, "UNSETTLED");
        when(laborDetailMapper.selectBatchIds(any())).thenReturn(Collections.singletonList(laborDetail));
        ProductionRecordDO record = new ProductionRecordDO();
        record.setId(200L);
        record.setFruitTypeId(400L);
        record.setProductionDate(LocalDate.of(2026, 12, 10));
        when(recordMapper.selectBatchIds(any())).thenReturn(Collections.singletonList(record));
        when(codeRuleService.createCodeUnique(eq(CodeRuleBizTypeEnum.PAYROLL.getBizType()), any()))
                .thenReturn("PY20261215001");
        doAnswer(inv -> {
            FruitPayrollDO obj = inv.getArgument(0);
            obj.setId(999L);
            return 1;
        }).when(payrollMapper).insert(any(FruitPayrollDO.class));

        Long id = payrollService.createPayroll(reqVO);

        assertNotNull(id);
        verify(payrollMapper).insert(argThat((FruitPayrollDO obj) ->
                "DRAFT".equals(obj.getStatus())
                        && "PY20261215001".equals(obj.getPayrollNo())
                        && new BigDecimal("50.00").compareTo(obj.getTotalAmount()) == 0));
        verify(detailMapper).insert(argThat((FruitPayrollDetailDO obj) ->
                obj.getPayrollId() == 999L
                        && obj.getProductionLaborDetailId() == 100L
                        && new BigDecimal("50.00").compareTo(obj.getAmount()) == 0));
    }

    @Test
    public void testCreatePayroll_detailAlreadySettled() {
        // 场景：计件明细已结算，拒绝创建
        FruitPayrollSaveReqVO reqVO = buildSaveReqVO();
        ProductionLaborDetailDO laborDetail = buildLaborDetail(100L, 200L, "SETTLED");
        when(laborDetailMapper.selectBatchIds(any())).thenReturn(Collections.singletonList(laborDetail));

        assertServiceException(() -> payrollService.createPayroll(reqVO),
                PAYROLL_DETAIL_ALREADY_SETTLED);
    }

    @Test
    public void testCreatePayroll_detailEmpty() {
        // 场景：结算明细为空，拒绝
        FruitPayrollSaveReqVO reqVO = buildSaveReqVO();
        reqVO.setDetails(Collections.emptyList());

        assertServiceException(() -> payrollService.createPayroll(reqVO), PAYROLL_DETAIL_EMPTY);
    }

    @Test
    public void testCreatePayroll_deductionInvalidType() {
        // M1 收口：扣款类型非法，拒绝且不落库
        FruitPayrollSaveReqVO reqVO = buildSaveReqVOWithDeduction("FOO", 100L, "午餐", "10.00");
        stubValidCreateDetail();

        assertServiceException(() -> payrollService.createPayroll(reqVO), PAYROLL_DEDUCT_TYPE_INVALID);
    }

    @Test
    public void testCreatePayroll_deductionMissingEmployee() {
        // 扣款员工编号为空，拒绝
        FruitPayrollSaveReqVO reqVO = buildSaveReqVOWithDeduction("DEDUCTION", null, "午餐", "10.00");
        stubValidCreateDetail();

        assertServiceException(() -> payrollService.createPayroll(reqVO), PAYROLL_DEDUCT_EMPLOYEE_INVALID);
    }

    @Test
    public void testCreatePayroll_deductionValid() {
        // 场景：合法扣款按员工落库，金额计入扣款合计
        FruitPayrollSaveReqVO reqVO = buildSaveReqVOWithDeduction("DEDUCTION", 100L, "午餐", "10.00");
        stubValidCreateDetail();
        when(codeRuleService.createCodeUnique(eq(CodeRuleBizTypeEnum.PAYROLL.getBizType()), any()))
                .thenReturn("PY20261215001");
        doAnswer(inv -> {
            FruitPayrollDO obj = inv.getArgument(0);
            obj.setId(999L);
            return 1;
        }).when(payrollMapper).insert(any(FruitPayrollDO.class));

        payrollService.createPayroll(reqVO);

        verify(payrollMapper).insert(argThat((FruitPayrollDO obj) ->
                new BigDecimal("40.00").compareTo(obj.getNetAmount()) == 0));
    }

    @Test
    public void testCreatePayroll_overrideQuantity() {
        // 场景：详情弹窗覆盖数量，金额按覆盖数量重算，快照落库覆盖后数量
        FruitPayrollSaveReqVO reqVO = buildSaveReqVO();
        reqVO.getDetails().get(0).setOverrideQuantity(new BigDecimal("8.000"));
        stubValidCreateDetail();
        when(codeRuleService.createCodeUnique(eq(CodeRuleBizTypeEnum.PAYROLL.getBizType()), any()))
                .thenReturn("PY20261215001");
        doAnswer(inv -> {
            FruitPayrollDO obj = inv.getArgument(0);
            obj.setId(999L);
            return 1;
        }).when(payrollMapper).insert(any(FruitPayrollDO.class));

        payrollService.createPayroll(reqVO);

        // 覆盖数量 8 × 单价 5 = 40.00，而非原始 10 × 5 = 50.00
        verify(payrollMapper).insert(argThat((FruitPayrollDO obj) ->
                new BigDecimal("40.00").compareTo(obj.getTotalAmount()) == 0));
        verify(detailMapper).insert(argThat((FruitPayrollDetailDO obj) ->
                obj.getPayrollId() == 999L
                        && obj.getProductionLaborDetailId() == 100L
                        && new BigDecimal("8.000").compareTo(obj.getQuantity()) == 0
                        && new BigDecimal("40.00").compareTo(obj.getAmount()) == 0));
    }

    // ==================== confirm ====================

    @Test
    public void testConfirmPayroll_success() {
        // 场景：DRAFT 确认，条件 UPDATE → CONFIRMED，计件明细 SETTLED
        FruitPayrollDO payroll = buildPayroll("DRAFT");
        when(payrollMapper.selectById(eq(payroll.getId()))).thenReturn(payroll);
        FruitPayrollDetailDO detail = new FruitPayrollDetailDO();
        detail.setPayrollId(payroll.getId());
        detail.setProductionLaborDetailId(100L);
        when(detailMapper.selectListByPayrollId(eq(payroll.getId())))
                .thenReturn(Collections.singletonList(detail));
        when(deductionMapper.selectListByPayrollId(any())).thenReturn(Collections.emptyList());
        when(payrollMapper.updateByIdAndStatus(eq(payroll.getId()), eq("DRAFT"), any()))
                .thenReturn(1);
        when(laborDetailMapper.updateSettlementStatusBatch(anyList(), eq("UNSETTLED"), eq("SETTLED")))
                .thenReturn(1);

        payrollService.confirmPayroll(payroll.getId());

        verify(payrollMapper).updateByIdAndStatus(eq(payroll.getId()), eq("DRAFT"),
                argThat((FruitPayrollDO obj) -> "CONFIRMED".equals(obj.getStatus())));
        verify(laborDetailMapper).updateSettlementStatusBatch(anyList(), eq("UNSETTLED"), eq("SETTLED"));
    }

    @Test
    public void testConfirmPayroll_notDraft() {
        // 场景：非 DRAFT 状态，拒绝确认
        FruitPayrollDO payroll = buildPayroll("CONFIRMED");
        when(payrollMapper.selectById(eq(payroll.getId()))).thenReturn(payroll);

        assertServiceException(() -> payrollService.confirmPayroll(payroll.getId()),
                PAYROLL_STATUS_INVALID);
    }

    @Test
    public void testConfirmPayroll_concurrentStatusChanged() {
        // 场景：条件 UPDATE 影响行数=0（并发状态变更），抛 PAYROLL_STATUS_CHANGED
        FruitPayrollDO payroll = buildPayroll("DRAFT");
        when(payrollMapper.selectById(eq(payroll.getId()))).thenReturn(payroll);
        when(detailMapper.selectListByPayrollId(any()))
                .thenReturn(Collections.singletonList(new FruitPayrollDetailDO()));
        when(payrollMapper.updateByIdAndStatus(any(), any(), any())).thenReturn(0);

        assertServiceException(() -> payrollService.confirmPayroll(payroll.getId()),
                PAYROLL_STATUS_CHANGED);
    }

    // ==================== cancel ====================

    @Test
    public void testCancelPayroll_success() {
        // 场景：CONFIRMED 反确认，条件 UPDATE → CANCELLED，计件明细回退 UNSETTLED
        FruitPayrollDO payroll = buildPayroll("CONFIRMED");
        when(payrollMapper.selectById(eq(payroll.getId()))).thenReturn(payroll);
        FruitPayrollDetailDO detail = new FruitPayrollDetailDO();
        detail.setPayrollId(payroll.getId());
        detail.setProductionLaborDetailId(100L);
        when(detailMapper.selectListByPayrollId(eq(payroll.getId())))
                .thenReturn(Collections.singletonList(detail));
        when(payrollMapper.updateByIdAndStatus(eq(payroll.getId()), eq("CONFIRMED"), any()))
                .thenReturn(1);
        when(laborDetailMapper.updateSettlementStatusBatch(anyList(), eq("SETTLED"), eq("UNSETTLED")))
                .thenReturn(1);

        payrollService.cancelPayroll(payroll.getId(), "测试反确认");

        verify(payrollMapper).updateByIdAndStatus(eq(payroll.getId()), eq("CONFIRMED"),
                argThat((FruitPayrollDO obj) -> "CANCELLED".equals(obj.getStatus())));
        verify(laborDetailMapper).updateSettlementStatusBatch(anyList(), eq("SETTLED"), eq("UNSETTLED"));
    }

    @Test
    public void testCancelPayroll_notConfirmed() {
        // 场景：非 CONFIRMED 状态，拒绝反确认
        FruitPayrollDO payroll = buildPayroll("DRAFT");
        when(payrollMapper.selectById(eq(payroll.getId()))).thenReturn(payroll);

        assertServiceException(() -> payrollService.cancelPayroll(payroll.getId(), null),
                PAYROLL_STATUS_INVALID);
    }

    // ==================== 辅助方法 ====================

    private FruitPayrollSaveReqVO buildSaveReqVO() {
        FruitPayrollSaveReqVO reqVO = new FruitPayrollSaveReqVO();
        reqVO.setPeriodStart(LocalDate.of(2026, 12, 1));
        reqVO.setPeriodEnd(LocalDate.of(2026, 12, 15));
        FruitPayrollDetailSaveReqVO detail = new FruitPayrollDetailSaveReqVO();
        detail.setProductionLaborDetailId(100L);
        reqVO.setDetails(Collections.singletonList(detail));
        return reqVO;
    }

    private FruitPayrollSaveReqVO buildSaveReqVOWithDeduction(String type, Long employeeId,
                                                               String itemName, String amount) {
        FruitPayrollSaveReqVO reqVO = buildSaveReqVO();
        FruitPayrollDeductionSaveReqVO deduction = new FruitPayrollDeductionSaveReqVO();
        deduction.setType(type);
        deduction.setEmployeeId(employeeId);
        deduction.setItemName(itemName);
        deduction.setAmount(new BigDecimal(amount));
        reqVO.setDeductions(Collections.singletonList(deduction));
        return reqVO;
    }

    private void stubValidCreateDetail() {
        ProductionLaborDetailDO laborDetail = buildLaborDetail(100L, 200L, "UNSETTLED");
        when(laborDetailMapper.selectBatchIds(any())).thenReturn(Collections.singletonList(laborDetail));
        ProductionRecordDO record = new ProductionRecordDO();
        record.setId(200L);
        record.setFruitTypeId(400L);
        record.setProductionDate(LocalDate.of(2026, 12, 10));
        when(recordMapper.selectBatchIds(any())).thenReturn(Collections.singletonList(record));
    }

    private ProductionLaborDetailDO buildLaborDetail(Long id, Long recordId, String settlementStatus) {
        ProductionLaborDetailDO detail = new ProductionLaborDetailDO();
        detail.setId(id);
        detail.setProductionRecordId(recordId);
        detail.setEmployeeId(300L);
        detail.setProcessTypeId(500L);
        detail.setQuantity(new BigDecimal("10.000"));
        detail.setUnitPrice(new BigDecimal("5.0000"));
        detail.setSettlementStatus(settlementStatus);
        return detail;
    }

    private FruitPayrollDO buildPayroll(String status) {
        FruitPayrollDO payroll = new FruitPayrollDO();
        payroll.setId(randomLongId());
        payroll.setPayrollNo("PY20261215001");
        payroll.setPeriodStart(LocalDate.of(2026, 12, 1));
        payroll.setPeriodEnd(LocalDate.of(2026, 12, 15));
        payroll.setStatus(status);
        payroll.setTotalAmount(new BigDecimal("50.00"));
        payroll.setDeductionAmount(BigDecimal.ZERO);
        payroll.setSubsidyAmount(BigDecimal.ZERO);
        payroll.setNetAmount(new BigDecimal("50.00"));
        return payroll;
    }

}
