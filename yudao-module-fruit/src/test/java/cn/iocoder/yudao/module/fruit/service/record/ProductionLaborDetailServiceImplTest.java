package cn.iocoder.yudao.module.fruit.service.record;

import cn.iocoder.yudao.framework.test.core.ut.BaseDbUnitTest;
import cn.iocoder.yudao.module.fruit.controller.admin.record.vo.ProductionLaborDetailSummaryRespVO;
import cn.iocoder.yudao.module.fruit.dal.mysql.record.ProductionLaborDetailMapper;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * {@link ProductionLaborDetailServiceImpl} 的单元测试类（阶段 4 BE-4.3）
 *
 * @author backend-dev
 */
@Import(ProductionLaborDetailServiceImpl.class)
public class ProductionLaborDetailServiceImplTest extends BaseDbUnitTest {

    @Resource
    private ProductionLaborDetailServiceImpl laborDetailService;

    @MockBean
    private ProductionLaborDetailMapper laborDetailMapper;

    // ==================== summary ====================

    @Test
    public void testGetLaborDetailSummary_success() {
        // 场景：汇总查询按员工/品种/工序/日期分组，返回数量与金额
        ProductionLaborDetailMapper.ProductionLaborDetailSummaryRow row =
                new ProductionLaborDetailMapper.ProductionLaborDetailSummaryRow();
        row.setEmployeeId(300L);
        row.setFruitTypeId(400L);
        row.setProcessTypeId(500L);
        row.setProductionDate(LocalDate.of(2026, 12, 10));
        row.setQuantity(new BigDecimal("10.000"));
        row.setAmount(new BigDecimal("50.00"));
        when(laborDetailMapper.selectSummary(any(), any(), any()))
                .thenReturn(Collections.singletonList(row));

        List<ProductionLaborDetailSummaryRespVO> result =
                laborDetailService.getLaborDetailSummary(null, null, null);

        assertEquals(1, result.size());
        assertEquals(300L, result.get(0).getEmployeeId());
        assertEquals(new BigDecimal("50.00"), result.get(0).getAmount());
    }

}
