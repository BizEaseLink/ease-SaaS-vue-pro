package cn.iocoder.yudao.module.fruit.dal.mysql.inventory.outbound;

import java.util.*;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.fruit.dal.dataobject.inventory.outbound.ProductOutboundItemDO;
import org.apache.ibatis.annotations.Mapper;

/**
 * 成品出库明细 Mapper
 *
 * @author backend-dev
 */
@Mapper
public interface ProductOutboundItemMapper extends BaseMapperX<ProductOutboundItemDO> {

    default List<ProductOutboundItemDO> selectListByOutboundId(Long outboundId) {
        return selectList(ProductOutboundItemDO::getOutboundId, outboundId);
    }

    default void deleteByOutboundId(Long outboundId) {
        delete(ProductOutboundItemDO::getOutboundId, outboundId);
    }

}
