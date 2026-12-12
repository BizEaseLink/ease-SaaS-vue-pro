package cn.iocoder.yudao.module.fruit.dal.mysql.type;

import java.util.*;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.fruit.dal.dataobject.type.FruitTypeDO;
import org.apache.ibatis.annotations.Mapper;
import cn.iocoder.yudao.module.fruit.controller.admin.type.vo.*;

/**
 * 水果品种 Mapper
 *
 * @author backend-dev
 */
@Mapper
public interface FruitTypeMapper extends BaseMapperX<FruitTypeDO> {

    default PageResult<FruitTypeDO> selectPage(FruitTypePageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<FruitTypeDO>()
                .eqIfPresent(FruitTypeDO::getCode, reqVO.getCode())
                .likeIfPresent(FruitTypeDO::getName, reqVO.getName())
                .eqIfPresent(FruitTypeDO::getBatchIntervalDays, reqVO.getBatchIntervalDays())
                .eqIfPresent(FruitTypeDO::getStatus, reqVO.getStatus())
                .eqIfPresent(FruitTypeDO::getRemark, reqVO.getRemark())
                .betweenIfPresent(FruitTypeDO::getCreateTime, reqVO.getCreateTime())
                .orderByDesc(FruitTypeDO::getId));
    }


    default FruitTypeDO selectByCode(String code) {
        return selectOne(FruitTypeDO::getCode, code);
    }

}
