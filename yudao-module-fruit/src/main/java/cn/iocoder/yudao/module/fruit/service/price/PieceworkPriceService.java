package cn.iocoder.yudao.module.fruit.service.price;

import java.util.*;
import javax.validation.*;
import cn.iocoder.yudao.module.fruit.controller.admin.price.vo.*;
import cn.iocoder.yudao.module.fruit.dal.dataobject.price.PieceworkPriceDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;

/**
 * 计件默认单价 Service 接口
 *
 * @author backend-dev
 */
public interface PieceworkPriceService {

    /**
     * 创建计件默认单价
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createPieceworkPrice(@Valid PieceworkPriceSaveReqVO createReqVO);

    /**
     * 更新计件默认单价
     *
     * @param updateReqVO 更新信息
     */
    void updatePieceworkPrice(@Valid PieceworkPriceSaveReqVO updateReqVO);

    /**
     * 删除计件默认单价
     *
     * @param id 编号
     */
    void deletePieceworkPrice(Long id);

    /**
    * 批量删除计件默认单价
    *
    * @param ids 编号
    */
    void deletePieceworkPriceList(List<Long> ids);

    /**
     * 获得计件默认单价
     *
     * @param id 编号
     * @return 计件默认单价
     */
    PieceworkPriceDO getPieceworkPrice(Long id);

    /**
     * 获得计件默认单价分页
     *
     * @param pageReqVO 分页查询
     * @return 计件默认单价分页
     */
    PageResult<PieceworkPriceDO> getPieceworkPricePage(PieceworkPricePageReqVO pageReqVO);


    /**
     * 获得计件默认单价列表（按品种/工序过滤，仅启用的）
     *
     * @param fruitTypeId 水果品种编号（可空）
     * @param processTypeId 工序编号（可空）
     * @return 计件默认单价列表
     */
    List<PieceworkPriceDO> getPieceworkPriceList(Long fruitTypeId, Long processTypeId);

}
