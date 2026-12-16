package cn.iocoder.yudao.module.fruit.service.inventory;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.test.core.ut.BaseDbUnitTest;
import cn.iocoder.yudao.framework.tenant.core.context.TenantContextHolder;
import cn.iocoder.yudao.module.fruit.controller.admin.inventory.vo.InventoryBalancePageReqVO;
import cn.iocoder.yudao.module.fruit.controller.admin.inventory.vo.InventoryTransactionPageReqVO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.inventory.InventoryBalanceDO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.inventory.InventoryTransactionDO;
import cn.iocoder.yudao.module.fruit.dal.mysql.inventory.InventoryBalanceMapper;
import cn.iocoder.yudao.module.fruit.dal.mysql.inventory.InventoryTransactionMapper;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;

import javax.annotation.Resource;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

/**
 * 库存账本查询 Service 测试（BE-5.6 查询增强：余额/流水分页过滤字段透传）
 *
 * @author backend-dev
 */
@Import(InventoryServiceImpl.class)
public class InventoryServiceImplTest extends BaseDbUnitTest {

    @Resource
    private InventoryServiceImpl inventoryService;
    @MockBean
    private InventoryBalanceMapper inventoryBalanceMapper;
    @MockBean
    private InventoryTransactionMapper inventoryTransactionMapper;

    @BeforeEach
    public void setUpTenant() {
        TenantContextHolder.setTenantId(1L);
    }

    @AfterEach
    public void tearDownTenant() {
        TenantContextHolder.clear();
    }

    // ==================== 余额分页查询 ====================

    @Test
    public void testGetBalancePage_basicDelegation() {
        // 场景：余额分页委托 mapper，返回结果透传
        InventoryBalancePageReqVO reqVO = new InventoryBalancePageReqVO();
        reqVO.setProductId(100L);
        PageResult<InventoryBalanceDO> page = new PageResult<>(Collections.singletonList(new InventoryBalanceDO()), 1L);
        when(inventoryBalanceMapper.selectPage(any(InventoryBalancePageReqVO.class))).thenReturn(page);

        PageResult<InventoryBalanceDO> result = inventoryService.getBalancePage(reqVO);

        assertNotNull(result);
        assertEquals(1L, result.getTotal());
        assertEquals(1, result.getList().size());
    }

    @Test
    public void testGetBalancePage_warehouseTypeAndCategoryFilter() {
        // 场景：余额分页携带 warehouseType + productCategory 过滤字段，透传至 mapper（BE-5.6 查询增强）
        InventoryBalancePageReqVO reqVO = new InventoryBalancePageReqVO();
        reqVO.setWarehouseType("RAW");
        reqVO.setProductCategory("FINISHED");
        PageResult<InventoryBalanceDO> page = new PageResult<>(Collections.emptyList(), 0L);
        when(inventoryBalanceMapper.selectPage(any(InventoryBalancePageReqVO.class))).thenReturn(page);

        PageResult<InventoryBalanceDO> result = inventoryService.getBalancePage(reqVO);

        assertNotNull(result);
        assertEquals(0L, result.getTotal());
    }

    // ==================== 流水分页查询 ====================

    @Test
    public void testGetTransactionPage_basicDelegation() {
        // 场景：流水分页委托 mapper，返回结果透传
        InventoryTransactionPageReqVO reqVO = new InventoryTransactionPageReqVO();
        reqVO.setProductId(100L);
        PageResult<InventoryTransactionDO> page = new PageResult<>(Collections.singletonList(new InventoryTransactionDO()), 1L);
        when(inventoryTransactionMapper.selectPage(any(InventoryTransactionPageReqVO.class))).thenReturn(page);

        PageResult<InventoryTransactionDO> result = inventoryService.getTransactionPage(reqVO);

        assertNotNull(result);
        assertEquals(1L, result.getTotal());
        assertEquals(1, result.getList().size());
    }

    @Test
    public void testGetTransactionPage_transactionTypeFilter() {
        // 场景：流水分页携带 transactionType 过滤字段，透传至 mapper（BE-5.6 查询增强）
        InventoryTransactionPageReqVO reqVO = new InventoryTransactionPageReqVO();
        reqVO.setTransactionType("TRANSFER_OUT");
        reqVO.setBizType("INVENTORY_TRANSFER");
        PageResult<InventoryTransactionDO> page = new PageResult<>(Collections.emptyList(), 0L);
        when(inventoryTransactionMapper.selectPage(any(InventoryTransactionPageReqVO.class))).thenReturn(page);

        PageResult<InventoryTransactionDO> result = inventoryService.getTransactionPage(reqVO);

        assertNotNull(result);
        assertEquals(0L, result.getTotal());
    }

}
