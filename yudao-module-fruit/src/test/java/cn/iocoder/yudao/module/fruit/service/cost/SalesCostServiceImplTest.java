package cn.iocoder.yudao.module.fruit.service.cost;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.test.core.ut.BaseDbUnitTest;
import cn.iocoder.yudao.module.fruit.controller.admin.cost.vo.FruitSalesCostDetailPageReqVO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.cost.FruitSalesCostDetailDO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.sales.SalesDeliveryItemDO;
import cn.iocoder.yudao.module.fruit.dal.mysql.cost.FruitSalesCostDetailMapper;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.Collections;

import static cn.iocoder.yudao.framework.test.core.util.AssertUtils.assertServiceException;
import static cn.iocoder.yudao.module.fruit.enums.ErrorCodeConstants.SALES_COST_SNAPSHOT_DUPLICATE;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * {@link SalesCostServiceImpl} 单元测试类（BE-7.3）
 *
 * <p>覆盖：发货 confirm 写快照（ESTIMATED 有值 / PENDING 为 null，INV-4）、重复写快照、
 * 发货 cancel 删快照、分页查询。
 *
 * @author backend-dev
 */
@Import(SalesCostServiceImpl.class)
public class SalesCostServiceImplTest extends BaseDbUnitTest {

    @Resource
    private SalesCostServiceImpl salesCostService;

    @MockBean
    private FruitSalesCostDetailMapper salesCostDetailMapper;
    @MockBean
    private BatchCostService batchCostService;

    private SalesDeliveryItemDO buildItem(Long batchId, BigDecimal quantity) {
        return SalesDeliveryItemDO.builder()
                .id(5120L)
                .batchId(batchId)
                .productId(4096L)
                .quantity(quantity)
                .unitPrice(new BigDecimal("100.00"))
                .amount(quantity.multiply(new BigDecimal("100.00")))
                .build();
    }

    @Test
    void testWriteSnapshotOnConfirm_estimated() {
        // 批次成本 ESTIMATED：unit_cost/cost_amount 有值
        when(batchCostService.getBatchUnitCost(2048L)).thenReturn(new BigDecimal("15.0000"));
        when(salesCostDetailMapper.selectByDeliveryItemId(5120L)).thenReturn(null);

        salesCostService.writeSnapshotOnConfirm(buildItem(2048L, new BigDecimal("100.000")), 1024L);

        // 校验写入快照：ESTIMATED + cost_amount = 15 × 100 = 1500
        org.mockito.ArgumentCaptor<FruitSalesCostDetailDO> captor =
                org.mockito.ArgumentCaptor.forClass(FruitSalesCostDetailDO.class);
        verify(salesCostDetailMapper).insert(captor.capture());
        FruitSalesCostDetailDO snapshot = captor.getValue();
        assertEquals("ESTIMATED", snapshot.getCalcStatus());
        assertEquals(new BigDecimal("15.0000"), snapshot.getUnitCost());
        assertEquals(new BigDecimal("1500.00"), snapshot.getCostAmount());
        assertEquals(new BigDecimal("100.000"), snapshot.getSoldWeight());
        assertEquals(1024L, snapshot.getDeliveryId());
        assertEquals(5120L, snapshot.getDeliveryItemId());
    }

    @Test
    void testWriteSnapshotOnConfirm_pending_nullValues() {
        // 批次成本 PENDING：unit_cost/cost_amount 为 null（INV-4 不伪造 0）
        when(batchCostService.getBatchUnitCost(2048L)).thenReturn(null);
        when(salesCostDetailMapper.selectByDeliveryItemId(5120L)).thenReturn(null);

        salesCostService.writeSnapshotOnConfirm(buildItem(2048L, new BigDecimal("100.000")), 1024L);

        org.mockito.ArgumentCaptor<FruitSalesCostDetailDO> captor =
                org.mockito.ArgumentCaptor.forClass(FruitSalesCostDetailDO.class);
        verify(salesCostDetailMapper).insert(captor.capture());
        FruitSalesCostDetailDO snapshot = captor.getValue();
        assertEquals("PENDING", snapshot.getCalcStatus());
        assertNull(snapshot.getUnitCost());
        assertNull(snapshot.getCostAmount());
    }

    @Test
    void testWriteSnapshotOnConfirm_duplicate() {
        // 同一发货明细已写快照 → 拒绝（uk 兜底并发）
        when(batchCostService.getBatchUnitCost(2048L)).thenReturn(new BigDecimal("15.0000"));
        when(salesCostDetailMapper.selectByDeliveryItemId(5120L))
                .thenReturn(new FruitSalesCostDetailDO().setDeliveryItemId(5120L));

        assertServiceException(
                () -> salesCostService.writeSnapshotOnConfirm(buildItem(2048L, new BigDecimal("100.000")), 1024L),
                SALES_COST_SNAPSHOT_DUPLICATE);
        verify(salesCostDetailMapper, never()).insert(any(FruitSalesCostDetailDO.class));
    }

    @Test
    void testDeleteByDeliveryId() {
        salesCostService.deleteByDeliveryId(1024L);
        verify(salesCostDetailMapper).deleteByDeliveryId(1024L);
    }

    @Test
    void testGetSalesCostPage() {
        FruitSalesCostDetailPageReqVO reqVO = new FruitSalesCostDetailPageReqVO();
        reqVO.setBatchId(2048L);
        when(salesCostDetailMapper.selectPage(reqVO))
                .thenReturn(new PageResult<>(Collections.emptyList(), 0L));

        PageResult<FruitSalesCostDetailDO> page = salesCostService.getSalesCostPage(reqVO);
        assertEquals(0L, page.getTotal());
        verify(salesCostDetailMapper).selectPage(reqVO);
    }

}
