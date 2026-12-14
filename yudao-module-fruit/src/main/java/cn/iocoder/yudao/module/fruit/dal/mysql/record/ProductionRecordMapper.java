package cn.iocoder.yudao.module.fruit.dal.mysql.record;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.fruit.controller.admin.record.vo.ProductionRecordPageReqVO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.record.ProductionRecordDO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDate;

/**
 * 生产记录 Mapper
 *
 * @author backend-dev
 */
@Mapper
public interface ProductionRecordMapper extends BaseMapperX<ProductionRecordDO> {

    default PageResult<ProductionRecordDO> selectPage(ProductionRecordPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<ProductionRecordDO>()
                .eqIfPresent(ProductionRecordDO::getProductionBatchId, reqVO.getProductionBatchId())
                .eqIfPresent(ProductionRecordDO::getFruitTypeId, reqVO.getFruitTypeId())
                .eqIfPresent(ProductionRecordDO::getEmployeeId, reqVO.getEmployeeId())
                .eqIfPresent(ProductionRecordDO::getStatus, reqVO.getStatus())
                .orderByDesc(ProductionRecordDO::getId));
    }

    // 含已删除行的记录号查询（raw SQL 绕过逻辑删除，租户拦截器自动追加 tenant_id）
    @Select("SELECT * FROM fruit_production_record WHERE record_no = #{recordNo} LIMIT 1")
    ProductionRecordDO selectByRecordNoIncludeDeleted(@Param("recordNo") String recordNo);

    /**
     * 统计指定批次下指定状态的生产记录数（close 校验 DRAFT，D18）
     *
     * @param batchId 批次编号
     * @param status  状态（DRAFT/CONFIRMED/CANCELLED）
     * @return 记录数
     */
    default Long selectCountByBatchIdAndStatus(Long batchId, String status) {
        return selectCount(new LambdaQueryWrapperX<ProductionRecordDO>()
                .eq(ProductionRecordDO::getProductionBatchId, batchId)
                .eq(ProductionRecordDO::getStatus, status));
    }

    /**
     * 查询指定批次 CONFIRMED 生产记录的最大生产日期（cancel 回退 last_production_date 用，INV-13）
     *
     * @param batchId 批次编号
     * @return 最大生产日期，无 CONFIRMED 记录返回 null
     */
    @org.apache.ibatis.annotations.Select("SELECT MAX(production_date) FROM fruit_production_record " +
            "WHERE production_batch_id = #{batchId} AND status = 'CONFIRMED' AND deleted = 0")
    LocalDate selectMaxProductionDateByBatchId(@org.apache.ibatis.annotations.Param("batchId") Long batchId);

}
