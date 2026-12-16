package cn.iocoder.yudao.module.fruit.service.sales;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.fruit.controller.admin.sales.vo.delivery.SalesDeliveryCandidateBatchReqVO;
import cn.iocoder.yudao.module.fruit.controller.admin.sales.vo.delivery.SalesDeliveryCandidateBatchRespVO;
import cn.iocoder.yudao.module.fruit.controller.admin.sales.vo.delivery.SalesDeliveryPageReqVO;
import cn.iocoder.yudao.module.fruit.controller.admin.sales.vo.delivery.SalesDeliverySaveReqVO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.sales.SalesDeliveryDO;

import javax.validation.Valid;
import java.util.List;

/**
 * 销售发货单 Service 接口
 *
 * @author backend-dev
 */
public interface SalesDeliveryService {

    Long createDelivery(@Valid SalesDeliverySaveReqVO createReqVO);

    void updateDelivery(@Valid SalesDeliverySaveReqVO updateReqVO);

    void deleteDelivery(Long id);

    void deleteDeliveryList(List<Long> ids);

    SalesDeliveryDO getDelivery(Long id);

    PageResult<SalesDeliveryDO> getDeliveryPage(SalesDeliveryPageReqVO pageReqVO);

    /** FIFO 候选批次（按订单下各产品的可用余额行，入库时间升序） */
    List<SalesDeliveryCandidateBatchRespVO> getCandidateBatches(@Valid SalesDeliveryCandidateBatchReqVO reqVO);

    void confirmDelivery(Long id);

    void cancelDelivery(Long id, String cancelReason);

}
