package cn.iocoder.yudao.module.fruit.dal.dataobject.receipt;

import lombok.*;
import java.util.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import com.baomidou.mybatisplus.annotation.*;
import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;

/**
 * 原料验收单（明细）DO
 *
 * @author backend-dev
 */
@TableName("fruit_raw_material_receipt_item")
@KeySequence("fruit_raw_material_receipt_item_seq")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RawMaterialReceiptItemDO extends TenantBaseDO {

    /**
     * 编号
     */
    @TableId
    private Long id;
    /**
     * 验收单头编号
     */
    private Long receiptId;
    /**
     * 品种编号
     */
    private Long fruitTypeId;
    /**
     * 原料 SKU 编号
     */
    private Long productId;
    /**
     * 到货重量（>0）
     */
    private BigDecimal supplierWeight;
    /**
     * 扣减比例（≥0，与 deduction_weight 二选一必填）
     */
    private BigDecimal deductionRate;
    /**
     * 扣减重量（与 rate 二选一必填，可由 rate×到货重推导）
     */
    private BigDecimal deductionWeight;
    /**
     * 入库净重 = 到货−扣减（confirm 后端重算）
     */
    private BigDecimal acceptedWeight;
    /**
     * 扣减原因（腐烂/损坏/杂质/不达标）
     */
    private String deductionReason;
    /**
     * 单价
     */
    private BigDecimal unitPrice;
    /**
     * 结算额 = 净重×单价（confirm 后端重算）
     */
    private BigDecimal settlementAmount;
    /**
     * 备注
     */
    private String remark;

}
