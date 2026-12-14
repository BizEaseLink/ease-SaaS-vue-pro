package cn.iocoder.yudao.module.fruit.dal.dataobject.record;

import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import com.baomidou.mybatisplus.annotation.*;
import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;

/**
 * 生产计件明细 DO
 *
 * @author backend-dev
 */
@TableName("fruit_production_labor_detail")
@KeySequence("fruit_production_labor_detail_seq")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProductionLaborDetailDO extends TenantBaseDO {

    @TableId
    private Long id;
    /** 生产记录编号 */
    private Long productionRecordId;
    /** 员工编号 */
    private Long employeeId;
    /** 工序编号（PEEL_CORE 去皮去心，INV-14） */
    private Long processTypeId;
    /** 计件数量 */
    private BigDecimal quantity;
    /** 单价快照（元/kg，INV-3，不受后续单价变更影响） */
    private BigDecimal unitPrice;
    /** 结算状态（UNSETTLED/SETTLED，阶段4结算） */
    private String settlementStatus;
    /** 备注 */
    private String remark;

}
