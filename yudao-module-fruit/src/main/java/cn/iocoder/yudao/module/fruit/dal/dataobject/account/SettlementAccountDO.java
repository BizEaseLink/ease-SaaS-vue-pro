package cn.iocoder.yudao.module.fruit.dal.dataobject.account;

import lombok.*;
import java.util.*;
import java.time.LocalDateTime;
import java.time.LocalDateTime;
import com.baomidou.mybatisplus.annotation.*;
import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;

/**
 * 收付款结算账户 DO
 *
 * @author backend-dev
 */
@TableName("fruit_settlement_account")
@KeySequence("fruit_settlement_account_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SettlementAccountDO extends TenantBaseDO {

    /**
     * 编号
     */
    @TableId
    private Long id;
    /**
     * 账户编码
     */
    private String code;
    /**
     * 账户名称（如 现金/微信/工行尾号1234）
     */
    private String name;
    /**
     * 账号/卡号（可空）
     */
    private String accountNo;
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