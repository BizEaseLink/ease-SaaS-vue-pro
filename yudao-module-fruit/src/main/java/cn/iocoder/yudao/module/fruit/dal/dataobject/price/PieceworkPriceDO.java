package cn.iocoder.yudao.module.fruit.dal.dataobject.price;

import lombok.*;
import java.util.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.LocalDateTime;
import com.baomidou.mybatisplus.annotation.*;
import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;

/**
 * 计件默认单价 DO
 *
 * @author backend-dev
 */
@TableName("fruit_piecework_price")
@KeySequence("fruit_piecework_price_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PieceworkPriceDO extends TenantBaseDO {

    /**
     * 编号
     */
    @TableId
    private Long id;
    /**
     * 水果品种编号（fruit_type.id）
     */
    private Long fruitTypeId;
    /**
     * 工序编号（fruit_process_type.id）
     */
    private Long processTypeId;
    /**
     * 默认单价（元/kg，DECIMAL(12,4)）
     */
    private BigDecimal unitPrice;
    /**
     * 状态（0开启 1停用）
     *
     * 枚举 {@link TODO common_status 对应的类}
     */
    private Integer status;
    /**
     * 备注
     */
    private String remark;


}