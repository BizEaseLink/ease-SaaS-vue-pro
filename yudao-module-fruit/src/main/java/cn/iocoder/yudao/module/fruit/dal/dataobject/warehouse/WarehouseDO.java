package cn.iocoder.yudao.module.fruit.dal.dataobject.warehouse;

import lombok.*;
import java.util.*;
import java.time.LocalDateTime;
import java.time.LocalDateTime;
import com.baomidou.mybatisplus.annotation.*;
import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;

/**
 * 仓库 DO
 *
 * @author backend-dev
 */
@TableName("fruit_warehouse")
@KeySequence("fruit_warehouse_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WarehouseDO extends TenantBaseDO {

    /**
     * 编号
     */
    @TableId
    private Long id;
    /**
     * 仓库编码
     */
    private String code;
    /**
     * 仓库名称（如 成品仓/原料仓）
     */
    private String name;
    /**
     * 仓库类型（RAW=原料库、PRODUCT=产品库，FRUIT_WAREHOUSE_TYPE 字典）
     */
    private String type;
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