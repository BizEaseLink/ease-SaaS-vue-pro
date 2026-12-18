package cn.iocoder.yudao.module.fruit.dal.mysql.cost;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.fruit.controller.admin.cost.vo.FruitSalesCostDetailPageReqVO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.cost.FruitSalesCostDetailDO;
import org.apache.ibatis.annotations.Mapper;

/**
 * 销售出库成本快照 Mapper
 *
 * @author backend-dev
 */
@Mapper
public interface FruitSalesCostDetailMapper extends BaseMapperX<FruitSalesCostDetailDO> {

    default PageResult<FruitSalesCostDetailDO> selectPage(FruitSalesCostDetailPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<FruitSalesCostDetailDO>()
                .eqIfPresent(FruitSalesCostDetailDO::getDeliveryId, reqVO.getDeliveryId())
                .eqIfPresent(FruitSalesCostDetailDO::getBatchId, reqVO.getBatchId())
                .eqIfPresent(FruitSalesCostDetailDO::getProductId, reqVO.getProductId())
                .eqIfPresent(FruitSalesCostDetailDO::getCalcStatus, reqVO.getCalcStatus())
                .orderByDesc(FruitSalesCostDetailDO::getId));
    }

    /** 按发货明细编号查询（BE-7.3 confirm 写快照前判重） */
    default FruitSalesCostDetailDO selectByDeliveryItemId(Long deliveryItemId) {
        return selectOne(FruitSalesCostDetailDO::getDeliveryItemId, deliveryItemId);
    }

    /** 按批次查询快照列表（级联重算用，D37） */
    default List<FruitSalesCostDetailDO> selectListByBatchId(Long batchId) {
        return selectList(FruitSalesCostDetailDO::getBatchId, batchId);
    }

    /** 按发货单头删除销售成本快照（发货 cancel 时清除，取消即无销售） */
    default int deleteByDeliveryId(Long deliveryId) {
        return delete(FruitSalesCostDetailDO::getDeliveryId, deliveryId);
    }

    /** 已核算销售成本合计（估算毛利减项，INV-16；仅 ESTIMATED 行，PENDING 不计入） */
    @org.apache.ibatis.annotations.Select(
            "SELECT COALESCE(SUM(cost_amount), 0) FROM fruit_sales_cost_detail " +
            "WHERE calc_status = 'ESTIMATED' AND deleted = 0")
    java.math.BigDecimal sumEstimatedCostAmount();

    /** 待核算销售成本行（PENDING，用于待核算批次清单，INV-4） */
    default List<FruitSalesCostDetailDO> selectPendingList() {
        return selectList(new LambdaQueryWrapperX<FruitSalesCostDetailDO>()
                .eq(FruitSalesCostDetailDO::getCalcStatus, FruitSalesCostDetailDO.CALC_STATUS_PENDING)
                .orderByAsc(FruitSalesCostDetailDO::getBatchId));
    }

    /**
     * 级联重算：批次 PENDING→ESTIMATED 时，更新关联销售成本快照（D37）。
     * cost_amount = unit_cost × sold_weight（按行计算，用原生 SQL 表达列运算）。
     */
    @org.apache.ibatis.annotations.Update("UPDATE fruit_sales_cost_detail " +
            "SET unit_cost = #{unitCost}, " +
            "    cost_amount = ROUND(#{unitCost} * sold_weight, 2), " +
            "    calc_status = #{calcStatus}, " +
            "    recalc_time = #{recalcTime}, " +
            "    update_time = NOW() " +
            "WHERE batch_id = #{batchId} AND calc_status = 'PENDING' AND deleted = 0")
    int cascadeUpdateByBatchId(@org.apache.ibatis.annotations.Param("batchId") Long batchId,
            @org.apache.ibatis.annotations.Param("unitCost") BigDecimal unitCost,
            @org.apache.ibatis.annotations.Param("calcStatus") String calcStatus,
            @org.apache.ibatis.annotations.Param("recalcTime") LocalDateTime recalcTime);

}
