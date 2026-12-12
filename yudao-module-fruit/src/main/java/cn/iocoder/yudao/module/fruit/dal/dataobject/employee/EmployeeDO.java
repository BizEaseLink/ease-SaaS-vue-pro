package cn.iocoder.yudao.module.fruit.dal.dataobject.employee;

import lombok.*;
import java.util.*;
import java.time.LocalDateTime;
import java.time.LocalDateTime;
import com.baomidou.mybatisplus.annotation.*;
import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;

/**
 * 员工档案（不登录） DO
 *
 * @author backend-dev
 */
@TableName("fruit_employee")
@KeySequence("fruit_employee_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EmployeeDO extends TenantBaseDO {

    /**
     * 编号
     */
    @TableId
    private Long id;
    /**
     * 员工编码
     */
    private String code;
    /**
     * 员工姓名
     */
    private String name;
    /**
     * 手机号
     */
    private String mobile;
    /**
     * 状态（0开启 1停用；停用不影响历史工资）
     *
     * 枚举 {@link TODO common_status 对应的类}
     */
    private Integer status;
    /**
     * 备注
     */
    private String remark;


}