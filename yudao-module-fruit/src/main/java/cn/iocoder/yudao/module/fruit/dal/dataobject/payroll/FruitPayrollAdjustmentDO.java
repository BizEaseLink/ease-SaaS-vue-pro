package cn.iocoder.yudao.module.fruit.dal.dataobject.payroll;

import lombok.*;
import java.math.BigDecimal;
import com.baomidou.mybatisplus.annotation.*;
import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;

/**
 * 工资调整单 DO（D21，INV-9：不改写已结数据）
 *
 * @author backend-dev
 */
@TableName("fruit_payroll_adjustment")
@KeySequence("fruit_payroll_adjustment_seq")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FruitPayrollAdjustmentDO extends TenantBaseDO {

    @TableId
    private Long id;
    /** 原结算单编号 */
    private Long payrollId;
    /** 原结算单号（非表字段，列表展示用，由 Service 回填） */
    @TableField(exist = false)
    private String payrollNo;
    /** 类型（SUPPLEMENT 补差 / REVERSE 冲销） */
    private String type;
    /** 调整额（补差为正/负，冲销为负） */
    private BigDecimal adjustAmount;
    /** 原因 */
    private String reason;

}
