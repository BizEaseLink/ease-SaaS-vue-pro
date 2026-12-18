package cn.iocoder.yudao.module.fruit.service.sales;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils;
import cn.iocoder.yudao.module.fruit.controller.admin.inventory.vo.InventoryChangeReqVO;
import cn.iocoder.yudao.module.fruit.controller.admin.sales.vo.delivery.*;
import cn.iocoder.yudao.module.fruit.dal.dataobject.batch.ProductionBatchDO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.inventory.InventoryBalanceDO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.inventory.outbound.BatchInboundTimeDO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.location.WarehouseLocationDO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.sales.AccountsReceivableDO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.sales.SalesDeliveryDO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.sales.SalesDeliveryItemDO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.sales.SalesOrderDO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.sales.SalesOrderItemDO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.warehouse.WarehouseDO;
import cn.iocoder.yudao.module.fruit.dal.mysql.batch.ProductionBatchMapper;
import cn.iocoder.yudao.module.fruit.dal.mysql.inventory.InventoryBalanceMapper;
import cn.iocoder.yudao.module.fruit.dal.mysql.inventory.inbound.ProductInboundMapper;
import cn.iocoder.yudao.module.fruit.dal.mysql.location.WarehouseLocationMapper;
import cn.iocoder.yudao.module.fruit.dal.mysql.sales.AccountsReceivableMapper;
import cn.iocoder.yudao.module.fruit.dal.mysql.sales.SalesDeliveryItemMapper;
import cn.iocoder.yudao.module.fruit.dal.mysql.sales.SalesDeliveryMapper;
import cn.iocoder.yudao.module.fruit.dal.mysql.sales.SalesOrderItemMapper;
import cn.iocoder.yudao.module.fruit.dal.mysql.sales.SalesOrderMapper;
import cn.iocoder.yudao.module.fruit.dal.mysql.warehouse.WarehouseMapper;
import cn.iocoder.yudao.module.fruit.enums.coderule.CodeRuleBizTypeEnum;
import cn.iocoder.yudao.module.fruit.service.coderule.CodeRuleService;
import cn.iocoder.yudao.module.fruit.service.inventory.InventoryService;
import cn.iocoder.yudao.module.fruit.service.product.ProductService;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.fruit.enums.ErrorCodeConstants.*;

/**
 * 销售发货单 Service 实现类（D29：销售发货与成品出库合并为发货单）
 *
 * @author backend-dev
 */
@Service
@Validated
public class SalesDeliveryServiceImpl implements SalesDeliveryService {

    private static final String STATUS_DRAFT = "DRAFT";
    private static final String STATUS_CONFIRMED = "CONFIRMED";
    private static final String STATUS_CANCELLED = "CANCELLED";
    /** 流水类型 */
    private static final String TX_TYPE_OUT = "OUT";
    private static final String TX_TYPE_ADJUST = "ADJUST";
    /** 业务类型（流水 biz_type，与阶段5出库区分，D29 保持单一账本） */
    private static final String BIZ_TYPE_SALES_OUT = "SALES_OUT";
    private static final String BIZ_TYPE_SALES_OUT_CANCEL = "SALES_OUT_CANCEL";
    /** 来源单据类型 */
    private static final String SOURCE_TYPE_DELIVERY = "SALES_DELIVERY";
    /** 成品产品允许分类（INV-24） */
    private static final Set<String> ALLOWED_CATEGORIES_FINISHED =
            new HashSet<>(Collections.singletonList("FINISHED"));
    /** 应收单号前缀 + 时间戳格式 */
    private static final DateTimeFormatter AR_NO_FMT = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");

    @Resource
    private SalesDeliveryMapper deliveryMapper;
    @Resource
    private SalesDeliveryItemMapper itemMapper;
    @Resource
    private SalesOrderMapper orderMapper;
    @Resource
    private SalesOrderItemMapper orderItemMapper;
    @Resource
    private AccountsReceivableMapper arMapper;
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
    @Resource
    private cn.iocoder.yudao.module.fruit.service.cost.SalesCostService salesCostService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createDelivery(SalesDeliverySaveReqVO createReqVO) {
        if (StrUtil.isBlank(createReqVO.getDeliveryNo())) {
            createReqVO.setDeliveryNo(codeRuleService.createCodeUnique(
                    CodeRuleBizTypeEnum.SALES_DELIVERY.getBizType(),
                    code -> validateDeliveryNoUnique(null, code)));
        }
        validateDeliveryNoUnique(null, createReqVO.getDeliveryNo());
        SalesOrderDO order = validateOrderConfirmed(createReqVO.getOrderId());
        validateWarehouseExists(createReqVO.getWarehouseId());
        validateDeliveryWarehouseProduct(createReqVO.getWarehouseId());
        validateLocation(createReqVO.getLocationId(), createReqVO.getWarehouseId());
        List<SalesDeliveryItemDO> items = buildItems(createReqVO.getItems());
        validateProductCategories(items);

        SalesDeliveryDO delivery = BeanUtils.toBean(createReqVO, SalesDeliveryDO.class);
        delivery.setCustomerId(order.getCustomerId()); // 客户快照取订单客户
        delivery.setTotalAmount(calcTotalAmount(items));
        delivery.setStatus(STATUS_DRAFT);
        try {
            deliveryMapper.insert(delivery);
        } catch (DuplicateKeyException e) {
            throw exception(SALES_DELIVERY_NO_DUPLICATE);
        }
        for (SalesDeliveryItemDO item : items) {
            item.setDeliveryId(delivery.getId());
            itemMapper.insert(item);
        }
        return delivery.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateDelivery(SalesDeliverySaveReqVO updateReqVO) {
        SalesDeliveryDO delivery = validateDeliveryExists(updateReqVO.getId());
        if (!STATUS_DRAFT.equals(delivery.getStatus())) {
            throw exception(SALES_DELIVERY_STATUS_INVALID); // INV-9：已确认不可直接改
        }
        validateDeliveryNoUnique(updateReqVO.getId(), updateReqVO.getDeliveryNo());
        SalesOrderDO order = validateOrderConfirmed(updateReqVO.getOrderId());
        validateWarehouseExists(updateReqVO.getWarehouseId());
        validateDeliveryWarehouseProduct(updateReqVO.getWarehouseId());
        validateLocation(updateReqVO.getLocationId(), updateReqVO.getWarehouseId());
        List<SalesDeliveryItemDO> items = buildItems(updateReqVO.getItems());
        validateProductCategories(items);

        SalesDeliveryDO updateObj = BeanUtils.toBean(updateReqVO, SalesDeliveryDO.class);
        updateObj.setCustomerId(order.getCustomerId());
        updateObj.setTotalAmount(calcTotalAmount(items));
        try {
            deliveryMapper.updateById(updateObj);
        } catch (DuplicateKeyException e) {
            throw exception(SALES_DELIVERY_NO_DUPLICATE);
        }
        itemMapper.physicalDeleteByDeliveryId(updateReqVO.getId());
        for (SalesDeliveryItemDO item : items) {
            item.setDeliveryId(updateReqVO.getId());
            itemMapper.insert(item);
        }
    }

    @Override
    public void deleteDelivery(Long id) {
        SalesDeliveryDO delivery = validateDeliveryExists(id);
        if (!STATUS_DRAFT.equals(delivery.getStatus())) {
            throw exception(SALES_DELIVERY_STATUS_INVALID); // INV-9：已确认不可直接删
        }
        deliveryMapper.deleteById(id);
        itemMapper.deleteByDeliveryId(id);
    }

    @Override
    public void deleteDeliveryList(List<Long> ids) {
        for (Long id : ids) {
            deleteDelivery(id);
        }
    }

    @Override
    public SalesDeliveryDO getDelivery(Long id) {
        return deliveryMapper.selectById(id);
    }

    @Override
    public PageResult<SalesDeliveryDO> getDeliveryPage(SalesDeliveryPageReqVO pageReqVO) {
        return deliveryMapper.selectPage(pageReqVO);
    }

    @Override
    public List<SalesDeliveryCandidateBatchRespVO> getCandidateBatches(SalesDeliveryCandidateBatchReqVO reqVO) {
        // 取订单下所有明细产品，汇总各产品在发货仓库/库位的可用余额候选（复用阶段5 FIFO 口径）
        List<SalesOrderItemDO> orderItems = orderItemMapper.selectListByOrderId(reqVO.getOrderId());
        if (CollUtil.isEmpty(orderItems)) {
            return Collections.emptyList();
        }
        // 发货仓库/库位由调用方选定；候选批次按订单产品聚合，按 warehouseId/locationId 过滤（M-4）
        List<SalesDeliveryCandidateBatchRespVO> candidates = new ArrayList<>();
        Set<Long> productIds = new HashSet<>();
        for (SalesOrderItemDO oi : orderItems) {
            productIds.add(oi.getProductId());
        }
        for (Long productId : productIds) {
            candidates.addAll(buildCandidates(productId, reqVO.getWarehouseId(), reqVO.getLocationId()));
        }
        return candidates;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void confirmDelivery(Long id) {
        SalesDeliveryDO delivery = validateDeliveryExists(id);
        if (!STATUS_DRAFT.equals(delivery.getStatus())) {
            throw exception(SALES_DELIVERY_STATUS_INVALID);
        }
        SalesOrderDO order = orderMapper.selectById(delivery.getOrderId());
        if (order == null) {
            throw exception(SALES_ORDER_NOT_EXISTS);
        }
        if (!STATUS_CONFIRMED.equals(order.getStatus())) {
            throw exception(SALES_DELIVERY_ORDER_NOT_CONFIRMED);
        }
        List<SalesDeliveryItemDO> items = itemMapper.selectListByDeliveryId(id);
        if (CollUtil.isEmpty(items)) {
            throw exception(SALES_DELIVERY_ITEM_EMPTY);
        }
        // 服务端重校验：数量>0、产品分类 FINISHED
        for (SalesDeliveryItemDO item : items) {
            validateItemQuantity(item);
        }
        validateProductCategories(items);

        // 防超发校验：逐明细 订单已发数量 + 本次发货 ≤ 订单数量
        Map<Long, SalesOrderItemDO> orderItemMap = new HashMap<>();
        List<SalesOrderItemDO> orderItems = orderItemMapper.selectListByOrderId(delivery.getOrderId());
        for (SalesOrderItemDO oi : orderItems) {
            orderItemMap.put(oi.getProductId(), oi);
        }
        for (SalesDeliveryItemDO item : items) {
            SalesOrderItemDO oi = orderItemMap.get(item.getProductId());
            if (oi == null) {
                throw exception(SALES_DELIVERY_OVER_DELIVER);
            }
            BigDecimal toDeliver = oi.getDeliveredQuantity() == null ? BigDecimal.ZERO : oi.getDeliveredQuantity();
            if (toDeliver.add(item.getQuantity()).compareTo(oi.getQuantity()) > 0) {
                throw exception(SALES_DELIVERY_OVER_DELIVER);
            }
        }

        // 乐观并发：DRAFT → CONFIRMED
        SalesDeliveryDO updateObj = new SalesDeliveryDO();
        updateObj.setStatus(STATUS_CONFIRMED);
        updateObj.setConfirmUser(getCurrentUserName());
        updateObj.setConfirmTime(LocalDateTime.now());
        int affected = deliveryMapper.updateByIdAndStatus(id, STATUS_DRAFT, updateObj);
        if (affected == 0) {
            throw exception(SALES_DELIVERY_STATUS_CHANGED);
        }

        // 事务：逐明细 FIFO 解析批次 → 回写 batch_id → change(OUT 负数) 行锁防负库存（INV-6）
        BigDecimal totalAmount = BigDecimal.ZERO;
        for (SalesDeliveryItemDO item : items) {
            // 金额兜底：confirm 时从订单明细带出单价快照重算（D30），防草稿单价缺失/漂移
            SalesOrderItemDO oi = orderItemMap.get(item.getProductId());
            if (oi != null && oi.getUnitPrice() != null) {
                item.setUnitPrice(oi.getUnitPrice());
                item.setAmount(item.getQuantity().multiply(oi.getUnitPrice()));
                itemMapper.updateUnitPriceAndAmount(item.getId(), item.getUnitPrice(), item.getAmount());
            }
            Long batchId = resolveFifoBatch(item.getProductId(), delivery.getWarehouseId(),
                    delivery.getLocationId(), item.getQuantity(), item.getBatchId());
            item.setBatchId(batchId);
            itemMapper.updateBatchId(item.getId(), batchId);
            inventoryService.change(buildChange(item, delivery, TX_TYPE_OUT, BIZ_TYPE_SALES_OUT));
            // 同事务写销售成本快照（D37）：ESTIMATED 填值，PENDING 为 null（INV-4）
            salesCostService.writeSnapshotOnConfirm(item, delivery.getId());
            totalAmount = totalAmount.add(item.getAmount());
        }
        // 更新发货单总额（实际发货金额，含批次解析后）
        SalesDeliveryDO amountUpdate = new SalesDeliveryDO();
        amountUpdate.setId(delivery.getId());
        amountUpdate.setTotalAmount(totalAmount);
        deliveryMapper.updateById(amountUpdate);

        // 同事务生成/更新应收记录（一发货单对应一应收，INV-16）
        createOrUpdateReceivable(delivery, order, totalAmount);

        // 更新订单明细已发货数量（累计，条件 UPDATE 行锁防并发超发，INV-6）
        for (SalesDeliveryItemDO item : items) {
            SalesOrderItemDO oi = orderItemMap.get(item.getProductId());
            if (oi != null) {
                int itemRows = orderItemMapper.increaseDeliveredQuantity(oi.getId(), item.getQuantity());
                if (itemRows == 0) {
                    throw exception(SALES_DELIVERY_OVER_DELIVER);
                }
            }
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancelDelivery(Long id, String cancelReason) {
        SalesDeliveryDO delivery = validateDeliveryExists(id);
        if (!STATUS_CONFIRMED.equals(delivery.getStatus())) {
            throw exception(SALES_DELIVERY_STATUS_INVALID);
        }
        List<SalesDeliveryItemDO> items = itemMapper.selectListByDeliveryId(id);
        if (CollUtil.isEmpty(items)) {
            throw exception(SALES_DELIVERY_ITEM_EMPTY);
        }

        // 乐观并发：CONFIRMED → CANCELLED
        SalesDeliveryDO updateObj = new SalesDeliveryDO();
        updateObj.setStatus(STATUS_CANCELLED);
        updateObj.setCancelReason(cancelReason);
        int affected = deliveryMapper.updateByIdAndStatus(id, STATUS_CONFIRMED, updateObj);
        if (affected == 0) {
            throw exception(SALES_DELIVERY_STATUS_CHANGED);
        }

        // 事务：逐明细冲回库存（ADJUST 正数回补，与阶段5 cancel 统一口径）
        BigDecimal cancelAmount = BigDecimal.ZERO;
        for (SalesDeliveryItemDO item : items) {
            inventoryService.change(buildChange(item, delivery, TX_TYPE_ADJUST, BIZ_TYPE_SALES_OUT_CANCEL));
            cancelAmount = cancelAmount.add(item.getAmount());
        }

        // 应收调整：扣减 original_amount（按本次发货金额冲减，INV-9 冲销口径）
        AccountsReceivableDO ar = arMapper.selectByDeliveryId(id);
        if (ar != null) {
            // H-4：应收已核销则不可反确认，避免 adjusted 累加致负余额/账实不符（INV-9/16）
            if (ar.getAllocatedAmount() != null && ar.getAllocatedAmount().compareTo(BigDecimal.ZERO) > 0) {
                throw exception(SALES_DELIVERY_ALLOCATED_CANNOT_CANCEL);
            }
            // M-2：累计调整 ≤ original，条件 UPDATE 影响行数 0 即超限
            int arAffected = arMapper.increaseAdjustedAmount(ar.getId(), cancelAmount);
            if (arAffected == 0) {
                throw exception(SALES_DELIVERY_OVER_DELIVER);
            }
            arMapper.recalcBalanceAndStatus(ar.getId());
        }

        // 删除该发货单的销售成本快照（取消即无销售，快照清除）
        salesCostService.deleteByDeliveryId(id);

        // 回退订单明细已发货数量
        Map<Long, BigDecimal> backMap = new HashMap<>();
        for (SalesDeliveryItemDO item : items) {
            backMap.merge(item.getProductId(), item.getQuantity(), BigDecimal::add);
        }
        for (Map.Entry<Long, BigDecimal> e : backMap.entrySet()) {
            List<SalesOrderItemDO> orderItems = orderItemMapper.selectListByOrderId(delivery.getOrderId());
            for (SalesOrderItemDO oi : orderItems) {
                if (oi.getProductId().equals(e.getKey())) {
                    orderItemMapper.decreaseDeliveredQuantity(oi.getId(), e.getValue());
                }
            }
        }
    }

    // ==================== 应收 ====================

    /** 生成或更新应收记录（一发货单对应一应收，uk(tenant_id,delivery_id) 兜底） */
    private void createOrUpdateReceivable(SalesDeliveryDO delivery, SalesOrderDO order, BigDecimal amount) {
        AccountsReceivableDO ar = arMapper.selectByDeliveryId(delivery.getId());
        if (ar != null) {
            // 已存在应收（理论上一发货单一应收，重复 confirm 走条件 UPDATE 兜底）
            arMapper.increaseAdjustedAmount(ar.getId(), BigDecimal.ZERO);
            return;
        }
        AccountsReceivableDO newAr = new AccountsReceivableDO();
        newAr.setArNo(generateArNo());
        newAr.setDeliveryId(delivery.getId());
        newAr.setCustomerId(delivery.getCustomerId() != null ? delivery.getCustomerId() : order.getCustomerId());
        newAr.setOriginalAmount(amount);
        newAr.setDiscountedAmount(BigDecimal.ZERO);
        newAr.setAdjustedAmount(BigDecimal.ZERO);
        newAr.setAllocatedAmount(BigDecimal.ZERO);
        newAr.setBalanceAmount(amount);
        newAr.setStatus("OPEN");
        try {
            arMapper.insert(newAr);
        } catch (DuplicateKeyException e) {
            // 并发兜底：已存在则跳过
        }
    }

    private String generateArNo() {
        return "AR" + LocalDateTime.now().format(AR_NO_FMT);
    }

    // ==================== FIFO 候选批次 ====================

    /** 构建 FIFO 候选批次列表（复用阶段5口径：按产品入库时间升序，最久在前） */
    private List<SalesDeliveryCandidateBatchRespVO> buildCandidates(Long productId, Long warehouseId, Long locationId) {
        List<InventoryBalanceDO> balances =
                inventoryBalanceMapper.selectPositiveBalanceByProduct(productId, warehouseId, locationId);
        if (CollUtil.isEmpty(balances)) {
            return Collections.emptyList();
        }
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
        List<SalesDeliveryCandidateBatchRespVO> candidates = new ArrayList<>(balances.size());
        for (InventoryBalanceDO balance : balances) {
            SalesDeliveryCandidateBatchRespVO vo = new SalesDeliveryCandidateBatchRespVO();
            vo.setBatchId(balance.getBatchId());
            vo.setQuantity(balance.getQuantity());
            vo.setInboundTime(timeMap.get(balance.getBatchId()));
            ProductionBatchDO batch = productionBatchMapper.selectById(balance.getBatchId());
            if (batch != null) {
                vo.setBatchNo(batch.getBatchNo());
            }
            candidates.add(vo);
        }
        candidates.sort(Comparator.comparing(SalesDeliveryCandidateBatchRespVO::getInboundTime,
                Comparator.nullsLast(Comparator.naturalOrder())));
        return candidates;
    }

    /** FIFO 解析实际出库批次（人工指定优先，否则默认最久且余额足够） */
    private Long resolveFifoBatch(Long productId, Long warehouseId, Long locationId,
            BigDecimal quantity, Long specifiedBatchId) {
        List<SalesDeliveryCandidateBatchRespVO> candidates =
                buildCandidates(productId, warehouseId, locationId);
        if (CollUtil.isEmpty(candidates)) {
            throw exception(OUTBOUND_BATCH_NOT_FOUND);
        }
        if (specifiedBatchId != null) {
            for (SalesDeliveryCandidateBatchRespVO c : candidates) {
                if (specifiedBatchId.equals(c.getBatchId())) {
                    if (quantity.compareTo(c.getQuantity()) <= 0) {
                        return c.getBatchId();
                    }
                    throw exception(OUTBOUND_BATCH_NOT_FOUND);
                }
            }
            throw exception(OUTBOUND_BATCH_NOT_FOUND);
        }
        for (SalesDeliveryCandidateBatchRespVO c : candidates) {
            if (quantity.compareTo(c.getQuantity()) <= 0) {
                return c.getBatchId();
            }
        }
        throw exception(OUTBOUND_BATCH_NOT_FOUND);
    }

    // ==================== 校验与构建 ====================

    private List<SalesDeliveryItemDO> buildItems(List<SalesDeliveryItemSaveReqVO> itemVOs) {
        if (CollUtil.isEmpty(itemVOs)) {
            throw exception(SALES_DELIVERY_ITEM_EMPTY);
        }
        List<SalesDeliveryItemDO> items = new ArrayList<>(itemVOs.size());
        Set<Long> seenProductIds = new HashSet<>();
        for (SalesDeliveryItemSaveReqVO vo : itemVOs) {
            SalesDeliveryItemDO item = BeanUtils.toBean(vo, SalesDeliveryItemDO.class);
            validateItemQuantity(item);
            if (!seenProductIds.add(item.getProductId())) {
                throw exception(SALES_DELIVERY_PRODUCT_DUPLICATE);
            }
            // 金额 = 数量 × 单价快照（D30，单价取订单明细单价，草稿即落金额）
            if (item.getQuantity() != null && item.getUnitPrice() != null) {
                item.setAmount(item.getQuantity().multiply(item.getUnitPrice()));
            }
            items.add(item);
        }
        return items;
    }

    private void validateItemQuantity(SalesDeliveryItemDO item) {
        if (item.getQuantity() == null || item.getQuantity().compareTo(BigDecimal.ZERO) <= 0) {
            throw exception(SALES_DELIVERY_QUANTITY_INVALID);
        }
    }

    private void validateProductCategories(List<SalesDeliveryItemDO> items) {
        Set<Long> productIds = new HashSet<>();
        for (SalesDeliveryItemDO item : items) {
            productIds.add(item.getProductId());
        }
        productService.validateProductCategories(productIds, ALLOWED_CATEGORIES_FINISHED);
    }

    private BigDecimal calcTotalAmount(List<SalesDeliveryItemDO> items) {
        BigDecimal total = BigDecimal.ZERO;
        for (SalesDeliveryItemDO item : items) {
            // 金额已在 buildItems 落库（quantity × unitPrice），此处汇总
            if (item.getAmount() != null) {
                total = total.add(item.getAmount());
            }
        }
        return total;
    }

    private void validateDeliveryNoUnique(Long id, String deliveryNo) {
        SalesDeliveryDO delivery = deliveryMapper.selectByDeliveryNoIncludeDeleted(deliveryNo);
        if (delivery == null) {
            return;
        }
        if (id == null || !id.equals(delivery.getId())) {
            throw exception(SALES_DELIVERY_NO_DUPLICATE);
        }
    }

    private SalesDeliveryDO validateDeliveryExists(Long id) {
        SalesDeliveryDO delivery = deliveryMapper.selectById(id);
        if (delivery == null) {
            throw exception(SALES_DELIVERY_NOT_EXISTS);
        }
        return delivery;
    }

    /** 关联订单必须存在且已确认（发货前置，防对未确认订单发货） */
    private SalesOrderDO validateOrderConfirmed(Long orderId) {
        SalesOrderDO order = orderMapper.selectById(orderId);
        if (order == null) {
            throw exception(SALES_ORDER_NOT_EXISTS);
        }
        if (!STATUS_CONFIRMED.equals(order.getStatus())) {
            throw exception(SALES_DELIVERY_ORDER_NOT_CONFIRMED);
        }
        return order;
    }

    private void validateWarehouseExists(Long warehouseId) {
        if (warehouseMapper.selectById(warehouseId) == null) {
            throw exception(WAREHOUSE_NOT_EXISTS);
        }
    }

    /** 发货仓库必须为产品库（PRODUCT，INV-22） */
    private void validateDeliveryWarehouseProduct(Long warehouseId) {
        WarehouseDO warehouse = warehouseMapper.selectById(warehouseId);
        if (warehouse == null || !"PRODUCT".equals(warehouse.getType())) {
            throw exception(SALES_DELIVERY_WAREHOUSE_NOT_PRODUCT);
        }
    }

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

    private InventoryChangeReqVO buildChange(SalesDeliveryItemDO item, SalesDeliveryDO delivery,
            String txType, String bizType) {
        InventoryChangeReqVO req = new InventoryChangeReqVO();
        req.setBizType(bizType);
        req.setTransactionType(txType);
        req.setProductId(item.getProductId());
        req.setBatchId(item.getBatchId());
        req.setWarehouseId(delivery.getWarehouseId());
        req.setLocationId(delivery.getLocationId() == null ? 0L : delivery.getLocationId());
        req.setQuantity(TX_TYPE_OUT.equals(txType) ? item.getQuantity().negate() : item.getQuantity());
        req.setSourceType(SOURCE_TYPE_DELIVERY);
        req.setSourceId(delivery.getId());
        return req;
    }

    private String getCurrentUserName() {
        String nickname = SecurityFrameworkUtils.getLoginUserNickname();
        return nickname != null ? nickname : "system";
    }

}
