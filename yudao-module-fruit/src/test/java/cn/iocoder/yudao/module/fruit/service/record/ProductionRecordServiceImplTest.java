package cn.iocoder.yudao.module.fruit.service.record;

import cn.iocoder.yudao.framework.test.core.ut.BaseDbUnitTest;
import cn.iocoder.yudao.module.fruit.controller.admin.record.vo.ProductionRecordSaveReqVO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.batch.ProductionBatchDO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.employee.EmployeeDO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.process.ProcessTypeDO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.price.PieceworkPriceDO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.product.ProductDO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.record.ProductionLaborDetailDO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.record.ProductionRecordDO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.type.FruitTypeDO;
import cn.iocoder.yudao.module.fruit.dal.mysql.batch.ProductionBatchMapper;
import cn.iocoder.yudao.module.fruit.dal.mysql.employee.EmployeeMapper;
import cn.iocoder.yudao.module.fruit.dal.mysql.price.PieceworkPriceMapper;
import cn.iocoder.yudao.module.fruit.dal.mysql.process.ProcessTypeMapper;
import cn.iocoder.yudao.module.fruit.dal.mysql.product.ProductMapper;
import cn.iocoder.yudao.module.fruit.dal.mysql.record.ProductionLaborDetailMapper;
import cn.iocoder.yudao.module.fruit.dal.mysql.record.ProductionRecordMapper;
import cn.iocoder.yudao.module.fruit.dal.mysql.type.FruitTypeMapper;
import cn.iocoder.yudao.module.fruit.service.batch.ProductionBatchService;
import cn.iocoder.yudao.module.fruit.service.coderule.CodeRuleService;
import cn.iocoder.yudao.module.fruit.service.inventory.InventoryService;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.time.LocalDate;

import static cn.iocoder.yudao.framework.test.core.util.AssertUtils.assertServiceException;
import static cn.iocoder.yudao.framework.test.core.util.RandomUtils.randomLongId;
import static cn.iocoder.yudao.module.fruit.enums.ErrorCodeConstants.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.*;

/**
 * {@link ProductionRecordServiceImpl} 的单元测试类（阶段 3 BE-3.2）
 *
 * @author backend-dev
 */
@Import(ProductionRecordServiceImpl.class)
public class ProductionRecordServiceImplTest extends BaseDbUnitTest {

    @Resource
    private ProductionRecordServiceImpl recordService;

    @MockBean
    private ProductionRecordMapper recordMapper;
    @MockBean
    private ProductionLaborDetailMapper laborDetailMapper;
    @MockBean
    private ProductionBatchMapper batchMapper;
    @MockBean
    private EmployeeMapper employeeMapper;
    @MockBean
    private FruitTypeMapper fruitTypeMapper;
    @MockBean
    private ProductMapper productMapper;
    @MockBean
    private PieceworkPriceMapper pieceworkPriceMapper;
    @MockBean
    private ProcessTypeMapper processTypeMapper;
    @MockBean
    private CodeRuleService codeRuleService;
    @MockBean
    private ProductionBatchService batchService;
    @MockBean
    private InventoryService inventoryService;

    private ProductionRecordSaveReqVO buildReqVO() {
        ProductionRecordSaveReqVO reqVO = new ProductionRecordSaveReqVO();
        reqVO.setProductionBatchId(randomLongId());
        reqVO.setFruitTypeId(randomLongId());
        reqVO.setEmployeeId(randomLongId());
        reqVO.setProductionDate(LocalDate.now());
        reqVO.setInputWeight(new BigDecimal("100.000"));
        reqVO.setPieceworkQuantity(new BigDecimal("50.000"));
        return reqVO;
    }

    private void mockBatchOpen(Long batchId, Long fruitTypeId) {
        ProductionBatchDO batch = new ProductionBatchDO();
        batch.setId(batchId);
        batch.setFruitTypeId(fruitTypeId);
        batch.setStatus("OPEN");
        when(batchMapper.selectById(eq(batchId))).thenReturn(batch);
    }

    // ==================== create ====================

    @Test
    public void testCreateRecord_success() {
        // 场景：批次 OPEN、品种匹配、员工存在，创建成功（DRAFT）
        ProductionRecordSaveReqVO reqVO = buildReqVO();
        mockBatchOpen(reqVO.getProductionBatchId(), reqVO.getFruitTypeId());
        when(employeeMapper.selectById(eq(reqVO.getEmployeeId()))).thenReturn(new EmployeeDO());
        when(codeRuleService.createCodeUnique(any(), any())).thenReturn("REC-001");
        // mock insert 回填 id（BaseMapperX insert 后 DO 带 id）
        doAnswer(inv -> {
            ProductionRecordDO obj = inv.getArgument(0);
            obj.setId(randomLongId());
            return 1;
        }).when(recordMapper).insert(any(ProductionRecordDO.class));

        Long id = recordService.createRecord(reqVO);

        assertNotNull(id);
        verify(recordMapper).insert(argThat((ProductionRecordDO obj) ->
                "DRAFT".equals(obj.getStatus()) && "REC-001".equals(obj.getRecordNo())));
    }

    @Test
    public void testCreateRecord_batchNotOpen() {
        // 场景：批次已关闭，拒绝创建
        ProductionRecordSaveReqVO reqVO = buildReqVO();
        ProductionBatchDO batch = new ProductionBatchDO();
        batch.setId(reqVO.getProductionBatchId());
        batch.setFruitTypeId(reqVO.getFruitTypeId());
        batch.setStatus("CLOSED");
        when(batchMapper.selectById(eq(reqVO.getProductionBatchId()))).thenReturn(batch);

        assertServiceException(() -> recordService.createRecord(reqVO), BATCH_ALREADY_CLOSED);
    }

    @Test
    public void testCreateRecord_fruitTypeMismatch() {
        // 场景：生产记录品种与批次品种不一致，拒绝
        ProductionRecordSaveReqVO reqVO = buildReqVO();
        mockBatchOpen(reqVO.getProductionBatchId(), randomLongId()); // 批次品种不同
        when(employeeMapper.selectById(any())).thenReturn(new EmployeeDO());

        assertServiceException(() -> recordService.createRecord(reqVO), RECORD_FRUIT_TYPE_MISMATCH);
    }

    @Test
    public void testCreateRecord_inputWeightInvalid() {
        // 场景：投入重量 ≤ 0，拒绝
        ProductionRecordSaveReqVO reqVO = buildReqVO();
        reqVO.setInputWeight(BigDecimal.ZERO);
        mockBatchOpen(reqVO.getProductionBatchId(), reqVO.getFruitTypeId());
        when(employeeMapper.selectById(any())).thenReturn(new EmployeeDO());

        assertServiceException(() -> recordService.createRecord(reqVO), RECORD_INPUT_WEIGHT_INVALID);
    }

    // ==================== confirm ====================

    @Test
    public void testConfirmRecord_success() {
        // 场景：DRAFT 记录确认，写投入流水 + 更新 last_production_date + 生成计件明细 + 状态 CONFIRMED
        ProductionRecordDO record = buildDraftRecord();
        when(recordMapper.selectById(eq(record.getId()))).thenReturn(record);
        // mock PEEL_CORE 工序 + 计件单价快照 + 原料产品
        when(processTypeMapper.selectByCode("PEEL_CORE")).thenReturn(new ProcessTypeDO());
        when(pieceworkPriceMapper.selectByFruitTypeIdAndProcessTypeId(any(), any()))
                .thenReturn(new PieceworkPriceDO());
        when(productMapper.selectRawByFruitType(any())).thenReturn(new ProductDO());
        when(fruitTypeMapper.selectById(any())).thenReturn(new FruitTypeDO());

        recordService.confirmRecord(record.getId());

        verify(inventoryService).writeTransaction(any());
        verify(batchService).updateLastProductionDate(eq(record.getProductionBatchId()), eq(record.getProductionDate()));
        verify(laborDetailMapper).insert(argThat((ProductionLaborDetailDO obj) ->
                "UNSETTLED".equals(obj.getSettlementStatus())));
        verify(recordMapper).updateById(argThat((ProductionRecordDO obj) ->
                "CONFIRMED".equals(obj.getStatus())));
    }

    @Test
    public void testConfirmRecord_notDraft() {
        // 场景：非 DRAFT 状态，拒绝确认
        ProductionRecordDO record = buildDraftRecord();
        record.setStatus("CONFIRMED");
        when(recordMapper.selectById(eq(record.getId()))).thenReturn(record);

        assertServiceException(() -> recordService.confirmRecord(record.getId()), RECORD_STATUS_INVALID);
    }

    // ==================== cancel ====================

    @Test
    public void testCancelRecord_success() {
        // 场景：CONFIRMED 记录反确认，冲回流水 + 回退 last_production_date + 冲销计件明细 + 状态 CANCELLED
        ProductionRecordDO record = buildDraftRecord();
        record.setStatus("CONFIRMED");
        when(recordMapper.selectById(eq(record.getId()))).thenReturn(record);
        when(recordMapper.selectMaxProductionDateByBatchId(eq(record.getProductionBatchId())))
                .thenReturn(LocalDate.now().minusDays(3));
        when(productMapper.selectRawByFruitType(any())).thenReturn(new ProductDO());
        when(fruitTypeMapper.selectById(any())).thenReturn(new FruitTypeDO());

        recordService.cancelRecord(record.getId());

        verify(inventoryService).writeTransaction(any());
        verify(batchService).updateLastProductionDate(eq(record.getProductionBatchId()), eq(LocalDate.now().minusDays(3)));
        verify(laborDetailMapper).delete(any());
        verify(recordMapper).updateById(argThat((ProductionRecordDO obj) ->
                "CANCELLED".equals(obj.getStatus())));
    }

    @Test
    public void testCancelRecord_lastConfirmedCancelled_setsNullLastProductionDate() {
        // 场景：批次最后一条 CONFIRMED 记录反确认，重算最大生产日期为 null，last_production_date 应置 null
        // MEDIUM-1：updateById 传 null 会被 MP 默认 NOT_NULL 策略跳过导致置空失效，必须显式 set
        ProductionRecordDO record = buildDraftRecord();
        record.setStatus("CONFIRMED");
        when(recordMapper.selectById(eq(record.getId()))).thenReturn(record);
        when(recordMapper.selectMaxProductionDateByBatchId(eq(record.getProductionBatchId())))
                .thenReturn(null);
        when(productMapper.selectRawByFruitType(any())).thenReturn(new ProductDO());
        when(fruitTypeMapper.selectById(any())).thenReturn(new FruitTypeDO());

        recordService.cancelRecord(record.getId());

        verify(inventoryService).writeTransaction(any());
        verify(batchService).updateLastProductionDate(eq(record.getProductionBatchId()), isNull());
        verify(laborDetailMapper).delete(any());
        verify(recordMapper).updateById(argThat((ProductionRecordDO obj) ->
                "CANCELLED".equals(obj.getStatus())));
    }

    @Test
    public void testCancelRecord_notConfirmed() {
        // 场景：非 CONFIRMED 状态，拒绝反确认
        ProductionRecordDO record = buildDraftRecord();
        record.setStatus("DRAFT");
        when(recordMapper.selectById(eq(record.getId()))).thenReturn(record);

        assertServiceException(() -> recordService.cancelRecord(record.getId()), RECORD_STATUS_INVALID);
    }

    @Test
    public void testCancelRecord_batchClosed() {
        // LOW-2 收口：批次已关闭则拒绝反确认生产记录
        ProductionRecordDO record = buildDraftRecord();
        record.setStatus("CONFIRMED");
        when(recordMapper.selectById(eq(record.getId()))).thenReturn(record);
        ProductionBatchDO closedBatch = new ProductionBatchDO();
        closedBatch.setId(record.getProductionBatchId());
        closedBatch.setStatus("CLOSED");
        when(batchMapper.selectById(eq(record.getProductionBatchId()))).thenReturn(closedBatch);

        assertServiceException(() -> recordService.cancelRecord(record.getId()),
                PAYROLL_CANCEL_BATCH_CLOSED);
    }

    private ProductionRecordDO buildDraftRecord() {
        ProductionRecordDO record = new ProductionRecordDO();
        record.setId(randomLongId());
        record.setRecordNo("REC-001");
        record.setProductionBatchId(randomLongId());
        record.setFruitTypeId(randomLongId());
        record.setEmployeeId(randomLongId());
        record.setProductionDate(LocalDate.now());
        record.setInputWeight(new BigDecimal("100.000"));
        record.setPieceworkQuantity(new BigDecimal("50.000"));
        record.setStatus("DRAFT");
        return record;
    }

}
