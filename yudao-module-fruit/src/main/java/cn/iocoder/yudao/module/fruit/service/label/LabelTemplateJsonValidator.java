package cn.iocoder.yudao.module.fruit.service.label;

import cn.hutool.core.util.StrUtil;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

/**
 * 标签模板 JSON 校验器（BE-8.2）
 *
 * 约定 80×90mm 热敏标签画布，元素坐标/尺寸单位 mm；支持文字、图片、条码、二维码，
 * 动态字段绑定仅限白名单，避免打印时注入非法字段。
 *
 * @author team-lead
 */
public final class LabelTemplateJsonValidator {

    public static final BigDecimal MAX_WIDTH_MM = new BigDecimal("80");
    public static final BigDecimal MAX_HEIGHT_MM = new BigDecimal("90");
    private static final int MAX_ELEMENTS = 100;
    private static final Set<String> ELEMENT_TYPES = new HashSet<>(Arrays.asList("TEXT", "IMAGE", "BARCODE", "QRCODE"));
    private static final Set<String> ALLOWED_FIELDS = Collections.unmodifiableSet(new HashSet<>(Arrays.asList(
            "productName", "productSku", "batchNo", "productionDate", "expiryDate",
            "weight", "unit", "warehouseName", "supplierName", "receiptNo",
            "deliveryNo", "orderNo", "operator", "printTime", "remark")));
    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    private LabelTemplateJsonValidator() {
    }

    public static Set<String> getAllowedFields() {
        return ALLOWED_FIELDS;
    }

    /**
     * @return 校验失败原因；合法时返回 null
     */
    public static String validate(String json) {
        if (StrUtil.isBlank(json)) {
            return "模板 JSON 不能为空";
        }
        JsonNode root;
        try {
            root = OBJECT_MAPPER.readTree(json);
        } catch (Exception e) {
            return "JSON 语法错误：" + e.getMessage();
        }
        if (root == null || !root.isObject()) {
            return "根节点必须是 JSON 对象";
        }
        BigDecimal width = decimal(root, "width");
        BigDecimal height = decimal(root, "height");
        if (width == null || height == null) {
            return "缺少 width / height 数值";
        }
        if (width.compareTo(BigDecimal.ZERO) <= 0 || width.compareTo(MAX_WIDTH_MM) > 0
                || height.compareTo(BigDecimal.ZERO) <= 0 || height.compareTo(MAX_HEIGHT_MM) > 0) {
            return "画布尺寸须在 0 < width <= 80mm、0 < height <= 90mm 范围内";
        }
        JsonNode elements = root.get("elements");
        if (elements == null || !elements.isArray()) {
            return "缺少 elements 数组";
        }
        if (elements.size() > MAX_ELEMENTS) {
            return "元素数量超过上限 " + MAX_ELEMENTS;
        }
        for (int i = 0; i < elements.size(); i++) {
            String err = validateElement(elements.get(i), i, width, height);
            if (err != null) {
                return err;
            }
        }
        return null;
    }

    private static String validateElement(JsonNode el, int index, BigDecimal width, BigDecimal height) {
        String prefix = "第 " + (index + 1) + " 个元素";
        if (el == null || !el.isObject()) {
            return prefix + " 必须是 JSON 对象";
        }
        String type = text(el, "type");
        if (!ELEMENT_TYPES.contains(type)) {
            return prefix + " 类型非法（仅支持 TEXT / IMAGE / BARCODE / QRCODE）";
        }
        BigDecimal x = decimal(el, "x");
        BigDecimal y = decimal(el, "y");
        BigDecimal w = decimal(el, "w");
        BigDecimal h = decimal(el, "h");
        if (x == null || y == null || w == null || h == null) {
            return prefix + " 缺少 x / y / w / h 数值";
        }
        if (x.signum() < 0 || y.signum() < 0 || w.compareTo(BigDecimal.ZERO) <= 0 || h.compareTo(BigDecimal.ZERO) <= 0) {
            return prefix + " 坐标/尺寸非法（x、y 须 >= 0，w、h 须 > 0）";
        }
        if (x.add(w).compareTo(width) > 0 || y.add(h).compareTo(height) > 0) {
            return prefix + " 超出 80×90mm 画布边界";
        }
        String field = text(el, "field");
        if (StrUtil.isNotBlank(field) && !ALLOWED_FIELDS.contains(field)) {
            return prefix + " 绑定字段不在白名单：" + field;
        }
        if (("BARCODE".equals(type) || "QRCODE".equals(type)) && StrUtil.isBlank(field)) {
            return prefix + " 条码/二维码必须绑定动态字段";
        }
        if ("TEXT".equals(type) && StrUtil.isBlank(field) && StrUtil.isBlank(text(el, "text"))) {
            return prefix + " 文字元素须提供固定文本或绑定字段";
        }
        if ("IMAGE".equals(type) && StrUtil.isBlank(field) && StrUtil.isBlank(text(el, "src"))) {
            return prefix + " 图片元素须提供 src 或绑定字段";
        }
        return null;
    }

    private static BigDecimal decimal(JsonNode node, String key) {
        JsonNode value = node.get(key);
        if (value == null || value.isNull() || !value.isNumber()) {
            return null;
        }
        return value.decimalValue();
    }

    private static String text(JsonNode node, String key) {
        JsonNode value = node.get(key);
        return value == null || value.isNull() ? null : value.asText();
    }

}
