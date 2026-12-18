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

    /** 看板：已结算计件工资金额合计（按生产日期，D36 人工维度） */
    @org.apache.ibatis.annotations.Select("SELECT CAST(SUM(amount) AS DECIMAL(14,2)) "
            + "FROM fruit_payroll_detail WHERE deleted = 0 "
            + "AND production_date BETWEEN #{start} AND #{end}")
    java.math.BigDecimal sumAmountByDateRange(@org.apache.ibatis.annotations.Param("start") java.time.LocalDate start,
            @org.apache.ibatis.annotations.Param("end") java.time.LocalDate end);

}
