package cn.iocoder.yudao.module.fruit.dal.mysql.inventory;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.fruit.controller.admin.inventory.vo.InventoryTransactionPageReqVO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.inventory.InventoryTransactionDO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.math.BigDecimal;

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
                .eqIfPresent(InventoryTransactionDO::getTransactionType, reqVO.getTransactionType())
                .eqIfPresent(InventoryTransactionDO::getSourceType, reqVO.getSourceType())
                .eqIfPresent(InventoryTransactionDO::getSourceId, reqVO.getSourceId())
                .eqIfPresent(InventoryTransactionDO::getProductId, reqVO.getProductId())
                .eqIfPresent(InventoryTransactionDO::getBatchId, reqVO.getBatchId())
                .eqIfPresent(InventoryTransactionDO::getWarehouseId, reqVO.getWarehouseId())
                .eqIfPresent(InventoryTransactionDO::getLocationId, reqVO.getLocationId())
                .betweenIfPresent(InventoryTransactionDO::getOccurredAt, reqVO.getOccurredAtStart(), reqVO.getOccurredAtEnd())
                .orderByDesc(InventoryTransactionDO::getId));
    }

    /**
     * 按批次 + 流水类型 + 业务类型聚合 quantity（累计量计算，D18）
     *
     * @param batchId         批次编号
     * @param transactionType 流水类型（IN/OUT/ADJUST 等）
     * @param bizType         业务类型（RECEIPT/PRODUCTION_INPUT 等）
     * @return 聚合值（无记录返回 0）
     */
    @Select("SELECT COALESCE(SUM(quantity), 0) FROM fruit_inventory_transaction " +
            "WHERE batch_id = #{batchId} AND transaction_type = #{transactionType} AND biz_type = #{bizType} AND deleted = 0")
    BigDecimal sumQuantityByBatch(@Param("batchId") Long batchId,
                                  @Param("transactionType") String transactionType,
                                  @Param("bizType") String bizType);

}
