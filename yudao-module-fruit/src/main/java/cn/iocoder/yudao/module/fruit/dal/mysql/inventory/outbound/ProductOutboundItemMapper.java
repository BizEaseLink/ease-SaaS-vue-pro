package cn.iocoder.yudao.module.fruit.dal.mysql.inventory.outbound;

import java.util.*;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.fruit.dal.dataobject.inventory.outbound.ProductOutboundItemDO;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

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

    /**
     * 回写实际出库批次（FIFO 解析结果，confirm 时写入）
     */
    default int updateBatchId(@Param("id") Long id, @Param("batchId") Long batchId) {
        return update(null, new LambdaUpdateWrapper<ProductOutboundItemDO>()
                .set(ProductOutboundItemDO::getBatchId, batchId)
                .eq(ProductOutboundItemDO::getId, id));
    }

}
