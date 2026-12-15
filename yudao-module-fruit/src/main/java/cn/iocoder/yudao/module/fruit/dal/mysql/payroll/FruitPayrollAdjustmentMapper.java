package cn.iocoder.yudao.module.fruit.dal.mysql.payroll;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.fruit.controller.admin.payroll.vo.FruitPayrollAdjustmentPageReqVO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.payroll.FruitPayrollAdjustmentDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 工资调整单 Mapper
 *
 * @author backend-dev
 */
@Mapper
public interface FruitPayrollAdjustmentMapper extends BaseMapperX<FruitPayrollAdjustmentDO> {

    default PageResult<FruitPayrollAdjustmentDO> selectPage(FruitPayrollAdjustmentPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<FruitPayrollAdjustmentDO>()
                .eqIfPresent(FruitPayrollAdjustmentDO::getPayrollId, reqVO.getPayrollId())
                .eqIfPresent(FruitPayrollAdjustmentDO::getType, reqVO.getType())
                .orderByDesc(FruitPayrollAdjustmentDO::getId));
    }

    default List<FruitPayrollAdjustmentDO> selectListByPayrollId(Long payrollId) {
        return selectList(FruitPayrollAdjustmentDO::getPayrollId, payrollId);
    }

}
