package cn.iocoder.yudao.module.fruit.service.record;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.fruit.controller.admin.record.vo.ProductionRecordPageReqVO;
import cn.iocoder.yudao.module.fruit.controller.admin.record.vo.ProductionRecordSaveReqVO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.record.ProductionRecordDO;

import javax.validation.Valid;

/**
 * 生产记录 Service
 *
 * @author backend-dev
 */
public interface ProductionRecordService {

    /**
     * 创建生产记录（DRAFT）
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createRecord(@Valid ProductionRecordSaveReqVO createReqVO);

    /**
     * 更新生产记录（仅 DRAFT）
     *
     * @param updateReqVO 更新信息
     */
    void updateRecord(@Valid ProductionRecordSaveReqVO updateReqVO);

    /**
     * 删除生产记录（仅 DRAFT）
     *
     * @param id 编号
     */
    void deleteRecord(Long id);

    /**
     * 确认生产记录：写投入流水 + 更新 last_production_date + 生成计件明细 + 状态 CONFIRMED
     *
     * @param id 编号
     */
    void confirmRecord(Long id);

    /**
     * 反确认生产记录：冲回投入流水 + 回退 last_production_date + 冲销计件明细 + 状态 CANCELLED
     *
     * @param id 编号
     */
    void cancelRecord(Long id);

    /**
     * 获得生产记录
     *
     * @param id 编号
     * @return 生产记录
     */
    ProductionRecordDO getRecord(Long id);

    /**
     * 获得生产记录分页
     *
     * @param pageReqVO 分页查询
     * @return 分页
     */
    PageResult<ProductionRecordDO> getRecordPage(ProductionRecordPageReqVO pageReqVO);

}
