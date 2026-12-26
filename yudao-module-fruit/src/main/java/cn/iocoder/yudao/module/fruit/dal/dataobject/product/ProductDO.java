package cn.iocoder.yudao.module.fruit.dal.dataobject.product;

import lombok.*;
import java.util.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.LocalDateTime;
import com.baomidou.mybatisplus.annotation.*;
import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;

/**
 * 产品 SKU DO
 *
 * @author backend-dev
 */
@TableName("fruit_product")
@KeySequence("fruit_product_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProductDO extends TenantBaseDO {

    /**
     * 编号
     */
    @TableId
    private Long id;
    /**
     * 产品编码
     */
    private String code;
    /**
     * 产品名称（实际经营组合）
     */
    private String name;
    /**
     * 水果品种编号（fruit_type.id）
     */
    private Long fruitTypeId;
    /**
     * 属性值组合（逗号分隔属性值 id，管理员手工组合）
     */
    private String attrValueIds;
    /**
     * 计量单位（如 kg）
     */
    private String unit;
    /**
     * 产品分类（FRUIT_PRODUCT_CATEGORY 字典：RAW=原料、SEMI_FINISHED=半成品、FINISHED=成品、OTHER=其他）
     */
    private String category;
    /**
     * 状态（0开启 1停用）
     *
     * 枚举 {@link TODO common_status 对应的类}
     */
    private Integer status;
    /**
     * 安全库存阈值（kg，低于此值触发低库存预警）
     */
    private BigDecimal safeStock;
    /**
     * 备注
     */
    private String remark;


}