package cn.iocoder.yudao.module.fruit.dal.mysql.sales;

import java.util.*;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.fruit.dal.dataobject.sales.SalesDeliveryItemDO;
import org.apache.ibatis.annotations.Mapper;

/**
 * 销售发货明细 Mapper
 *
 * @author backend-dev
 */
@Mapper
public interface SalesDeliveryItemMapper extends BaseMapperX<SalesDeliveryItemDO> {

    default List<SalesDeliveryItemDO> selectListByDeliveryId(Long deliveryId) {
        return selectList(SalesDeliveryItemDO::getDeliveryId, deliveryId);
    }

    default void deleteByDeliveryId(Long deliveryId) {
        delete(SalesDeliveryItemDO::getDeliveryId, deliveryId);
    }

    // 物理删除明细（update 场景：软删行仍占用 uk，需物理删后重插，KP-6）
    @org.apache.ibatis.annotations.Delete("DELETE FROM fruit_sales_delivery_item WHERE delivery_id = #{deliveryId}")
    void physicalDeleteByDeliveryId(@org.apache.ibatis.annotations.Param("deliveryId") Long deliveryId);

    /** 回写实际出库批次（FIFO 解析后，D25） */
    default int updateBatchId(Long id, Long batchId) {
        return update(null, new com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper<SalesDeliveryItemDO>()
                .eq(SalesDeliveryItemDO::getId, id)
                .set(SalesDeliveryItemDO::getBatchId, batchId));
    }

    /** 回写单价快照与金额（confirm 时从订单明细带出兜底，D30） */
    default int updateUnitPriceAndAmount(Long id, java.math.BigDecimal unitPrice, java.math.BigDecimal amount) {
        return update(null, new com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper<SalesDeliveryItemDO>()
                .eq(SalesDeliveryItemDO::getId, id)
                .set(SalesDeliveryItemDO::getUnitPrice, unitPrice)
                .set(SalesDeliveryItemDO::getAmount, amount));
    }

    /** 看板排名：按产品汇总已确认发货明细金额（按确认时间，D36），返回 product_id/amount */
    @org.apache.ibatis.annotations.Select("SELECT i.product_id AS targetId, "
            + "CAST(SUM(i.amount) AS DECIMAL(14,2)) AS amount "
            + "FROM fruit_sales_delivery_item i "
            + "JOIN fruit_sales_delivery d ON d.id = i.delivery_id AND d.deleted = 0 "
            + "WHERE d.status = 'CONFIRMED' AND i.deleted = 0 "
            + "AND d.confirm_time BETWEEN #{start} AND #{end} AND i.product_id IS NOT NULL "
            + "GROUP BY i.product_id ORDER BY amount DESC")
    List<java.util.Map<String, Object>> selectProductRank(@org.apache.ibatis.annotations.Param("start") java.time.LocalDateTime start,
            @org.apache.ibatis.annotations.Param("end") java.time.LocalDateTime end);

}
