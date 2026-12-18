package cn.iocoder.yudao.module.fruit.service.cost;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.fruit.controller.admin.cost.vo.FruitSalesCostDetailPageReqVO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.cost.FruitSalesCostDetailDO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.sales.SalesDeliveryItemDO;

/**
 * 销售出库成本快照 Service
 *
 * @author backend-dev
 */
public interface SalesCostService {

    /**
     * 发货 confirm 时同事务写销售成本快照（D37）
     * 批次成本 ESTIMATED：unit_cost/cost_amount 有值；PENDING：为 null（INV-4）
     *
     * @param item       发货明细（已回写 batch_id）
     * @param deliveryId 发货单头编号
     */
    void writeSnapshotOnConfirm(SalesDeliveryItemDO item, Long deliveryId);

    /**
     * 发货 cancel 时删除该发货单的销售成本快照（取消即无销售，快照清除）
     *
     * @param deliveryId 发货单头编号
     */
    void deleteByDeliveryId(Long deliveryId);

    /**
     * 销售成本分页查询
     *
     * @param pageReqVO 分页查询条件
     * @return 销售成本快照分页
     */
    PageResult<FruitSalesCostDetailDO> getSalesCostPage(FruitSalesCostDetailPageReqVO pageReqVO);

}
