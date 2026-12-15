package cn.iocoder.yudao.module.fruit.dal.dataobject.payroll;

import lombok.*;
import java.math.BigDecimal;
import com.baomidou.mybatisplus.annotation.*;
import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;

/**
 * 工资扣款/补助 DO
 *
 * @author backend-dev
 */
@TableName("fruit_payroll_deduction")
@KeySequence("fruit_payroll_deduction_seq")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FruitPayrollDeductionDO extends TenantBaseDO {

    @TableId
    private Long id;
    /** 结算单编号 */
    private Long payrollId;
    /** 类型（DEDUCTION 扣款 / SUBSIDY 补助） */
    private String type;
    /** 员工编号（0=全部员工，实际按员工逐行落库） */
    private Long employeeId;
    /** 扣款/补助项名称（如午餐扣款、交通补助） */
    private String itemName;
    /** 金额（正数） */
    private BigDecimal amount;
    /** 原因 */
    private String reason;

}
