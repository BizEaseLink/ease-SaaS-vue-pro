package cn.iocoder.yudao.module.fruit.service.sales;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.fruit.controller.admin.sales.vo.returns.SalesReturnPageReqVO;
import cn.iocoder.yudao.module.fruit.controller.admin.sales.vo.returns.SalesReturnSaveReqVO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.sales.SalesReturnDO;

import javax.validation.Valid;
import java.util.List;

/**
 * 销售退货单 Service 接口
 *
 * @author backend-dev
 */
public interface SalesReturnService {

    Long createReturn(@Valid SalesReturnSaveReqVO createReqVO);

    void updateReturn(@Valid SalesReturnSaveReqVO updateReqVO);

    void deleteReturn(Long id);

    void deleteReturnList(List<Long> ids);

    SalesReturnDO getReturn(Long id);

    PageResult<SalesReturnDO> getReturnPage(SalesReturnPageReqVO pageReqVO);

    void confirmReturn(Long id);

    void cancelReturn(Long id, String cancelReason);

}
