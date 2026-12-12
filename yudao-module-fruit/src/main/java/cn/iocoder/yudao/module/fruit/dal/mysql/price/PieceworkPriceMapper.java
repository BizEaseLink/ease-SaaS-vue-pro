package cn.iocoder.yudao.module.fruit.dal.mysql.price;

import java.util.*;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.fruit.dal.dataobject.price.PieceworkPriceDO;
import org.apache.ibatis.annotations.Mapper;
import cn.iocoder.yudao.module.fruit.controller.admin.price.vo.*;

/**
 * 计件默认单价 Mapper
 *
 * @author backend-dev
 */
@Mapper
public interface PieceworkPriceMapper extends BaseMapperX<PieceworkPriceDO> {

    default PageResult<PieceworkPriceDO> selectPage(PieceworkPricePageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<PieceworkPriceDO>()
                .eqIfPresent(PieceworkPriceDO::getFruitTypeId, reqVO.getFruitTypeId())
                .eqIfPresent(PieceworkPriceDO::getProcessTypeId, reqVO.getProcessTypeId())
                .eqIfPresent(PieceworkPriceDO::getUnitPrice, reqVO.getUnitPrice())
                .eqIfPresent(PieceworkPriceDO::getStatus, reqVO.getStatus())
                .eqIfPresent(PieceworkPriceDO::getRemark, reqVO.getRemark())
                .betweenIfPresent(PieceworkPriceDO::getCreateTime, reqVO.getCreateTime())
                .orderByDesc(PieceworkPriceDO::getId));
    }


    default PieceworkPriceDO selectByFruitTypeIdAndProcessTypeId(Long fruitTypeId, Long processTypeId) {
        return selectOne(new LambdaQueryWrapperX<PieceworkPriceDO>()
                .eq(PieceworkPriceDO::getFruitTypeId, fruitTypeId)
                .eq(PieceworkPriceDO::getProcessTypeId, processTypeId));
    }

}
