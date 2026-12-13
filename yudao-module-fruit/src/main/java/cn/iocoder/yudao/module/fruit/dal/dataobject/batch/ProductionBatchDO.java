package cn.iocoder.yudao.module.fruit.dal.dataobject.batch;

import lombok.*;
import java.util.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import com.baomidou.mybatisplus.annotation.*;
import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;

/**
 * 生产批次 DO
 *
 * @author backend-dev
 */
@TableName("fruit_production_batch")
@KeySequence("fruit_production_batch_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProductionBatchDO extends TenantBaseDO {

    /**
     * 编号
     */
    @TableId
    private Long id;
    /**
     * 批次号（PRODUCTION_BATCH 编码规则生成，唯一）
     */
    private String batchNo;
    /**
     * 品种编号（批次区分维度）
     */
    private Long fruitTypeId;
    /**
     * 创建日
     */
    private LocalDate startDate;
    /**
     * 最后生产日（仅由实际生产记录更新，INV-13，阶段 3 接入）
     */
    private LocalDate lastProductionDate;
    /**
     * 状态（OPEN/CLOSED/ARCHIVED，一期仅 OPEN）
     */
    private String status;
    /**
     * 关闭原因（阶段 3 接入）
     */
    private String closeReason;
    /**
     * 重开原因（reopen 时记录，阶段 3 接入）
     */
    private String reopenReason;
    /**
     * 备注
     */
    private String remark;

}
