package cn.iocoder.yudao.module.fruit.dal.dataobject.receipt;

import lombok.*;
import java.util.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import com.baomidou.mybatisplus.annotation.*;
import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;

/**
 * 原料验收单（头）DO
 *
 * @author backend-dev
 */
@TableName("fruit_raw_material_receipt")
@KeySequence("fruit_raw_material_receipt_seq")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RawMaterialReceiptDO extends TenantBaseDO {

    /**
     * 编号
     */
    @TableId
    private Long id;
    /**
     * 验收单号（RAW_RECEIPT 编码规则生成，唯一）
     */
    private String receiptNo;
    /**
     * 供应商编号
     */
    private Long supplierId;
    /**
     * 生产批次编号（D-07 必填，验收关联批次）
     */
    private Long productionBatchId;
    /**
     * 入库仓库编号（库存四维之一）
     */
    private Long warehouseId;
    /**
     * 入库库位编号（库存四维之一，0=无库位哨兵；存量 0 保留历史）
     */
    private Long locationId;
    /**
     * 验收日期
     */
    private LocalDate receiptDate;
    /**
     * 状态（DRAFT/CONFIRMED/CANCELLED）
     */
    private String status;
    /**
     * 到货总重（Σ明细，confirm 重算）
     */
    private BigDecimal totalSupplierWeight;
    /**
     * 扣减总重（Σ明细，confirm 重算）
     */
    private BigDecimal totalDeductionWeight;
    /**
     * 入库总重（Σ明细，confirm 重算）
     */
    private BigDecimal totalAcceptedWeight;
    /**
     * 结算总额（Σ明细，confirm 重算）
     */
    private BigDecimal totalAmount;
    /**
     * 备注
     */
    private String remark;

}
