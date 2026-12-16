package cn.iocoder.yudao.module.fruit.dal.mysql.sales;

import java.util.*;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.fruit.dal.dataobject.sales.SalesOrderItemDO;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import org.apache.ibatis.annotations.Mapper;

/**
 * 销售订单明细 Mapper
 *
 * @author backend-dev
 */
@Mapper
public interface SalesOrderItemMapper extends BaseMapperX<SalesOrderItemDO> {

    default List<SalesOrderItemDO> selectListByOrderId(Long orderId) {
        return selectList(SalesOrderItemDO::getOrderId, orderId);
    }

    default void deleteByOrderId(Long orderId) {
        delete(SalesOrderItemDO::getOrderId, orderId);
    }

    // 物理删除明细（update 场景：软删行仍占用 uk，需物理删后重插，KP-6）
    @org.apache.ibatis.annotations.Delete("DELETE FROM fruit_sales_order_item WHERE order_id = #{orderId}")
    void physicalDeleteByOrderId(@org.apache.ibatis.annotations.Param("orderId") Long orderId);

    /**
     * 累加已发货数量（条件更新，防并发超发：累计+本次 ≤ 订单数量，影响行数 0 即超发）
     */
    default int increaseDeliveredQuantity(Long itemId, java.math.BigDecimal delta) {
        return update(null, new LambdaUpdateWrapper<SalesOrderItemDO>()
                .eq(SalesOrderItemDO::getId, itemId)
                .apply("delivered_quantity + {0} <= quantity", delta)
                .setSql("delivered_quantity = delivered_quantity + " + delta.toPlainString()));
    }

    /**
     * 回减已发货数量（发货 cancel 冲回，条件更新防并发）
     */
    default int decreaseDeliveredQuantity(Long itemId, java.math.BigDecimal delta) {
        return update(null, new LambdaUpdateWrapper<SalesOrderItemDO>()
                .eq(SalesOrderItemDO::getId, itemId)
                .setSql("delivered_quantity = delivered_quantity - " + delta.toPlainString()));
    }

}
