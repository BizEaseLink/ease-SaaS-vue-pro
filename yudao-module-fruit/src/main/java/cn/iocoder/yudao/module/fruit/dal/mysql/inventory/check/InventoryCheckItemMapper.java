package cn.iocoder.yudao.module.fruit.dal.mysql.inventory.check;

import java.util.*;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.fruit.dal.dataobject.inventory.check.InventoryCheckItemDO;
import org.apache.ibatis.annotations.Mapper;

/**
 * 库存盘点明细 Mapper
 *
 * @author backend-dev
 */
@Mapper
public interface InventoryCheckItemMapper extends BaseMapperX<InventoryCheckItemDO> {

    default List<InventoryCheckItemDO> selectListByCheckId(Long checkId) {
        return selectList(InventoryCheckItemDO::getCheckId, checkId);
    }

    default void deleteByCheckId(Long checkId) {
        delete(InventoryCheckItemDO::getCheckId, checkId);
    }

}
