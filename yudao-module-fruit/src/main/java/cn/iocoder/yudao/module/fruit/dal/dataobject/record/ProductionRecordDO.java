package cn.iocoder.yudao.module.fruit.dal.dataobject.record;

import lombok.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import com.baomidou.mybatisplus.annotation.*;
import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;

/**
 * 生产记录 DO
 *
 * @author backend-dev
 */
@TableName("fruit_production_record")
@KeySequence("fruit_production_record_seq")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProductionRecordDO extends TenantBaseDO {

    /**
     * 编号
     */
    @TableId
    private Long id;
    /**
     * 记录号（PRODUCTION_RECORD 编码规则生成，唯一）
     */
    private String recordNo;
    /**
     * 生产批次编号（D-07 必选）
     */
    private Long productionBatchId;
    /**
     * 生产日期
     */
    private LocalDate productionDate;
    /**
     * 投入重量（去皮原料量，INV-21 不录产出）
     */
    private java.math.BigDecimal inputWeight;
    /**
     * 状态（DRAFT/CONFIRMED/CANCELLED）
     */
    private String status;
    /**
     * 备注
     */
    private String remark;

}
