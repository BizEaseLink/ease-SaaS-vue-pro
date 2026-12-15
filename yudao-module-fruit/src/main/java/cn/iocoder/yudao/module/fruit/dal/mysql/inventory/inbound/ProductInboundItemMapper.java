package cn.iocoder.yudao.module.fruit.dal.mysql.inventory.inbound;

import java.util.*;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.fruit.dal.dataobject.inventory.inbound.ProductInboundItemDO;
import org.apache.ibatis.annotations.Mapper;

/**
 * 成品入库明细 Mapper
 *
 * @author backend-dev
 */
@Mapper
public interface ProductInboundItemMapper extends BaseMapperX<ProductInboundItemDO> {

    default List<ProductInboundItemDO> selectListByInboundId(Long inboundId) {
        return selectList(ProductInboundItemDO::getInboundId, inboundId);
    }

    default void deleteByInboundId(Long inboundId) {
        delete(ProductInboundItemDO::getInboundId, inboundId);
    }

}
