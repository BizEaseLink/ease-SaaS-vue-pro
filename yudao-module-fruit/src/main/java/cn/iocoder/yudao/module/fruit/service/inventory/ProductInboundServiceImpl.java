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
import cn.iocoder.yudao.module.fruit.controller.admin.inventory.vo.inbound.*;
import cn.iocoder.yudao.module.fruit.dal.dataobject.inventory.inbound.ProductInboundDO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.inventory.inbound.ProductInboundItemDO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.warehouse.WarehouseDO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.location.WarehouseLocationDO;
import cn.iocoder.yudao.module.fruit.dal.mysql.inventory.inbound.ProductInboundItemMapper;
import cn.iocoder.yudao.module.fruit.dal.mysql.inventory.inbound.ProductInboundMapper;
import cn.iocoder.yudao.module.fruit.dal.mysql.batch.ProductionBatchMapper;
import cn.iocoder.yudao.module.fruit.dal.mysql.warehouse.WarehouseMapper;
import cn.iocoder.yudao.module.fruit.dal.mysql.location.WarehouseLocationMapper;
import cn.iocoder.yudao.module.fruit.enums.coderule.CodeRuleBizTypeEnum;
import cn.iocoder.yudao.module.fruit.service.coderule.CodeRuleService;
import cn.iocoder.yudao.module.fruit.service.product.ProductService;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.fruit.enums.ErrorCodeConstants.*;

/**
 * 成品入库单 Service 实现类
 *
 * @author backend-dev
 */
@Service
@Validated
public class ProductInboundServiceImpl implements ProductInboundService {

    /** 状态 */
    private static final String STATUS_DRAFT = "DRAFT";
    private static final String STATUS_CONFIRMED = "CONFIRMED";
    private static final String STATUS_CANCELLED = "CANCELLED";
    /** 业务类型（流水 biz_type） */
    private static final String BIZ_TYPE_INBOUND = "PRODUCT_INBOUND";
    private static final String BIZ_TYPE_INBOUND_CANCEL = "PRODUCT_INBOUND_CANCEL";
    /** 来源单据类型 */
    private static final String SOURCE_TYPE_INBOUND = "PRODUCT_INBOUND";
    /** 流水类型 */
    private static final String TX_TYPE_IN = "IN";
    private static final String TX_TYPE_ADJUST = "ADJUST";
    /** 成品入库产品允许分类（INV-24：成品入库产品 category=FINISHED） */
    private static final Set<String> ALLOWED_CATEGORIES_FINISHED =
            new HashSet<>(Collections.singletonList("FINISHED"));

    @Resource
    private ProductInboundMapper inboundMapper;
    @Resource
    private ProductInboundItemMapper itemMapper;
    @Resource
    private CodeRuleService codeRuleService;
    @Resource
    private ProductionBatchMapper batchMapper;
    @Resource
    private WarehouseMapper warehouseMapper;
    @Resource
    private WarehouseLocationMapper warehouseLocationMapper;
    @Resource
    private ProductService productService;
    @Resource
    private InventoryService inventoryService;

    @Override
    public Long createInbound(ProductInboundSaveReqVO createReqVO) {
        // 入库单号为空时按编码规则自动生成（PRODUCT_INBOUND，含占用顺延）
        if (StrUtil.isBlank(createReqVO.getInboundNo())) {
            createReqVO.setInboundNo(codeRuleService.createCodeUnique(
                    CodeRuleBizTypeEnum.PRODUCT_INBOUND.getBizType(),
                    code -> validateInboundNoUnique(null, code)));
        }
        validateInboundNoUnique(null, createReqVO.getInboundNo());
        validateBatchExists(createReqVO.getBatchId());
        validateWarehouseExists(createReqVO.getWarehouseId());
        validateInboundWarehouseProduct(createReqVO.getWarehouseId());
        validateLocation(createReqVO.getLocationId(), createReqVO.getWarehouseId());
        List<ProductInboundItemDO> items = buildItems(createReqVO.getItems());
        validateProductCategories(items);

        ProductInboundDO inbound = BeanUtils.toBean(createReqVO, ProductInboundDO.class);
        inbound.setStatus(STATUS_DRAFT);
        try {
            inboundMapper.insert(inbound);
        } catch (DuplicateKeyException e) { // [D13-C′] 并发兜底
            throw exception(INBOUND_NO_DUPLICATE);
        }
        for (ProductInboundItemDO item : items) {
            item.setInboundId(inbound.getId());
            itemMapper.insert(item);
        }
        return inbound.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateInbound(ProductInboundSaveReqVO updateReqVO) {
        ProductInboundDO inbound = validateInboundExists(updateReqVO.getId());
        if (!STATUS_DRAFT.equals(inbound.getStatus())) {
            throw exception(INBOUND_STATUS_INVALID); // INV-9：已确认不可直接改
        }
        validateInboundNoUnique(updateReqVO.getId(), updateReqVO.getInboundNo());
        validateBatchExists(updateReqVO.getBatchId());
        validateWarehouseExists(updateReqVO.getWarehouseId());
        validateInboundWarehouseProduct(updateReqVO.getWarehouseId());
        validateLocation(updateReqVO.getLocationId(), updateReqVO.getWarehouseId());
        List<ProductInboundItemDO> items = buildItems(updateReqVO.getItems());
        validateProductCategories(items);

        ProductInboundDO updateObj = BeanUtils.toBean(updateReqVO, ProductInboundDO.class);
        try {
            inboundMapper.updateById(updateObj);
        } catch (DuplicateKeyException e) { // [D13-C′] 并发兜底
            throw exception(INBOUND_NO_DUPLICATE);
        }
        // 物理删除明细再插入：软删行仍占用 uk(tenant_id,inbound_id,product_id)（deleted 未纳入 uk），
        // 新明细 insert 会撞键抛 PersistenceException（KP-6）。事务保证主表/明细替换原子性。
        itemMapper.physicalDeleteByInboundId(updateReqVO.getId());
        for (ProductInboundItemDO item : items) {
            item.setInboundId(updateReqVO.getId());
            itemMapper.insert(item);
        }
    }

    @Override
    public void deleteInbound(Long id) {
        ProductInboundDO inbound = validateInboundExists(id);
        if (!STATUS_DRAFT.equals(inbound.getStatus())) {
            throw exception(INBOUND_STATUS_INVALID); // INV-9：已确认不可直接删
        }
        inboundMapper.deleteById(id);
        itemMapper.deleteByInboundId(id);
    }

    @Override
    public void deleteInboundList(List<Long> ids) {
        for (Long id : ids) {
            deleteInbound(id);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void confirmInbound(Long id) {
        ProductInboundDO inbound = validateInboundExists(id);
        if (!STATUS_DRAFT.equals(inbound.getStatus())) {
            throw exception(INBOUND_STATUS_INVALID);
        }
        List<ProductInboundItemDO> items = itemMapper.selectListByInboundId(id);
        if (CollUtil.isEmpty(items)) {
            throw exception(INBOUND_ITEM_EMPTY);
        }
        // 服务端重校验（不信任存量数据）：数量>0、产品分类 FINISHED
        for (ProductInboundItemDO item : items) {
            validateItemQuantity(item);
        }
        validateProductCategories(items);

        // 乐观并发：DRAFT → CONFIRMED（条件 UPDATE，影响行数=0 即状态已变更）
        ProductInboundDO updateObj = new ProductInboundDO();
        updateObj.setStatus(STATUS_CONFIRMED);
        updateObj.setConfirmUser(getCurrentUserName());
        updateObj.setConfirmTime(LocalDateTime.now());
        int affected = inboundMapper.updateByIdAndStatus(id, STATUS_DRAFT, updateObj);
        if (affected == 0) {
            throw exception(INBOUND_STATUS_CHANGED);
        }

        // 事务：逐明细写成品入库流水(IN)+余额（批次累计3 由流水 SUM 自动算出）
        for (ProductInboundItemDO item : items) {
            inventoryService.change(buildChange(item, inbound, TX_TYPE_IN, BIZ_TYPE_INBOUND));
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancelInbound(Long id, String cancelReason) {
        ProductInboundDO inbound = validateInboundExists(id);
        if (!STATUS_CONFIRMED.equals(inbound.getStatus())) {
            throw exception(INBOUND_STATUS_INVALID);
        }
        List<ProductInboundItemDO> items = itemMapper.selectListByInboundId(id);
        if (CollUtil.isEmpty(items)) {
            throw exception(INBOUND_ITEM_EMPTY);
        }

        // 乐观并发：CONFIRMED → CANCELLED（条件 UPDATE）
        ProductInboundDO updateObj = new ProductInboundDO();
        updateObj.setStatus(STATUS_CANCELLED);
        updateObj.setCancelReason(cancelReason);
        int affected = inboundMapper.updateByIdAndStatus(id, STATUS_CONFIRMED, updateObj);
        if (affected == 0) {
            throw exception(INBOUND_STATUS_CHANGED);
        }

        // 事务：逐明细冲回（ADJUST 负数走条件扣减防负库存，余额不足整体回滚）
        for (ProductInboundItemDO item : items) {
            inventoryService.change(buildChange(item, inbound, TX_TYPE_ADJUST, BIZ_TYPE_INBOUND_CANCEL));
        }
    }

    @Override
    public ProductInboundDO getInbound(Long id) {
        return inboundMapper.selectById(id);
    }

    @Override
    public PageResult<ProductInboundDO> getInboundPage(ProductInboundPageReqVO pageReqVO) {
        return inboundMapper.selectPage(pageReqVO);
    }

    // ==================== 校验与构建 ====================

    /** 构建明细并校验：明细非空、数量>0、同单同产品不重复（uk 兜底并发） */
    private List<ProductInboundItemDO> buildItems(List<ProductInboundItemSaveReqVO> itemVOs) {
        if (CollUtil.isEmpty(itemVOs)) {
            throw exception(INBOUND_ITEM_EMPTY);
        }
        List<ProductInboundItemDO> items = new ArrayList<>(itemVOs.size());
        Set<Long> seenProductIds = new HashSet<>();
        for (ProductInboundItemSaveReqVO vo : itemVOs) {
            ProductInboundItemDO item = BeanUtils.toBean(vo, ProductInboundItemDO.class);
            validateItemQuantity(item);
            // 同单同产品不重复（显式校验，DB uk(tenant_id,inbound_id,product_id) 兜底并发）
            if (!seenProductIds.add(item.getProductId())) {
                throw exception(INBOUND_PRODUCT_DUPLICATE);
            }
            items.add(item);
        }
        return items;
    }

    /** 单条明细数量校验（服务端硬约束，前端过滤仅缩小候选） */
    private void validateItemQuantity(ProductInboundItemDO item) {
        if (item.getQuantity() == null || item.getQuantity().compareTo(BigDecimal.ZERO) <= 0) {
            throw exception(INBOUND_QUANTITY_INVALID);
        }
    }

    /** 产品分类校验（INV-24）：成品入库产品 category 必须为 FINISHED */
    private void validateProductCategories(List<ProductInboundItemDO> items) {
        Set<Long> productIds = new HashSet<>();
        for (ProductInboundItemDO item : items) {
            productIds.add(item.getProductId());
        }
        productService.validateProductCategories(productIds, ALLOWED_CATEGORIES_FINISHED);
    }

    private void validateInboundNoUnique(Long id, String inboundNo) {
        ProductInboundDO inbound = inboundMapper.selectByInboundNoIncludeDeleted(inboundNo);
        if (inbound == null) {
            return;
        }
        if (id == null || !id.equals(inbound.getId())) {
            throw exception(INBOUND_NO_DUPLICATE);
        }
    }

    private ProductInboundDO validateInboundExists(Long id) {
        ProductInboundDO inbound = inboundMapper.selectById(id);
        if (inbound == null) {
            throw exception(INBOUND_NOT_EXISTS);
        }
        return inbound;
    }

    private void validateBatchExists(Long batchId) {
        if (batchMapper.selectById(batchId) == null) {
            throw exception(BATCH_NOT_EXISTS);
        }
    }

    private void validateWarehouseExists(Long warehouseId) {
        if (warehouseMapper.selectById(warehouseId) == null) {
            throw exception(WAREHOUSE_NOT_EXISTS);
        }
    }

    /** 成品入库的仓库必须为产品库（PRODUCT，INV-22） */
    private void validateInboundWarehouseProduct(Long warehouseId) {
        WarehouseDO warehouse = warehouseMapper.selectById(warehouseId);
        if (warehouse == null || !"PRODUCT".equals(warehouse.getType())) {
            throw exception(INBOUND_WAREHOUSE_NOT_PRODUCT);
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

    /** 构建库存变动请求（IN 正数入库 / ADJUST 负数冲回，统一口径） */
    private InventoryChangeReqVO buildChange(ProductInboundItemDO item, ProductInboundDO inbound,
            String txType, String bizType) {
        InventoryChangeReqVO req = new InventoryChangeReqVO();
        req.setBizType(bizType);
        req.setTransactionType(txType);
        req.setProductId(item.getProductId());
        req.setBatchId(inbound.getBatchId());
        req.setWarehouseId(inbound.getWarehouseId());
        req.setLocationId(inbound.getLocationId() == null ? 0L : inbound.getLocationId());
        req.setQuantity(TX_TYPE_IN.equals(txType) ? item.getQuantity() : item.getQuantity().negate());
        req.setSourceType(SOURCE_TYPE_INBOUND);
        req.setSourceId(inbound.getId());
        return req;
    }

    private String getCurrentUserName() {
        String nickname = SecurityFrameworkUtils.getLoginUserNickname();
        return nickname != null ? nickname : "system";
    }

}
