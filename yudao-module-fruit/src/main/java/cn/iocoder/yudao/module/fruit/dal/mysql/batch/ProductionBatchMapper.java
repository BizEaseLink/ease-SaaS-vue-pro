package cn.iocoder.yudao.module.fruit.dal.mysql.batch;

import java.util.*;
import java.time.LocalDate;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import cn.iocoder.yudao.module.fruit.dal.dataobject.batch.ProductionBatchDO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import cn.iocoder.yudao.module.fruit.controller.admin.batch.vo.*;

/**
 * 生产批次 Mapper
 *
 * @author backend-dev
 */
@Mapper
public interface ProductionBatchMapper extends BaseMapperX<ProductionBatchDO> {

    default PageResult<ProductionBatchDO> selectPage(ProductionBatchPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<ProductionBatchDO>()
                .eqIfPresent(ProductionBatchDO::getBatchNo, reqVO.getBatchNo())
                .eqIfPresent(ProductionBatchDO::getFruitTypeId, reqVO.getFruitTypeId())
                .eqIfPresent(ProductionBatchDO::getStatus, reqVO.getStatus())
                .betweenIfPresent(ProductionBatchDO::getStartDate, reqVO.getStartDate())
                .orderByDesc(ProductionBatchDO::getId));
    }

    // [D13-A] 含已删除行的批次号查询（raw SQL 绕过逻辑删除，租户拦截器自动追加 tenant_id）
    @org.apache.ibatis.annotations.Select("SELECT * FROM fruit_production_batch WHERE batch_no = #{batchNo} LIMIT 1")
    ProductionBatchDO selectByBatchNoIncludeDeleted(@org.apache.ibatis.annotations.Param("batchNo") String batchNo);

    default ProductionBatchDO selectByBatchNo(String batchNo) {
        return selectOne(ProductionBatchDO::getBatchNo, batchNo);
    }

    /**
     * 条件更新：仅当状态等于 expectedStatus 时更新，影响行数=0 表示状态已被并发变更
     *
     * @return 影响行数
     */
    default int updateByIdAndStatus(@Param("id") Long id,
                                    @Param("expectedStatus") String expectedStatus,
                                    @Param("updateObj") ProductionBatchDO updateObj) {
        return update(updateObj, new LambdaUpdateWrapper<ProductionBatchDO>()
                .eq(ProductionBatchDO::getId, id)
                .eq(ProductionBatchDO::getStatus, expectedStatus));
    }

    /**
     * 更新最近生产日期：显式 set，允许置 null（cancel 最后一条 CONFIRMED 记录后需清空，
     * updateById 默认 NOT_NULL 策略会跳过 null 字段，故不能用 updateById）
     *
     * @return 影响行数
     */
    default int updateLastProductionDate(@Param("id") Long id,
                                         @Param("productionDate") LocalDate productionDate) {
        return update(null, new LambdaUpdateWrapper<ProductionBatchDO>()
                .set(ProductionBatchDO::getLastProductionDate, productionDate)
                .eq(ProductionBatchDO::getId, id));
    }

}
