package cn.iocoder.yudao.module.fruit.service.receipt;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.tenant.core.context.TenantContextHolder;
import cn.iocoder.yudao.module.fruit.controller.admin.receipt.vo.*;
import cn.iocoder.yudao.module.fruit.controller.admin.inventory.vo.InventoryChangeReqVO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.inventory.InventoryBalanceDO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.receipt.RawMaterialReceiptDO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.receipt.RawMaterialReceiptItemDO;
import cn.iocoder.yudao.module.fruit.dal.mysql.inventory.InventoryTransactionMapper;
import cn.iocoder.yudao.module.fruit.dal.mysql.receipt.RawMaterialReceiptMapper;
import cn.iocoder.yudao.module.fruit.dal.mysql.receipt.RawMaterialReceiptItemMapper;
import cn.iocoder.yudao.module.fruit.dal.mysql.batch.ProductionBatchMapper;
import cn.iocoder.yudao.module.fruit.dal.mysql.supplier.SupplierMapper;
import cn.iocoder.yudao.module.fruit.dal.mysql.product.ProductMapper;
import cn.iocoder.yudao.module.fruit.dal.dataobject.product.ProductDO;
import cn.iocoder.yudao.module.fruit.dal.mysql.warehouse.WarehouseMapper;
import cn.iocoder.yudao.module.fruit.dal.mysql.type.FruitTypeMapper;
import cn.iocoder.yudao.module.fruit.enums.coderule.CodeRuleBizTypeEnum;
import cn.iocoder.yudao.module.fruit.service.coderule.CodeRuleService;
import cn.iocoder.yudao.module.fruit.service.inventory.InventoryService;
import cn.iocoder.yudao.module.fruit.util.UnitConvertUtil;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.framework.common.util.collection.CollectionUtils.convertList;
import static cn.iocoder.yudao.module.fruit.enums.ErrorCodeConstants.*;

/**
 * 原料验收单 Service 实现类
 *
 * @author backend-dev
 */
@Service
@Validated
public class RawMaterialReceiptServiceImpl implements RawMaterialReceiptService {

    /** 状态 */
    private static final String STATUS_DRAFT = "DRAFT";
    private static final String STATUS_CONFIRMED = "CONFIRMED";
    private static final String STATUS_CANCELLED = "CANCELLED";
    /** 业务类型 */
    private static final String BIZ_TYPE_RECEIPT = "RECEIPT";
    private static final String BIZ_TYPE_RECEIPT_CANCEL = "RECEIPT_CANCEL";
    private static final String BIZ_TYPE_PRODUCTION_INPUT = "PRODUCTION_INPUT";
    /** 流水类型 */
    private static final String TX_TYPE_IN = "IN";
    private static final String TX_TYPE_OUT = "OUT";
    private static final String TX_TYPE_ADJUST = "ADJUST";
    /** 来源单据类型 */
    private static final String SOURCE_TYPE_RECEIPT = "RAW_MATERIAL_RECEIPT";
    /** 精度（table-dictionary §0.2） */
    private static final int SCALE_WEIGHT = 3;   // DECIMAL(12,3)
    private static final int SCALE_AMOUNT = 2;   // DECIMAL(14,2)

    @Resource
    private RawMaterialReceiptMapper receiptMapper;
    @Resource
    private RawMaterialReceiptItemMapper itemMapper;
    @Resource
    private CodeRuleService codeRuleService;
    @Resource
    private ProductionBatchMapper batchMapper;
    @Resource
    private SupplierMapper supplierMapper;
    @Resource
    private ProductMapper productMapper;
    @Resource
    private WarehouseMapper warehouseMapper;
    @Resource
    private cn.iocoder.yudao.module.fruit.dal.mysql.location.WarehouseLocationMapper warehouseLocationMapper;
    @Resource
    private FruitTypeMapper fruitTypeMapper;
    @Resource
    private InventoryTransactionMapper inventoryTransactionMapper;
    @Resource
    private InventoryService inventoryService;

    @Override
    public Long createReceipt(RawMaterialReceiptSaveReqVO createReqVO) {
        // 验收单号为空时按编码规则自动生成（RAW_RECEIPT，含占用顺延 D13）
        if (StrUtil.isBlank(createReqVO.getReceiptNo())) {
            createReqVO.setReceiptNo(codeRuleService.createCodeUnique(
                    CodeRuleBizTypeEnum.RAW_RECEIPT.getBizType(),
                    code -> validateReceiptNoUnique(null, code)));
        }
        validateReceiptNoUnique(null, createReqVO.getReceiptNo());
        validateBatchExists(createReqVO.getProductionBatchId());
        validateSupplierExists(createReqVO.getSupplierId());
        validateWarehouseExists(createReqVO.getWarehouseId());
        validateReceiptWarehouseRaw(createReqVO.getWarehouseId());
        validateLocation(createReqVO.getLocationId(), createReqVO.getWarehouseId());
        List<RawMaterialReceiptItemDO> items = buildItems(createReqVO.getItems());
        recalcAndValidateItems(items);

        RawMaterialReceiptDO receipt = BeanUtils.toBean(createReqVO, RawMaterialReceiptDO.class);
        receipt.setStatus(STATUS_DRAFT);
        recalcTotals(receipt, items);
        try {
            receiptMapper.insert(receipt);
        } catch (DuplicateKeyException e) { // [D13-C′] 并发兜底
            throw exception(RECEIPT_NO_DUPLICATE);
        }
        for (RawMaterialReceiptItemDO item : items) {
            item.setReceiptId(receipt.getId());
            itemMapper.insert(item);
        }
        return receipt.getId();
    }

    @Override
    public void updateReceipt(RawMaterialReceiptSaveReqVO updateReqVO) {
        RawMaterialReceiptDO receipt = validateReceiptExists(updateReqVO.getId());
        if (!STATUS_DRAFT.equals(receipt.getStatus())) {
            throw exception(RECEIPT_STATUS_INVALID);
        }
        validateReceiptNoUnique(updateReqVO.getId(), updateReqVO.getReceiptNo());
        validateBatchExists(updateReqVO.getProductionBatchId());
        validateSupplierExists(updateReqVO.getSupplierId());
        validateWarehouseExists(updateReqVO.getWarehouseId());
        validateReceiptWarehouseRaw(updateReqVO.getWarehouseId());
        validateLocation(updateReqVO.getLocationId(), updateReqVO.getWarehouseId());
        List<RawMaterialReceiptItemDO> items = buildItems(updateReqVO.getItems());
        recalcAndValidateItems(items);

        RawMaterialReceiptDO updateObj = BeanUtils.toBean(updateReqVO, RawMaterialReceiptDO.class);
        recalcTotals(updateObj, items);
        try {
            receiptMapper.updateById(updateObj);
        } catch (DuplicateKeyException e) { // [D13-C′] 并发兜底
            throw exception(RECEIPT_NO_DUPLICATE);
        }
        itemMapper.deleteByReceiptId(updateReqVO.getId());
        for (RawMaterialReceiptItemDO item : items) {
            item.setReceiptId(updateReqVO.getId());
            itemMapper.insert(item);
        }
    }

    @Override
    public void deleteReceipt(Long id) {
        RawMaterialReceiptDO receipt = validateReceiptExists(id);
        if (!STATUS_DRAFT.equals(receipt.getStatus())) {
            throw exception(RECEIPT_STATUS_INVALID);
        }
        receiptMapper.deleteById(id);
        itemMapper.deleteByReceiptId(id);
    }

    @Override
    public void deleteReceiptList(List<Long> ids) {
        for (Long id : ids) {
            deleteReceipt(id);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void confirmReceipt(Long id) {
        RawMaterialReceiptDO receipt = validateReceiptExists(id);
        if (!STATUS_DRAFT.equals(receipt.getStatus())) {
            throw exception(RECEIPT_STATUS_INVALID);
        }
        List<RawMaterialReceiptItemDO> items = itemMapper.selectListByReceiptId(id);
        if (CollUtil.isEmpty(items)) {
            throw exception(RECEIPT_ITEM_EMPTY);
        }
        // 后端重算净重/金额（不信任前端），并校验扣减
        for (RawMaterialReceiptItemDO item : items) {
            recalcItem(item);
            validateDeduct(item);
        }
        recalcTotals(receipt, items);

        // 事务：写状态 + 明细重算值 + 原料入库流水(+) + 余额 upsert（按批次累计）
        receipt.setStatus(STATUS_CONFIRMED);
        receiptMapper.updateById(receipt);
        for (RawMaterialReceiptItemDO item : items) {
            itemMapper.updateById(item);
            inventoryService.writeTransaction(buildChange(item, receipt, TX_TYPE_IN, BIZ_TYPE_RECEIPT));
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancelReceipt(Long id) {
        RawMaterialReceiptDO receipt = validateReceiptExists(id);
        if (!STATUS_CONFIRMED.equals(receipt.getStatus())) {
            throw exception(RECEIPT_STATUS_INVALID);
        }
        List<RawMaterialReceiptItemDO> items = itemMapper.selectListByReceiptId(id);
        // 校验未投入量 ≥ 该验收单入库量（原料无余额，未投入量=累计入库(1)−累计投入(2)），不足则提示先冲销下游投入
        // 批次为验收单头表统一绑定（D-07），循环外一次查询复用，避免逐明细 N+1（LOW-1）
        Long batchId = receipt.getProductionBatchId();
        BigDecimal totalInput = inventoryTransactionMapper.sumQuantityByBatch(batchId, TX_TYPE_IN, BIZ_TYPE_RECEIPT);
        BigDecimal totalPeeled = inventoryTransactionMapper.sumQuantityByBatch(batchId, TX_TYPE_OUT, BIZ_TYPE_PRODUCTION_INPUT);
        if (totalPeeled == null) {
            totalPeeled = BigDecimal.ZERO;
        }
        BigDecimal uninvested = totalInput.subtract(totalPeeled.abs());
        for (RawMaterialReceiptItemDO item : items) {
            if (uninvested.compareTo(item.getAcceptedWeight()) < 0) {
                throw exception(RECEIPT_CANCEL_BALANCE_INSUFFICIENT);
            }
        }
        // 事务：逐明细冲回流水（ADJUST 可正可负，适合冲销；只写流水不写余额）
        for (RawMaterialReceiptItemDO item : items) {
            inventoryService.writeTransaction(buildChange(item, receipt, TX_TYPE_ADJUST, BIZ_TYPE_RECEIPT_CANCEL));
        }
        receipt.setStatus(STATUS_CANCELLED);
        receiptMapper.updateById(receipt);
    }

    private InventoryChangeReqVO buildChange(RawMaterialReceiptItemDO item, RawMaterialReceiptDO receipt,
            String txType, String bizType) {
        InventoryChangeReqVO req = new InventoryChangeReqVO();
        req.setBizType(bizType);
        req.setTransactionType(txType);
        req.setProductId(item.getProductId());
        req.setBatchId(receipt.getProductionBatchId());
        req.setWarehouseId(receipt.getWarehouseId());
        req.setLocationId(receipt.getLocationId() == null ? 0L : receipt.getLocationId());
        req.setQuantity(TX_TYPE_IN.equals(txType) ? item.getAcceptedWeight() : item.getAcceptedWeight().negate());
        req.setSourceType(SOURCE_TYPE_RECEIPT);
        req.setSourceId(receipt.getId());
        return req;
    }

    private List<RawMaterialReceiptItemDO> buildItems(List<RawMaterialReceiptItemSaveReqVO> itemVOs) {
        if (CollUtil.isEmpty(itemVOs)) {
            throw exception(RECEIPT_ITEM_EMPTY);
        }
        List<RawMaterialReceiptItemDO> items = convertList(itemVOs, vo -> BeanUtils.toBean(vo, RawMaterialReceiptItemDO.class));
        // 多品种拆单（LOW-5）：一张验收单只能一个品种
        Long firstType = items.get(0).getFruitTypeId();
        for (RawMaterialReceiptItemDO item : items) {
            if (!firstType.equals(item.getFruitTypeId())) {
                throw exception(RECEIPT_MULTI_TYPE);
            }
        }
        for (RawMaterialReceiptItemDO item : items) {
            validateFruitTypeExists(item.getFruitTypeId());
            validateProductExists(item.getProductId());
            // 按产品单位将录入重量换算为基准单位 kg（INV-26，单价固定元/kg，结算=净重(kg)×单价）
            ProductDO product = productMapper.selectById(item.getProductId());
            String unit = product.getUnit();
            if (item.getSupplierWeight() != null) {
                item.setSupplierWeight(UnitConvertUtil.toKg(item.getSupplierWeight(), unit));
            }
            if (item.getDeductionWeight() != null) {
                item.setDeductionWeight(UnitConvertUtil.toKg(item.getDeductionWeight(), unit));
            }
            if (item.getDeductionRate() == null && item.getDeductionWeight() == null) {
                throw exception(RECEIPT_DEDUCT_RATE_WEIGHT);
            }
        }
        return items;
    }

    private void recalcAndValidateItems(List<RawMaterialReceiptItemDO> items) {
        for (RawMaterialReceiptItemDO item : items) {
            recalcItem(item);
            validateDeduct(item);
        }
    }

    /** 重算明细：扣减（rate 优先，重量为准）、净重、结算额（后端不信任前端） */
    private void recalcItem(RawMaterialReceiptItemDO item) {
        BigDecimal supplierWeight = item.getSupplierWeight();
        BigDecimal deductionWeight;
        if (item.getDeductionRate() != null) {
            deductionWeight = supplierWeight.multiply(item.getDeductionRate()).setScale(SCALE_WEIGHT, RoundingMode.HALF_UP);
        } else {
            deductionWeight = item.getDeductionWeight().setScale(SCALE_WEIGHT, RoundingMode.HALF_UP);
        }
        item.setDeductionWeight(deductionWeight);
        BigDecimal acceptedWeight = supplierWeight.subtract(deductionWeight).setScale(SCALE_WEIGHT, RoundingMode.HALF_UP);
        item.setAcceptedWeight(acceptedWeight);
        item.setSettlementAmount(acceptedWeight.multiply(item.getUnitPrice()).setScale(SCALE_AMOUNT, RoundingMode.HALF_UP));
    }

    /** 扣减校验：扣减≥0、扣减<到货（不得用扣减=到货伪装整批拒收）、净重>0 */
    private void validateDeduct(RawMaterialReceiptItemDO item) {
        BigDecimal deductionWeight = item.getDeductionWeight();
        BigDecimal supplierWeight = item.getSupplierWeight();
        if (deductionWeight.compareTo(BigDecimal.ZERO) < 0
                || deductionWeight.compareTo(supplierWeight) >= 0) {
            throw exception(RECEIPT_DEDUCT_INVALID);
        }
        if (supplierWeight.subtract(deductionWeight).compareTo(BigDecimal.ZERO) <= 0) {
            throw exception(RECEIPT_DEDUCT_INVALID);
        }
    }

    private void recalcTotals(RawMaterialReceiptDO receipt, List<RawMaterialReceiptItemDO> items) {
        BigDecimal ts = BigDecimal.ZERO, td = BigDecimal.ZERO, ta = BigDecimal.ZERO, tam = BigDecimal.ZERO;
        for (RawMaterialReceiptItemDO item : items) {
            ts = ts.add(item.getSupplierWeight());
            td = td.add(item.getDeductionWeight());
            ta = ta.add(item.getAcceptedWeight());
            tam = tam.add(item.getSettlementAmount());
        }
        receipt.setTotalSupplierWeight(ts.setScale(SCALE_WEIGHT, RoundingMode.HALF_UP));
        receipt.setTotalDeductionWeight(td.setScale(SCALE_WEIGHT, RoundingMode.HALF_UP));
        receipt.setTotalAcceptedWeight(ta.setScale(SCALE_WEIGHT, RoundingMode.HALF_UP));
        receipt.setTotalAmount(tam.setScale(SCALE_AMOUNT, RoundingMode.HALF_UP));
    }

    private void validateReceiptNoUnique(Long id, String receiptNo) {
        RawMaterialReceiptDO receipt = receiptMapper.selectByReceiptNoIncludeDeleted(receiptNo);
        if (receipt == null) {
            return;
        }
        if (id == null || !id.equals(receipt.getId())) {
            throw exception(RECEIPT_NO_DUPLICATE);
        }
    }

    private RawMaterialReceiptDO validateReceiptExists(Long id) {
        RawMaterialReceiptDO receipt = receiptMapper.selectById(id);
        if (receipt == null) {
            throw exception(RECEIPT_NOT_EXISTS);
        }
        return receipt;
    }

    private void validateBatchExists(Long batchId) {
        if (batchMapper.selectById(batchId) == null) {
            throw exception(BATCH_NOT_EXISTS);
        }
    }

    private void validateSupplierExists(Long supplierId) {
        if (supplierMapper.selectById(supplierId) == null) {
            throw exception(SUPPLIER_NOT_EXISTS);
        }
    }

    private void validateWarehouseExists(Long warehouseId) {
        if (warehouseMapper.selectById(warehouseId) == null) {
            throw exception(WAREHOUSE_NOT_EXISTS);
        }
    }

    /** 原料验收的仓库必须为原料库（RAW） */
    private void validateReceiptWarehouseRaw(Long warehouseId) {
        cn.iocoder.yudao.module.fruit.dal.dataobject.warehouse.WarehouseDO warehouse = warehouseMapper.selectById(warehouseId);
        if (warehouse == null || !"RAW".equals(warehouse.getType())) {
            throw exception(WAREHOUSE_TYPE_INVALID);
        }
    }

    /** 库位校验：0 哨兵放行（无库位），非 0 须存在且属于所选仓库 */
    private void validateLocation(Long locationId, Long warehouseId) {
        if (locationId == null || locationId == 0L) {
            return;
        }
        cn.iocoder.yudao.module.fruit.dal.dataobject.location.WarehouseLocationDO location = warehouseLocationMapper.selectById(locationId);
        if (location == null) {
            throw exception(LOCATION_NOT_EXISTS);
        }
        if (!warehouseId.equals(location.getWarehouseId())) {
            throw exception(LOCATION_WAREHOUSE_MISMATCH);
        }
    }

    private void validateFruitTypeExists(Long fruitTypeId) {
        if (fruitTypeMapper.selectById(fruitTypeId) == null) {
            throw exception(TYPE_NOT_EXISTS);
        }
    }

    private void validateProductExists(Long productId) {
        ProductDO product = productMapper.selectById(productId);
        if (product == null) {
            throw exception(PRODUCT_NOT_EXISTS);
        }
        // 原料验收单：产品分类必须为原料（RAW）
        if (!"RAW".equals(product.getCategory())) {
            throw exception(PRODUCT_CATEGORY_NOT_RAW);
        }
    }

    @Override
    public RawMaterialReceiptDO getReceipt(Long id) {
        return receiptMapper.selectById(id);
    }

    @Override
    public PageResult<RawMaterialReceiptDO> getReceiptPage(RawMaterialReceiptPageReqVO pageReqVO) {
        return receiptMapper.selectPage(pageReqVO);
    }

}
