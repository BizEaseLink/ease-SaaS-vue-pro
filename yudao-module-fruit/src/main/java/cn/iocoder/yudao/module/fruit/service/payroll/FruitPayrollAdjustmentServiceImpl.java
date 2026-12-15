package cn.iocoder.yudao.module.fruit.service.payroll;

import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import javax.annotation.Resource;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.fruit.controller.admin.payroll.vo.FruitPayrollAdjustmentPageReqVO;
import cn.iocoder.yudao.module.fruit.controller.admin.payroll.vo.FruitPayrollAdjustmentSaveReqVO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.payroll.FruitPayrollAdjustmentDO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.payroll.FruitPayrollDO;
import cn.iocoder.yudao.module.fruit.dal.mysql.payroll.FruitPayrollAdjustmentMapper;
import cn.iocoder.yudao.module.fruit.dal.mysql.payroll.FruitPayrollMapper;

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

    @Resource
    private FruitPayrollAdjustmentMapper adjustmentMapper;
    @Resource
    private FruitPayrollMapper payrollMapper;

    @Override
    public Long createAdjustment(FruitPayrollAdjustmentSaveReqVO createReqVO) {
        // 校验类型合法
        if (!ADJUST_SUPPLEMENT.equals(createReqVO.getType()) && !ADJUST_REVERSE.equals(createReqVO.getType())) {
            throw exception(PAYROLL_ADJUSTMENT_TYPE_INVALID);
        }
        // 冲销调整额必须为负（D21 口径）
        if (ADJUST_REVERSE.equals(createReqVO.getType())
                && createReqVO.getAdjustAmount().compareTo(java.math.BigDecimal.ZERO) >= 0) {
            throw exception(PAYROLL_ADJUSTMENT_AMOUNT_INVALID);
        }
        // 校验原结算单存在且已确认（D21，INV-9）
        FruitPayrollDO payroll = payrollMapper.selectById(createReqVO.getPayrollId());
        if (payroll == null) {
            throw exception(PAYROLL_NOT_EXISTS);
        }
        if (!STATUS_CONFIRMED.equals(payroll.getStatus())) {
            throw exception(PAYROLL_ADJUSTMENT_NOT_CONFIRMED);
        }

        FruitPayrollAdjustmentDO adjustment = BeanUtils.toBean(createReqVO, FruitPayrollAdjustmentDO.class);
        adjustmentMapper.insert(adjustment);
        return adjustment.getId();
    }

    @Override
    public PageResult<FruitPayrollAdjustmentDO> getAdjustmentPage(FruitPayrollAdjustmentPageReqVO pageReqVO) {
        return adjustmentMapper.selectPage(pageReqVO);
    }

}
