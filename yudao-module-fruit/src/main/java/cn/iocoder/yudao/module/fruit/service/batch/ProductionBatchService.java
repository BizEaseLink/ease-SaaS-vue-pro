package cn.iocoder.yudao.module.fruit.service.batch;

import java.util.*;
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

}
