package cn.iocoder.yudao.module.fruit.service.cost;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.fruit.controller.admin.cost.vo.FruitSalesCostDetailPageReqVO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.cost.FruitSalesCostDetailDO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.sales.SalesDeliveryItemDO;
import cn.iocoder.yudao.module.fruit.dal.mysql.cost.FruitSalesCostDetailMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.fruit.enums.ErrorCodeConstants.SALES_COST_SNAPSHOT_DUPLICATE;

/**
 * 销售出库成本快照 Service 实现类
 *
 * <p>发货 confirm 时同事务写快照（D37），批次成本 ESTIMATED 时填 unit_cost/cost_amount，
 * PENDING 时为 null（INV-4，不伪造 0）。批次成本重算后由 cascadeUpdateByBatchId 级联补齐。
 *
 * @author backend-dev
 */
@Service
@Validated
public class SalesCostServiceImpl implements SalesCostService {

    /** 成本金额精度（元，2 位） */
    private static final int COST_AMOUNT_SCALE = 2;

    @Resource
    private FruitSalesCostDetailMapper salesCostDetailMapper;
    @Resource
    private BatchCostService batchCostService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void writeSnapshotOnConfirm(SalesDeliveryItemDO item, Long deliveryId) {
        // 查批次单位估算成本：ESTIMATED 有值，PENDING 为 null
        BigDecimal unitCost = batchCostService.getBatchUnitCost(item.getBatchId());
        FruitSalesCostDetailDO snapshot = FruitSalesCostDetailDO.builder()
                .deliveryId(deliveryId)
                .deliveryItemId(item.getId())
                .batchId(item.getBatchId())
                .productId(item.getProductId())
                .soldWeight(item.getQuantity())
                .unitCost(unitCost)
                .calcStatus(unitCost != null
                        ? FruitSalesCostDetailDO.CALC_STATUS_ESTIMATED
                        : FruitSalesCostDetailDO.CALC_STATUS_PENDING)
                .build();
        if (unitCost != null) {
            snapshot.setCostAmount(unitCost.multiply(item.getQuantity()).setScale(COST_AMOUNT_SCALE, RoundingMode.HALF_UP));
        }
        // uk(tenant_id,delivery_item_id) 兜底并发：同一发货明细只写一条
        FruitSalesCostDetailDO exists = salesCostDetailMapper.selectByDeliveryItemId(item.getId());
        if (exists != null) {
            throw exception(SALES_COST_SNAPSHOT_DUPLICATE);
        }
        salesCostDetailMapper.insert(snapshot);
    }

    @Override
    public void deleteByDeliveryId(Long deliveryId) {
        salesCostDetailMapper.deleteByDeliveryId(deliveryId);
    }

    @Override
    public PageResult<FruitSalesCostDetailDO> getSalesCostPage(FruitSalesCostDetailPageReqVO pageReqVO) {
        return salesCostDetailMapper.selectPage(pageReqVO);
    }

}
