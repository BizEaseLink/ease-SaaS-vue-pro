package cn.iocoder.yudao.module.fruit.dal.mysql.payroll;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.fruit.dal.dataobject.payroll.FruitPayrollAdjustmentItemDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 工资调整单补差明细 Mapper
 *
 * @author backend-dev
 */
@Mapper
public interface FruitPayrollAdjustmentItemMapper extends BaseMapperX<FruitPayrollAdjustmentItemDO> {

    default List<FruitPayrollAdjustmentItemDO> selectListByAdjustmentId(Long adjustmentId) {
        return selectList(FruitPayrollAdjustmentItemDO::getAdjustmentId, adjustmentId);
    }

    default List<FruitPayrollAdjustmentItemDO> selectListByPayrollId(Long payrollId) {
        return selectList(FruitPayrollAdjustmentItemDO::getPayrollId, payrollId);
    }

    default void deleteByAdjustmentId(Long adjustmentId) {
        delete(FruitPayrollAdjustmentItemDO::getAdjustmentId, adjustmentId);
    }

}
