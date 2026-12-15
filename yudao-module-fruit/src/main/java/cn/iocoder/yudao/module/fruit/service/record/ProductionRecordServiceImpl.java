package cn.iocoder.yudao.module.fruit.service.record;

import cn.hutool.core.util.StrUtil;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.fruit.controller.admin.inventory.vo.InventoryChangeReqVO;
import cn.iocoder.yudao.module.fruit.controller.admin.record.vo.ProductionRecordPageReqVO;
import cn.iocoder.yudao.module.fruit.controller.admin.record.vo.ProductionRecordSaveReqVO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.batch.ProductionBatchDO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.record.ProductionLaborDetailDO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.record.ProductionRecordDO;
import cn.iocoder.yudao.module.fruit.dal.mysql.record.ProductionLaborDetailMapper;
import cn.iocoder.yudao.module.fruit.dal.mysql.record.ProductionRecordMapper;
import cn.iocoder.yudao.module.fruit.dal.mysql.batch.ProductionBatchMapper;
import cn.iocoder.yudao.module.fruit.dal.mysql.employee.EmployeeMapper;
import cn.iocoder.yudao.module.fruit.dal.mysql.price.PieceworkPriceMapper;
import cn.iocoder.yudao.module.fruit.dal.mysql.process.ProcessTypeMapper;
import cn.iocoder.yudao.module.fruit.dal.mysql.product.ProductMapper;
import cn.iocoder.yudao.module.fruit.dal.mysql.type.FruitTypeMapper;
import cn.iocoder.yudao.module.fruit.enums.coderule.CodeRuleBizTypeEnum;
import cn.iocoder.yudao.module.fruit.service.batch.ProductionBatchService;
import cn.iocoder.yudao.module.fruit.service.coderule.CodeRuleService;
import cn.iocoder.yudao.module.fruit.service.inventory.InventoryService;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.fruit.enums.ErrorCodeConstants.*;

/**
 * 生产记录 Service 实现类
 *
 * @author backend-dev
 */
@Service
@Validated
public class ProductionRecordServiceImpl implements ProductionRecordService {

    private static final String STATUS_DRAFT = "DRAFT";
    private static final String STATUS_CONFIRMED = "CONFIRMED";
    private static final String STATUS_CANCELLED = "CANCELLED";
    /** 流水业务类型：生产投入（累计 2） */
    private static final String BIZ_TYPE_PRODUCTION_INPUT = "PRODUCTION_INPUT";
    /** 流水类型：出库（投入为原料出库，负数） */
    private static final String TX_TYPE_OUT = "OUT";
    /** 流水类型：调整（冲回投入，正数） */
    private static final String TX_TYPE_ADJUST = "ADJUST";
    /** 来源单据类型 */
    private static final String SOURCE_TYPE_PRODUCTION_RECORD = "PRODUCTION_RECORD";
    /** 计件工序：去皮去心（INV-14） */
    private static final String PROCESS_PEEL_CORE = "PEEL_CORE";
    /** 计件明细结算状态：未结算（阶段 4 结算） */
    private static final String SETTLEMENT_UNSETTLED = "UNSETTLED";

    @Resource
    private ProductionRecordMapper recordMapper;
    @Resource
    private ProductionLaborDetailMapper laborDetailMapper;
    @Resource
    private ProductionBatchMapper batchMapper;
    @Resource
    private EmployeeMapper employeeMapper;
    @Resource
    private FruitTypeMapper fruitTypeMapper;
    @Resource
    private ProductMapper productMapper;
    @Resource
    private PieceworkPriceMapper pieceworkPriceMapper;
    @Resource
    private ProcessTypeMapper processTypeMapper;
    @Resource
    private CodeRuleService codeRuleService;
    @Resource
    private ProductionBatchService batchService;
    @Resource
    private InventoryService inventoryService;

    @Override
    public Long createRecord(ProductionRecordSaveReqVO createReqVO) {
        validateBatchOpen(createReqVO.getProductionBatchId());
        validateFruitTypeMatchesBatch(createReqVO.getProductionBatchId(), createReqVO.getFruitTypeId());
        validateEmployeeExists(createReqVO.getEmployeeId());
        validateInputWeight(createReqVO.getInputWeight());
        validatePieceworkQuantity(createReqVO.getPieceworkQuantity());

        ProductionRecordDO record = BeanUtils.toBean(createReqVO, ProductionRecordDO.class);
        if (StrUtil.isBlank(record.getRecordNo())) {
            record.setRecordNo(codeRuleService.createCodeUnique(
                    CodeRuleBizTypeEnum.PRODUCTION_RECORD.getBizType(),
                    code -> validateRecordNoUnique(null, code)));
        }
        validateRecordNoUnique(null, record.getRecordNo());
        record.setStatus(STATUS_DRAFT);
        try {
            recordMapper.insert(record);
        } catch (DuplicateKeyException e) {
            throw exception(RECORD_NO_DUPLICATE);
        }
        return record.getId();
    }

    @Override
    public void updateRecord(ProductionRecordSaveReqVO updateReqVO) {
        ProductionRecordDO record = validateRecordExists(updateReqVO.getId());
        if (!STATUS_DRAFT.equals(record.getStatus())) {
            throw exception(RECORD_STATUS_INVALID);
        }
        validateBatchOpen(updateReqVO.getProductionBatchId());
        validateFruitTypeMatchesBatch(updateReqVO.getProductionBatchId(), updateReqVO.getFruitTypeId());
        validateEmployeeExists(updateReqVO.getEmployeeId());
        validateInputWeight(updateReqVO.getInputWeight());
        validatePieceworkQuantity(updateReqVO.getPieceworkQuantity());
        validateRecordNoUnique(updateReqVO.getId(), updateReqVO.getRecordNo());

        ProductionRecordDO updateObj = BeanUtils.toBean(updateReqVO, ProductionRecordDO.class);
        updateObj.setStatus(STATUS_DRAFT);
        try {
            recordMapper.updateById(updateObj);
        } catch (DuplicateKeyException e) {
            throw exception(RECORD_NO_DUPLICATE);
        }
    }

    @Override
    public void deleteRecord(Long id) {
        ProductionRecordDO record = validateRecordExists(id);
        if (!STATUS_DRAFT.equals(record.getStatus())) {
            throw exception(RECORD_STATUS_INVALID);
        }
        recordMapper.deleteById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void confirmRecord(Long id) {
        ProductionRecordDO record = validateRecordExists(id);
        if (!STATUS_DRAFT.equals(record.getStatus())) {
            throw exception(RECORD_STATUS_INVALID);
        }
        // 写投入流水（原料出库，负数，bizType=PRODUCTION_INPUT，只写流水不写余额 D18）
        inventoryService.writeTransaction(buildInputChange(record, TX_TYPE_OUT));
        // 更新批次最近生产日期（INV-13）
        batchService.updateLastProductionDate(record.getProductionBatchId(), record.getProductionDate());
        // 生成计件明细（单价快照 INV-3，结算状态 UNSETTLED）
        createLaborDetail(record);
        // 状态 CONFIRMED
        ProductionRecordDO updateObj = new ProductionRecordDO();
        updateObj.setId(record.getId());
        updateObj.setStatus(STATUS_CONFIRMED);
        recordMapper.updateById(updateObj);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancelRecord(Long id) {
        ProductionRecordDO record = validateRecordExists(id);
        if (!STATUS_CONFIRMED.equals(record.getStatus())) {
            throw exception(RECORD_STATUS_INVALID);
        }
        // LOW-2 收口：批次已关闭则拒绝反确认（批次关闭后不再允许冲回投入）
        ProductionBatchDO batch = batchMapper.selectById(record.getProductionBatchId());
        if (batch != null && !"OPEN".equals(batch.getStatus())) {
            throw exception(PAYROLL_CANCEL_BATCH_CLOSED);
        }
        // 冲回投入流水（正数，ADJUST，只写流水不写余额）
        inventoryService.writeTransaction(buildInputChange(record, TX_TYPE_ADJUST));
        // 回退批次最近生产日期：重算该批次 CONFIRMED 记录最大生产日期（INV-13）
        LocalDate maxDate = recordMapper.selectMaxProductionDateByBatchId(record.getProductionBatchId());
        batchService.updateLastProductionDate(record.getProductionBatchId(), maxDate);
        // 冲销计件明细
        laborDetailMapper.delete(new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<ProductionLaborDetailDO>()
                .eq(ProductionLaborDetailDO::getProductionRecordId, record.getId()));
        // 状态 CANCELLED
        ProductionRecordDO updateObj = new ProductionRecordDO();
        updateObj.setId(record.getId());
        updateObj.setStatus(STATUS_CANCELLED);
        recordMapper.updateById(updateObj);
    }

    @Override
    public ProductionRecordDO getRecord(Long id) {
        return recordMapper.selectById(id);
    }

    @Override
    public PageResult<ProductionRecordDO> getRecordPage(ProductionRecordPageReqVO pageReqVO) {
        return recordMapper.selectPage(pageReqVO);
    }

    // ==================== 内部方法 ====================

    private void createLaborDetail(ProductionRecordDO record) {
        ProductionLaborDetailDO detail = new ProductionLaborDetailDO();
        detail.setProductionRecordId(record.getId());
        detail.setEmployeeId(record.getEmployeeId());
        // 去皮去心工序（INV-14 固定 PEEL_CORE）
        detail.setProcessTypeId(resolvePeelCoreProcessId());
        detail.setQuantity(record.getPieceworkQuantity());
        // 单价快照：按品种+去皮去心工序取当前默认单价（INV-3，不受后续变更影响）
        detail.setUnitPrice(resolvePieceworkUnitPrice(record.getFruitTypeId()));
        detail.setSettlementStatus(SETTLEMENT_UNSETTLED);
        laborDetailMapper.insert(detail);
    }

    private Long resolvePeelCoreProcessId() {
        // PEEL_CORE 工序编号：阶段 1 工序 CRUD 已建，按 code 查
        cn.iocoder.yudao.module.fruit.dal.dataobject.process.ProcessTypeDO peelCore =
                processTypeMapper.selectByCode(PROCESS_PEEL_CORE);
        if (peelCore == null) {
            throw exception(PROCESS_TYPE_NOT_EXISTS);
        }
        return peelCore.getId();
    }

    private BigDecimal resolvePieceworkUnitPrice(Long fruitTypeId) {
        Long processId = resolvePeelCoreProcessId();
        cn.iocoder.yudao.module.fruit.dal.dataobject.price.PieceworkPriceDO price =
                pieceworkPriceMapper.selectByFruitTypeIdAndProcessTypeId(fruitTypeId, processId);
        if (price == null) {
            throw exception(PIECEWORK_PRICE_NOT_EXISTS);
        }
        return price.getUnitPrice();
    }

    private InventoryChangeReqVO buildInputChange(ProductionRecordDO record, String txType) {
        InventoryChangeReqVO req = new InventoryChangeReqVO();
        req.setBizType(BIZ_TYPE_PRODUCTION_INPUT);
        req.setTransactionType(txType);
        req.setProductId(resolveProductId(record));
        req.setBatchId(record.getProductionBatchId());
        req.setWarehouseId(0L);
        req.setLocationId(0L);
        // 出库为负、冲回为正
        req.setQuantity(TX_TYPE_OUT.equals(txType) ? record.getInputWeight().negate() : record.getInputWeight());
        req.setSourceType(SOURCE_TYPE_PRODUCTION_RECORD);
        req.setSourceId(record.getId());
        return req;
    }

    private Long resolveProductId(ProductionRecordDO record) {
        // 生产投入的产品：按品种取该品种下的原料产品（去皮原料投入，INV-14）
        // 简化：生产记录不直接存 productId，投入流水以品种维度记录，productId 取品种对应原料产品
        cn.iocoder.yudao.module.fruit.dal.dataobject.type.FruitTypeDO fruitType = fruitTypeMapper.selectById(record.getFruitTypeId());
        if (fruitType == null) {
            throw exception(TYPE_NOT_EXISTS);
        }
        cn.iocoder.yudao.module.fruit.dal.dataobject.product.ProductDO product =
                productMapper.selectRawByFruitType(record.getFruitTypeId());
        if (product == null) {
            throw exception(PRODUCT_NOT_EXISTS);
        }
        return product.getId();
    }

    private void validateBatchOpen(Long batchId) {
        ProductionBatchDO batch = batchMapper.selectById(batchId);
        if (batch == null) {
            throw exception(BATCH_NOT_EXISTS);
        }
        if (!"OPEN".equals(batch.getStatus())) {
            throw exception(BATCH_ALREADY_CLOSED);
        }
    }

    private void validateFruitTypeMatchesBatch(Long batchId, Long fruitTypeId) {
        ProductionBatchDO batch = batchMapper.selectById(batchId);
        if (!fruitTypeId.equals(batch.getFruitTypeId())) {
            throw exception(RECORD_FRUIT_TYPE_MISMATCH);
        }
    }

    private void validateEmployeeExists(Long employeeId) {
        if (employeeMapper.selectById(employeeId) == null) {
            throw exception(EMPLOYEE_NOT_EXISTS);
        }
    }

    private void validateInputWeight(BigDecimal inputWeight) {
        if (inputWeight == null || inputWeight.compareTo(BigDecimal.ZERO) <= 0) {
            throw exception(RECORD_INPUT_WEIGHT_INVALID);
        }
    }

    private void validatePieceworkQuantity(BigDecimal pieceworkQuantity) {
        if (pieceworkQuantity == null || pieceworkQuantity.compareTo(BigDecimal.ZERO) <= 0) {
            throw exception(RECORD_PIECEWORK_QTY_INVALID);
        }
    }

    private void validateRecordNoUnique(Long id, String recordNo) {
        if (StrUtil.isBlank(recordNo)) {
            return;
        }
        ProductionRecordDO record = recordMapper.selectByRecordNoIncludeDeleted(recordNo);
        if (record == null) {
            return;
        }
        if (id == null || !id.equals(record.getId())) {
            throw exception(RECORD_NO_DUPLICATE);
        }
    }

    private ProductionRecordDO validateRecordExists(Long id) {
        ProductionRecordDO record = recordMapper.selectById(id);
        if (record == null) {
            throw exception(RECORD_NOT_EXISTS);
        }
        return record;
    }

}
