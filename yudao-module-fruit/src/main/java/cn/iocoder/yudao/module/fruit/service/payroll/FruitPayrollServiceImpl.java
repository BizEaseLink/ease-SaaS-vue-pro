package cn.iocoder.yudao.module.fruit.service.payroll;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.fruit.controller.admin.payroll.vo.*;
import cn.iocoder.yudao.module.fruit.dal.dataobject.payroll.FruitPayrollDO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.payroll.FruitPayrollDeductionDO;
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

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.fruit.enums.ErrorCodeConstants.*;

/**
 * 工资结算 Service 实现类（阶段 4 BE-4.2）
 *
 * @author backend-dev
 */
@Service
@Validated
public class FruitPayrollServiceImpl implements FruitPayrollService {

    private static final String STATUS_DRAFT = "DRAFT";
    private static final String STATUS_CONFIRMED = "CONFIRMED";
    private static final String STATUS_CANCELLED = "CANCELLED";
    private static final String SETTLING_UNSETTLED = "UNSETTLED";
    private static final String SETTLING_SETTLED = "SETTLED";
    private static final String DEDUCT_TYPE = "DEDUCTION";
    private static final String SUBSIDY_TYPE = "SUBSIDY";
    private static final String SCOPE_MONTHLY = "MONTHLY";
    private static final String SCOPE_SINGLE = "SINGLE";

    @Resource
    private FruitPayrollMapper payrollMapper;
    @Resource
    private FruitPayrollDetailMapper detailMapper;
    @Resource
    private FruitPayrollDeductionMapper deductionMapper;
    @Resource
    private ProductionLaborDetailMapper laborDetailMapper;
    @Resource
    private ProductionRecordMapper recordMapper;
    @Resource
    private CodeRuleService codeRuleService;

    @Override
    public List<FruitPayrollPreviewRespVO> previewPayroll(FruitPayrollPreviewReqVO previewReqVO) {
        validatePeriod(previewReqVO.getPeriodStart(), previewReqVO.getPeriodEnd());
        List<ProductionLaborDetailMapper.ProductionLaborDetailPreviewRow> rows =
                laborDetailMapper.selectPreviewList(
                        previewReqVO.getPeriodStart(), previewReqVO.getPeriodEnd(), previewReqVO.getEmployeeIds());
        return rows.stream().map(row -> {
            FruitPayrollPreviewRespVO vo = new FruitPayrollPreviewRespVO();
            vo.setProductionLaborDetailId(row.getProductionLaborDetailId());
            vo.setProductionRecordId(row.getProductionRecordId());
            vo.setEmployeeId(row.getEmployeeId());
            vo.setFruitTypeId(row.getFruitTypeId());
            vo.setProcessTypeId(row.getProcessTypeId());
            vo.setProductionDate(row.getProductionDate());
            vo.setQuantity(row.getQuantity());
            vo.setUnitPrice(row.getUnitPrice());
            vo.setAmount(calcAmount(row.getQuantity(), row.getUnitPrice()));
            vo.setRemark(row.getRemark());
            return vo;
        }).collect(Collectors.toList());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createPayroll(FruitPayrollSaveReqVO createReqVO) {
        validatePeriod(createReqVO.getPeriodStart(), createReqVO.getPeriodEnd());
        if (CollUtil.isEmpty(createReqVO.getDetails())) {
            throw exception(PAYROLL_DETAIL_EMPTY);
        }

        // 加载计件明细 + 生产记录（快照用），校验未结算
        List<Long> detailIds = createReqVO.getDetails().stream()
                .map(FruitPayrollDetailSaveReqVO::getProductionLaborDetailId)
                .collect(Collectors.toList());
        List<ProductionLaborDetailDO> laborDetails = laborDetailMapper.selectBatchIds(detailIds);
        Map<Long, ProductionLaborDetailDO> laborDetailMap = laborDetails.stream()
                .collect(Collectors.toMap(ProductionLaborDetailDO::getId, d -> d));
        // 校验全部存在且未结算
        for (Long detailId : detailIds) {
            ProductionLaborDetailDO ld = laborDetailMap.get(detailId);
            if (ld == null) {
                throw exception(PAYROLL_LABOR_DETAIL_NOT_FOUND);
            }
            if (SETTLING_SETTLED.equals(ld.getSettlementStatus())) {
                throw exception(PAYROLL_DETAIL_ALREADY_SETTLED);
            }
        }
        // 批量加载生产记录（取品种与生产日期快照）
        List<Long> recordIds = laborDetails.stream()
                .map(ProductionLaborDetailDO::getProductionRecordId)
                .distinct().collect(Collectors.toList());
        Map<Long, ProductionRecordDO> recordMap = recordMapper.selectBatchIds(recordIds).stream()
                .collect(Collectors.toMap(ProductionRecordDO::getId, r -> r));

        // 构建明细快照 + 后端重算金额
        BigDecimal totalAmount = BigDecimal.ZERO;
        List<FruitPayrollDetailDO> detailDOs = new ArrayList<>();
        for (FruitPayrollDetailSaveReqVO detailReq : createReqVO.getDetails()) {
            ProductionLaborDetailDO ld = laborDetailMap.get(detailReq.getProductionLaborDetailId());
            ProductionRecordDO record = recordMap.get(ld.getProductionRecordId());
            BigDecimal unitPrice = detailReq.getOverrideUnitPrice() != null
                    ? detailReq.getOverrideUnitPrice() : ld.getUnitPrice();
            BigDecimal amount = calcAmount(ld.getQuantity(), unitPrice);
            totalAmount = totalAmount.add(amount);

            FruitPayrollDetailDO detailDO = new FruitPayrollDetailDO();
            detailDO.setPayrollId(null); // 先设 null，insert 后回填
            detailDO.setProductionLaborDetailId(ld.getId());
            detailDO.setEmployeeId(ld.getEmployeeId());
            detailDO.setFruitTypeId(record.getFruitTypeId());
            detailDO.setProcessTypeId(ld.getProcessTypeId());
            detailDO.setProductionDate(record.getProductionDate());
            detailDO.setQuantity(ld.getQuantity());
            detailDO.setUnitPrice(unitPrice);
            detailDO.setAmount(amount);
            detailDO.setRemark(detailReq.getRemark());
            detailDOs.add(detailDO);
        }

        // 扣款/补助汇总
        BigDecimal deductionAmount = BigDecimal.ZERO;
        BigDecimal subsidyAmount = BigDecimal.ZERO;
        List<FruitPayrollDeductionDO> deductionDOs = new ArrayList<>();
        if (CollUtil.isNotEmpty(createReqVO.getDeductions())) {
            for (FruitPayrollDeductionSaveReqVO dedReq : createReqVO.getDeductions()) {
                if (dedReq.getAmount() == null || dedReq.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
                    throw exception(PAYROLL_DEDUCT_AMOUNT_INVALID);
                }
                // 类型枚举校验（非法 type 不得落库、金额不得静默忽略，INV-17）
                if (!DEDUCT_TYPE.equals(dedReq.getType()) && !SUBSIDY_TYPE.equals(dedReq.getType())) {
                    throw exception(PAYROLL_DEDUCT_TYPE_INVALID);
                }
                // 范围枚举校验 + SINGLE 必填目标日期（D20）
                if (!SCOPE_MONTHLY.equals(dedReq.getScopeType()) && !SCOPE_SINGLE.equals(dedReq.getScopeType())) {
                    throw exception(PAYROLL_DEDUCT_SCOPE_INVALID);
                }
                if (SCOPE_SINGLE.equals(dedReq.getScopeType()) && dedReq.getTargetDate() == null) {
                    throw exception(PAYROLL_DEDUCT_SCOPE_INVALID);
                }
                if (DEDUCT_TYPE.equals(dedReq.getType())) {
                    deductionAmount = deductionAmount.add(dedReq.getAmount());
                } else {
                    subsidyAmount = subsidyAmount.add(dedReq.getAmount());
                }
                FruitPayrollDeductionDO dedDO = BeanUtils.toBean(dedReq, FruitPayrollDeductionDO.class);
                deductionDOs.add(dedDO);
            }
        }
        BigDecimal netAmount = totalAmount.subtract(deductionAmount).add(subsidyAmount);

        // 生成单号
        String payrollNo = codeRuleService.createCodeUnique(
                CodeRuleBizTypeEnum.PAYROLL.getBizType(),
                code -> {
                    if (payrollMapper.selectByPayrollNo(code) != null) {
                        throw exception(PAYROLL_NO_DUPLICATE);
                    }
                });

        // 保存结算单
        FruitPayrollDO payroll = new FruitPayrollDO();
        payroll.setPayrollNo(payrollNo);
        payroll.setPeriodStart(createReqVO.getPeriodStart());
        payroll.setPeriodEnd(createReqVO.getPeriodEnd());
        payroll.setStatus(STATUS_DRAFT);
        payroll.setTotalAmount(totalAmount);
        payroll.setDeductionAmount(deductionAmount);
        payroll.setSubsidyAmount(subsidyAmount);
        payroll.setNetAmount(netAmount);
        payroll.setEmployeeScope(createReqVO.getEmployeeScope());
        payroll.setRemark(createReqVO.getRemark());
        try {
            payrollMapper.insert(payroll);
        } catch (DuplicateKeyException e) {
            throw exception(PAYROLL_NO_DUPLICATE);
        }

        // 保存明细快照（uk 兜底并发，KP-6）
        for (FruitPayrollDetailDO detailDO : detailDOs) {
            detailDO.setPayrollId(payroll.getId());
            try {
                detailMapper.insert(detailDO);
            } catch (DuplicateKeyException e) {
                throw exception(PAYROLL_DETAIL_ALREADY_SETTLED);
            }
        }

        // 保存扣款补助
        for (FruitPayrollDeductionDO dedDO : deductionDOs) {
            dedDO.setPayrollId(payroll.getId());
            deductionMapper.insert(dedDO);
        }

        return payroll.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void confirmPayroll(Long id) {
        FruitPayrollDO payroll = validatePayrollExists(id);
        if (!STATUS_DRAFT.equals(payroll.getStatus())) {
            throw exception(PAYROLL_STATUS_INVALID);
        }
        // 获取明细，收集计件明细编号
        List<FruitPayrollDetailDO> details = detailMapper.selectListByPayrollId(id);
        if (CollUtil.isEmpty(details)) {
            throw exception(PAYROLL_DETAIL_EMPTY);
        }
        List<Long> laborDetailIds = details.stream()
                .map(FruitPayrollDetailDO::getProductionLaborDetailId)
                .collect(Collectors.toList());

        // 乐观并发：DRAFT → CONFIRMED（条件 UPDATE，影响行数=0 即状态已变更）
        FruitPayrollDO updateObj = new FruitPayrollDO();
        updateObj.setStatus(STATUS_CONFIRMED);
        updateObj.setConfirmUser(getCurrentUserName());
        updateObj.setConfirmTime(LocalDateTime.now());
        // 重算 net_amount（确认时扣款补助可能已变，以当前值为准）
        BigDecimal deductionAmount = calcDeductionSum(id, DEDUCT_TYPE);
        BigDecimal subsidyAmount = calcDeductionSum(id, SUBSIDY_TYPE);
        updateObj.setDeductionAmount(deductionAmount);
        updateObj.setSubsidyAmount(subsidyAmount);
        updateObj.setNetAmount(payroll.getTotalAmount().subtract(deductionAmount).add(subsidyAmount));
        int affected = payrollMapper.updateByIdAndStatus(id, STATUS_DRAFT, updateObj);
        if (affected == 0) {
            throw exception(PAYROLL_STATUS_CHANGED);
        }

        // 标记计件明细 SETTLED（条件批量更新，防并发重复结算 D22）
        int settled = laborDetailMapper.updateSettlementStatusBatch(
                laborDetailIds, SETTLING_UNSETTLED, SETTLING_SETTLED);
        if (settled != laborDetailIds.size()) {
            throw exception(PAYROLL_DETAIL_ALREADY_SETTLED);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancelPayroll(Long id, String cancelReason) {
        FruitPayrollDO payroll = validatePayrollExists(id);
        if (!STATUS_CONFIRMED.equals(payroll.getStatus())) {
            throw exception(PAYROLL_STATUS_INVALID);
        }
        // 获取明细，收集计件明细编号
        List<FruitPayrollDetailDO> details = detailMapper.selectListByPayrollId(id);
        List<Long> laborDetailIds = details.stream()
                .map(FruitPayrollDetailDO::getProductionLaborDetailId)
                .collect(Collectors.toList());

        // 乐观并发：CONFIRMED → CANCELLED
        FruitPayrollDO updateObj = new FruitPayrollDO();
        updateObj.setStatus(STATUS_CANCELLED);
        updateObj.setCancelReason(cancelReason);
        int affected = payrollMapper.updateByIdAndStatus(id, STATUS_CONFIRMED, updateObj);
        if (affected == 0) {
            throw exception(PAYROLL_STATUS_CHANGED);
        }

        // 回退计件明细 UNSETTLED
        if (CollUtil.isNotEmpty(laborDetailIds)) {
            laborDetailMapper.updateSettlementStatusBatch(
                    laborDetailIds, SETTLING_SETTLED, SETTLING_UNSETTLED);
        }
    }

    @Override
    public PageResult<FruitPayrollDO> getPayrollPage(FruitPayrollPageReqVO pageReqVO) {
        return payrollMapper.selectPage(pageReqVO);
    }

    @Override
    public FruitPayrollDO getPayroll(Long id) {
        return payrollMapper.selectById(id);
    }

    @Override
    public List<FruitPayrollDetailDO> getPayrollDetails(Long payrollId) {
        return detailMapper.selectListByPayrollId(payrollId);
    }

    @Override
    public List<FruitPayrollDeductionDO> getPayrollDeductions(Long payrollId) {
        return deductionMapper.selectListByPayrollId(payrollId);
    }

    // ==================== 内部方法 ====================

    private BigDecimal calcAmount(BigDecimal quantity, BigDecimal unitPrice) {
        if (quantity == null || unitPrice == null) {
            return BigDecimal.ZERO;
        }
        return quantity.multiply(unitPrice).setScale(2, java.math.RoundingMode.HALF_UP);
    }

    private BigDecimal calcDeductionSum(Long payrollId, String type) {
        return deductionMapper.selectListByPayrollId(payrollId).stream()
                .filter(d -> type.equals(d.getType()))
                .map(FruitPayrollDeductionDO::getAmount)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private void validatePeriod(java.time.LocalDate start, java.time.LocalDate end) {
        if (start == null || end == null) {
            throw exception(PAYROLL_PERIOD_INVALID);
        }
        if (start.isAfter(end)) {
            throw exception(PAYROLL_PERIOD_INVALID);
        }
    }

    private FruitPayrollDO validatePayrollExists(Long id) {
        FruitPayrollDO payroll = payrollMapper.selectById(id);
        if (payroll == null) {
            throw exception(PAYROLL_NOT_EXISTS);
        }
        return payroll;
    }

    private String getCurrentUserName() {
        String nickname = cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils.getLoginUserNickname();
        return nickname != null ? nickname : "system";
    }

}
