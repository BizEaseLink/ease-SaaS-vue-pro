package cn.iocoder.yudao.module.fruit.dal.dataobject.sales;

import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import com.baomidou.mybatisplus.annotation.*;
import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;

/**
 * 销售订单（头）DO
 *
 * @author backend-dev
 */
@TableName("fruit_sales_order")
@KeySequence("fruit_sales_order_seq")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SalesOrderDO extends TenantBaseDO {

    @TableId
    private Long id;
    /** 订单号（SALES_ORDER 编码规则生成，唯一） */
    private String orderNo;
    /** 客户编号 */
    private Long customerId;
    /** 下单时间 */
    private LocalDateTime orderTime;
    /** 订单总金额（由明细汇总，confirm 时重算） */
    private BigDecimal orderAmount;
    /** 状态（DRAFT/CONFIRMED/CANCELLED） */
    private String status;
    /** 确认人 */
    private String confirmUser;
    /** 确认时间 */
    private LocalDateTime confirmTime;
    /** 取消原因 */
    private String cancelReason;
    /** 备注 */
    private String remark;

}
