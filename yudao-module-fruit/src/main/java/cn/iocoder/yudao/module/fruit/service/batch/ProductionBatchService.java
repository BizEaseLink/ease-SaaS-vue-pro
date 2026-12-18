package cn.iocoder.yudao.module.fruit.service.batch;

import java.util.*;
import java.time.LocalDate;
import javax.validation.*;
import cn.iocoder.yudao.module.fruit.controller.admin.batch.vo.*;
import cn.iocoder.yudao.module.fruit.dal.dataobject.batch.ProductionBatchDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;

/**
 * 生产批次 Service 接口
 *
 * @author backend-dev
 */
public interface ProductionBatchService {

    /**
     * 创建生产批次
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createBatch(@Valid ProductionBatchSaveReqVO createReqVO);

    /**
     * 更新生产批次
     *
     * @param updateReqVO 更新信息
     */
    void updateBatch(@Valid ProductionBatchSaveReqVO updateReqVO);

    /**
     * 删除生产批次
     *
     * @param id 编号
     */
    void deleteBatch(Long id);

    /**
     * 批量删除生产批次
     *
     * @param ids 编号列表
     */
    void deleteBatchList(List<Long> ids);

    /**
     * 获得生产批次
     *
     * @param id 编号
     * @return 生产批次
     */
    ProductionBatchDO getBatch(Long id);

    /**
     * 获得生产批次分页
     *
     * @param pageReqVO 分页查询
     * @return 生产批次分页
     */
    PageResult<ProductionBatchDO> getBatchPage(ProductionBatchPageReqVO pageReqVO);

    /**
     * 推荐批次：2 自然日推荐，按品种 batch_interval_days 判断 canReuse（INV-12）
     *
     * @param fruitTypeId     品种编号
     * @param productionDate  基准日（计划生产日期，可空，空则取当天）
     * @return 推荐结果（推荐批次 + 可选批次 + 间隔天数 + dayGap + canReuse）
     */
    ProductionBatchRecommendRespVO recommendBatch(@Valid Long fruitTypeId, LocalDate productionDate);

    /**
     * 关闭批次：不强制余额=0；算初加工去皮损耗（D18）
     *
     * @param reqVO 关闭请求
     */
    void closeBatch(@Valid ProductionBatchCloseReqVO reqVO);

    /**
     * 重开批次：权限控制 + 记录原因
     *
     * @param reqVO 重开请求
     */
    void reopenBatch(@Valid ProductionBatchReopenReqVO reqVO);

    /**
     * 批次统计：累计 1/2/3 与两种损耗（D18）
     *
     * @param batchId 批次编号
     * @return 统计结果
     */
    ProductionBatchStatisticsRespVO getBatchStatistics(@Valid Long batchId);

    /**
     * 更新批次最近生产日期（INV-13：仅实际生产记录 confirm/cancel 触发）
     *
     * @param batchId        批次编号
     * @param productionDate 生产日期（cancel 传重算后的最大日期，无则 null）
     */
    void updateLastProductionDate(Long batchId, LocalDate productionDate);

    /**
     * 自动关闭过期批次：最后生产日距今超 7 天的 OPEN 批次自动置 CLOSED（INV-29）
     *
     * @return 本次自动关闭的批次数量
     */
    int autoCloseExpiredBatches();

}
