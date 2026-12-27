package cn.iocoder.yudao.module.fruit.dal.dataobject.sales;

import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import com.baomidou.mybatisplus.annotation.*;
import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;

/**
 * 销售发货单（头）DO（D29：销售发货与成品出库合并为发货单）
 *
 * @author backend-dev
 */
@TableName("fruit_sales_delivery")
@KeySequence("fruit_sales_delivery_seq")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SalesDeliveryDO extends TenantBaseDO {

    @TableId
    private Long id;
    /** 发货单号（SALES_DELIVERY 编码规则生成，唯一） */
    private String deliveryNo;
    /** 关联销售订单编号 */
    private Long orderId;
    /** 客户快照编号 */
    private Long customerId;
    /** 出库仓库编号（产品库） */
    private Long warehouseId;
    /** 出库库位编号（0=无库位哨兵） */
    private Long locationId;
    /** 发货时间 */
    private LocalDateTime deliveryTime;
    /** 本次发货金额（明细汇总） */
    private BigDecimal totalAmount;
    /** 状态（DRAFT/CONFIRMED/CANCELLED） */
    private String status;
    /** 确认人 */
    private String confirmUser;
    /** 确认时间 */
    private LocalDateTime confirmTime;
    /** 反确认原因 */
    private String cancelReason;
    /** 司机姓名 */
    private String driverName;
    /** 司机电话 */
    private String driverPhone;
    /** 车牌号 */
    private String vehicleNo;
    /** 备注 */
    private String remark;

}
