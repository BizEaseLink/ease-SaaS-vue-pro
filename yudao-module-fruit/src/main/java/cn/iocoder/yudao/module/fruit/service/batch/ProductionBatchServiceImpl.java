package cn.iocoder.yudao.module.fruit.service.batch;

import cn.hutool.core.util.StrUtil;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;

import cn.iocoder.yudao.framework.common.exception.ServiceException;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.fruit.controller.admin.batch.vo.*;
import cn.iocoder.yudao.module.fruit.dal.dataobject.batch.ProductionBatchDO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.type.FruitTypeDO;
import cn.iocoder.yudao.module.fruit.dal.mysql.batch.ProductionBatchMapper;
import cn.iocoder.yudao.module.fruit.dal.mysql.inventory.InventoryTransactionMapper;
import cn.iocoder.yudao.module.fruit.dal.mysql.record.ProductionRecordMapper;
import cn.iocoder.yudao.module.fruit.dal.mysql.type.FruitTypeMapper;
import cn.iocoder.yudao.module.fruit.enums.coderule.CodeRuleBizTypeEnum;
import cn.iocoder.yudao.module.fruit.service.coderule.CodeRuleService;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.fruit.enums.ErrorCodeConstants.*;

/**
 * 生产批次 Service 实现类
 *
 * @author backend-dev
 */
@Service
@Validated
public class ProductionBatchServiceImpl implements ProductionBatchService {

    /** 批次状态：一期仅 OPEN */
    private static final String STATUS_OPEN = "OPEN";
    private static final String STATUS_CLOSED = "CLOSED";

    /** 流水业务类型：验收入库（累计 1） */
    private static final String BIZ_TYPE_RECEIPT = "RECEIPT";
    /** 流水业务类型：生产投入（累计 2，BE-3.2 写入） */
    private static final String BIZ_TYPE_PRODUCTION_INPUT = "PRODUCTION_INPUT";
    /** 流水类型：入库 */
    private static final String TX_TYPE_IN = "IN";
    /** 流水类型：出库 */
    private static final String TX_TYPE_OUT = "OUT";
    /** 生产记录状态：DRAFT */
    private static final String RECORD_STATUS_DRAFT = "DRAFT";

    @Resource
    private ProductionBatchMapper batchMapper;
    @Resource
    private FruitTypeMapper fruitTypeMapper;
    @Resource
    private CodeRuleService codeRuleService;
    @Resource
    private ProductionRecordMapper productionRecordMapper;
    @Resource
    private InventoryTransactionMapper inventoryTransactionMapper;

    @Override
    public Long createBatch(ProductionBatchSaveReqVO createReqVO) {
        // 校验品种存在（MEDIUM-2），并取品种码作批次号前缀
        FruitTypeDO fruitType = validateFruitTypeExists(createReqVO.getFruitTypeId());
        // 批次号为空时按编码规则自动生成（PRODUCTION_BATCH，品种码动态前缀，含占用顺延 D13）
        if (StrUtil.isBlank(createReqVO.getBatchNo())) {
            String generated = codeRuleService.createCodeUnique(
                    CodeRuleBizTypeEnum.PRODUCTION_BATCH.getBizType(), fruitType.getCode(),
                    code -> validateBatchNoUnique(null, code));
            // 批次号后缀带水果名，看号即知品种
            createReqVO.setBatchNo(generated + "-" + StrUtil.trim(fruitType.getName()));
        }
        // 校验批次号唯一（含已删行 D13）
        validateBatchNoUnique(null, createReqVO.getBatchNo());
        // 一期状态固定 OPEN
        ProductionBatchDO batch = BeanUtils.toBean(createReqVO, ProductionBatchDO.class);
        batch.setStatus(STATUS_OPEN);
        try {
            batchMapper.insert(batch);
        } catch (DuplicateKeyException e) { // [D13-C′] 并发兜底
            throw exception(BATCH_NO_DUPLICATE);
        }
        return batch.getId();
    }

    @Override
    public void updateBatch(ProductionBatchSaveReqVO updateReqVO) {
        // 校验存在
        validateBatchExists(updateReqVO.getId());
        // 校验品种存在（MEDIUM-2）
        validateFruitTypeExists(updateReqVO.getFruitTypeId());
        // 校验批次号唯一（含已删行 D13，排除自身）
        validateBatchNoUnique(updateReqVO.getId(), updateReqVO.getBatchNo());
        // 更新（status/lastProductionDate/closeReason 一期不在此更新）
        ProductionBatchDO updateObj = BeanUtils.toBean(updateReqVO, ProductionBatchDO.class);
        try {
            batchMapper.updateById(updateObj);
        } catch (DuplicateKeyException e) { // [D13-C′] 并发兜底
            throw exception(BATCH_NO_DUPLICATE);
        }
    }

    @Override
    public void deleteBatch(Long id) {
        validateBatchExists(id);
        batchMapper.deleteById(id);
    }

    @Override
    public void deleteBatchList(List<Long> ids) {
        batchMapper.deleteByIds(ids);
    }

    private void validateBatchNoUnique(Long id, String batchNo) {
        ProductionBatchDO batch = batchMapper.selectByBatchNoIncludeDeleted(batchNo);
        if (batch == null) {
            return;
        }
        if (id == null || !id.equals(batch.getId())) {
            throw exception(BATCH_NO_DUPLICATE);
        }
    }

    private ProductionBatchDO validateBatchExists(Long id) {
        ProductionBatchDO batch = batchMapper.selectById(id);
        if (batch == null) {
            throw exception(BATCH_NOT_EXISTS);
        }
        return batch;
    }

    private FruitTypeDO validateFruitTypeExists(Long fruitTypeId) {
        FruitTypeDO fruitType = fruitTypeMapper.selectById(fruitTypeId);
        if (fruitType == null) {
            throw exception(TYPE_NOT_EXISTS);
        }
        return fruitType;
    }

    @Override
    public ProductionBatchDO getBatch(Long id) {
        return batchMapper.selectById(id);
    }

    @Override
    public PageResult<ProductionBatchDO> getBatchPage(ProductionBatchPageReqVO pageReqVO) {
        return batchMapper.selectPage(pageReqVO);
    }

    // ==================== 推荐/关闭/重开/统计（阶段 3） ====================

    @Override
    public ProductionBatchRecommendRespVO recommendBatch(Long fruitTypeId, LocalDate productionDate) {
        // 基准日：传入的计划生产日期，空则取当天（契约对齐，支持按指定日期预览推荐）
        LocalDate today = productionDate != null ? productionDate : LocalDate.now();
        // 校验品种存在，取批次间隔天数（D17 / INV-12）；null 防御默认 2 天
        FruitTypeDO fruitType = validateFruitTypeExists(fruitTypeId);
        Integer intervalDays = fruitType.getBatchIntervalDays();
        if (intervalDays == null) {
            intervalDays = 2;
        }
        // 查询该品种所有 OPEN 批次，按最近日期降序
        List<ProductionBatchDO> openBatches = batchMapper.selectList(
                new LambdaQueryWrapperX<ProductionBatchDO>()
                        .eq(ProductionBatchDO::getFruitTypeId, fruitTypeId)
                        .eq(ProductionBatchDO::getStatus, STATUS_OPEN)
                        .orderByDesc(ProductionBatchDO::getLastProductionDate)
                        .orderByDesc(ProductionBatchDO::getStartDate));
        ProductionBatchRecommendRespVO respVO = new ProductionBatchRecommendRespVO();
        respVO.setBatchIntervalDays(intervalDays);

        // 计算 dayGap 判断 canReuse（INV-12：dayGap ∈ [0, interval]）
        ProductionBatchDO recommended = null;
        Long recommendedDayGap = null;
        for (ProductionBatchDO batch : openBatches) {
            LocalDate batchDate = batch.getLastProductionDate() != null
                    ? batch.getLastProductionDate() : batch.getStartDate();
            long dayGap = ChronoUnit.DAYS.between(batchDate, today);
            if (dayGap >= 0 && dayGap <= intervalDays) {
                recommended = batch;
                recommendedDayGap = dayGap;
                break;
            }
        }
        if (recommended != null) {
            respVO.setRecommendedBatch(BeanUtils.toBean(recommended, ProductionBatchRespVO.class));
            respVO.setDayGap(recommendedDayGap);
            respVO.setCanReuse(true);
        } else {
            respVO.setCanReuse(false);
        }
        // alternativeBatches：除推荐批次外的其他 OPEN 批次（INV-12 允许多批次并存）
        List<ProductionBatchRespVO> alternatives = new ArrayList<>();
        for (ProductionBatchDO batch : openBatches) {
            if (recommended != null && batch.getId().equals(recommended.getId())) {
                continue;
            }
            alternatives.add(BeanUtils.toBean(batch, ProductionBatchRespVO.class));
        }
        respVO.setAlternativeBatches(alternatives);
        return respVO;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void closeBatch(ProductionBatchCloseReqVO reqVO) {
        ProductionBatchDO batch = validateBatchExists(reqVO.getId());
        if (!STATUS_OPEN.equals(batch.getStatus())) {
            throw exception(BATCH_ALREADY_CLOSED);
        }
        // 前置校验：无 DRAFT 生产单（D18）
        Long draftCount = productionRecordMapper.selectCountByBatchIdAndStatus(batch.getId(), RECORD_STATUS_DRAFT);
        if (draftCount != null && draftCount > 0) {
            throw exception(BATCH_HAS_DRAFT_PRODUCTION);
        }
        // 不强制余额=0（D18：原料无余额概念）；损耗在 statistics 接口实时计算
        // 条件更新：仅当状态仍为 OPEN 时更新，影响行数=0 表示状态已被并发变更（MEDIUM-1）
        ProductionBatchDO updateObj = new ProductionBatchDO();
        updateObj.setStatus(STATUS_CLOSED);
        updateObj.setCloseReason(reqVO.getCloseReason());
        int affected = batchMapper.updateByIdAndStatus(batch.getId(), STATUS_OPEN, updateObj);
        if (affected == 0) {
            throw exception(BATCH_STATUS_CHANGED);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void reopenBatch(ProductionBatchReopenReqVO reqVO) {
        ProductionBatchDO batch = validateBatchExists(reqVO.getId());
        if (!STATUS_CLOSED.equals(batch.getStatus())) {
            throw exception(BATCH_ALREADY_OPEN);
        }
        // 条件更新：仅当状态仍为 CLOSED 时更新，影响行数=0 表示状态已被并发变更（MEDIUM-1）
        ProductionBatchDO updateObj = new ProductionBatchDO();
        updateObj.setStatus(STATUS_OPEN);
        updateObj.setReopenReason(reqVO.getReopenReason());
        int affected = batchMapper.updateByIdAndStatus(batch.getId(), STATUS_CLOSED, updateObj);
        if (affected == 0) {
            throw exception(BATCH_STATUS_CHANGED);
        }
    }

    @Override
    public ProductionBatchStatisticsRespVO getBatchStatistics(Long batchId) {
        ProductionBatchDO batch = validateBatchExists(batchId);
        ProductionBatchStatisticsRespVO respVO = new ProductionBatchStatisticsRespVO();
        respVO.setBatchId(batch.getId());
        respVO.setBatchNo(batch.getBatchNo());

        // 累计1：原料入库（验收流水累计，正数，D18）
        BigDecimal total1 = inventoryTransactionMapper.sumQuantityByBatch(batchId, TX_TYPE_IN, BIZ_TYPE_RECEIPT);
        if (total1 == null) {
            total1 = BigDecimal.ZERO;
        }
        respVO.setTotalInputWeight(total1);

        // 累计2：去皮原料投入（生产投入流水，出库负数，取绝对值，D18）
        BigDecimal raw2 = inventoryTransactionMapper.sumQuantityByBatch(batchId, TX_TYPE_OUT, BIZ_TYPE_PRODUCTION_INPUT);
        BigDecimal total2 = raw2 == null ? BigDecimal.ZERO : raw2.abs();
        respVO.setTotalPeeledInputWeight(total2);

        // 累计3：产品（阶段 5 成品入库累计预留）
        respVO.setTotalOutputWeight(BigDecimal.ZERO);

        // 初加工去皮损耗 = 1 - 2（正数，负数取 0）
        BigDecimal peelingLoss = total1.subtract(total2);
        if (peelingLoss.compareTo(BigDecimal.ZERO) < 0) {
            peelingLoss = BigDecimal.ZERO;
        }
        respVO.setPeelingLoss(peelingLoss);

        // 加工产品损耗 = 2 - 3（阶段 5 预留）
        respVO.setProcessingLoss(BigDecimal.ZERO);

        return respVO;
    }

    @Override
    public void updateLastProductionDate(Long batchId, LocalDate productionDate) {
        // 显式 set 更新（可置 null）：cancel 最后一条 CONFIRMED 记录后需清空 last_production_date，
        // updateById 默认 NOT_NULL 策略会跳过 null 字段导致置空失效（BE-3.2 审查 MEDIUM-1）
        batchMapper.updateLastProductionDate(batchId, productionDate);
    }

    /** 自动关闭过期阈值：最后生产日距今超 7 天（INV-29） */
    private static final int AUTO_CLOSE_EXPIRE_DAYS = 7;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int autoCloseExpiredBatches() {
        LocalDate today = LocalDate.now();
        // 查询所有 OPEN 批次，筛选最后生产日距今超 7 天的
        List<ProductionBatchDO> openBatches = batchMapper.selectList(
                new LambdaQueryWrapperX<ProductionBatchDO>()
                        .eq(ProductionBatchDO::getStatus, STATUS_OPEN));
        int closed = 0;
        for (ProductionBatchDO batch : openBatches) {
            if (batch.getLastProductionDate() == null) {
                continue;
            }
            long dayGap = ChronoUnit.DAYS.between(batch.getLastProductionDate(), today);
            if (dayGap <= AUTO_CLOSE_EXPIRE_DAYS) {
                continue;
            }
            // 复用 closeBatch：含状态校验、DRAFT 生产单校验、条件更新；并发场景跳过（MEDIUM-1）
            try {
                ProductionBatchCloseReqVO reqVO = new ProductionBatchCloseReqVO();
                reqVO.setId(batch.getId());
                reqVO.setCloseReason("最后生产日超 " + AUTO_CLOSE_EXPIRE_DAYS + " 天自动关闭");
                closeBatch(reqVO);
                closed++;
            } catch (ServiceException e) {
                // 并发场景：批次已被其他操作关闭或状态变更，跳过不中断整体
            }
        }
        return closed;
    }

}
