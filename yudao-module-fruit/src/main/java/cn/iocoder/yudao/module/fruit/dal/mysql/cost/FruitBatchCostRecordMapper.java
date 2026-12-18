package cn.iocoder.yudao.module.fruit.dal.mysql.cost;

import java.util.*;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.fruit.dal.dataobject.cost.FruitBatchCostRecordDO;
import org.apache.ibatis.annotations.Mapper;

/**
 * 批次成本归集快照 Mapper
 *
 * @author backend-dev
 */
@Mapper
public interface FruitBatchCostRecordMapper extends BaseMapperX<FruitBatchCostRecordDO> {

    /** 按批次查询归集来源记录（detail 展示 + 汇总用） */
    default List<FruitBatchCostRecordDO> selectListByBatchId(Long batchId) {
        return selectList(FruitBatchCostRecordDO::getBatchId, batchId);
    }

    /** 物理删除批次全部归集记录（重算前清空旧快照，uk 不占位） */
    @org.apache.ibatis.annotations.Delete("DELETE FROM fruit_batch_cost_record WHERE batch_id = #{batchId}")
    void physicalDeleteByBatchId(@org.apache.ibatis.annotations.Param("batchId") Long batchId);

}
