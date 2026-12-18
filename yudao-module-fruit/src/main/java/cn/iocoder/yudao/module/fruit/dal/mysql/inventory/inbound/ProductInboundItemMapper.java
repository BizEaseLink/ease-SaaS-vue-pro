package cn.iocoder.yudao.module.fruit.dal.mysql.inventory.inbound;

import java.util.*;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.fruit.dal.dataobject.inventory.inbound.ProductInboundItemDO;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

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

    /**
     * 物理删除明细（update 替换明细时用，避免软删行占用 uk(tenant_id,inbound_id,product_id) 致新明细撞键，KP-6）
     * 租户拦截器自动追加 tenant_id 条件
     */
    @Delete("DELETE FROM fruit_product_inbound_item WHERE inbound_id = #{inboundId}")
    int physicalDeleteByInboundId(@Param("inboundId") Long inboundId);

    /**
     * 查询批次下已确认入库明细（JOIN 入库头，仅 CONFIRMED），SKU 分摊用（INV-16）
     * 租户拦截器自动追加 tenant_id
     */
    @org.apache.ibatis.annotations.Select("SELECT i.* FROM fruit_product_inbound_item i "
            + "JOIN fruit_product_inbound h ON i.inbound_id = h.id AND h.deleted = 0 "
            + "WHERE i.deleted = 0 AND h.batch_id = #{batchId} AND h.status = 'CONFIRMED'")
    List<ProductInboundItemDO> selectConfirmedItemsByBatchId(@Param("batchId") Long batchId);

    /** 看板：各 SKU 成品累计产量（已确认入库，按 product_id 聚合，D36 库存维度） */
    @org.apache.ibatis.annotations.Select("SELECT i.product_id AS productId, CAST(SUM(i.quantity) AS DECIMAL(12,3)) AS quantity "
            + "FROM fruit_product_inbound_item i "
            + "JOIN fruit_product_inbound h ON i.inbound_id = h.id AND h.deleted = 0 "
            + "WHERE i.deleted = 0 AND h.status = 'CONFIRMED' "
            + "GROUP BY i.product_id")
    List<ProductInboundItemDO> sumOutputWeightGroupByProduct();

}
