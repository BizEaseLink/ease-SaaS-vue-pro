package cn.iocoder.yudao.module.fruit.service.cost;

import cn.iocoder.yudao.module.fruit.controller.admin.cost.vo.BatchCostDetailRespVO;

import java.math.BigDecimal;

/**
 * 批次成本归集 Service
 *
 * @author backend-dev
 */
public interface BatchCostService {

    /**
     * 查询批次成本明细（实时归集，不写快照）
     *
     * @param batchId 生产批次编号
     * @return 批次成本明细（含来源追溯、SKU 分摊、待核算判断）
     */
    BatchCostDetailRespVO getBatchCostDetail(Long batchId);

    /**
     * 手动触发批次成本重算：写 fruit_batch_cost_record 快照，
     * PENDING→ESTIMATED 时级联重算关联 fruit_sales_cost_detail（D37）
     *
     * @param batchId 生产批次编号
     * @return 重算后的批次成本明细
     */
    BatchCostDetailRespVO calculateBatchCost(Long batchId);

    /**
     * 查询批次单位估算成本（元/kg，实时归集）
     *
     * @param batchId 生产批次编号
     * @return 单位成本（PENDING 时为 null，INV-4）
     */
    BigDecimal getBatchUnitCost(Long batchId);

}
