package cn.iocoder.yudao.module.fruit.dal.mysql.payroll;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.fruit.dal.dataobject.payroll.FruitPayrollDeductionDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 工资扣款/补助 Mapper
 *
 * @author backend-dev
 */
@Mapper
public interface FruitPayrollDeductionMapper extends BaseMapperX<FruitPayrollDeductionDO> {

    default List<FruitPayrollDeductionDO> selectListByPayrollId(Long payrollId) {
        return selectList(FruitPayrollDeductionDO::getPayrollId, payrollId);
    }

    default void deleteByPayrollId(Long payrollId) {
        delete(FruitPayrollDeductionDO::getPayrollId, payrollId);
    }

}
