package cn.iocoder.yudao.module.fruit.dal.mysql.inventory;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.fruit.controller.admin.inventory.vo.InventoryTransactionPageReqVO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.inventory.InventoryTransactionDO;
import org.apache.ibatis.annotations.Mapper;

/**
 * 库存流水 Mapper
 *
 * @author backend-dev
 */
@Mapper
public interface InventoryTransactionMapper extends BaseMapperX<InventoryTransactionDO> {

    default PageResult<InventoryTransactionDO> selectPage(InventoryTransactionPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<InventoryTransactionDO>()
                .eqIfPresent(InventoryTransactionDO::getBizType, reqVO.getBizType())
                .eqIfPresent(InventoryTransactionDO::getSourceType, reqVO.getSourceType())
                .eqIfPresent(InventoryTransactionDO::getSourceId, reqVO.getSourceId())
                .eqIfPresent(InventoryTransactionDO::getProductId, reqVO.getProductId())
                .eqIfPresent(InventoryTransactionDO::getBatchId, reqVO.getBatchId())
                .eqIfPresent(InventoryTransactionDO::getWarehouseId, reqVO.getWarehouseId())
                .eqIfPresent(InventoryTransactionDO::getLocationId, reqVO.getLocationId())
                .betweenIfPresent(InventoryTransactionDO::getOccurredAt, reqVO.getOccurredAtStart(), reqVO.getOccurredAtEnd())
                .orderByDesc(InventoryTransactionDO::getId));
    }

}
