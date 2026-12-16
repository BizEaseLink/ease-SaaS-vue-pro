package cn.iocoder.yudao.module.fruit.dal.dataobject.sales;

import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import com.baomidou.mybatisplus.annotation.*;
import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;

/**
 * 销售退货单（头）DO（confirm 库存回流 + 应收调整，INV-11）
 *
 * @author backend-dev
 */
@TableName("fruit_sales_return")
@KeySequence("fruit_sales_return_seq")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SalesReturnDO extends TenantBaseDO {

    @TableId
    private Long id;
    /** 退货单号（SALES_RETURN 编码规则生成，唯一） */
    private String returnNo;
    /** 客户编号 */
    private Long customerId;
    /** 关联原发货单编号 */
    private Long deliveryId;
    /** 退货入库仓库编号（产品库） */
    private Long warehouseId;
    /** 退货入库库位编号（0=无库位哨兵） */
    private Long locationId;
    /** 退货金额（应收调整金额） */
    private BigDecimal returnAmount;
    /** 退货时间 */
    private LocalDateTime returnTime;
    /** 状态（DRAFT/CONFIRMED/CANCELLED） */
    private String status;
    /** 确认人 */
    private String confirmUser;
    /** 确认时间 */
    private LocalDateTime confirmTime;
    /** 反确认原因 */
    private String cancelReason;
    /** 备注 */
    private String remark;

}
