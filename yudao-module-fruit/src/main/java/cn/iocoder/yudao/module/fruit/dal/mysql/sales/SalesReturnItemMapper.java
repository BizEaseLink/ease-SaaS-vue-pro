package cn.iocoder.yudao.module.fruit.dal.mysql.sales;

import java.util.*;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.fruit.dal.dataobject.sales.SalesReturnItemDO;
import org.apache.ibatis.annotations.Mapper;

/**
 * 销售退货明细 Mapper
 *
 * @author backend-dev
 */
@Mapper
public interface SalesReturnItemMapper extends BaseMapperX<SalesReturnItemDO> {

    default List<SalesReturnItemDO> selectListByReturnId(Long returnId) {
        return selectList(SalesReturnItemDO::getReturnId, returnId);
    }

    default void deleteByReturnId(Long returnId) {
        delete(SalesReturnItemDO::getReturnId, returnId);
    }

    // 物理删除明细（update 场景：软删行仍占用 uk，需物理删后重插，KP-6）
    @org.apache.ibatis.annotations.Delete("DELETE FROM fruit_sales_return_item WHERE return_id = #{returnId}")
    void physicalDeleteByReturnId(@org.apache.ibatis.annotations.Param("returnId") Long returnId);

    /**
     * 汇总同一发货单下已确认退货单的各产品退货数量（防累计超退，H-3）
     * 通过 return_id 关联退货单头，过滤 CONFIRMED 状态。
     */
    @org.apache.ibatis.annotations.Select("SELECT r.product_id AS productId, SUM(r.quantity) AS totalQuantity "
            + "FROM fruit_sales_return_item r "
            + "JOIN fruit_sales_return h ON h.id = r.return_id AND h.deleted = 0 AND h.tenant_id = r.tenant_id "
            + "WHERE h.delivery_id = #{deliveryId} AND h.status = 'CONFIRMED' AND r.deleted = 0 "
            + "GROUP BY r.product_id")
    List<Map<String, Object>> sumConfirmedReturnedQuantityByDeliveryId(@org.apache.ibatis.annotations.Param("deliveryId") Long deliveryId);

}
