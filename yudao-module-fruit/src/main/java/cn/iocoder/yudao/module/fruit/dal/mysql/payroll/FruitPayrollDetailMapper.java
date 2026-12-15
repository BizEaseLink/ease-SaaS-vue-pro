package cn.iocoder.yudao.module.fruit.dal.mysql.payroll;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.fruit.dal.dataobject.payroll.FruitPayrollDetailDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 工资结算明细快照 Mapper
 *
 * @author backend-dev
 */
@Mapper
public interface FruitPayrollDetailMapper extends BaseMapperX<FruitPayrollDetailDO> {

    default List<FruitPayrollDetailDO> selectListByPayrollId(Long payrollId) {
        return selectList(FruitPayrollDetailDO::getPayrollId, payrollId);
    }

    default FruitPayrollDetailDO selectByProductionLaborDetailId(Long productionLaborDetailId) {
        return selectOne(FruitPayrollDetailDO::getProductionLaborDetailId, productionLaborDetailId);
    }

    default void deleteByPayrollId(Long payrollId) {
        delete(FruitPayrollDetailDO::getPayrollId, payrollId);
    }

}
