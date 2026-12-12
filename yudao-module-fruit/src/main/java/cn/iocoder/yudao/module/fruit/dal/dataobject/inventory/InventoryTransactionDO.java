package cn.iocoder.yudao.module.fruit.dal.dataobject.inventory;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 库存流水 DO（事实来源）
 *
 * @author backend-dev
 */
@TableName("fruit_inventory_transaction")
@KeySequence("fruit_inventory_transaction_seq")
@Data
@EqualsAndHashCode(callSuper = true)
public class InventoryTransactionDO extends TenantBaseDO {

    @TableId
    private Long id;
    /** 流水号 */
    private String transactionNo;
    /** 流水类型（IN/OUT/TRANSFER_IN/TRANSFER_OUT/ADJUST） */
    private String transactionType;
    /** 业务类型字典（验收/投入/成品入库/销售出库等） */
    private String bizType;
    /** 来源单据类型（可追溯） */
    private String sourceType;
    /** 来源单据编号（可追溯） */
    private Long sourceId;
    /** 产品编号 */
    private Long productId;
    /** 批次编号（0=无批次哨兵） */
    private Long batchId;
    /** 仓库编号 */
    private Long warehouseId;
    /** 库位编号（0=无库位哨兵） */
    private Long locationId;
    /** 变动数量（正负） */
    private BigDecimal quantity;
    /** 变动后余额（便于核对） */
    private BigDecimal balanceAfter;
    /** 发生时间 */
    private LocalDateTime occurredAt;

}
