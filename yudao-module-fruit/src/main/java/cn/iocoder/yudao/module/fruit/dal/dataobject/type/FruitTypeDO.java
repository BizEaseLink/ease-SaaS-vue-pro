package cn.iocoder.yudao.module.fruit.dal.dataobject.type;

import lombok.*;
import java.util.*;
import java.time.LocalDateTime;
import java.time.LocalDateTime;
import com.baomidou.mybatisplus.annotation.*;
import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;

/**
 * 水果品种 DO
 *
 * @author backend-dev
 */
@TableName("fruit_type")
@KeySequence("fruit_type_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FruitTypeDO extends TenantBaseDO {

    /**
     * 编号
     */
    @TableId
    private Long id;
    /**
     * 品种编码
     */
    private String code;
    /**
     * 品种名称（如 菠萝/芒果）
     */
    private String name;
    /**
     * 批次推荐间隔天数（自然日，INV-12 可配置）
     */
    private Integer batchIntervalDays;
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