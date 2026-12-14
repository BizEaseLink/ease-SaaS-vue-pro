package cn.iocoder.yudao.module.fruit.service.receipt;

import cn.iocoder.yudao.framework.test.core.ut.BaseDbUnitTest;
import cn.iocoder.yudao.module.fruit.controller.admin.receipt.vo.RawMaterialReceiptItemSaveReqVO;
import cn.iocoder.yudao.module.fruit.controller.admin.receipt.vo.RawMaterialReceiptSaveReqVO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.location.WarehouseLocationDO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.receipt.RawMaterialReceiptDO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.receipt.RawMaterialReceiptItemDO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.warehouse.WarehouseDO;
import cn.iocoder.yudao.module.fruit.dal.mysql.inventory.InventoryTransactionMapper;
import cn.iocoder.yudao.module.fruit.dal.mysql.location.WarehouseLocationMapper;
import cn.iocoder.yudao.module.fruit.dal.mysql.receipt.RawMaterialReceiptItemMapper;
import cn.iocoder.yudao.module.fruit.dal.mysql.receipt.RawMaterialReceiptMapper;
import cn.iocoder.yudao.module.fruit.dal.mysql.batch.ProductionBatchMapper;
import cn.iocoder.yudao.module.fruit.dal.mysql.product.ProductMapper;
import cn.iocoder.yudao.module.fruit.dal.mysql.supplier.SupplierMapper;
import cn.iocoder.yudao.module.fruit.dal.mysql.type.FruitTypeMapper;
import cn.iocoder.yudao.module.fruit.dal.mysql.warehouse.WarehouseMapper;
import cn.iocoder.yudao.module.fruit.service.coderule.CodeRuleService;
import cn.iocoder.yudao.module.fruit.service.inventory.InventoryService;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.Collections;

import static cn.iocoder.yudao.framework.test.core.util.AssertUtils.assertServiceException;
import static cn.iocoder.yudao.framework.test.core.util.RandomUtils.randomLongId;
import static cn.iocoder.yudao.module.fruit.enums.ErrorCodeConstants.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

/**
 * {@link RawMaterialReceiptServiceImpl} 的单元测试类
 *
 * @author backend-dev
 */
@Import(RawMaterialReceiptServiceImpl.class)
public class RawMaterialReceiptServiceImplTest extends BaseDbUnitTest {

    @Resource
    private RawMaterialReceiptServiceImpl receiptService;

    @MockBean
    private RawMaterialReceiptMapper receiptMapper;
    @MockBean
    private RawMaterialReceiptItemMapper itemMapper;
    @MockBean
    private CodeRuleService codeRuleService;
    @MockBean
    private ProductionBatchMapper batchMapper;
    @MockBean
    private SupplierMapper supplierMapper;
    @MockBean
    private ProductMapper productMapper;
    @MockBean
    private WarehouseMapper warehouseMapper;
    @MockBean
    private WarehouseLocationMapper warehouseLocationMapper;
    @MockBean
    private FruitTypeMapper fruitTypeMapper;
    @MockBean
    private InventoryService inventoryService;
    @MockBean
    private InventoryTransactionMapper inventoryTransactionMapper;

    private RawMaterialReceiptSaveReqVO buildValidReqVO(Long warehouseId, Long locationId) {
        RawMaterialReceiptSaveReqVO reqVO = new RawMaterialReceiptSaveReqVO();
        reqVO.setReceiptNo("TEST-RECEIPT-001");
        reqVO.setProductionBatchId(randomLongId());
        reqVO.setSupplierId(randomLongId());
        reqVO.setWarehouseId(warehouseId);
        reqVO.setLocationId(locationId);

        RawMaterialReceiptItemSaveReqVO item = new RawMaterialReceiptItemSaveReqVO();
        item.setFruitTypeId(randomLongId());
        item.setProductId(randomLongId());
        item.setSupplierWeight(new BigDecimal("100.000"));
        item.setDeductionRate(new BigDecimal("0.10"));
        item.setUnitPrice(new BigDecimal("10.00"));
        reqVO.setItems(Collections.singletonList(item));
        return reqVO;
    }

    private void mockBasicExists() {
        // mock 批次、供应商、品种、产品存在
        when(batchMapper.selectById(any())).thenReturn(mock(cn.iocoder.yudao.module.fruit.dal.dataobject.batch.ProductionBatchDO.class));
        when(supplierMapper.selectById(any())).thenReturn(mock(cn.iocoder.yudao.module.fruit.dal.dataobject.supplier.SupplierDO.class));
        when(fruitTypeMapper.selectById(any())).thenReturn(mock(cn.iocoder.yudao.module.fruit.dal.dataobject.type.FruitTypeDO.class));
        // 产品分类设为 RAW（原料验收单要求，默认放行）；单位设为 kg（基准，换算不变）
        cn.iocoder.yudao.module.fruit.dal.dataobject.product.ProductDO rawProduct =
                new cn.iocoder.yudao.module.fruit.dal.dataobject.product.ProductDO();
        rawProduct.setId(randomLongId());
        rawProduct.setCategory("RAW");
        rawProduct.setUnit("kg");
        when(productMapper.selectById(any())).thenReturn(rawProduct);
        // mock 编码规则（验收单号已指定，不触发自动生成，但保留兜底）
        when(codeRuleService.createCodeUnique(any(), any())).thenReturn("TEST-RECEIPT-001");
    }

    @Test
    public void testCreateReceipt_warehouseNotRaw() {
        // 场景：仓库类型为 PRODUCT（非原料库），预期抛 WAREHOUSE_TYPE_INVALID (043)
        mockBasicExists();
        // mock 仓库为 PRODUCT 类型
        WarehouseDO productWarehouse = new WarehouseDO();
        productWarehouse.setId(100L);
        productWarehouse.setType("PRODUCT");
        when(warehouseMapper.selectById(eq(100L))).thenReturn(productWarehouse);

        RawMaterialReceiptSaveReqVO reqVO = buildValidReqVO(100L, 0L);

        // 调用，断言异常
        assertServiceException(() -> receiptService.createReceipt(reqVO), WAREHOUSE_TYPE_INVALID);
    }

    @Test
    public void testCreateReceipt_locationNotExists() {
        // 场景：库位不存在，预期抛 LOCATION_NOT_EXISTS (044)
        mockBasicExists();
        // mock 仓库为 RAW 类型
        WarehouseDO rawWarehouse = new WarehouseDO();
        rawWarehouse.setId(100L);
        rawWarehouse.setType("RAW");
        when(warehouseMapper.selectById(eq(100L))).thenReturn(rawWarehouse);
        // mock 库位不存在
        when(warehouseLocationMapper.selectById(eq(200L))).thenReturn(null);

        RawMaterialReceiptSaveReqVO reqVO = buildValidReqVO(100L, 200L);

        // 调用，断言异常
        assertServiceException(() -> receiptService.createReceipt(reqVO), LOCATION_NOT_EXISTS);
    }

    @Test
    public void testCreateReceipt_locationWarehouseMismatch() {
        // 场景：库位不属于所选仓库，预期抛 LOCATION_WAREHOUSE_MISMATCH (045)
        mockBasicExists();
        // mock 仓库为 RAW 类型（id=100）
        WarehouseDO rawWarehouse = new WarehouseDO();
        rawWarehouse.setId(100L);
        rawWarehouse.setType("RAW");
        when(warehouseMapper.selectById(eq(100L))).thenReturn(rawWarehouse);
        // mock 库位存在，但属于其他仓库（warehouseId=200）
        WarehouseLocationDO location = new WarehouseLocationDO();
        location.setId(300L);
        location.setWarehouseId(200L);
        when(warehouseLocationMapper.selectById(eq(300L))).thenReturn(location);

        RawMaterialReceiptSaveReqVO reqVO = buildValidReqVO(100L, 300L);

        // 调用，断言异常
        assertServiceException(() -> receiptService.createReceipt(reqVO), LOCATION_WAREHOUSE_MISMATCH);
    }

    @Test
    public void testCreateReceipt_locationZeroSentinel() {
        // 场景：locationId=0 哨兵放行，不校验库位，预期创建成功
        mockBasicExists();
        // mock 仓库为 RAW 类型
        WarehouseDO rawWarehouse = new WarehouseDO();
        rawWarehouse.setId(100L);
        rawWarehouse.setType("RAW");
        when(warehouseMapper.selectById(eq(100L))).thenReturn(rawWarehouse);
        // locationId=0，不校验库位，无需 mock warehouseLocationMapper
        // mock receiptMapper.insert() 设置 id（模拟插入后获取自增 id）
        doAnswer(invocation -> {
            RawMaterialReceiptDO receipt = invocation.getArgument(0);
            receipt.setId(500L);
            return 1;
        }).when(receiptMapper).insert(any(RawMaterialReceiptDO.class));

        RawMaterialReceiptSaveReqVO reqVO = buildValidReqVO(100L, 0L);

        // 调用，预期成功
        Long receiptId = receiptService.createReceipt(reqVO);
        assertNotNull(receiptId);
        // 校验 insert 被调用
        verify(receiptMapper, times(1)).insert(any(RawMaterialReceiptDO.class));
    }

    @Test
    public void testCreateReceipt_productCategoryNotRaw() {
        // 场景：产品分类为 FINISHED（成品），原料验收单拒绝，预期抛 PRODUCT_CATEGORY_NOT_RAW (050)
        mockBasicExists();
        // mock 仓库为 RAW 类型
        WarehouseDO rawWarehouse = new WarehouseDO();
        rawWarehouse.setId(100L);
        rawWarehouse.setType("RAW");
        when(warehouseMapper.selectById(eq(100L))).thenReturn(rawWarehouse);
        // mock 产品分类为 FINISHED（非原料）
        cn.iocoder.yudao.module.fruit.dal.dataobject.product.ProductDO finishedProduct =
                new cn.iocoder.yudao.module.fruit.dal.dataobject.product.ProductDO();
        finishedProduct.setId(randomLongId());
        finishedProduct.setCategory("FINISHED");
        when(productMapper.selectById(any())).thenReturn(finishedProduct);

        RawMaterialReceiptSaveReqVO reqVO = buildValidReqVO(100L, 0L);

        // 调用，断言异常
        assertServiceException(() -> receiptService.createReceipt(reqVO), PRODUCT_CATEGORY_NOT_RAW);
    }

    private void mockRawWarehouse(Long warehouseId) {
        WarehouseDO rawWarehouse = new WarehouseDO();
        rawWarehouse.setId(warehouseId);
        rawWarehouse.setType("RAW");
        when(warehouseMapper.selectById(eq(warehouseId))).thenReturn(rawWarehouse);
        doAnswer(invocation -> {
            RawMaterialReceiptDO receipt = invocation.getArgument(0);
            receipt.setId(500L);
            return 1;
        }).when(receiptMapper).insert(any(RawMaterialReceiptDO.class));
    }

    private cn.iocoder.yudao.module.fruit.dal.dataobject.product.ProductDO mockProduct(String unit) {
        cn.iocoder.yudao.module.fruit.dal.dataobject.product.ProductDO product =
                new cn.iocoder.yudao.module.fruit.dal.dataobject.product.ProductDO();
        product.setId(randomLongId());
        product.setCategory("RAW");
        product.setUnit(unit);
        when(productMapper.selectById(any())).thenReturn(product);
        return product;
    }

    @Test
    public void testCreateReceipt_unitJinConvertsToKg() {
        // 场景：产品单位为斤，录入 100 斤，换算为 50 kg 存储（INV-26）
        mockBasicExists();
        mockProduct("jin");
        mockRawWarehouse(100L);

        RawMaterialReceiptSaveReqVO reqVO = buildValidReqVO(100L, 0L);
        receiptService.createReceipt(reqVO);

        ArgumentCaptor<RawMaterialReceiptItemDO> captor = ArgumentCaptor.forClass(RawMaterialReceiptItemDO.class);
        verify(itemMapper).insert(captor.capture());
        // 100 斤 × 0.5 = 50 kg
        assertEquals(0, new BigDecimal("50").compareTo(captor.getValue().getSupplierWeight()));
    }

    @Test
    public void testCreateReceipt_unitBoxConvertsToKg() {
        // 场景：产品单位为 12.5kg/箱，录入 10 箱，换算为 125 kg 存储（INV-26）
        mockBasicExists();
        mockProduct("box_12_5");
        mockRawWarehouse(100L);

        RawMaterialReceiptSaveReqVO reqVO = buildValidReqVO(100L, 0L);
        reqVO.getItems().get(0).setSupplierWeight(new BigDecimal("10"));
        receiptService.createReceipt(reqVO);

        ArgumentCaptor<RawMaterialReceiptItemDO> captor = ArgumentCaptor.forClass(RawMaterialReceiptItemDO.class);
        verify(itemMapper).insert(captor.capture());
        // 10 箱 × 12.5 = 125 kg
        assertEquals(0, new BigDecimal("125").compareTo(captor.getValue().getSupplierWeight()));
    }

    @Test
    public void testCreateReceipt_countUnitNotConvertible() {
        // 场景：产品单位为件（COUNT），不可换算为重量，预期抛 UNIT_NOT_CONVERTIBLE (053)（INV-28）
        mockBasicExists();
        mockProduct("piece");
        mockRawWarehouse(100L);

        RawMaterialReceiptSaveReqVO reqVO = buildValidReqVO(100L, 0L);

        assertServiceException(() -> receiptService.createReceipt(reqVO), UNIT_NOT_CONVERTIBLE);
    }

    // ==================== confirm/cancel（BE-3.2 调整：writeTransaction + 未投入量校验） ====================

    @Test
    public void testConfirmReceipt_usesWriteTransaction() {
        // 场景：确认验收单，写入库流水走 writeTransaction（只写流水不写余额，D18）
        RawMaterialReceiptDO receipt = buildConfirmedReceipt("DRAFT");
        when(receiptMapper.selectById(eq(receipt.getId()))).thenReturn(receipt);
        RawMaterialReceiptItemDO item = buildItem(receipt);
        when(itemMapper.selectListByReceiptId(receipt.getId())).thenReturn(Collections.singletonList(item));

        receiptService.confirmReceipt(receipt.getId());

        verify(inventoryService).writeTransaction(any());
        verify(inventoryService, never()).change(any());
    }

    @Test
    public void testCancelReceipt_uninvestedInsufficient_rejected() {
        // 场景：反确认，未投入量（累计入库−累计投入）< 入库量，拒绝（RECEIPT_CANCEL_BALANCE_INSUFFICIENT）
        RawMaterialReceiptDO receipt = buildConfirmedReceipt("CONFIRMED");
        when(receiptMapper.selectById(eq(receipt.getId()))).thenReturn(receipt);
        RawMaterialReceiptItemDO item = buildItem(receipt);
        when(itemMapper.selectListByReceiptId(receipt.getId())).thenReturn(Collections.singletonList(item));
        // 累计入库(1)=10，累计投入(2)=8，未投入量=2 < 入库量 9.000 → 拒绝
        when(inventoryTransactionMapper.sumQuantityByBatch(eq(receipt.getProductionBatchId()), eq("IN"), eq("RECEIPT")))
                .thenReturn(new BigDecimal("10.000"));
        when(inventoryTransactionMapper.sumQuantityByBatch(eq(receipt.getProductionBatchId()), eq("OUT"), eq("PRODUCTION_INPUT")))
                .thenReturn(new BigDecimal("-8.000"));

        assertServiceException(() -> receiptService.cancelReceipt(receipt.getId()),
                RECEIPT_CANCEL_BALANCE_INSUFFICIENT);
        verify(inventoryService, never()).writeTransaction(any());
    }

    @Test
    public void testCancelReceipt_uninvestedSufficient_usesWriteTransaction() {
        // 场景：未投入量充足，反确认冲回走 writeTransaction（只写流水不写余额）
        RawMaterialReceiptDO receipt = buildConfirmedReceipt("CONFIRMED");
        when(receiptMapper.selectById(eq(receipt.getId()))).thenReturn(receipt);
        RawMaterialReceiptItemDO item = buildItem(receipt);
        when(itemMapper.selectListByReceiptId(receipt.getId())).thenReturn(Collections.singletonList(item));
        // 累计入库(1)=100，累计投入(2)=10，未投入量=90 ≥ 入库量 9.000 → 放行
        when(inventoryTransactionMapper.sumQuantityByBatch(eq(receipt.getProductionBatchId()), eq("IN"), eq("RECEIPT")))
                .thenReturn(new BigDecimal("100.000"));
        when(inventoryTransactionMapper.sumQuantityByBatch(eq(receipt.getProductionBatchId()), eq("OUT"), eq("PRODUCTION_INPUT")))
                .thenReturn(new BigDecimal("-10.000"));

        receiptService.cancelReceipt(receipt.getId());

        verify(inventoryService).writeTransaction(any());
        verify(inventoryService, never()).change(any());
    }

    @Test
    public void testCancelReceipt_overInvested_uninvestedNegative_rejected() {
        // 场景：超投入（累计投入>累计入库），未投入量为负，任何明细反确认都拒绝（LOW-4）
        RawMaterialReceiptDO receipt = buildConfirmedReceipt("CONFIRMED");
        when(receiptMapper.selectById(eq(receipt.getId()))).thenReturn(receipt);
        RawMaterialReceiptItemDO item = buildItem(receipt);
        when(itemMapper.selectListByReceiptId(receipt.getId())).thenReturn(Collections.singletonList(item));
        // 累计入库(1)=5，累计投入(2)=8，未投入量=-3 < 入库量 9.000 → 拒绝
        when(inventoryTransactionMapper.sumQuantityByBatch(eq(receipt.getProductionBatchId()), eq("IN"), eq("RECEIPT")))
                .thenReturn(new BigDecimal("5.000"));
        when(inventoryTransactionMapper.sumQuantityByBatch(eq(receipt.getProductionBatchId()), eq("OUT"), eq("PRODUCTION_INPUT")))
                .thenReturn(new BigDecimal("-8.000"));

        assertServiceException(() -> receiptService.cancelReceipt(receipt.getId()),
                RECEIPT_CANCEL_BALANCE_INSUFFICIENT);
        verify(inventoryService, never()).writeTransaction(any());
    }

    @Test
    public void testCancelReceipt_noInvestment_uninvestedEqualsInput_pass() {
        // 场景：无投入记录（totalPeeled=null 兜底 0），未投入量=累计入库，冲回放行（LOW-4）
        RawMaterialReceiptDO receipt = buildConfirmedReceipt("CONFIRMED");
        when(receiptMapper.selectById(eq(receipt.getId()))).thenReturn(receipt);
        RawMaterialReceiptItemDO item = buildItem(receipt);
        when(itemMapper.selectListByReceiptId(receipt.getId())).thenReturn(Collections.singletonList(item));
        // 累计入库(1)=100，累计投入(2)=null（兜底 0），未投入量=100 ≥ 入库量 9.000 → 放行
        when(inventoryTransactionMapper.sumQuantityByBatch(eq(receipt.getProductionBatchId()), eq("IN"), eq("RECEIPT")))
                .thenReturn(new BigDecimal("100.000"));
        when(inventoryTransactionMapper.sumQuantityByBatch(eq(receipt.getProductionBatchId()), eq("OUT"), eq("PRODUCTION_INPUT")))
                .thenReturn(null);

        receiptService.cancelReceipt(receipt.getId());

        verify(inventoryService).writeTransaction(any());
    }

    private RawMaterialReceiptDO buildConfirmedReceipt(String status) {
        RawMaterialReceiptDO receipt = new RawMaterialReceiptDO();
        receipt.setId(randomLongId());
        receipt.setReceiptNo("TEST-RECEIPT-001");
        receipt.setProductionBatchId(randomLongId());
        receipt.setWarehouseId(100L);
        receipt.setLocationId(0L);
        receipt.setStatus(status);
        return receipt;
    }

    private RawMaterialReceiptItemDO buildItem(RawMaterialReceiptDO receipt) {
        RawMaterialReceiptItemDO item = new RawMaterialReceiptItemDO();
        item.setId(randomLongId());
        item.setFruitTypeId(randomLongId());
        item.setProductId(randomLongId());
        item.setSupplierWeight(new BigDecimal("10.000"));
        item.setDeductionWeight(new BigDecimal("1.000"));
        item.setAcceptedWeight(new BigDecimal("9.000"));
        item.setUnitPrice(new BigDecimal("10.00"));
        return item;
    }

}
