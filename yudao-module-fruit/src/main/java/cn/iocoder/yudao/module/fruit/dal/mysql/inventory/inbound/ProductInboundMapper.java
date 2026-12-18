package cn.iocoder.yudao.module.fruit.dal.mysql.inventory.inbound;

import java.util.*;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.fruit.controller.admin.inventory.vo.inbound.ProductInboundPageReqVO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.inventory.inbound.ProductInboundDO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.inventory.outbound.BatchInboundTimeDO;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 成品入库单（头）Mapper
 *
 * @author backend-dev
 */
@Mapper
public interface ProductInboundMapper extends BaseMapperX<ProductInboundDO> {

    default PageResult<ProductInboundDO> selectPage(ProductInboundPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<ProductInboundDO>()
                .eqIfPresent(ProductInboundDO::getInboundNo, reqVO.getInboundNo())
                .eqIfPresent(ProductInboundDO::getBatchId, reqVO.getBatchId())
                .eqIfPresent(ProductInboundDO::getWarehouseId, reqVO.getWarehouseId())
                .eqIfPresent(ProductInboundDO::getStatus, reqVO.getStatus())
                .geIfPresent(ProductInboundDO::getInboundTime, reqVO.getInboundTimeStart())
                .leIfPresent(ProductInboundDO::getInboundTime, reqVO.getInboundTimeEnd())
                .orderByDesc(ProductInboundDO::getId));
    }

    // [D13-A] 含已删除行的入库单号查询（绕过逻辑删除）
    @org.apache.ibatis.annotations.Select("SELECT * FROM fruit_product_inbound WHERE inbound_no = #{inboundNo} LIMIT 1")
    ProductInboundDO selectByInboundNoIncludeDeleted(@org.apache.ibatis.annotations.Param("inboundNo") String inboundNo);

    default ProductInboundDO selectByInboundNo(String inboundNo) {
        return selectOne(ProductInboundDO::getInboundNo, inboundNo);
    }

    /**
     * 条件更新：仅当状态等于 expectedStatus 时更新，影响行数=0 表示状态已被并发变更
     */
    default int updateByIdAndStatus(@Param("id") Long id,
                                    @Param("expectedStatus") String expectedStatus,
                                    @Param("updateObj") ProductInboundDO updateObj) {
        return update(updateObj, new LambdaUpdateWrapper<ProductInboundDO>()
                .eq(ProductInboundDO::getId, id)
                .eq(ProductInboundDO::getStatus, expectedStatus));
    }

    /**
     * 查询指定批次集合中每个批次的最早入库时间（仅 CONFIRMED，FIFO 排序键，D25）
     * 租户拦截器自动追加 tenant_id 条件
     */
    @org.apache.ibatis.annotations.Select("<script>SELECT batch_id, MIN(inbound_time) AS inbound_time "
            + "FROM fruit_product_inbound WHERE status = 'CONFIRMED' AND deleted = 0 "
            + "AND batch_id IN <foreach collection='batchIds' item='id' open='(' separator=',' close=')'>#{id}</foreach> "
            + "GROUP BY batch_id</script>")
    List<BatchInboundTimeDO> selectEarliestInboundTimeByBatchIds(@Param("batchIds") Collection<Long> batchIds);

    /**
     * 汇总批次成品总产出重量（kg）：JOIN 入库明细，仅已确认入库单（INV-16 单位成本分母）
     * 租户拦截器自动追加 tenant_id
     */
    @org.apache.ibatis.annotations.Select("SELECT CAST(SUM(i.quantity) AS DECIMAL(12,3)) "
            + "FROM fruit_product_inbound_item i "
            + "JOIN fruit_product_inbound h ON i.inbound_id = h.id AND h.deleted = 0 "
            + "WHERE i.deleted = 0 AND h.batch_id = #{batchId} AND h.status = 'CONFIRMED'")
    java.math.BigDecimal sumOutputWeightByBatchId(@Param("batchId") Long batchId);

    /** 看板：已确认成品入库重量合计（按入库时间，D36 生产维度） */
    @org.apache.ibatis.annotations.Select("SELECT CAST(SUM(i.quantity) AS DECIMAL(12,3)) "
            + "FROM fruit_product_inbound_item i "
            + "JOIN fruit_product_inbound h ON i.inbound_id = h.id AND h.deleted = 0 "
            + "WHERE i.deleted = 0 AND h.status = 'CONFIRMED' "
            + "AND h.inbound_time BETWEEN #{start} AND #{end}")
    java.math.BigDecimal sumConfirmedWeightByTimeRange(@Param("start") java.time.LocalDateTime start,
            @Param("end") java.time.LocalDateTime end);

}
