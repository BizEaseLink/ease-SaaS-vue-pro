package cn.iocoder.yudao.module.fruit.service.payroll;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import javax.annotation.Resource;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.fruit.controller.admin.payroll.vo.FruitPayrollAdjustmentItemSaveReqVO;
import cn.iocoder.yudao.module.fruit.controller.admin.payroll.vo.FruitPayrollAdjustmentPageReqVO;
import cn.iocoder.yudao.module.fruit.controller.admin.payroll.vo.FruitPayrollAdjustmentSaveReqVO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.payroll.FruitPayrollAdjustmentDO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.payroll.FruitPayrollAdjustmentItemDO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.payroll.FruitPayrollDO;
import cn.iocoder.yudao.module.fruit.dal.mysql.payroll.FruitPayrollAdjustmentItemMapper;
import cn.iocoder.yudao.module.fruit.dal.mysql.payroll.FruitPayrollAdjustmentMapper;
import cn.iocoder.yudao.module.fruit.dal.mysql.payroll.FruitPayrollMapper;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.fruit.enums.ErrorCodeConstants.*;

/**
 * 工资调整单 Service 实现类（阶段 4 BE-4.2）
 *
 * @author backend-dev
 */
@Service
@Validated
public class FruitPayrollAdjustmentServiceImpl implements FruitPayrollAdjustmentService {

    private static final String STATUS_CONFIRMED = "CONFIRMED";
    private static final String ADJUST_SUPPLEMENT = "SUPPLEMENT";
    private static final String ADJUST_REVERSE = "REVERSE";
    private static final String ITEM_DEDUCTION = "DEDUCTION";
    private static final String ITEM_SUBSIDY = "SUBSIDY";

    @Resource
    private FruitPayrollAdjustmentMapper adjustmentMapper;
    @Resource
    private FruitPayrollAdjustmentItemMapper adjustmentItemMapper;
    @Resource
    private FruitPayrollMapper payrollMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createAdjustment(FruitPayrollAdjustmentSaveReqVO createReqVO) {
        // 校验类型合法
        if (!ADJUST_SUPPLEMENT.equals(createReqVO.getType()) && !ADJUST_REVERSE.equals(createReqVO.getType())) {
            throw exception(PAYROLL_ADJUSTMENT_TYPE_INVALID);
        }
        // 校验原结算单存在且已确认（D21，INV-9）
        FruitPayrollDO payroll = payrollMapper.selectById(createReqVO.getPayrollId());
        if (payroll == null) {
            throw exception(PAYROLL_NOT_EXISTS);
        }
        if (!STATUS_CONFIRMED.equals(payroll.getStatus())) {
            throw exception(PAYROLL_ADJUSTMENT_NOT_CONFIRMED);
        }

        // 冲销：整单回撤，调整额必填且为负，不挂明细
        if (ADJUST_REVERSE.equals(createReqVO.getType())) {
            if (createReqVO.getAdjustAmount() == null
                    || createReqVO.getAdjustAmount().compareTo(BigDecimal.ZERO) >= 0) {
                throw exception(PAYROLL_ADJUSTMENT_AMOUNT_INVALID);
            }
            FruitPayrollAdjustmentDO adjustment = BeanUtils.toBean(createReqVO, FruitPayrollAdjustmentDO.class);
            adjustment.setAdjustAmount(createReqVO.getAdjustAmount());
            adjustmentMapper.insert(adjustment);
            return adjustment.getId();
        }

        // 补差：明细式，调整额由明细合计计算（补助 - 扣款），不写死前端传值
        List<FruitPayrollAdjustmentItemSaveReqVO> items = createReqVO.getItems();
        if (items == null || items.isEmpty()) {
            throw exception(PAYROLL_ADJUSTMENT_ITEMS_EMPTY);
        }
        BigDecimal subsidySum = BigDecimal.ZERO;
        BigDecimal deductionSum = BigDecimal.ZERO;
        for (FruitPayrollAdjustmentItemSaveReqVO item : items) {
            if (!ITEM_DEDUCTION.equals(item.getType()) && !ITEM_SUBSIDY.equals(item.getType())) {
                throw exception(PAYROLL_ADJUSTMENT_ITEM_TYPE_INVALID);
            }
            if (ITEM_SUBSIDY.equals(item.getType())) {
                subsidySum = subsidySum.add(item.getAmount());
            } else {
                deductionSum = deductionSum.add(item.getAmount());
            }
        }
        BigDecimal adjustAmount = subsidySum.subtract(deductionSum);

        FruitPayrollAdjustmentDO adjustment = BeanUtils.toBean(createReqVO, FruitPayrollAdjustmentDO.class);
        adjustment.setAdjustAmount(adjustAmount);
        adjustmentMapper.insert(adjustment);

        List<FruitPayrollAdjustmentItemDO> itemDOs = BeanUtils.toBean(items, FruitPayrollAdjustmentItemDO.class);
        itemDOs.forEach(itemDO -> {
            itemDO.setAdjustmentId(adjustment.getId());
            itemDO.setPayrollId(createReqVO.getPayrollId());
        });
        adjustmentItemMapper.insertBatch(itemDOs);
        return adjustment.getId();
    }

    @Override
    public List<FruitPayrollAdjustmentItemDO> getAdjustmentItemsByPayroll(Long payrollId) {
        return adjustmentItemMapper.selectListByPayrollId(payrollId);
    }

    @Override
    public PageResult<FruitPayrollAdjustmentDO> getAdjustmentPage(FruitPayrollAdjustmentPageReqVO pageReqVO) {
        PageResult<FruitPayrollAdjustmentDO> pageResult = adjustmentMapper.selectPage(pageReqVO);
        // 批量回填原结算单号，便于列表展示
        List<Long> payrollIds = pageResult.getList().stream()
                .map(FruitPayrollAdjustmentDO::getPayrollId)
                .filter(java.util.Objects::nonNull)
                .distinct()
                .collect(java.util.stream.Collectors.toList());
        if (!payrollIds.isEmpty()) {
            Map<Long, String> payrollNoMap = payrollMapper.selectBatchIds(payrollIds).stream()
                    .collect(java.util.stream.Collectors.toMap(
                            FruitPayrollDO::getId,
                            FruitPayrollDO::getPayrollNo,
                            (a, b) -> a));
            pageResult.getList().forEach(adjustment ->
                    adjustment.setPayrollNo(payrollNoMap.get(adjustment.getPayrollId())));
        }
        return pageResult;
    }

}
