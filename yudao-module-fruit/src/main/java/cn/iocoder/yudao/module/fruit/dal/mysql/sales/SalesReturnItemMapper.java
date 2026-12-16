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

}
