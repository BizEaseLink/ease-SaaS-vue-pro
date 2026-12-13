package cn.iocoder.yudao.module.fruit.dal.mysql.record;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.fruit.dal.dataobject.record.ProductionRecordDO;
import org.apache.ibatis.annotations.Mapper;

/**
 * 生产记录 Mapper
 *
 * @author backend-dev
 */
@Mapper
public interface ProductionRecordMapper extends BaseMapperX<ProductionRecordDO> {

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

}
