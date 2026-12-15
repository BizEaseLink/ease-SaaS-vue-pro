package cn.iocoder.yudao.module.fruit.service.payroll;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.fruit.controller.admin.payroll.vo.*;
import cn.iocoder.yudao.module.fruit.dal.dataobject.payroll.FruitPayrollDO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.payroll.FruitPayrollDeductionDO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.payroll.FruitPayrollDetailDO;

import javax.validation.Valid;
import java.util.List;

/**
 * 工资结算 Service 接口
 *
 * @author backend-dev
 */
public interface FruitPayrollService {

    /**
     * 预览：按区间带出 UNSETTLED 计件明细，默认单价自动填充，不锁定
     */
    List<FruitPayrollPreviewRespVO> previewPayroll(@Valid FruitPayrollPreviewReqVO previewReqVO);

    /**
     * 创建草稿：校验明细未结算，金额后端重算，扣款补助保存
     *
     * @return 结算单编号
     */
    Long createPayroll(@Valid FruitPayrollSaveReqVO createReqVO);

    /**
     * 确认：条件 UPDATE（DRAFT→CONFIRMED），锁定明细快照，计件 UNSETTLED→SETTLED，重算 net_amount
     */
    void confirmPayroll(Long id);

    /**
     * 反确认：仅 CONFIRMED 且未支付，计件 SETTLED→UNSETTLED，条件 UPDATE
     */
    void cancelPayroll(Long id, String cancelReason);

    /**
     * 获得结算单分页
     */
    PageResult<FruitPayrollDO> getPayrollPage(FruitPayrollPageReqVO pageReqVO);

    /**
     * 获得结算单详情
     */
    FruitPayrollDO getPayroll(Long id);

    /**
     * 获得结算明细快照列表
     */
    List<FruitPayrollDetailDO> getPayrollDetails(Long payrollId);

    /**
     * 获得扣款/补助列表
     */
    List<FruitPayrollDeductionDO> getPayrollDeductions(Long payrollId);

}
