package cn.iocoder.yudao.module.fruit.dal.mysql.customer;

import java.util.*;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.fruit.dal.dataobject.customer.CustomerDO;
import org.apache.ibatis.annotations.Mapper;
import cn.iocoder.yudao.module.fruit.controller.admin.customer.vo.*;

/**
 * 客户 Mapper
 *
 * @author backend-dev
 */
@Mapper
public interface CustomerMapper extends BaseMapperX<CustomerDO> {

    default PageResult<CustomerDO> selectPage(CustomerPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<CustomerDO>()
                .eqIfPresent(CustomerDO::getCode, reqVO.getCode())
                .likeIfPresent(CustomerDO::getName, reqVO.getName())
                .likeIfPresent(CustomerDO::getContactName, reqVO.getContactName())
                .eqIfPresent(CustomerDO::getContactMobile, reqVO.getContactMobile())
                .eqIfPresent(CustomerDO::getAddress, reqVO.getAddress())
                .eqIfPresent(CustomerDO::getStatus, reqVO.getStatus())
                .eqIfPresent(CustomerDO::getRemark, reqVO.getRemark())
                .betweenIfPresent(CustomerDO::getCreateTime, reqVO.getCreateTime())
                .orderByDesc(CustomerDO::getId));
    }



    // [D13-A] 含已删除行的编码查询（raw SQL 绕过逻辑删除，租户拦截器自动追加 tenant_id）
    @org.apache.ibatis.annotations.Select("SELECT * FROM fruit_customer WHERE code = #{code} LIMIT 1")
    CustomerDO selectByCodeIncludeDeleted(@org.apache.ibatis.annotations.Param("code") String code);

    default CustomerDO selectByCode(String code) {
        return selectOne(CustomerDO::getCode, code);
    }

}
