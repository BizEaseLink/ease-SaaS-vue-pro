package cn.iocoder.yudao.module.fruit.service.inventory;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils;
import cn.iocoder.yudao.module.fruit.controller.admin.inventory.vo.InventoryChangeReqVO;
import cn.iocoder.yudao.module.fruit.controller.admin.inventory.vo.outbound.*;
import cn.iocoder.yudao.module.fruit.dal.dataobject.batch.ProductionBatchDO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.inventory.InventoryBalanceDO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.inventory.outbound.BatchInboundTimeDO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.inventory.outbound.ProductOutboundDO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.inventory.outbound.ProductOutboundItemDO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.location.WarehouseLocationDO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.warehouse.WarehouseDO;
import cn.iocoder.yudao.module.fruit.dal.mysql.batch.ProductionBatchMapper;
import cn.iocoder.yudao.module.fruit.dal.mysql.inventory.InventoryBalanceMapper;
import cn.iocoder.yudao.module.fruit.dal.mysql.inventory.inbound.ProductInboundMapper;
import cn.iocoder.yudao.module.fruit.dal.mysql.inventory.outbound.ProductOutboundItemMapper;
import cn.iocoder.yudao.module.fruit.dal.mysql.inventory.outbound.ProductOutboundMapper;
import cn.iocoder.yudao.module.fruit.dal.mysql.location.WarehouseLocationMapper;
import cn.iocoder.yudao.module.fruit.dal.mysql.warehouse.WarehouseMapper;
import cn.iocoder.yudao.module.fruit.enums.coderule.CodeRuleBizTypeEnum;
import cn.iocoder.yudao.module.fruit.service.coderule.CodeRuleService;
import cn.iocoder.yudao.module.fruit.service.product.ProductService;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.fruit.enums.ErrorCodeConstants.*;

/**
 * 成品出库单 Service 实现类
 *
 * @author backend-dev
 */
@Service
@Validated
public class ProductOutboundServiceImpl implements ProductOutboundService {

    /** 状态 */
    private static final String STATUS_DRAFT = "DRAFT";
    private static final String STATUS_CONFIRMED = "CONFIRMED";
    private static final String STATUS_CANCELLED = "CANCELLED";
    /** 业务类型（流水 biz_type） */
    private static final String BIZ_TYPE_OUTBOUND = "PRODUCT_OUTBOUND";
    private static final String BIZ_TYPE_OUTBOUND_CANCEL = "PRODUCT_OUTBOUND_CANCEL";
    /** 来源单据类型 */
    private static final String SOURCE_TYPE_OUTBOUND = "PRODUCT_OUTBOUND";
    /** 流水类型 */
    private static final String TX_TYPE_OUT = "OUT";
    private static final String TX_TYPE_ADJUST = "ADJUST";
    /** 成品出库产品允许分类（INV-24：成品出库产品 category=FINISHED） */
    private static final Set<String> ALLOWED_CATEGORIES_FINISHED =
            new HashSet<>(Collections.singletonList("FINISHED"));

    @Resource
    private ProductOutboundMapper outboundMapper;
    @Resource
    private ProductOutboundItemMapper itemMapper;
    @Resource
    private CodeRuleService codeRuleService;
    @Resource
    private WarehouseMapper warehouseMapper;
    @Resource
    private WarehouseLocationMapper warehouseLocationMapper;
    @Resource
    private ProductService productService;
    @Resource
    private InventoryService inventoryService;
    @Resource
    private InventoryBalanceMapper inventoryBalanceMapper;
    @Resource
    private ProductInboundMapper productInboundMapper;
    @Resource
    private ProductionBatchMapper productionBatchMapper;

    @Override
    public Long createOutbound(ProductOutboundSaveReqVO createReqVO) {
        // 出库单号为空时按编码规则自动生成（PRODUCT_OUTBOUND，含占用顺延）
        if (StrUtil.isBlank(createReqVO.getOutboundNo())) {
            createReqVO.setOutboundNo(codeRuleService.createCodeUnique(
                    CodeRuleBizTypeEnum.PRODUCT_OUTBOUND.getBizType(),
                    code -> validateOutboundNoUnique(null, code)));
        }
        validateOutboundNoUnique(null, createReqVO.getOutboundNo());
        validateWarehouseExists(createReqVO.getWarehouseId());
        validateOutboundWarehouseProduct(createReqVO.getWarehouseId());
        validateLocation(createReqVO.getLocationId(), createReqVO.getWarehouseId());
        List<ProductOutboundItemDO> items = buildItems(createReqVO.getItems());
        validateProductCategories(items);

        ProductOutboundDO outbound = BeanUtils.toBean(createReqVO, ProductOutboundDO.class);
        outbound.setStatus(STATUS_DRAFT);
        try {
            outboundMapper.insert(outbound);
        } catch (DuplicateKeyException e) { // [D13-C′] 并发兜底
            throw exception(OUTBOUND_NO_DUPLICATE);
        }
        for (ProductOutboundItemDO item : items) {
            item.setOutboundId(outbound.getId());
            itemMapper.insert(item);
        }
        return outbound.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateOutbound(ProductOutboundSaveReqVO updateReqVO) {
        ProductOutboundDO outbound = validateOutboundExists(updateReqVO.getId());
        if (!STATUS_DRAFT.equals(outbound.getStatus())) {
            throw exception(OUTBOUND_STATUS_INVALID); // INV-9：已确认不可直接改
        }
        validateOutboundNoUnique(updateReqVO.getId(), updateReqVO.getOutboundNo());
        validateWarehouseExists(updateReqVO.getWarehouseId());
        validateOutboundWarehouseProduct(updateReqVO.getWarehouseId());
        validateLocation(updateReqVO.getLocationId(), updateReqVO.getWarehouseId());
        List<ProductOutboundItemDO> items = buildItems(updateReqVO.getItems());
        validateProductCategories(items);

        ProductOutboundDO updateObj = BeanUtils.toBean(updateReqVO, ProductOutboundDO.class);
        try {
            outboundMapper.updateById(updateObj);
        } catch (DuplicateKeyException e) { // [D13-C′] 并发兜底
            throw exception(OUTBOUND_NO_DUPLICATE);
        }
        itemMapper.deleteByOutboundId(updateReqVO.getId());
        for (ProductOutboundItemDO item : items) {
            item.setOutboundId(updateReqVO.getId());
            itemMapper.insert(item);
        }
    }

    @Override
    public void deleteOutbound(Long id) {
        ProductOutboundDO outbound = validateOutboundExists(id);
        if (!STATUS_DRAFT.equals(outbound.getStatus())) {
            throw exception(OUTBOUND_STATUS_INVALID); // INV-9：已确认不可直接删
        }
        outboundMapper.deleteById(id);
        itemMapper.deleteByOutboundId(id);
    }

    @Override
    public void deleteOutboundList(List<Long> ids) {
        for (Long id : ids) {
            deleteOutbound(id);
        }
    }

    @Override
    public ProductOutboundDO getOutbound(Long id) {
        return outboundMapper.selectById(id);
    }

    @Override
    public PageResult<ProductOutboundDO> getOutboundPage(ProductOutboundPageReqVO pageReqVO) {
        return outboundMapper.selectPage(pageReqVO);
    }

    @Override
    public List<ProductOutboundCandidateBatchRespVO> getCandidateBatches(ProductOutboundCandidateBatchReqVO reqVO) {
        return buildCandidates(reqVO.getProductId(), reqVO.getWarehouseId(), reqVO.getLocationId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void confirmOutbound(Long id) {
        ProductOutboundDO outbound = validateOutboundExists(id);
        if (!STATUS_DRAFT.equals(outbound.getStatus())) {
            throw exception(OUTBOUND_STATUS_INVALID);
        }
        List<ProductOutboundItemDO> items = itemMapper.selectListByOutboundId(id);
        if (CollUtil.isEmpty(items)) {
            throw exception(OUTBOUND_ITEM_EMPTY);
        }
        // 服务端重校验（不信任存量数据）：数量>0、产品分类 FINISHED
        for (ProductOutboundItemDO item : items) {
            validateItemQuantity(item);
        }
        validateProductCategories(items);

        // 乐观并发：DRAFT → CONFIRMED（条件 UPDATE，影响行数=0 即状态已变更）
        ProductOutboundDO updateObj = new ProductOutboundDO();
        updateObj.setStatus(STATUS_CONFIRMED);
        updateObj.setConfirmUser(getCurrentUserName());
        updateObj.setConfirmTime(LocalDateTime.now());
        int affected = outboundMapper.updateByIdAndStatus(id, STATUS_DRAFT, updateObj);
        if (affected == 0) {
            throw exception(OUTBOUND_STATUS_CHANGED);
        }

        // 事务：逐明细 FIFO 解析实际出库批次 → 回写 batch_id → change(OUT 负数) 行锁防负库存（INV-6）
        // 同事务内前一条明细 change 扣减后，下一条明细 buildCandidates 读到更新后余额，自然串行防超卖
        for (ProductOutboundItemDO item : items) {
            Long batchId = resolveFifoBatch(item.getProductId(), outbound.getWarehouseId(),
                    outbound.getLocationId(), item.getQuantity(), item.getBatchId());
            item.setBatchId(batchId);
            itemMapper.updateBatchId(item.getId(), batchId);
            inventoryService.change(buildChange(item, outbound, TX_TYPE_OUT, BIZ_TYPE_OUTBOUND));
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancelOutbound(Long id, String cancelReason) {
        ProductOutboundDO outbound = validateOutboundExists(id);
        if (!STATUS_CONFIRMED.equals(outbound.getStatus())) {
            throw exception(OUTBOUND_STATUS_INVALID);
        }
        List<ProductOutboundItemDO> items = itemMapper.selectListByOutboundId(id);
        if (CollUtil.isEmpty(items)) {
            throw exception(OUTBOUND_ITEM_EMPTY);
        }

        // 乐观并发：CONFIRMED → CANCELLED（条件 UPDATE）
        ProductOutboundDO updateObj = new ProductOutboundDO();
        updateObj.setStatus(STATUS_CANCELLED);
        updateObj.setCancelReason(cancelReason);
        int affected = outboundMapper.updateByIdAndStatus(id, STATUS_CONFIRMED, updateObj);
        if (affected == 0) {
            throw exception(OUTBOUND_STATUS_CHANGED);
        }

        // 事务：逐明细冲回（ADJUST 正数回补库存，与 BE-5.2 cancel 统一口径）
        for (ProductOutboundItemDO item : items) {
            inventoryService.change(buildChange(item, outbound, TX_TYPE_ADJUST, BIZ_TYPE_OUTBOUND_CANCEL));
        }
    }

    // ==================== FIFO 候选批次 ====================

    /**
     * 构建 FIFO 候选批次列表：查该产品可用余额行，关联批次最早入库时间与批次号，按入库时间升序（最久在前）
     */
    private List<ProductOutboundCandidateBatchRespVO> buildCandidates(Long productId, Long warehouseId, Long locationId) {
        List<InventoryBalanceDO> balances =
                inventoryBalanceMapper.selectPositiveBalanceByProduct(productId, warehouseId, locationId);
        if (CollUtil.isEmpty(balances)) {
            return Collections.emptyList();
        }
        // 批次最早入库时间（FIFO 排序键）
        Set<Long> batchIds = new HashSet<>();
        for (InventoryBalanceDO balance : balances) {
            batchIds.add(balance.getBatchId());
        }
        Map<Long, LocalDateTime> timeMap = new HashMap<>();
        if (!batchIds.isEmpty()) {
            for (BatchInboundTimeDO t : productInboundMapper.selectEarliestInboundTimeByBatchIds(batchIds)) {
                timeMap.put(t.getBatchId(), t.getInboundTime());
            }
        }
        // 组装候选
        List<ProductOutboundCandidateBatchRespVO> candidates = new ArrayList<>(balances.size());
        for (InventoryBalanceDO balance : balances) {
            ProductOutboundCandidateBatchRespVO vo = new ProductOutboundCandidateBatchRespVO();
            vo.setBatchId(balance.getBatchId());
            vo.setQuantity(balance.getQuantity());
            vo.setInboundTime(timeMap.get(balance.getBatchId()));
            ProductionBatchDO batch = productionBatchMapper.selectById(balance.getBatchId());
            if (batch != null) {
                vo.setBatchNo(batch.getBatchNo());
            }
            candidates.add(vo);
        }
        // 按入库时间升序（最久在前），入库时间为 null 的排最后
        candidates.sort(Comparator.comparing(ProductOutboundCandidateBatchRespVO::getInboundTime,
                Comparator.nullsLast(Comparator.naturalOrder())));
        return candidates;
    }

    /**
     * FIFO 解析实际出库批次：明细已指定 batch_id 则用指定批次（须有足够余额），
     * 否则默认出最久批次且余额足够的批次；均不可用则抛 OUTBOUND_BATCH_NOT_FOUND
     */
    private Long resolveFifoBatch(Long productId, Long warehouseId, Long locationId,
            BigDecimal quantity, Long specifiedBatchId) {
        List<ProductOutboundCandidateBatchRespVO> candidates =
                buildCandidates(productId, warehouseId, locationId);
        if (CollUtil.isEmpty(candidates)) {
            throw exception(OUTBOUND_BATCH_NOT_FOUND);
        }
        // 人工指定批次改选
        if (specifiedBatchId != null) {
            for (ProductOutboundCandidateBatchRespVO c : candidates) {
                if (specifiedBatchId.equals(c.getBatchId())) {
                    if (quantity.compareTo(c.getQuantity()) <= 0) {
                        return c.getBatchId();
                    }
                    throw exception(OUTBOUND_BATCH_NOT_FOUND);
                }
            }
            throw exception(OUTBOUND_BATCH_NOT_FOUND);
        }
        // FIFO 默认：取最久且余额足够的批次
        for (ProductOutboundCandidateBatchRespVO c : candidates) {
            if (quantity.compareTo(c.getQuantity()) <= 0) {
                return c.getBatchId();
            }
        }
        throw exception(OUTBOUND_BATCH_NOT_FOUND);
    }

    // ==================== 校验与构建 ====================

    /** 构建明细并校验：明细非空、数量>0、同单同产品+批次不重复（batchId 非空时） */
    private List<ProductOutboundItemDO> buildItems(List<ProductOutboundItemSaveReqVO> itemVOs) {
        if (CollUtil.isEmpty(itemVOs)) {
            throw exception(OUTBOUND_ITEM_EMPTY);
        }
        List<ProductOutboundItemDO> items = new ArrayList<>(itemVOs.size());
        Set<String> seen = new HashSet<>();
        for (ProductOutboundItemSaveReqVO vo : itemVOs) {
            ProductOutboundItemDO item = BeanUtils.toBean(vo, ProductOutboundItemDO.class);
            validateItemQuantity(item);
            // 同单同产品+批次不重复（batchId 非空时参与去重；batchId 为空走 FIFO 待定，不判重）
            if (item.getBatchId() != null) {
                if (!seen.add(item.getProductId() + "#" + item.getBatchId())) {
                    throw exception(OUTBOUND_ITEM_DUPLICATE);
                }
            }
            items.add(item);
        }
        return items;
    }

    /** 单条明细数量校验（服务端硬约束，前端过滤仅缩小候选） */
    private void validateItemQuantity(ProductOutboundItemDO item) {
        if (item.getQuantity() == null || item.getQuantity().compareTo(BigDecimal.ZERO) <= 0) {
            throw exception(OUTBOUND_QUANTITY_INVALID);
        }
    }

    /** 产品分类校验（INV-24）：成品出库产品 category 必须为 FINISHED */
    private void validateProductCategories(List<ProductOutboundItemDO> items) {
        Set<Long> productIds = new HashSet<>();
        for (ProductOutboundItemDO item : items) {
            productIds.add(item.getProductId());
        }
        productService.validateProductCategories(productIds, ALLOWED_CATEGORIES_FINISHED);
    }

    private void validateOutboundNoUnique(Long id, String outboundNo) {
        ProductOutboundDO outbound = outboundMapper.selectByOutboundNoIncludeDeleted(outboundNo);
        if (outbound == null) {
            return;
        }
        if (id == null || !id.equals(outbound.getId())) {
            throw exception(OUTBOUND_NO_DUPLICATE);
        }
    }

    private ProductOutboundDO validateOutboundExists(Long id) {
        ProductOutboundDO outbound = outboundMapper.selectById(id);
        if (outbound == null) {
            throw exception(OUTBOUND_NOT_EXISTS);
        }
        return outbound;
    }

    private void validateWarehouseExists(Long warehouseId) {
        if (warehouseMapper.selectById(warehouseId) == null) {
            throw exception(WAREHOUSE_NOT_EXISTS);
        }
    }

    /** 成品出库的仓库必须为产品库（PRODUCT，INV-22） */
    private void validateOutboundWarehouseProduct(Long warehouseId) {
        WarehouseDO warehouse = warehouseMapper.selectById(warehouseId);
        if (warehouse == null || !"PRODUCT".equals(warehouse.getType())) {
            throw exception(OUTBOUND_WAREHOUSE_NOT_PRODUCT);
        }
    }

    /** 库位校验：0 哨兵放行（无库位），非 0 须存在且属于所选仓库 */
    private void validateLocation(Long locationId, Long warehouseId) {
        if (locationId == null || locationId == 0L) {
            return;
        }
        WarehouseLocationDO location = warehouseLocationMapper.selectById(locationId);
        if (location == null) {
            throw exception(LOCATION_NOT_EXISTS);
        }
        if (!warehouseId.equals(location.getWarehouseId())) {
            throw exception(LOCATION_WAREHOUSE_MISMATCH);
        }
    }

    /** 构建库存变动请求（OUT 负数出库 / ADJUST 正数冲回，统一口径） */
    private InventoryChangeReqVO buildChange(ProductOutboundItemDO item, ProductOutboundDO outbound,
            String txType, String bizType) {
        InventoryChangeReqVO req = new InventoryChangeReqVO();
        req.setBizType(bizType);
        req.setTransactionType(txType);
        req.setProductId(item.getProductId());
        req.setBatchId(item.getBatchId());
        req.setWarehouseId(outbound.getWarehouseId());
        req.setLocationId(outbound.getLocationId() == null ? 0L : outbound.getLocationId());
        // OUT 负数出库，ADJUST 正数冲回
        req.setQuantity(TX_TYPE_OUT.equals(txType) ? item.getQuantity().negate() : item.getQuantity());
        req.setSourceType(SOURCE_TYPE_OUTBOUND);
        req.setSourceId(outbound.getId());
        return req;
    }

    private String getCurrentUserName() {
        String nickname = SecurityFrameworkUtils.getLoginUserNickname();
        return nickname != null ? nickname : "system";
    }

}
