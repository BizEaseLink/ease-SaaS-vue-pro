package cn.iocoder.yudao.module.fruit.dal.mysql.sales;

import java.util.*;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.fruit.dal.dataobject.sales.ClaimPaymentDO;
import org.apache.ibatis.annotations.Mapper;

/**
 * 索赔赔偿付款 Mapper
 *
 * @author backend-dev
 */
@Mapper
public interface ClaimPaymentMapper extends BaseMapperX<ClaimPaymentDO> {

    default List<ClaimPaymentDO> selectListByClaimId(Long claimId) {
        return selectList(ClaimPaymentDO::getClaimId, claimId);
    }

}
