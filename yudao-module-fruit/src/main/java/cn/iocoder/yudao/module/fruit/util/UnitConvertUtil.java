package cn.iocoder.yudao.module.fruit.util;

import cn.iocoder.yudao.module.fruit.enums.ErrorCodeConstants;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;

/**
 * 计量单位换算工具
 *
 * 重量/包装单位可换算为基准单位 kg，计数单位（件/筐）不可换算，避免计数单位混入重量计算。
 * 系数为稳定业务常量，字典 FRUIT_UNIT 负责单位可选性与合法性校验。
 * 新增单位时，需在此补充系数与类型。
 *
 * @author backend-dev
 */
public final class UnitConvertUtil {

    public static final String TYPE_WEIGHT = "WEIGHT";
    public static final String TYPE_PACKAGE = "PACKAGE";
    public static final String TYPE_COUNT = "COUNT";

    /** 单位 → 相对 kg 的换算系数（仅重量/包装单位有） */
    private static final Map<String, BigDecimal> FACTORS;
    /** 单位 → 类型 */
    private static final Map<String, String> TYPES;

    static {
        Map<String, BigDecimal> factors = new HashMap<>();
        Map<String, String> types = new HashMap<>();
        // 重量单位
        factors.put("kg", new BigDecimal("1"));
        types.put("kg", TYPE_WEIGHT);
        factors.put("jin", new BigDecimal("0.5"));
        types.put("jin", TYPE_WEIGHT);
        factors.put("ton", new BigDecimal("1000"));
        types.put("ton", TYPE_WEIGHT);
        // 包装单位（每个具体规格独立 value，带固定克重；label 展示给人，value 参与换算与存储）
        factors.put("box_12_5", new BigDecimal("12.5"));
        types.put("box_12_5", TYPE_PACKAGE);
        factors.put("box_10", new BigDecimal("10"));
        types.put("box_10", TYPE_PACKAGE);
        factors.put("bag_20", new BigDecimal("20"));
        types.put("bag_20", TYPE_PACKAGE);
        // 计数单位（不可换算）
        types.put("piece", TYPE_COUNT);
        types.put("basket", TYPE_COUNT);
        FACTORS = Collections.unmodifiableMap(factors);
        TYPES = Collections.unmodifiableMap(types);
    }

    private UnitConvertUtil() {
    }

    /**
     * 获取单位类型（WEIGHT/PACKAGE/COUNT），单位未配置则抛 UNIT_INVALID
     */
    public static String getType(String unit) {
        String type = TYPES.get(unit);
        if (type == null) {
            throw exception(ErrorCodeConstants.UNIT_INVALID);
        }
        return type;
    }

    /**
     * 是否可换算为重量（重量/包装单位可，计数单位不可）
     */
    public static boolean isConvertible(String unit) {
        return !TYPE_COUNT.equals(getType(unit));
    }

    /**
     * 数量按单位换算为 kg（基准单位）。计数单位抛 UNIT_NOT_CONVERTIBLE。
     */
    public static BigDecimal toKg(BigDecimal qty, String unit) {
        if (qty == null) {
            throw exception(ErrorCodeConstants.UNIT_INVALID);
        }
        if (!isConvertible(unit)) {
            throw exception(ErrorCodeConstants.UNIT_NOT_CONVERTIBLE);
        }
        return qty.multiply(FACTORS.get(unit));
    }

    /**
     * kg（基准单位）按单位换算回展示值。计数单位抛 UNIT_NOT_CONVERTIBLE。
     */
    public static BigDecimal fromKg(BigDecimal kg, String unit) {
        if (kg == null) {
            throw exception(ErrorCodeConstants.UNIT_INVALID);
        }
        if (!isConvertible(unit)) {
            throw exception(ErrorCodeConstants.UNIT_NOT_CONVERTIBLE);
        }
        return kg.divide(FACTORS.get(unit), 3, RoundingMode.HALF_UP);
    }
}
