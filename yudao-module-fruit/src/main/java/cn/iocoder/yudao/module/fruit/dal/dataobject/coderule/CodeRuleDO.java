package cn.iocoder.yudao.module.fruit.dal.dataobject.coderule;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 编码规则 DO
 *
 * @author backend-dev
 */
@TableName("fruit_code_rule")
@KeySequence("fruit_code_rule_seq")
@Data
@EqualsAndHashCode(callSuper = true)
public class CodeRuleDO extends TenantBaseDO {

    @TableId
    private Long id;
    /** 业务类型编码（唯一） */
    private String bizType;
    /** 编码前缀 */
    private String prefix;
    /** 编码模板（yyyy/yy/mm/dd/hh 小写参数与字面量） */
    private String template;
    /** 流水号重置策略（1按日 2按月 3按年 4不更新） */
    private Integer snType;
    /** 流水号位数（1-10） */
    private Integer snLength;
    /** 当前序号（非负，FOR UPDATE 行锁保护） */
    private Integer currentSn;
    /** 上次重置周期键 */
    private String lastResetKey;
    /** 是否内置规则（不可删可改） */
    private Boolean isSystem;
    /** 状态（0开启 1停用） */
    private Integer status;
    /** 备注（规则用途说明） */
    private String remark;

}
