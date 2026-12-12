package cn.iocoder.yudao.module.fruit.enums.coderule;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 编码规则流水号重置策略
 *
 * @author backend-dev
 */
@Getter
@AllArgsConstructor
public enum CodeRuleSnTypeEnum {

    /** 按日重置 */
    DAY(1, "按日", "yyyymmdd"),
    /** 按月重置 */
    MONTH(2, "按月", "yyyymm"),
    /** 按年重置 */
    YEAR(3, "按年", "yyyy"),
    /** 不更新（永不重置） */
    NEVER(4, "不更新", "");

    private final Integer type;
    private final String name;
    /** 周期键格式（与模板参数同语义，小写） */
    private final String resetKeyPattern;

}
