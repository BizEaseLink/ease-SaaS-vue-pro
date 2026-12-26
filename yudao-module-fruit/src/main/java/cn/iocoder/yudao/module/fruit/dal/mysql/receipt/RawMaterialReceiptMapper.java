package cn.iocoder.yudao.module.fruit.dal.mysql.receipt;

import java.util.*;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.fruit.dal.dataobject.receipt.RawMaterialReceiptDO;
import org.apache.ibatis.annotations.Mapper;
import cn.iocoder.yudao.module.fruit.controller.admin.receipt.vo.*;

/**
 * 原料验收单（头）Mapper
 *
 * @author backend-dev
 */
@Mapper
public interface RawMaterialReceiptMapper extends BaseMapperX<RawMaterialReceiptDO> {

    default PageResult<RawMaterialReceiptDO> selectPage(RawMaterialReceiptPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<RawMaterialReceiptDO>()
                .eqIfPresent(RawMaterialReceiptDO::getReceiptNo, reqVO.getReceiptNo())
                .eqIfPresent(RawMaterialReceiptDO::getSupplierId, reqVO.getSupplierId())
                .eqIfPresent(RawMaterialReceiptDO::getProductionBatchId, reqVO.getProductionBatchId())
                .eqIfPresent(RawMaterialReceiptDO::getStatus, reqVO.getStatus())
                .betweenIfPresent(RawMaterialReceiptDO::getReceiptDate, reqVO.getReceiptDate())
                .orderByDesc(RawMaterialReceiptDO::getId));
    }

    // [D13-A] 含已删除行的验收单号查询（raw SQL 绕过逻辑删除，租户拦截器自动追加 tenant_id）
    @org.apache.ibatis.annotations.Select("SELECT * FROM fruit_raw_material_receipt WHERE receipt_no = #{receiptNo} LIMIT 1")
    RawMaterialReceiptDO selectByReceiptNoIncludeDeleted(@org.apache.ibatis.annotations.Param("receiptNo") String receiptNo);

    default RawMaterialReceiptDO selectByReceiptNo(String receiptNo) {
        return selectOne(RawMaterialReceiptDO::getReceiptNo, receiptNo);
    }

    /**
     * 汇总批次已确认验收单采购金额（全额，D34）：仅 CONFIRMED，Σ total_amount
     * 租户拦截器自动追加 tenant_id
     */
    @org.apache.ibatis.annotations.Select("SELECT CAST(SUM(total_amount) AS DECIMAL(14,2)) "
            + "FROM fruit_raw_material_receipt "
            + "WHERE production_batch_id = #{batchId} AND status = 'CONFIRMED' AND deleted = 0")
    java.math.BigDecimal sumConfirmedAmountByBatchId(@org.apache.ibatis.annotations.Param("batchId") Long batchId);

    /**
     * 查询批次下已确认验收单列表（追溯来源，D34）
     */
    default List<RawMaterialReceiptDO> selectConfirmedListByBatchId(Long batchId) {
        return selectList(new LambdaQueryWrapperX<RawMaterialReceiptDO>()
                .eq(RawMaterialReceiptDO::getProductionBatchId, batchId)
                .eq(RawMaterialReceiptDO::getStatus, "CONFIRMED")
                .orderByAsc(RawMaterialReceiptDO::getId));
    }

    /** 看板：已确认验收入库重量合计（按验收日，D36） */
    @org.apache.ibatis.annotations.Select("SELECT CAST(SUM(total_accepted_weight) AS DECIMAL(12,3)) "
            + "FROM fruit_raw_material_receipt WHERE status = 'CONFIRMED' AND deleted = 0 "
            + "AND receipt_date BETWEEN #{start} AND #{end}")
    java.math.BigDecimal sumConfirmedWeightByDateRange(@org.apache.ibatis.annotations.Param("start") java.time.LocalDate start,
            @org.apache.ibatis.annotations.Param("end") java.time.LocalDate end);

    /** 看板：已确认验收采购金额合计（按验收日，D36） */
    @org.apache.ibatis.annotations.Select("SELECT CAST(SUM(total_amount) AS DECIMAL(14,2)) "
            + "FROM fruit_raw_material_receipt WHERE status = 'CONFIRMED' AND deleted = 0 "
            + "AND receipt_date BETWEEN #{start} AND #{end}")
    java.math.BigDecimal sumConfirmedAmountByDateRange(@org.apache.ibatis.annotations.Param("start") java.time.LocalDate start,
            @org.apache.ibatis.annotations.Param("end") java.time.LocalDate end);

    /** 看板排名：按供应商汇总已确认验收采购金额（按验收日，D36），返回 supplier_id/amount */
    @org.apache.ibatis.annotations.Select("SELECT supplier_id AS targetId, "
            + "CAST(SUM(total_amount) AS DECIMAL(14,2)) AS amount "
            + "FROM fruit_raw_material_receipt WHERE status = 'CONFIRMED' AND deleted = 0 "
            + "AND receipt_date BETWEEN #{start} AND #{end} AND supplier_id IS NOT NULL "
            + "GROUP BY supplier_id ORDER BY amount DESC")
    List<java.util.Map<String, Object>> selectSupplierRank(@org.apache.ibatis.annotations.Param("start") java.time.LocalDate start,
            @org.apache.ibatis.annotations.Param("end") java.time.LocalDate end);

}
