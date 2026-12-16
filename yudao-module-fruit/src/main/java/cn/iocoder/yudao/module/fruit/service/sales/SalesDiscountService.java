package cn.iocoder.yudao.module.fruit.service.sales;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.fruit.controller.admin.sales.vo.discount.SalesDiscountPageReqVO;
import cn.iocoder.yudao.module.fruit.controller.admin.sales.vo.discount.SalesDiscountSaveReqVO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.sales.SalesDiscountDO;

import javax.validation.Valid;
import java.util.List;

/**
 * 销售折让单 Service 接口
 *
 * @author backend-dev
 */
public interface SalesDiscountService {

    Long createDiscount(@Valid SalesDiscountSaveReqVO createReqVO);

    void updateDiscount(@Valid SalesDiscountSaveReqVO updateReqVO);

    void deleteDiscount(Long id);

    void deleteDiscountList(List<Long> ids);

    SalesDiscountDO getDiscount(Long id);

    PageResult<SalesDiscountDO> getDiscountPage(SalesDiscountPageReqVO pageReqVO);

    void confirmDiscount(Long id);

    void cancelDiscount(Long id);

}
