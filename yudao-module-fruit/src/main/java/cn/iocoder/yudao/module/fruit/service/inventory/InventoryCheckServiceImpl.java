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
import cn.iocoder.yudao.framework.tenant.core.context.TenantContextHolder;
import cn.iocoder.yudao.module.fruit.controller.admin.inventory.vo.InventoryChangeReqVO;
import cn.iocoder.yudao.module.fruit.controller.admin.inventory.vo.check.*;
import cn.iocoder.yudao.module.fruit.dal.dataobject.inventory.InventoryBalanceDO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.inventory.check.InventoryCheckDO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.inventory.check.InventoryCheckItemDO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.location.WarehouseLocationDO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.warehouse.WarehouseDO;
import cn.iocoder.yudao.module.fruit.dal.mysql.inventory.InventoryBalanceMapper;
import cn.iocoder.yudao.module.fruit.dal.mysql.inventory.check.InventoryCheckItemMapper;
import cn.iocoder.yudao.module.fruit.dal.mysql.inventory.check.InventoryCheckMapper;
import cn.iocoder.yudao.module.fruit.dal.mysql.location.WarehouseLocationMapper;
import cn.iocoder.yudao.module.fruit.dal.mysql.warehouse.WarehouseMapper;
import cn.iocoder.yudao.module.fruit.enums.coderule.CodeRuleBizTypeEnum;
import cn.iocoder.yudao.module.fruit.service.coderule.CodeRuleService;
import cn.iocoder.yudao.module.fruit.service.product.ProductService;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.fruit.enums.ErrorCodeConstants.*;

/**
 * 库存盘点单 Service 实现类
 *
 * @author backend-dev
 */
@Service
@Validated
public class InventoryCheckServiceImpl implements InventoryCheckService {

    /** 状态 */
    private static final String STATUS_DRAFT = "DRAFT";
    private static final String STATUS_CONFIRMED = "CONFIRMED";
    private static final String STATUS_CANCELLED = "CANCELLED";
    /** 业务类型（流水 biz_type） */
    private static final String BIZ_TYPE_CHECK = "INVENTORY_CHECK";
    private static final String BIZ_TYPE_CHECK_CANCEL = "INVENTORY_CHECK_CANCEL";
    /** 来源单据类型 */
    private static final String SOURCE_TYPE_CHECK = "INVENTORY_CHECK";
    /** 流水类型 */
    private static final String TX_TYPE_ADJUST = "ADJUST";
    /** 成品盘点产品允许分类（INV-24：盘点产品 category=FINISHED） */
    private static final Set<String> ALLOWED_CATEGORIES_FINISHED =
            new HashSet<>(Collections.singletonList("FINISHED"));

    @Resource
    private InventoryCheckMapper checkMapper;
    @Resource
    private InventoryCheckItemMapper itemMapper;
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

    @Override
    public Long createCheck(InventoryCheckSaveReqVO createReqVO) {
        // 盘点单号为空时按编码规则自动生成（INVENTORY_CHECK，含占用顺延）
        if (StrUtil.isBlank(createReqVO.getCheckNo())) {
            createReqVO.setCheckNo(codeRuleService.createCodeUnique(
                    CodeRuleBizTypeEnum.INVENTORY_CHECK.getBizType(),
                    code -> validateCheckNoUnique(null, code)));
        }
        validateCheckNoUnique(null, createReqVO.getCheckNo());
        validateWarehouseProduct(createReqVO.getWarehouseId());
        List<InventoryCheckItemDO> items = buildItems(createReqVO.getItems(), createReqVO.getWarehouseId());
        validateProductCategories(items);

        InventoryCheckDO check = BeanUtils.toBean(createReqVO, InventoryCheckDO.class);
        check.setStatus(STATUS_DRAFT);
        try {
            checkMapper.insert(check);
        } catch (DuplicateKeyException e) { // [D13-C′] 并发兜底
            throw exception(CHECK_NO_DUPLICATE);
        }
        for (InventoryCheckItemDO item : items) {
            item.setCheckId(check.getId());
            itemMapper.insert(item);
        }
        return check.getId();
    }

    @Override
    public void updateCheck(InventoryCheckSaveReqVO updateReqVO) {
        InventoryCheckDO check = validateCheckExists(updateReqVO.getId());
        if (!STATUS_DRAFT.equals(check.getStatus())) {
            throw exception(CHECK_STATUS_INVALID); // INV-9：已确认不可直接改
        }
        validateCheckNoUnique(updateReqVO.getId(), updateReqVO.getCheckNo());
        validateWarehouseProduct(updateReqVO.getWarehouseId());
        List<InventoryCheckItemDO> items = buildItems(updateReqVO.getItems(), updateReqVO.getWarehouseId());
        validateProductCategories(items);

        InventoryCheckDO updateObj = BeanUtils.toBean(updateReqVO, InventoryCheckDO.class);
        try {
            checkMapper.updateById(updateObj);
        } catch (DuplicateKeyException e) { // [D13-C′] 并发兜底
            throw exception(CHECK_NO_DUPLICATE);
        }
        // 明细软删后重新插入：盘点明细表无 uk（仅普通索引），软删行不占唯一键，不会撞键（KP-6 不适用）
        itemMapper.deleteByCheckId(updateReqVO.getId());
        for (InventoryCheckItemDO item : items) {
            item.setCheckId(updateReqVO.getId());
            itemMapper.insert(item);
        }
    }

    @Override
    public void deleteCheck(Long id) {
        InventoryCheckDO check = validateCheckExists(id);
        if (!STATUS_DRAFT.equals(check.getStatus())) {
            throw exception(CHECK_STATUS_INVALID); // INV-9：已确认不可直接删
        }
        checkMapper.deleteById(id);
        itemMapper.deleteByCheckId(id);
    }

    @Override
    public void deleteCheckList(List<Long> ids) {
        for (Long id : ids) {
            deleteCheck(id);
        }
    }

    @Override
    public InventoryCheckDO getCheck(Long id) {
        return checkMapper.selectById(id);
    }

    @Override
    public PageResult<InventoryCheckDO> getCheckPage(InventoryCheckPageReqVO pageReqVO) {
        return checkMapper.selectPage(pageReqVO);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void confirmCheck(Long id) {
        InventoryCheckDO check = validateCheckExists(id);
        if (!STATUS_DRAFT.equals(check.getStatus())) {
            throw exception(CHECK_STATUS_INVALID);
        }
        List<InventoryCheckItemDO> items = itemMapper.selectListByCheckId(id);
        if (CollUtil.isEmpty(items)) {
            throw exception(CHECK_ITEM_EMPTY);
        }
        // 服务端重校验（不信任存量数据）：实盘数量 >= 0、产品分类 FINISHED
        for (InventoryCheckItemDO item : items) {
            validateItemQuantity(item);
        }
        validateProductCategories(items);

        // 乐观并发：DRAFT → CONFIRMED（条件 UPDATE，影响行数=0 即状态已变更）
        InventoryCheckDO updateObj = new InventoryCheckDO();
        updateObj.setStatus(STATUS_CONFIRMED);
        updateObj.setConfirmUser(getCurrentUserName());
        updateObj.setConfirmTime(LocalDateTime.now());
        int affected = checkMapper.updateByIdAndStatus(id, STATUS_DRAFT, updateObj);
        if (affected == 0) {
            throw exception(CHECK_STATUS_CHANGED);
        }

        // 事务（INV-9）：逐明细快照系统账面数量，计算差异 diff = 实盘 − 账面，
        // 差异≠0 时同事务调 change(ADJUST, diff) 调整库存（正数增加、负数行锁扣减防负库存 INV-6）
        // 任一明细 change 失败（如负差异余额不足抛 INVENTORY_INSUFFICIENT_STOCK），
        // 整体事务回滚，已调整的明细不留流水、余额复原，杜绝部分生效
        Long tenantId = TenantContextHolder.getRequiredTenantId();
        for (InventoryCheckItemDO item : items) {
            // 快照系统账面数量（盘点时点，不加锁读最新值）
            InventoryBalanceDO balance = inventoryBalanceMapper.selectByDims(tenantId,
                    item.getProductId(), item.getBatchId(), check.getWarehouseId(), item.getLocationId());
            BigDecimal systemQuantity = balance != null && balance.getQuantity() != null
                    ? balance.getQuantity() : BigDecimal.ZERO;
            // 计算差异 = 实盘 − 账面
            BigDecimal diff = item.getActualQuantity().subtract(systemQuantity);
            // 回写快照与差异（before=systemQuantity, after=actualQuantity，记录于明细，流水记录 balanceAfter）
            item.setSystemQuantity(systemQuantity);
            item.setDiffQuantity(diff);
            itemMapper.updateById(item);
            // 差异≠0 才调库存变动（diff=0 不产生 ADJUST 流水）
            if (diff.compareTo(BigDecimal.ZERO) != 0) {
                inventoryService.change(buildAdjustChange(item, check, diff, BIZ_TYPE_CHECK));
            }
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancelCheck(Long id, String cancelReason) {
        InventoryCheckDO check = validateCheckExists(id);
        if (!STATUS_CONFIRMED.equals(check.getStatus())) {
            throw exception(CHECK_STATUS_INVALID);
        }
        List<InventoryCheckItemDO> items = itemMapper.selectListByCheckId(id);
        if (CollUtil.isEmpty(items)) {
            throw exception(CHECK_ITEM_EMPTY);
        }

        // 乐观并发：CONFIRMED → CANCELLED（条件 UPDATE）
        InventoryCheckDO updateObj = new InventoryCheckDO();
        updateObj.setStatus(STATUS_CANCELLED);
        updateObj.setCancelReason(cancelReason);
        int affected = checkMapper.updateByIdAndStatus(id, STATUS_CONFIRMED, updateObj);
        if (affected == 0) {
            throw exception(CHECK_STATUS_CHANGED);
        }

        // 事务：逐明细按差异反向冲回（ADJUST -diff，与 BE-5.2/5.3/5.4 cancel 统一 ADJUST 口径）
        // confirm 时 diff>0 增加的冲回为负数（条件扣减防负库存），diff<0 扣减的回补为正数（upsert 增量）
        for (InventoryCheckItemDO item : items) {
            BigDecimal diff = item.getDiffQuantity();
            if (diff == null || diff.compareTo(BigDecimal.ZERO) == 0) {
                continue;
            }
            // 反向 ADJUST：-diff（正差异冲回为负、负差异冲回为正）
            inventoryService.change(buildAdjustChange(item, check, diff.negate(), BIZ_TYPE_CHECK_CANCEL));
        }
    }

    // ==================== 校验与构建 ====================

    /** 构建明细并校验：明细非空、实盘数量>=0、同单同产品+批次+库位不重复（locationId 参与去重）、库位归属仓库 */
    private List<InventoryCheckItemDO> buildItems(List<InventoryCheckItemSaveReqVO> itemVOs, Long warehouseId) {
        if (CollUtil.isEmpty(itemVOs)) {
            throw exception(CHECK_ITEM_EMPTY);
        }
        List<InventoryCheckItemDO> items = new ArrayList<>(itemVOs.size());
        Set<String> seen = new HashSet<>();
        for (InventoryCheckItemSaveReqVO vo : itemVOs) {
            InventoryCheckItemDO item = BeanUtils.toBean(vo, InventoryCheckItemDO.class);
            validateItemQuantity(item);
            // 同单同产品+批次+库位不重复（locationId 必填，显式校验；DB 无 uk，并发由行锁+乐观并发兜底）
            if (!seen.add(item.getProductId() + "#" + item.getBatchId() + "#" + item.getLocationId())) {
                throw exception(CHECK_ITEM_DUPLICATE);
            }
            // 库位校验：0 哨兵放行（无库位），非 0 须存在且属于盘点仓库
            validateLocation(item.getLocationId(), warehouseId);
            // system_quantity / diff_quantity 为 NOT NULL 无默认值，create 时初始化为 0（draft 暂存，confirm 时快照真实值）
            item.setSystemQuantity(BigDecimal.ZERO);
            item.setDiffQuantity(BigDecimal.ZERO);
            items.add(item);
        }
        return items;
    }

    /** 单条明细数量校验（服务端硬约束：实盘数量 >= 0） */
    private void validateItemQuantity(InventoryCheckItemDO item) {
        if (item.getActualQuantity() == null || item.getActualQuantity().compareTo(BigDecimal.ZERO) < 0) {
            throw exception(CHECK_ACTUAL_QUANTITY_INVALID);
        }
    }

    /** 产品分类校验（INV-24）：盘点产品 category 必须为 FINISHED */
    private void validateProductCategories(List<InventoryCheckItemDO> items) {
        Set<Long> productIds = new HashSet<>();
        for (InventoryCheckItemDO item : items) {
            productIds.add(item.getProductId());
        }
        productService.validateProductCategories(productIds, ALLOWED_CATEGORIES_FINISHED);
    }

    /** 盘点仓库校验：仓库存在且类型为 PRODUCT 产品库（INV-22） */
    private void validateWarehouseProduct(Long warehouseId) {
        WarehouseDO warehouse = warehouseMapper.selectById(warehouseId);
        if (warehouse == null) {
            throw exception(WAREHOUSE_NOT_EXISTS);
        }
        if (!"PRODUCT".equals(warehouse.getType())) {
            throw exception(CHECK_WAREHOUSE_NOT_PRODUCT);
        }
    }

    /** 库位校验：0 哨兵放行（无库位），非 0 须存在且属于盘点仓库 */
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

    private void validateCheckNoUnique(Long id, String checkNo) {
        InventoryCheckDO check = checkMapper.selectByCheckNoIncludeDeleted(checkNo);
        if (check == null) {
            return;
        }
        if (id == null || !id.equals(check.getId())) {
            throw exception(CHECK_NO_DUPLICATE);
        }
    }

    private InventoryCheckDO validateCheckExists(Long id) {
        InventoryCheckDO check = checkMapper.selectById(id);
        if (check == null) {
            throw exception(CHECK_NOT_EXISTS);
        }
        return check;
    }

    /**
     * 构建盘点差异调整的库存变动请求
     *
     * @param item    盘点明细（含 productId/batchId/locationId/actualQuantity）
     * @param check   盘点单头（含 warehouseId）
     * @param diff    差异量（confirm 时为 diff，cancel 时为 -diff）
     * @param bizType 业务类型
     * @return 变动请求（ADJUST 流水，quantity=diff，正=增加、负=扣减）
     */
    private InventoryChangeReqVO buildAdjustChange(InventoryCheckItemDO item, InventoryCheckDO check,
            BigDecimal diff, String bizType) {
        InventoryChangeReqVO req = new InventoryChangeReqVO();
        req.setBizType(bizType);
        req.setTransactionType(TX_TYPE_ADJUST);
        req.setProductId(item.getProductId());
        req.setBatchId(item.getBatchId());
        req.setWarehouseId(check.getWarehouseId());
        req.setLocationId(item.getLocationId() == null ? 0L : item.getLocationId());
        req.setQuantity(diff);
        req.setSourceType(SOURCE_TYPE_CHECK);
        req.setSourceId(check.getId());
        return req;
    }

    private String getCurrentUserName() {
        String nickname = SecurityFrameworkUtils.getLoginUserNickname();
        return nickname != null ? nickname : "system";
    }

}
