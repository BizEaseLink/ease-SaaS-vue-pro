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
import cn.iocoder.yudao.module.fruit.controller.admin.inventory.vo.transfer.*;
import cn.iocoder.yudao.module.fruit.dal.dataobject.inventory.transfer.InventoryTransferDO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.inventory.transfer.InventoryTransferItemDO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.location.WarehouseLocationDO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.warehouse.WarehouseDO;
import cn.iocoder.yudao.module.fruit.dal.mysql.inventory.transfer.InventoryTransferItemMapper;
import cn.iocoder.yudao.module.fruit.dal.mysql.inventory.transfer.InventoryTransferMapper;
import cn.iocoder.yudao.module.fruit.dal.mysql.location.WarehouseLocationMapper;
import cn.iocoder.yudao.module.fruit.dal.mysql.warehouse.WarehouseMapper;
import cn.iocoder.yudao.module.fruit.enums.coderule.CodeRuleBizTypeEnum;
import cn.iocoder.yudao.module.fruit.service.coderule.CodeRuleService;
import cn.iocoder.yudao.module.fruit.service.product.ProductService;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.fruit.enums.ErrorCodeConstants.*;

/**
 * 库存调拨单 Service 实现类
 *
 * @author backend-dev
 */
@Service
@Validated
public class InventoryTransferServiceImpl implements InventoryTransferService {

    /** 状态 */
    private static final String STATUS_DRAFT = "DRAFT";
    private static final String STATUS_CONFIRMED = "CONFIRMED";
    private static final String STATUS_CANCELLED = "CANCELLED";
    /** 业务类型（流水 biz_type） */
    private static final String BIZ_TYPE_TRANSFER = "INVENTORY_TRANSFER";
    private static final String BIZ_TYPE_TRANSFER_CANCEL = "INVENTORY_TRANSFER_CANCEL";
    /** 来源单据类型 */
    private static final String SOURCE_TYPE_TRANSFER = "INVENTORY_TRANSFER";
    /** 流水类型 */
    private static final String TX_TYPE_TRANSFER_OUT = "TRANSFER_OUT";
    private static final String TX_TYPE_TRANSFER_IN = "TRANSFER_IN";
    private static final String TX_TYPE_ADJUST = "ADJUST";
    /** 成品调拨产品允许分类（INV-24：调拨产品 category=FINISHED） */
    private static final Set<String> ALLOWED_CATEGORIES_FINISHED =
            new HashSet<>(Collections.singletonList("FINISHED"));

    @Resource
    private InventoryTransferMapper transferMapper;
    @Resource
    private InventoryTransferItemMapper itemMapper;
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

    @Override
    public Long createTransfer(InventoryTransferSaveReqVO createReqVO) {
        // 调拨单号为空时按编码规则自动生成（INVENTORY_TRANSFER，含占用顺延）
        if (StrUtil.isBlank(createReqVO.getTransferNo())) {
            createReqVO.setTransferNo(codeRuleService.createCodeUnique(
                    CodeRuleBizTypeEnum.INVENTORY_TRANSFER.getBizType(),
                    code -> validateTransferNoUnique(null, code)));
        }
        validateTransferNoUnique(null, createReqVO.getTransferNo());
        validateWarehousePair(createReqVO);
        List<InventoryTransferItemDO> items = buildItems(createReqVO.getItems());
        validateProductCategories(items);

        InventoryTransferDO transfer = BeanUtils.toBean(createReqVO, InventoryTransferDO.class);
        transfer.setStatus(STATUS_DRAFT);
        try {
            transferMapper.insert(transfer);
        } catch (DuplicateKeyException e) { // [D13-C′] 并发兜底
            throw exception(TRANSFER_NO_DUPLICATE);
        }
        for (InventoryTransferItemDO item : items) {
            item.setTransferId(transfer.getId());
            itemMapper.insert(item);
        }
        return transfer.getId();
    }

    @Override
    public void updateTransfer(InventoryTransferSaveReqVO updateReqVO) {
        InventoryTransferDO transfer = validateTransferExists(updateReqVO.getId());
        if (!STATUS_DRAFT.equals(transfer.getStatus())) {
            throw exception(TRANSFER_STATUS_INVALID); // INV-9：已确认不可直接改
        }
        validateTransferNoUnique(updateReqVO.getId(), updateReqVO.getTransferNo());
        validateWarehousePair(updateReqVO);
        List<InventoryTransferItemDO> items = buildItems(updateReqVO.getItems());
        validateProductCategories(items);

        InventoryTransferDO updateObj = BeanUtils.toBean(updateReqVO, InventoryTransferDO.class);
        try {
            transferMapper.updateById(updateObj);
        } catch (DuplicateKeyException e) { // [D13-C′] 并发兜底
            throw exception(TRANSFER_NO_DUPLICATE);
        }
        // 明细软删后重新插入：调拨明细表无 uk（仅普通索引），软删行不占唯一键，不会撞键（KP-6 不适用）
        itemMapper.deleteByTransferId(updateReqVO.getId());
        for (InventoryTransferItemDO item : items) {
            item.setTransferId(updateReqVO.getId());
            itemMapper.insert(item);
        }
    }

    @Override
    public void deleteTransfer(Long id) {
        InventoryTransferDO transfer = validateTransferExists(id);
        if (!STATUS_DRAFT.equals(transfer.getStatus())) {
            throw exception(TRANSFER_STATUS_INVALID); // INV-9：已确认不可直接删
        }
        transferMapper.deleteById(id);
        itemMapper.deleteByTransferId(id);
    }

    @Override
    public void deleteTransferList(List<Long> ids) {
        for (Long id : ids) {
            deleteTransfer(id);
        }
    }

    @Override
    public InventoryTransferDO getTransfer(Long id) {
        return transferMapper.selectById(id);
    }

    @Override
    public PageResult<InventoryTransferDO> getTransferPage(InventoryTransferPageReqVO pageReqVO) {
        return transferMapper.selectPage(pageReqVO);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void confirmTransfer(Long id) {
        InventoryTransferDO transfer = validateTransferExists(id);
        if (!STATUS_DRAFT.equals(transfer.getStatus())) {
            throw exception(TRANSFER_STATUS_INVALID);
        }
        List<InventoryTransferItemDO> items = itemMapper.selectListByTransferId(id);
        if (CollUtil.isEmpty(items)) {
            throw exception(TRANSFER_ITEM_EMPTY);
        }
        // 服务端重校验（不信任存量数据）：数量>0、产品分类 FINISHED
        for (InventoryTransferItemDO item : items) {
            validateItemQuantity(item);
        }
        validateProductCategories(items);

        // 乐观并发：DRAFT → CONFIRMED（条件 UPDATE，影响行数=0 即状态已变更）
        InventoryTransferDO updateObj = new InventoryTransferDO();
        updateObj.setStatus(STATUS_CONFIRMED);
        updateObj.setConfirmUser(getCurrentUserName());
        updateObj.setConfirmTime(LocalDateTime.now());
        int affected = transferMapper.updateByIdAndStatus(id, STATUS_DRAFT, updateObj);
        if (affected == 0) {
            throw exception(TRANSFER_STATUS_CHANGED);
        }

        // 事务（INV-7）：逐明细同事务调出 change(TRANSFER_OUT 负数) + 调入 change(TRANSFER_IN 正数)
        // 任一明细调出/调入 change 失败（如调出余额不足抛 INVENTORY_INSUFFICIENT_STOCK），
        // 整体事务回滚，调出不留流水、余额不扣，杜绝单边成功
        for (InventoryTransferItemDO item : items) {
            // 调出：行锁条件扣减防负库存（INV-6）
            inventoryService.change(buildChange(item, transfer, true, TX_TYPE_TRANSFER_OUT, BIZ_TYPE_TRANSFER));
            // 调入：upsert 增量增加
            inventoryService.change(buildChange(item, transfer, false, TX_TYPE_TRANSFER_IN, BIZ_TYPE_TRANSFER));
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancelTransfer(Long id, String cancelReason) {
        InventoryTransferDO transfer = validateTransferExists(id);
        if (!STATUS_CONFIRMED.equals(transfer.getStatus())) {
            throw exception(TRANSFER_STATUS_INVALID);
        }
        List<InventoryTransferItemDO> items = itemMapper.selectListByTransferId(id);
        if (CollUtil.isEmpty(items)) {
            throw exception(TRANSFER_ITEM_EMPTY);
        }

        // 乐观并发：CONFIRMED → CANCELLED（条件 UPDATE）
        InventoryTransferDO updateObj = new InventoryTransferDO();
        updateObj.setStatus(STATUS_CANCELLED);
        updateObj.setCancelReason(cancelReason);
        int affected = transferMapper.updateByIdAndStatus(id, STATUS_CONFIRMED, updateObj);
        if (affected == 0) {
            throw exception(TRANSFER_STATUS_CHANGED);
        }

        // 事务：逐明细冲回（调出 ADJUST 正数回补、调入 ADJUST 负数条件扣减，与 BE-5.2/5.3 cancel 统一口径）
        for (InventoryTransferItemDO item : items) {
            // 调入侧先冲回（负数条件扣减防负库存，余额不足整体回滚）
            inventoryService.change(buildChange(item, transfer, false, TX_TYPE_ADJUST, BIZ_TYPE_TRANSFER_CANCEL));
            // 调出侧回补（正数 upsert 增量）
            inventoryService.change(buildChange(item, transfer, true, TX_TYPE_ADJUST, BIZ_TYPE_TRANSFER_CANCEL));
        }
    }

    // ==================== 校验与构建 ====================

    /** 构建明细并校验：明细非空、数量>0、同单同产品+批次不重复（batchId 必填，参与去重） */
    private List<InventoryTransferItemDO> buildItems(List<InventoryTransferItemSaveReqVO> itemVOs) {
        if (CollUtil.isEmpty(itemVOs)) {
            throw exception(TRANSFER_ITEM_EMPTY);
        }
        List<InventoryTransferItemDO> items = new ArrayList<>(itemVOs.size());
        Set<String> seen = new HashSet<>();
        for (InventoryTransferItemSaveReqVO vo : itemVOs) {
            InventoryTransferItemDO item = BeanUtils.toBean(vo, InventoryTransferItemDO.class);
            validateItemQuantity(item);
            // 同单同产品+批次不重复（batchId 必填，显式校验；DB 无 uk，并发由行锁+乐观并发兜底）
            if (!seen.add(item.getProductId() + "#" + item.getBatchId())) {
                throw exception(TRANSFER_ITEM_DUPLICATE);
            }
            items.add(item);
        }
        return items;
    }

    /** 单条明细数量校验（服务端硬约束） */
    private void validateItemQuantity(InventoryTransferItemDO item) {
        if (item.getQuantity() == null || item.getQuantity().compareTo(BigDecimal.ZERO) <= 0) {
            throw exception(TRANSFER_QUANTITY_INVALID);
        }
    }

    /** 产品分类校验（INV-24）：调拨产品 category 必须为 FINISHED */
    private void validateProductCategories(List<InventoryTransferItemDO> items) {
        Set<Long> productIds = new HashSet<>();
        for (InventoryTransferItemDO item : items) {
            productIds.add(item.getProductId());
        }
        productService.validateProductCategories(productIds, ALLOWED_CATEGORIES_FINISHED);
    }

    /** 调出/调入仓库对校验：仓库存在、类型 PRODUCT、调出≠调入、调出/调入库位归属对应仓库 */
    private void validateWarehousePair(InventoryTransferSaveReqVO reqVO) {
        Long fromWarehouseId = reqVO.getFromWarehouseId();
        Long toWarehouseId = reqVO.getToWarehouseId();
        WarehouseDO fromWarehouse = warehouseMapper.selectById(fromWarehouseId);
        if (fromWarehouse == null) {
            throw exception(WAREHOUSE_NOT_EXISTS);
        }
        WarehouseDO toWarehouse = warehouseMapper.selectById(toWarehouseId);
        if (toWarehouse == null) {
            throw exception(WAREHOUSE_NOT_EXISTS);
        }
        // INV-22：调出/调入仓库均须为产品库 PRODUCT（与入库/出库/盘点口径拉齐）
        if (!"PRODUCT".equals(fromWarehouse.getType()) || !"PRODUCT".equals(toWarehouse.getType())) {
            throw exception(TRANSFER_WAREHOUSE_NOT_PRODUCT);
        }
        // 调出仓库 ≠ 调入仓库
        if (fromWarehouseId.equals(toWarehouseId)) {
            throw exception(TRANSFER_WAREHOUSE_SAME);
        }
        // 调出库位属于调出仓库
        validateLocation(reqVO.getFromLocationId(), fromWarehouseId);
        // 调入库位属于调入仓库
        validateLocation(reqVO.getToLocationId(), toWarehouseId);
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
            throw exception(TRANSFER_LOCATION_WAREHOUSE_MISMATCH);
        }
    }

    private void validateTransferNoUnique(Long id, String transferNo) {
        InventoryTransferDO transfer = transferMapper.selectByTransferNoIncludeDeleted(transferNo);
        if (transfer == null) {
            return;
        }
        if (id == null || !id.equals(transfer.getId())) {
            throw exception(TRANSFER_NO_DUPLICATE);
        }
    }

    private InventoryTransferDO validateTransferExists(Long id) {
        InventoryTransferDO transfer = transferMapper.selectById(id);
        if (transfer == null) {
            throw exception(TRANSFER_NOT_EXISTS);
        }
        return transfer;
    }

    /**
     * 构建库存变动请求
     *
     * @param item     调拨明细
     * @param transfer 调拨单头
     * @param isOut    是否调出侧（true=调出仓库/库位，false=调入仓库/库位）
     * @param txType   流水类型（TRANSFER_OUT/TRANSFER_IN/ADJUST）
     * @param bizType  业务类型
     * @return 变动请求
     * <p>
     * 调出侧：TRANSFER_OUT 负数扣减 / ADJUST 正数回补（cancel）；
     * 调入侧：TRANSFER_IN 正数增加 / ADJUST 负数冲回（cancel）
     */
    private InventoryChangeReqVO buildChange(InventoryTransferItemDO item, InventoryTransferDO transfer,
            boolean isOut, String txType, String bizType) {
        InventoryChangeReqVO req = new InventoryChangeReqVO();
        req.setBizType(bizType);
        req.setTransactionType(txType);
        req.setProductId(item.getProductId());
        req.setBatchId(item.getBatchId());
        if (isOut) {
            req.setWarehouseId(transfer.getFromWarehouseId());
            req.setLocationId(transfer.getFromLocationId() == null ? 0L : transfer.getFromLocationId());
            req.setQuantity(TX_TYPE_TRANSFER_OUT.equals(txType) ? item.getQuantity().negate() : item.getQuantity());
        } else {
            req.setWarehouseId(transfer.getToWarehouseId());
            req.setLocationId(transfer.getToLocationId() == null ? 0L : transfer.getToLocationId());
            req.setQuantity(TX_TYPE_TRANSFER_IN.equals(txType) ? item.getQuantity() : item.getQuantity().negate());
        }
        req.setSourceType(SOURCE_TYPE_TRANSFER);
        req.setSourceId(transfer.getId());
        return req;
    }

    private String getCurrentUserName() {
        String nickname = SecurityFrameworkUtils.getLoginUserNickname();
        return nickname != null ? nickname : "system";
    }

}
