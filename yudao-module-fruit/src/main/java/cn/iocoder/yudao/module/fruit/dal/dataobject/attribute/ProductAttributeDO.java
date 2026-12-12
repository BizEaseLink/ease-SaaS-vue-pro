package cn.iocoder.yudao.module.fruit.dal.dataobject.attribute;

import lombok.*;
import java.util.*;
import java.time.LocalDateTime;
import java.time.LocalDateTime;
import com.baomidou.mybatisplus.annotation.*;
import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;

/**
 * 产品属性定义 DO
 *
 * @author backend-dev
 */
@TableName("fruit_product_attribute")
@KeySequence("fruit_product_attribute_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProductAttributeDO extends TenantBaseDO {

    /**
     * 编号
     */
    @TableId
    private Long id;
    /**
     * 属性编码
     */
    private String code;
    /**
     * 属性名称（如 形态/规格/等级/包装）
     */
    private String name;
    /**
     * 显示顺序
     */
    private Integer sort;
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