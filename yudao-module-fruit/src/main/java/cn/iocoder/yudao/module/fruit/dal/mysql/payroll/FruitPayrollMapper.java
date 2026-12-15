package cn.iocoder.yudao.module.fruit.dal.mysql.payroll;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.fruit.controller.admin.payroll.vo.FruitPayrollPageReqVO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.payroll.FruitPayrollDO;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 工资结算单 Mapper
 *
 * @author backend-dev
 */
@Mapper
public interface FruitPayrollMapper extends BaseMapperX<FruitPayrollDO> {

    default PageResult<FruitPayrollDO> selectPage(FruitPayrollPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<FruitPayrollDO>()
                .eqIfPresent(FruitPayrollDO::getPayrollNo, reqVO.getPayrollNo())
                .eqIfPresent(FruitPayrollDO::getStatus, reqVO.getStatus())
                .geIfPresent(FruitPayrollDO::getPeriodStart, reqVO.getPeriodStart())
                .leIfPresent(FruitPayrollDO::getPeriodEnd, reqVO.getPeriodEnd())
                .orderByDesc(FruitPayrollDO::getId));
    }

    default FruitPayrollDO selectByPayrollNo(String payrollNo) {
        return selectOne(FruitPayrollDO::getPayrollNo, payrollNo);
    }

    /**
     * 条件更新：仅当状态等于 expectedStatus 时更新，影响行数=0 表示状态已被并发变更
     *
     * @return 影响行数
     */
    default int updateByIdAndStatus(@Param("id") Long id,
                                    @Param("expectedStatus") String expectedStatus,
                                    @Param("updateObj") FruitPayrollDO updateObj) {
        return update(updateObj, new LambdaUpdateWrapper<FruitPayrollDO>()
                .eq(FruitPayrollDO::getId, id)
                .eq(FruitPayrollDO::getStatus, expectedStatus));
    }

}
