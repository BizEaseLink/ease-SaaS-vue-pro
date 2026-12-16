package cn.iocoder.yudao.module.fruit.service.sales;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.fruit.controller.admin.sales.vo.order.SalesOrderPageReqVO;
import cn.iocoder.yudao.module.fruit.controller.admin.sales.vo.order.SalesOrderSaveReqVO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.sales.SalesOrderDO;

import javax.validation.Valid;
import java.util.List;

/**
 * 销售订单 Service 接口
 *
 * @author backend-dev
 */
public interface SalesOrderService {

    Long createOrder(@Valid SalesOrderSaveReqVO createReqVO);

    void updateOrder(@Valid SalesOrderSaveReqVO updateReqVO);

    void deleteOrder(Long id);

    void deleteOrderList(List<Long> ids);

    SalesOrderDO getOrder(Long id);

    PageResult<SalesOrderDO> getOrderPage(SalesOrderPageReqVO pageReqVO);

    void confirmOrder(Long id);

    void cancelOrder(Long id, String cancelReason);

}
