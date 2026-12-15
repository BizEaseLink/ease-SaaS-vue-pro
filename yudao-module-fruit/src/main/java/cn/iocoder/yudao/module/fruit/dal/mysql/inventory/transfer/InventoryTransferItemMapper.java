package cn.iocoder.yudao.module.fruit.dal.mysql.inventory.transfer;

import java.util.*;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.fruit.dal.dataobject.inventory.transfer.InventoryTransferItemDO;
import org.apache.ibatis.annotations.Mapper;

/**
 * 库存调拨明细 Mapper
 *
 * @author backend-dev
 */
@Mapper
public interface InventoryTransferItemMapper extends BaseMapperX<InventoryTransferItemDO> {

    default List<InventoryTransferItemDO> selectListByTransferId(Long transferId) {
        return selectList(InventoryTransferItemDO::getTransferId, transferId);
    }

    default void deleteByTransferId(Long transferId) {
        delete(InventoryTransferItemDO::getTransferId, transferId);
    }

}
