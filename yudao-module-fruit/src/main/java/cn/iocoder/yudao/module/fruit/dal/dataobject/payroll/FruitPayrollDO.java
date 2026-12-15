package cn.iocoder.yudao.module.fruit.dal.dataobject.payroll;

import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import com.baomidou.mybatisplus.annotation.*;
import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;

/**
 * 工资结算单 DO
 *
 * @author backend-dev
 */
@TableName("fruit_payroll")
@KeySequence("fruit_payroll_seq")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FruitPayrollDO extends TenantBaseDO {

    @TableId
    private Long id;
    /** 结算单号（编码规则 PAYROLL） */
    private String payrollNo;
    /** 结算区间起 */
    private LocalDate periodStart;
    /** 结算区间止 */
    private LocalDate periodEnd;
    /** 状态（DRAFT/CONFIRMED/CANCELLED） */
    private String status;
    /** 计件总额（后端重算） */
    private BigDecimal totalAmount;
    /** 扣款合计 */
    private BigDecimal deductionAmount;
    /** 补助合计 */
    private BigDecimal subsidyAmount;
    /** 实发 = 计件总额 − 扣款 + 补助 */
    private BigDecimal netAmount;
    /** 员工范围描述 */
    private String employeeScope;
    /** 确认人 */
    private String confirmUser;
    /** 确认时间 */
    private LocalDateTime confirmTime;
    /** 反确认原因 */
    private String cancelReason;
    /** 备注 */
    private String remark;

}
