package cn.iocoder.yudao.module.fruit.util;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static cn.iocoder.yudao.framework.test.core.util.AssertUtils.assertServiceException;
import static cn.iocoder.yudao.module.fruit.enums.ErrorCodeConstants.UNIT_INVALID;
import static cn.iocoder.yudao.module.fruit.enums.ErrorCodeConstants.UNIT_NOT_CONVERTIBLE;
import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * {@link UnitConvertUtil} 的单元测试类
 *
 * @author backend-dev
 */
public class UnitConvertUtilTest {

    @Test
    public void testToKg_weightUnits() {
        // 重量单位：kg=1、jin=0.5、ton=1000
        assertEquals(0, new BigDecimal("100").compareTo(UnitConvertUtil.toKg(new BigDecimal("100"), "kg")));
        assertEquals(0, new BigDecimal("50").compareTo(UnitConvertUtil.toKg(new BigDecimal("100"), "jin")));
        assertEquals(0, new BigDecimal("100000").compareTo(UnitConvertUtil.toKg(new BigDecimal("100"), "ton")));
    }

    @Test
    public void testToKg_packageUnits() {
        // 包装单位：box_12_5=12.5、box_10=10、bag_20=20
        assertEquals(0, new BigDecimal("125").compareTo(UnitConvertUtil.toKg(new BigDecimal("10"), "box_12_5")));
        assertEquals(0, new BigDecimal("100").compareTo(UnitConvertUtil.toKg(new BigDecimal("10"), "box_10")));
        assertEquals(0, new BigDecimal("200").compareTo(UnitConvertUtil.toKg(new BigDecimal("10"), "bag_20")));
    }

    @Test
    public void testToKg_countUnitThrows() {
        // 计数单位不可换算（INV-28）
        assertServiceException(() -> UnitConvertUtil.toKg(new BigDecimal("10"), "piece"), UNIT_NOT_CONVERTIBLE);
        assertServiceException(() -> UnitConvertUtil.toKg(new BigDecimal("10"), "basket"), UNIT_NOT_CONVERTIBLE);
    }

    @Test
    public void testToKg_invalidUnitThrows() {
        // 未配置单位抛 UNIT_INVALID
        assertServiceException(() -> UnitConvertUtil.toKg(new BigDecimal("10"), "xxx"), UNIT_INVALID);
        assertServiceException(() -> UnitConvertUtil.toKg(new BigDecimal("10"), null), UNIT_INVALID);
    }

    @Test
    public void testToKg_nullQtyThrows() {
        assertServiceException(() -> UnitConvertUtil.toKg(null, "kg"), UNIT_INVALID);
    }

    @Test
    public void testFromKg_roundTrip() {
        // 正反换算一致（kg 基准）
        assertEquals(0, new BigDecimal("100").compareTo(UnitConvertUtil.fromKg(UnitConvertUtil.toKg(new BigDecimal("100"), "jin"), "jin")));
        assertEquals(0, new BigDecimal("10").compareTo(UnitConvertUtil.fromKg(UnitConvertUtil.toKg(new BigDecimal("10"), "box_12_5"), "box_12_5")));
    }

    @Test
    public void testToKg_negativeQty() {
        // 负数换算：符号保持、精度精确（负扣减场景口径）
        assertEquals(0, new BigDecimal("-50").compareTo(UnitConvertUtil.toKg(new BigDecimal("-100"), "jin")));
        assertEquals(0, new BigDecimal("-125").compareTo(UnitConvertUtil.toKg(new BigDecimal("-10"), "box_12_5")));
    }

    @Test
    public void testFromKg_negative() {
        // 负数反换算：fromKg 3 位 HALF_UP，符号保持
        assertEquals(0, new BigDecimal("-100").compareTo(UnitConvertUtil.fromKg(new BigDecimal("-50"), "jin")));
    }

    @Test
    public void testIsConvertible() {
        assertEquals(true, UnitConvertUtil.isConvertible("kg"));
        assertEquals(true, UnitConvertUtil.isConvertible("box_12_5"));
        assertEquals(false, UnitConvertUtil.isConvertible("piece"));
        assertEquals(false, UnitConvertUtil.isConvertible("basket"));
    }

}
