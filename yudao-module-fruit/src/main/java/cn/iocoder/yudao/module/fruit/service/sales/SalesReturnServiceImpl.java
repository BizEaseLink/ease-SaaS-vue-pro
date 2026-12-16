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
import java.util.*;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils;
import cn.iocoder.yudao.module.fruit.controller.admin.inventory.vo.InventoryChangeReqVO;
import cn.iocoder.yudao.module.fruit.controller.admin.sales.vo.returns.*;
import cn.iocoder.yudao.module.fruit.dal.dataobject.sales.AccountsReceivableDO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.sales.SalesDeliveryDO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.sales.SalesDeliveryItemDO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.sales.SalesReturnDO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.sales.SalesReturnItemDO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.location.WarehouseLocationDO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.warehouse.WarehouseDO;
import cn.iocoder.yudao.module.fruit.dal.mysql.sales.AccountsReceivableMapper;
import cn.iocoder.yudao.module.fruit.dal.mysql.sales.SalesDeliveryItemMapper;
import cn.iocoder.yudao.module.fruit.dal.mysql.sales.SalesDeliveryMapper;
import cn.iocoder.yudao.module.fruit.dal.mysql.sales.SalesReturnItemMapper;
import cn.iocoder.yudao.module.fruit.dal.mysql.sales.SalesReturnMapper;
import cn.iocoder.yudao.module.fruit.dal.mysql.location.WarehouseLocationMapper;
import cn.iocoder.yudao.module.fruit.dal.mysql.warehouse.WarehouseMapper;
import cn.iocoder.yudao.module.fruit.dal.mysql.customer.CustomerMapper;
import cn.iocoder.yudao.module.fruit.enums.coderule.CodeRuleBizTypeEnum;
import cn.iocoder.yudao.module.fruit.service.coderule.CodeRuleService;
import cn.iocoder.yudao.module.fruit.service.inventory.InventoryService;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.fruit.enums.ErrorCodeConstants.*;

/**
 * 销售退货单 Service 实现类
 *
 * <p>confirm 逐明细调 change(IN 销售退货入库) 库存回流 + 同事务更新应收 adjusted_amount（INV-11，不改原发货单）。
 *
 * @author backend-dev
 */
@Service
@Validated
public class SalesReturnServiceImpl implements SalesReturnService {

    private static final String STATUS_DRAFT = "DRAFT";
    private static final String STATUS_CONFIRMED = "CONFIRMED";
    private static final String STATUS_CANCELLED = "CANCELLED";
    /** 流水类型 */
    private static final String TX_TYPE_IN = "IN";
    private static final String TX_TYPE_ADJUST = "ADJUST";
    /** 业务类型（流水 biz_type） */
    private static final String BIZ_TYPE_SALES_RETURN = "SALES_RETURN_IN";
    private static final String BIZ_TYPE_SALES_RETURN_CANCEL = "SALES_RETURN_IN_CANCEL";
    /** 来源单据类型 */
    private static final String SOURCE_TYPE_RETURN = "SALES_RETURN";

    @Resource
    private SalesReturnMapper returnMapper;
    @Resource
    private SalesReturnItemMapper itemMapper;
    @Resource
    private SalesDeliveryMapper deliveryMapper;
    @Resource
    private SalesDeliveryItemMapper deliveryItemMapper;
    @Resource
    private AccountsReceivableMapper arMapper;
    @Resource
    private CustomerMapper customerMapper;
    @Resource
    private CodeRuleService codeRuleService;
    @Resource
    private WarehouseMapper warehouseMapper;
    @Resource
    private WarehouseLocationMapper warehouseLocationMapper;
    @Resource
    private InventoryService inventoryService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createReturn(SalesReturnSaveReqVO createReqVO) {
        if (StrUtil.isBlank(createReqVO.getReturnNo())) {
            createReqVO.setReturnNo(codeRuleService.createCodeUnique(
                    CodeRuleBizTypeEnum.SALES_RETURN.getBizType(),
                    code -> validateReturnNoUnique(null, code)));
        }
        validateReturnNoUnique(null, createReqVO.getReturnNo());
        SalesDeliveryDO delivery = validateDeliveryConfirmed(createReqVO.getDeliveryId());
        validateCustomerExists(createReqVO.getCustomerId());
        // M-3：退货单客户须与来源发货单客户对齐，防挂错客户
        if (delivery.getCustomerId() == null || !delivery.getCustomerId().equals(createReqVO.getCustomerId())) {
            throw exception(SALES_RETURN_CUSTOMER_MISMATCH);
        }
        validateReturnWarehouseProduct(createReqVO.getWarehouseId());
        validateLocation(createReqVO.getLocationId(), createReqVO.getWarehouseId());
        List<SalesReturnItemDO> items = buildItems(createReqVO.getItems());

        SalesReturnDO returnDO = BeanUtils.toBean(createReqVO, SalesReturnDO.class);
        returnDO.setReturnAmount(calcTotalAmount(items));
        returnDO.setStatus(STATUS_DRAFT);
        try {
            returnMapper.insert(returnDO);
        } catch (DuplicateKeyException e) {
            throw exception(SALES_RETURN_NO_DUPLICATE);
        }
        for (SalesReturnItemDO item : items) {
            item.setReturnId(returnDO.getId());
            itemMapper.insert(item);
        }
        return returnDO.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateReturn(SalesReturnSaveReqVO updateReqVO) {
        SalesReturnDO returnDO = validateReturnExists(updateReqVO.getId());
        if (!STATUS_DRAFT.equals(returnDO.getStatus())) {
            throw exception(SALES_RETURN_STATUS_INVALID); // INV-9：已确认不可直接改
        }
        validateReturnNoUnique(updateReqVO.getId(), updateReqVO.getReturnNo());
        SalesDeliveryDO delivery = validateDeliveryConfirmed(updateReqVO.getDeliveryId());
        validateCustomerExists(updateReqVO.getCustomerId());
        // M-3：退货单客户须与来源发货单客户对齐
        if (delivery.getCustomerId() == null || !delivery.getCustomerId().equals(updateReqVO.getCustomerId())) {
            throw exception(SALES_RETURN_CUSTOMER_MISMATCH);
        }
        validateReturnWarehouseProduct(updateReqVO.getWarehouseId());
        validateLocation(updateReqVO.getLocationId(), updateReqVO.getWarehouseId());
        List<SalesReturnItemDO> items = buildItems(updateReqVO.getItems());

        SalesReturnDO updateObj = BeanUtils.toBean(updateReqVO, SalesReturnDO.class);
        updateObj.setReturnAmount(calcTotalAmount(items));
        try {
            returnMapper.updateById(updateObj);
        } catch (DuplicateKeyException e) {
            throw exception(SALES_RETURN_NO_DUPLICATE);
        }
        itemMapper.physicalDeleteByReturnId(updateReqVO.getId());
        for (SalesReturnItemDO item : items) {
            item.setReturnId(updateReqVO.getId());
            itemMapper.insert(item);
        }
    }

    @Override
    public void deleteReturn(Long id) {
        SalesReturnDO returnDO = validateReturnExists(id);
        if (!STATUS_DRAFT.equals(returnDO.getStatus())) {
            throw exception(SALES_RETURN_STATUS_INVALID); // INV-9：已确认不可直接删
        }
        returnMapper.deleteById(id);
        itemMapper.deleteByReturnId(id);
    }

    @Override
    public void deleteReturnList(List<Long> ids) {
        for (Long id : ids) {
            deleteReturn(id);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void confirmReturn(Long id) {
        SalesReturnDO returnDO = validateReturnExists(id);
        if (!STATUS_DRAFT.equals(returnDO.getStatus())) {
            throw exception(SALES_RETURN_STATUS_INVALID);
        }
        SalesDeliveryDO delivery = deliveryMapper.selectById(returnDO.getDeliveryId());
        if (delivery == null || !STATUS_CONFIRMED.equals(delivery.getStatus())) {
            throw exception(SALES_RETURN_DELIVERY_NOT_CONFIRMED);
        }
        List<SalesReturnItemDO> items = itemMapper.selectListByReturnId(id);
        if (CollUtil.isEmpty(items)) {
            throw exception(SALES_RETURN_ITEM_EMPTY);
        }
        // 服务端重校验：退货数量>0
        for (SalesReturnItemDO item : items) {
            validateItemQuantity(item);
        }
        // 防超退校验：已确认退货累计 + 本次 ≤ 原发货对应产品已发数量（H-3，防多张退货单累计超退）
        List<SalesDeliveryItemDO> deliveryItems = deliveryItemMapper.selectListByDeliveryId(returnDO.getDeliveryId());
        Map<Long, BigDecimal> deliveredMap = new HashMap<>();
        for (SalesDeliveryItemDO di : deliveryItems) {
            deliveredMap.merge(di.getProductId(), di.getQuantity(), BigDecimal::add);
        }
        // 已确认退货累计（同发货单下其他已确认退货单，排除本次）
        Map<Long, BigDecimal> returnedMap = new HashMap<>();
        for (Map<String, Object> row : itemMapper.sumConfirmedReturnedQuantityByDeliveryId(returnDO.getDeliveryId())) {
            Object pid = row.get("productId");
            Object qty = row.get("totalQuantity");
            if (pid != null && qty != null) {
                returnedMap.put(((Number) pid).longValue(), (BigDecimal) qty);
            }
        }
        Map<Long, BigDecimal> returnMap = new HashMap<>();
        for (SalesReturnItemDO item : items) {
            BigDecimal delivered = deliveredMap.get(item.getProductId());
            if (delivered == null) {
                throw exception(SALES_RETURN_OVER_DELIVERED);
            }
            BigDecimal alreadyReturned = nullToZero(returnedMap.get(item.getProductId()));
            if (alreadyReturned.add(item.getQuantity()).compareTo(delivered) > 0) {
                throw exception(SALES_RETURN_OVER_DELIVERED);
            }
            returnMap.merge(item.getProductId(), item.getAmount(), BigDecimal::add);
        }

        // 乐观并发：DRAFT → CONFIRMED
        SalesReturnDO updateObj = new SalesReturnDO();
        updateObj.setStatus(STATUS_CONFIRMED);
        updateObj.setConfirmUser(getCurrentUserName());
        updateObj.setConfirmTime(LocalDateTime.now());
        int affected = returnMapper.updateByIdAndStatus(id, STATUS_DRAFT, updateObj);
        if (affected == 0) {
            throw exception(SALES_RETURN_STATUS_CHANGED);
        }

        // 事务：逐明细调 change(IN 正数) 库存回流（INV-11）
        BigDecimal totalReturnAmount = BigDecimal.ZERO;
        for (SalesReturnItemDO item : items) {
            inventoryService.change(buildChange(item, returnDO, TX_TYPE_IN, BIZ_TYPE_SALES_RETURN));
            totalReturnAmount = totalReturnAmount.add(item.getAmount());
        }
        // 回写退货单金额
        SalesReturnDO amountUpdate = new SalesReturnDO();
        amountUpdate.setId(returnDO.getId());
        amountUpdate.setReturnAmount(totalReturnAmount);
        returnMapper.updateById(amountUpdate);

        // 同事务：更新应收 adjusted_amount + 重算 balance（INV-11，不改原发货金额）
        AccountsReceivableDO ar = arMapper.selectByDeliveryId(returnDO.getDeliveryId());
        if (ar != null) {
            // M-2：累计调整（已退+本次）≤ original，条件 UPDATE 影响行数 0 即超限
            int arAffected = arMapper.increaseAdjustedAmount(ar.getId(), totalReturnAmount);
            if (arAffected == 0) {
                throw exception(SALES_RETURN_OVER_DELIVERED);
            }
            arMapper.recalcBalanceAndStatus(ar.getId());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancelReturn(Long id, String cancelReason) {
        SalesReturnDO returnDO = validateReturnExists(id);
        if (!STATUS_CONFIRMED.equals(returnDO.getStatus())) {
            throw exception(SALES_RETURN_STATUS_INVALID);
        }
        List<SalesReturnItemDO> items = itemMapper.selectListByReturnId(id);
        if (CollUtil.isEmpty(items)) {
            throw exception(SALES_RETURN_ITEM_EMPTY);
        }

        // 乐观并发：CONFIRMED → CANCELLED
        SalesReturnDO updateObj = new SalesReturnDO();
        updateObj.setStatus(STATUS_CANCELLED);
        updateObj.setCancelReason(cancelReason);
        int affected = returnMapper.updateByIdAndStatus(id, STATUS_CONFIRMED, updateObj);
        if (affected == 0) {
            throw exception(SALES_RETURN_STATUS_CHANGED);
        }

        // 事务：逐明细冲回库存（ADJUST 负数扣回，行锁防负库存 INV-6）
        BigDecimal cancelAmount = BigDecimal.ZERO;
        for (SalesReturnItemDO item : items) {
            inventoryService.change(buildChange(item, returnDO, TX_TYPE_ADJUST, BIZ_TYPE_SALES_RETURN_CANCEL));
            cancelAmount = cancelAmount.add(item.getAmount());
        }
        // 应收调整冲回：负数累加 adjusted_amount + 重算
        AccountsReceivableDO ar = arMapper.selectByDeliveryId(returnDO.getDeliveryId());
        if (ar != null) {
            arMapper.increaseAdjustedAmount(ar.getId(), cancelAmount.negate());
            arMapper.recalcBalanceAndStatus(ar.getId());
        }
    }

    @Override
    public SalesReturnDO getReturn(Long id) {
        return returnMapper.selectById(id);
    }

    @Override
    public PageResult<SalesReturnDO> getReturnPage(SalesReturnPageReqVO pageReqVO) {
        return returnMapper.selectPage(pageReqVO);
    }

    // ==================== 校验与构建 ====================

    private List<SalesReturnItemDO> buildItems(List<SalesReturnItemSaveReqVO> itemVOs) {
        if (CollUtil.isEmpty(itemVOs)) {
            throw exception(SALES_RETURN_ITEM_EMPTY);
        }
        List<SalesReturnItemDO> items = new ArrayList<>(itemVOs.size());
        Set<Long> seenProductIds = new HashSet<>();
        for (SalesReturnItemSaveReqVO vo : itemVOs) {
            SalesReturnItemDO item = BeanUtils.toBean(vo, SalesReturnItemDO.class);
            validateItemQuantity(item);
            if (!seenProductIds.add(item.getProductId())) {
                throw exception(SALES_RETURN_PRODUCT_DUPLICATE);
            }
            // 金额 = 数量 × 单价（单价快照取原发货明细单价，前端传入）
            if (item.getQuantity() != null && item.getUnitPrice() != null) {
                item.setAmount(item.getQuantity().multiply(item.getUnitPrice()));
            }
            items.add(item);
        }
        return items;
    }

    private void validateItemQuantity(SalesReturnItemDO item) {
        if (item.getQuantity() == null || item.getQuantity().compareTo(BigDecimal.ZERO) <= 0) {
            throw exception(SALES_RETURN_QUANTITY_INVALID);
        }
    }

    private BigDecimal nullToZero(BigDecimal v) {
        return v == null ? BigDecimal.ZERO : v;
    }

    private BigDecimal calcTotalAmount(List<SalesReturnItemDO> items) {
        BigDecimal total = BigDecimal.ZERO;
        for (SalesReturnItemDO item : items) {
            if (item.getAmount() != null) {
                total = total.add(item.getAmount());
            }
        }
        return total;
    }

    private void validateReturnNoUnique(Long id, String returnNo) {
        SalesReturnDO returnDO = returnMapper.selectByReturnNoIncludeDeleted(returnNo);
        if (returnDO == null) {
            return;
        }
        if (id == null || !id.equals(returnDO.getId())) {
            throw exception(SALES_RETURN_NO_DUPLICATE);
        }
    }

    private SalesReturnDO validateReturnExists(Long id) {
        SalesReturnDO returnDO = returnMapper.selectById(id);
        if (returnDO == null) {
            throw exception(SALES_RETURN_NOT_EXISTS);
        }
        return returnDO;
    }

    /** 关联发货单必须存在且已确认 */
    private SalesDeliveryDO validateDeliveryConfirmed(Long deliveryId) {
        SalesDeliveryDO delivery = deliveryMapper.selectById(deliveryId);
        if (delivery == null || !STATUS_CONFIRMED.equals(delivery.getStatus())) {
            throw exception(SALES_RETURN_DELIVERY_NOT_CONFIRMED);
        }
        return delivery;
    }

    private void validateCustomerExists(Long customerId) {
        if (customerMapper.selectById(customerId) == null) {
            throw exception(CUSTOMER_NOT_EXISTS);
        }
    }

    /** 退货入库仓库必须为产品库（PRODUCT，INV-22） */
    private void validateReturnWarehouseProduct(Long warehouseId) {
        WarehouseDO warehouse = warehouseMapper.selectById(warehouseId);
        if (warehouse == null || !"PRODUCT".equals(warehouse.getType())) {
            throw exception(SALES_RETURN_WAREHOUSE_NOT_PRODUCT);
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

    private InventoryChangeReqVO buildChange(SalesReturnItemDO item, SalesReturnDO returnDO,
            String txType, String bizType) {
        InventoryChangeReqVO req = new InventoryChangeReqVO();
        req.setBizType(bizType);
        req.setTransactionType(txType);
        req.setProductId(item.getProductId());
        req.setBatchId(item.getBatchId());
        req.setWarehouseId(returnDO.getWarehouseId());
        req.setLocationId(returnDO.getLocationId() == null ? 0L : returnDO.getLocationId());
        // IN 正数入库回流，ADJUST 负数冲回
        req.setQuantity(TX_TYPE_IN.equals(txType) ? item.getQuantity() : item.getQuantity().negate());
        req.setSourceType(SOURCE_TYPE_RETURN);
        req.setSourceId(returnDO.getId());
        return req;
    }

    private String getCurrentUserName() {
        String nickname = SecurityFrameworkUtils.getLoginUserNickname();
        return nickname != null ? nickname : "system";
    }

}
