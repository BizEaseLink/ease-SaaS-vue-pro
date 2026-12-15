package cn.iocoder.yudao.module.fruit.dal.dataobject.payroll;

import lombok.*;
import java.math.BigDecimal;
import com.baomidou.mybatisplus.annotation.*;
import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;

/**
 * 工资调整单补差明细 DO（D21，员工可空=不挂个人/整单，INV-9 不改写已结数据）
 *
 * @author backend-dev
 */
@TableName("fruit_payroll_adjustment_item")
@KeySequence("fruit_payroll_adjustment_item_seq")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FruitPayrollAdjustmentItemDO extends TenantBaseDO {

    @TableId
    private Long id;
    /** 调整单编号 */
    private Long adjustmentId;
    /** 原结算单编号 */
    private Long payrollId;
    /** 员工编号（空=不挂个人/整单） */
    private Long employeeId;
    /** 类型（DEDUCTION 扣款 / SUBSIDY 补助） */
    private String type;
    /** 项名称 */
    private String itemName;
    /** 金额（正数，扣款/补助均正数） */
    private BigDecimal amount;
    /** 原因 */
    private String reason;

}
