package cn.iocoder.yudao.module.fruit.service.payroll;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.fruit.controller.admin.payroll.vo.FruitPayrollAdjustmentItemRespVO;
import cn.iocoder.yudao.module.fruit.controller.admin.payroll.vo.FruitPayrollAdjustmentPageReqVO;
import cn.iocoder.yudao.module.fruit.controller.admin.payroll.vo.FruitPayrollAdjustmentSaveReqVO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.payroll.FruitPayrollAdjustmentDO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.payroll.FruitPayrollAdjustmentItemDO;

import javax.validation.Valid;
import java.util.List;

/**
 * 工资调整单 Service 接口
 *
 * @author backend-dev
 */
public interface FruitPayrollAdjustmentService {

    /**
     * 创建调整单：对已结算 payroll 开调整单（SUPPLEMENT/REVERSE），不改写已结明细（INV-9）
     *
     * @return 调整单编号
     */
    Long createAdjustment(@Valid FruitPayrollAdjustmentSaveReqVO createReqVO);

    /**
     * 获得调整单分页
     */
    PageResult<FruitPayrollAdjustmentDO> getAdjustmentPage(FruitPayrollAdjustmentPageReqVO pageReqVO);

    /**
     * 获得某结算单下的全部补差明细（工资条展示用）
     */
    List<FruitPayrollAdjustmentItemDO> getAdjustmentItemsByPayroll(Long payrollId);

}
