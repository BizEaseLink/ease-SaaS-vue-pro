package cn.iocoder.yudao.module.fruit.dal.mysql.account;

import java.util.*;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.fruit.dal.dataobject.account.SettlementAccountDO;
import org.apache.ibatis.annotations.Mapper;
import cn.iocoder.yudao.module.fruit.controller.admin.account.vo.*;

/**
 * 收付款结算账户 Mapper
 *
 * @author backend-dev
 */
@Mapper
public interface SettlementAccountMapper extends BaseMapperX<SettlementAccountDO> {

    default PageResult<SettlementAccountDO> selectPage(SettlementAccountPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<SettlementAccountDO>()
                .eqIfPresent(SettlementAccountDO::getCode, reqVO.getCode())
                .likeIfPresent(SettlementAccountDO::getName, reqVO.getName())
                .eqIfPresent(SettlementAccountDO::getAccountNo, reqVO.getAccountNo())
                .eqIfPresent(SettlementAccountDO::getSort, reqVO.getSort())
                .eqIfPresent(SettlementAccountDO::getStatus, reqVO.getStatus())
                .eqIfPresent(SettlementAccountDO::getRemark, reqVO.getRemark())
                .betweenIfPresent(SettlementAccountDO::getCreateTime, reqVO.getCreateTime())
                .orderByDesc(SettlementAccountDO::getId));
    }



    // [D13-A] 含已删除行的编码查询（raw SQL 绕过逻辑删除，租户拦截器自动追加 tenant_id）
    @org.apache.ibatis.annotations.Select("SELECT * FROM fruit_settlement_account WHERE code = #{code} LIMIT 1")
    SettlementAccountDO selectByCodeIncludeDeleted(@org.apache.ibatis.annotations.Param("code") String code);

    default SettlementAccountDO selectByCode(String code) {
        return selectOne(SettlementAccountDO::getCode, code);
    }

}
