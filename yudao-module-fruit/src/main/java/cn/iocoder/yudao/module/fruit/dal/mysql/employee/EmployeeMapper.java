package cn.iocoder.yudao.module.fruit.dal.mysql.employee;

import java.util.*;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.fruit.dal.dataobject.employee.EmployeeDO;
import org.apache.ibatis.annotations.Mapper;
import cn.iocoder.yudao.module.fruit.controller.admin.employee.vo.*;

/**
 * 员工档案（不登录） Mapper
 *
 * @author backend-dev
 */
@Mapper
public interface EmployeeMapper extends BaseMapperX<EmployeeDO> {

    default PageResult<EmployeeDO> selectPage(EmployeePageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<EmployeeDO>()
                .eqIfPresent(EmployeeDO::getCode, reqVO.getCode())
                .likeIfPresent(EmployeeDO::getName, reqVO.getName())
                .eqIfPresent(EmployeeDO::getMobile, reqVO.getMobile())
                .eqIfPresent(EmployeeDO::getStatus, reqVO.getStatus())
                .eqIfPresent(EmployeeDO::getRemark, reqVO.getRemark())
                .betweenIfPresent(EmployeeDO::getCreateTime, reqVO.getCreateTime())
                .orderByDesc(EmployeeDO::getId));
    }



    // [D13-A] 含已删除行的编码查询（raw SQL 绕过逻辑删除，租户拦截器自动追加 tenant_id）
    @org.apache.ibatis.annotations.Select("SELECT * FROM fruit_employee WHERE code = #{code} LIMIT 1")
    EmployeeDO selectByCodeIncludeDeleted(@org.apache.ibatis.annotations.Param("code") String code);

    default EmployeeDO selectByCode(String code) {
        return selectOne(EmployeeDO::getCode, code);
    }

}
