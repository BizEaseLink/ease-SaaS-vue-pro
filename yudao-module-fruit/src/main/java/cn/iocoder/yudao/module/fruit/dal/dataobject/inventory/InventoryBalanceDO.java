package cn.iocoder.yudao.module.fruit.dal.dataobject.inventory;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * 库存四维余额 DO（派生缓存，流水是事实来源）
 *
 * @author backend-dev
 */
@TableName("fruit_inventory_balance")
@KeySequence("fruit_inventory_balance_seq")
@Data
@EqualsAndHashCode(callSuper = true)
public class InventoryBalanceDO extends TenantBaseDO {

    @TableId
    private Long id;
    /** 产品编号（原料/成品统一 SKU） */
    private Long productId;
    /** 批次编号（0=无批次哨兵） */
    private Long batchId;
    /** 仓库编号 */
    private Long warehouseId;
    /** 库位编号（0=无库位哨兵） */
    private Long locationId;
    /** 余额（非负） */
    private BigDecimal quantity;

}
