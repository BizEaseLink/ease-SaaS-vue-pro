package cn.iocoder.yudao.module.fruit.dal.dataobject.sales;

import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import com.baomidou.mybatisplus.annotation.*;
import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;

/**
 * 客户质量索赔单（头）DO
 *
 * @author backend-dev
 */
@TableName("fruit_claim")
@KeySequence("fruit_claim_seq")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ClaimDO extends TenantBaseDO {

    @TableId
    private Long id;
    /** 索赔单号（CLAIM 编码规则生成，唯一） */
    private String claimNo;
    /** 客户编号 */
    private Long customerId;
    /** 关联订单编号（可空） */
    private Long orderId;
    /** 关联发货单编号（可空） */
    private Long deliveryId;
    /** 产品编号（可空） */
    private Long productId;
    /** 批次编号（可空） */
    private Long batchId;
    /** 问题原因 */
    private String reason;
    /** 索赔金额 */
    private BigDecimal claimAmount;
    /** 处理方式（字典） */
    private String handleType;
    /** 状态（DRAFT/CONFIRMED/CANCELLED） */
    private String status;
    /** 确认人 */
    private String confirmUser;
    /** 确认时间 */
    private LocalDateTime confirmTime;
    /** 证据附件 */
    private String evidenceUrl;
    /** 备注 */
    private String remark;

}
