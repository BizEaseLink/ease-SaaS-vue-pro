package cn.iocoder.yudao.module.fruit.dal.dataobject.payroll;

import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;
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
    /** 范围（MONTHLY 按月固定 / SINGLE 单笔临时） */
    private String scopeType;
    /** 单笔目标日期（SINGLE 用，MONTHLY 可空） */
    private LocalDate targetDate;
    /** 金额（正数） */
    private BigDecimal amount;
    /** 原因 */
    private String reason;

}
