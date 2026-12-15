package cn.iocoder.yudao.module.fruit.dal.dataobject.payroll;

import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import com.baomidou.mybatisplus.annotation.*;
import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;

/**
 * 工资结算明细快照 DO
 *
 * @author backend-dev
 */
@TableName("fruit_payroll_detail")
@KeySequence("fruit_payroll_detail_seq")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FruitPayrollDetailDO extends TenantBaseDO {

    @TableId
    private Long id;
    /** 结算单编号 */
    private Long payrollId;
    /** 计件明细编号（唯一，防重复结算 D22） */
    private Long productionLaborDetailId;
    /** 员工编号快照 */
    private Long employeeId;
    /** 品种编号快照 */
    private Long fruitTypeId;
    /** 工序编号快照（PEEL_CORE） */
    private Long processTypeId;
    /** 生产日期快照 */
    private LocalDate productionDate;
    /** 计件数量快照 */
    private BigDecimal quantity;
    /** 实际单价快照（元/kg，INV-3） */
    private BigDecimal unitPrice;
    /** 金额快照 = quantity × unit_price */
    private BigDecimal amount;
    /** 备注 */
    private String remark;

}
