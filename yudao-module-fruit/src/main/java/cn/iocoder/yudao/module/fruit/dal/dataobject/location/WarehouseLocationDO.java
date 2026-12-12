package cn.iocoder.yudao.module.fruit.dal.dataobject.location;

import lombok.*;
import java.util.*;
import java.time.LocalDateTime;
import java.time.LocalDateTime;
import com.baomidou.mybatisplus.annotation.*;
import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;

/**
 * 库位/冰库分区 DO
 *
 * @author backend-dev
 */
@TableName("fruit_warehouse_location")
@KeySequence("fruit_warehouse_location_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WarehouseLocationDO extends TenantBaseDO {

    /**
     * 编号
     */
    @TableId
    private Long id;
    /**
     * 仓库编号（fruit_warehouse.id）
     */
    private Long warehouseId;
    /**
     * 库位编码（仓库内唯一）
     */
    private String code;
    /**
     * 库位名称（如 一号冰库 A 区）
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