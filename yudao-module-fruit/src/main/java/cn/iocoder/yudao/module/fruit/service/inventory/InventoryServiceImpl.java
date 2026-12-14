package cn.iocoder.yudao.module.fruit.service.inventory;

import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils;
import cn.iocoder.yudao.framework.tenant.core.context.TenantContextHolder;
import cn.iocoder.yudao.module.fruit.controller.admin.inventory.vo.InventoryBalancePageReqVO;
import cn.iocoder.yudao.module.fruit.controller.admin.inventory.vo.InventoryChangeReqVO;
import cn.iocoder.yudao.module.fruit.controller.admin.inventory.vo.InventoryTransactionPageReqVO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.inventory.InventoryBalanceDO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.inventory.InventoryTransactionDO;
import cn.iocoder.yudao.module.fruit.dal.mysql.inventory.InventoryBalanceMapper;
import cn.iocoder.yudao.module.fruit.dal.mysql.inventory.InventoryTransactionMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.fruit.enums.ErrorCodeConstants.*;

/**
 * 库存账本 Service 实现类
 *
 * @author backend-dev
 */
@Service
public class InventoryServiceImpl implements InventoryService {

    @Resource
    private InventoryBalanceMapper inventoryBalanceMapper;
    @Resource
    private InventoryTransactionMapper inventoryTransactionMapper;

    // ==================== 变动（核心） ====================

    @Override
    @Transactional(rollbackFor = Exception.class)
    public InventoryBalanceDO change(InventoryChangeReqVO reqVO) {
        BigDecimal qty = reqVO.getQuantity();
        if (qty == null || qty.compareTo(BigDecimal.ZERO) == 0) {
            throw exception(INVENTORY_CHANGE_QTY_INVALID);
        }
        // 流水类型与数量符号一致性（LOW-4）：入库类须为正、出库类须为负，ADJUST 可正可负
        String transactionType = reqVO.getTransactionType();
        boolean isOut = "OUT".equals(transactionType) || "TRANSFER_OUT".equals(transactionType);
        boolean isIn = "IN".equals(transactionType) || "TRANSFER_IN".equals(transactionType);
        if ((isOut && qty.signum() > 0) || (isIn && qty.signum() < 0)) {
            throw exception(INVENTORY_TX_TYPE_QTY_MISMATCH);
        }
        Long tenantId = TenantContextHolder.getRequiredTenantId();
        Long batchId = reqVO.getBatchId() == null ? 0L : reqVO.getBatchId();
        Long locationId = reqVO.getLocationId() == null ? 0L : reqVO.getLocationId();
        String updater = currentOperator();

        // 1. 更新余额（+走 upsert 增量，−走行锁条件扣减防负库存）
        BigDecimal balanceAfter;
        if (qty.signum() > 0) {
            inventoryBalanceMapper.upsertAdd(buildBalance(tenantId, reqVO, batchId, locationId, qty, updater));
            InventoryBalanceDO latest = inventoryBalanceMapper.selectByDims(tenantId, reqVO.getProductId(), batchId,
                    reqVO.getWarehouseId(), locationId);
            balanceAfter = latest == null ? qty : latest.getQuantity();
        } else {
            InventoryBalanceDO balance = inventoryBalanceMapper.selectByDimsForUpdate(tenantId, reqVO.getProductId(),
                    batchId, reqVO.getWarehouseId(), locationId);
            if (balance == null) {
                throw exception(INVENTORY_INSUFFICIENT_STOCK);
            }
            int rows = inventoryBalanceMapper.conditionalDecrease(balance.getId(), qty.abs(), updater);
            if (rows == 0) {
                throw exception(INVENTORY_INSUFFICIENT_STOCK);
            }
            balanceAfter = inventoryBalanceMapper.selectById(balance.getId()).getQuantity();
        }

        // 2. 同事务写流水（事实来源，INV-5）
        InventoryTransactionDO transaction = buildTransaction(reqVO, batchId, locationId, qty, balanceAfter, tenantId, updater);
        inventoryTransactionMapper.insert(transaction);

        return inventoryBalanceMapper.selectByDims(tenantId, reqVO.getProductId(), batchId,
                reqVO.getWarehouseId(), locationId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void writeTransaction(InventoryChangeReqVO reqVO) {
        BigDecimal qty = reqVO.getQuantity();
        if (qty == null || qty.compareTo(BigDecimal.ZERO) == 0) {
            throw exception(INVENTORY_CHANGE_QTY_INVALID);
        }
        // 流水类型与数量符号一致性（与 change 一致）
        String transactionType = reqVO.getTransactionType();
        boolean isOut = "OUT".equals(transactionType) || "TRANSFER_OUT".equals(transactionType);
        boolean isIn = "IN".equals(transactionType) || "TRANSFER_IN".equals(transactionType);
        if ((isOut && qty.signum() > 0) || (isIn && qty.signum() < 0)) {
            throw exception(INVENTORY_TX_TYPE_QTY_MISMATCH);
        }
        Long tenantId = TenantContextHolder.getRequiredTenantId();
        Long batchId = reqVO.getBatchId() == null ? 0L : reqVO.getBatchId();
        Long locationId = reqVO.getLocationId() == null ? 0L : reqVO.getLocationId();
        String updater = currentOperator();
        // 只写流水，不写余额（原料无余额模型，D18）；balanceAfter 无口径填 0
        InventoryTransactionDO transaction = buildTransaction(reqVO, batchId, locationId, qty, BigDecimal.ZERO, tenantId, updater);
        inventoryTransactionMapper.insert(transaction);
    }

    private InventoryBalanceDO buildBalance(Long tenantId, InventoryChangeReqVO reqVO, Long batchId, Long locationId,
            BigDecimal qty, String updater) {
        InventoryBalanceDO balance = new InventoryBalanceDO();
        balance.setTenantId(tenantId);
        balance.setProductId(reqVO.getProductId());
        balance.setBatchId(batchId);
        balance.setWarehouseId(reqVO.getWarehouseId());
        balance.setLocationId(locationId);
        balance.setQuantity(qty);
        balance.setCreator(updater);
        balance.setUpdater(updater);
        return balance;
    }

    private InventoryTransactionDO buildTransaction(InventoryChangeReqVO reqVO, Long batchId, Long locationId,
            BigDecimal qty, BigDecimal balanceAfter, Long tenantId, String updater) {
        InventoryTransactionDO transaction = new InventoryTransactionDO();
        transaction.setTenantId(tenantId);
        transaction.setTransactionNo(IdUtil.fastSimpleUUID());
        transaction.setTransactionType(reqVO.getTransactionType());
        transaction.setBizType(reqVO.getBizType());
        transaction.setSourceType(reqVO.getSourceType());
        transaction.setSourceId(reqVO.getSourceId());
        transaction.setProductId(reqVO.getProductId());
        transaction.setBatchId(batchId);
        transaction.setWarehouseId(reqVO.getWarehouseId());
        transaction.setLocationId(locationId);
        transaction.setQuantity(qty);
        transaction.setBalanceAfter(balanceAfter);
        transaction.setOccurredAt(LocalDateTime.now());
        transaction.setCreator(updater);
        transaction.setUpdater(updater);
        return transaction;
    }

    // ==================== 查询 ====================

    @Override
    public PageResult<InventoryBalanceDO> getBalancePage(InventoryBalancePageReqVO pageReqVO) {
        return inventoryBalanceMapper.selectPage(pageReqVO);
    }

    @Override
    public PageResult<InventoryTransactionDO> getTransactionPage(InventoryTransactionPageReqVO pageReqVO) {
        return inventoryTransactionMapper.selectPage(pageReqVO);
    }

    // ==================== 重建 ====================

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int rebuildBalance() {
        Long tenantId = TenantContextHolder.getRequiredTenantId();
        String updater = currentOperator();
        // 1. 流水聚合（Σ流水）
        List<InventoryBalanceDO> rows = inventoryBalanceMapper.selectBalanceFromTransactions(tenantId);
        // 2. 物理删除全部余额行（派生缓存，可丢弃重建，uk 随即释放）
        inventoryBalanceMapper.physicalDeleteAll(tenantId);
        // 3. 按聚合值重建
        int count = 0;
        for (InventoryBalanceDO row : rows) {
            if (row.getQuantity() == null || row.getQuantity().compareTo(BigDecimal.ZERO) == 0) {
                continue;
            }
            InventoryBalanceDO balance = new InventoryBalanceDO();
            balance.setTenantId(tenantId);
            balance.setProductId(row.getProductId());
            balance.setBatchId(row.getBatchId());
            balance.setWarehouseId(row.getWarehouseId());
            balance.setLocationId(row.getLocationId());
            balance.setQuantity(row.getQuantity());
            balance.setCreator(updater);
            balance.setUpdater(updater);
            inventoryBalanceMapper.upsertSet(balance);
            count++;
        }
        return count;
    }

    private String currentOperator() {
        return StrUtil.blankToDefault(SecurityFrameworkUtils.getLoginUserNickname(), "system");
    }

}
