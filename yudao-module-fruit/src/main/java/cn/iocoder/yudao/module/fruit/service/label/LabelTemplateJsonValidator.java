package cn.iocoder.yudao.module.fruit.service.label;

import cn.hutool.core.util.StrUtil;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 标签模板 JSON 校验器（BE-8.2）
 *
 * 默认 80×90mm 热敏标签画布，可选其它尺寸（上限 300×300mm），元素坐标/尺寸单位 mm；支持文字、图片、条码、二维码，
 * 动态字段绑定仅限对应单据类型的字段白名单，避免打印时注入非法字段。
 *
 * @author team-lead
 */
public final class LabelTemplateJsonValidator {

    public static final BigDecimal MAX_WIDTH_MM = new BigDecimal("300");
    public static final BigDecimal MAX_HEIGHT_MM = new BigDecimal("300");
    private static final int MAX_ELEMENTS = 100;
    private static final int MAX_MANUAL_FIELDS = 20;
    /** 手动表单字段绑定前缀，元素 field 形如 form:mf_xxx */
    public static final String MANUAL_FIELD_PREFIX = "form:";
    private static final Set<String> MANUAL_CONTROL_TYPES = new HashSet<>(Arrays.asList(
            "input", "textarea", "number", "date", "datetime", "time",
            "daterange", "datetimerange", "timerange", "select"));
    /** base64 图片上限约 2MB（JSON 字符数约 2.8M） */
    private static final int MAX_IMAGE_DATA_URL_LENGTH = 3_000_000;
    private static final Set<String> ELEMENT_TYPES = new HashSet<>(
            Arrays.asList("TEXT", "IMAGE", "BARCODE", "QRCODE", "LINE", "RECT", "ELLIPSE", "FORM"));

    private static final List<String> COMMON_FIELDS = Arrays.asList("operator", "printTime", "remark");
    private static final Map<String, List<String>> BIZ_TYPE_FIELD_MAP = new HashMap<>();

    static {
        // 原料验收单真实表字段（主表 fruit_raw_material_receipt + 明细 fruit_raw_material_receipt_item + 详情装配名称）
        // 末尾为历史模板兼容字段，设计器不再展示
        BIZ_TYPE_FIELD_MAP.put("RAW_RECEIPT", Arrays.asList(
                "receiptNo", "supplierName", "receiptDate", "status",
                "totalSupplierWeight", "totalDeductionWeight", "totalAcceptedWeight", "totalAmount", "remark", "createTime",
                "item.fruitTypeName", "item.productName", "item.supplierWeight", "item.deductionRate",
                "item.deductionWeight", "item.acceptedWeight", "item.deductionReason",
                "item.unitPrice", "item.settlementAmount", "item.remark",
                "warehouseName", "productName", "productSku", "productionDate", "batchNo", "weight", "unit"));
        BIZ_TYPE_FIELD_MAP.put("PRODUCTION_RECORD", Arrays.asList(
                "recordNo", "productName", "productSku", "batchNo", "productionDate", "weight", "unit"));
        BIZ_TYPE_FIELD_MAP.put("PRODUCT_INBOUND", Arrays.asList(
                "inboundNo", "productName", "productSku", "batchNo", "productionDate", "expiryDate",
                "weight", "unit", "warehouseName"));
        BIZ_TYPE_FIELD_MAP.put("PRODUCT_OUTBOUND", Arrays.asList(
                "outboundNo", "productName", "productSku", "batchNo", "productionDate", "expiryDate",
                "weight", "unit", "warehouseName"));
        // 发货单真实表字段（主表 fruit_sales_delivery + 明细 fruit_sales_delivery_item + 详情装配名称）
        // 末尾为历史模板兼容字段，设计器不再展示
        BIZ_TYPE_FIELD_MAP.put("SALES_DELIVERY", Arrays.asList(
                "deliveryNo", "customerName", "warehouseName", "deliveryTime", "totalAmount",
                "status", "confirmUser", "confirmTime", "cancelReason", "remark", "createTime",
                "item.productName", "item.quantity", "item.unitPrice", "item.amount", "item.batchId",
                "orderNo", "productName", "productSku", "batchNo", "productionDate", "expiryDate",
                "weight", "unit"));
        BIZ_TYPE_FIELD_MAP.put("SALES_ORDER", Arrays.asList(
                "orderNo", "customerName", "productName", "productSku", "batchNo", "weight", "unit"));
    }

    private static final Map<String, Set<String>> BIZ_TYPE_ALLOWED_FIELDS = new HashMap<>();
    private static final Set<String> ALLOWED_FIELDS = new HashSet<>();

    static {
        Set<String> all = new HashSet<>(COMMON_FIELDS);
        for (Map.Entry<String, List<String>> entry : BIZ_TYPE_FIELD_MAP.entrySet()) {
            Set<String> fields = new HashSet<>(entry.getValue());
            fields.addAll(COMMON_FIELDS);
            BIZ_TYPE_ALLOWED_FIELDS.put(entry.getKey(), Collections.unmodifiableSet(fields));
            all.addAll(fields);
        }
        ALLOWED_FIELDS.addAll(all);
    }

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    private LabelTemplateJsonValidator() {
    }

    /** 全部白名单字段（兼容未绑定单据类型的通用模板） */
    public static Set<String> getAllowedFields() {
        return Collections.unmodifiableSet(ALLOWED_FIELDS);
    }

    /** 指定单据类型可用字段；bizType 为空时返回全量白名单 */
    public static Set<String> getAllowedFields(String bizType) {
        return StrUtil.isBlank(bizType) ? getAllowedFields()
                : BIZ_TYPE_ALLOWED_FIELDS.getOrDefault(bizType, Collections.emptySet());
    }

    public static Set<String> getBizTypes() {
        return Collections.unmodifiableSet(BIZ_TYPE_FIELD_MAP.keySet());
    }

    public static boolean isValidBizType(String bizType) {
        return StrUtil.isBlank(bizType) || BIZ_TYPE_FIELD_MAP.containsKey(bizType);
    }

    /**
     * @return 校验失败原因；合法时返回 null
     */
    public static String validate(String json) {
        return validate(json, null);
    }

    /**
     * 按单据类型校验模板 JSON（动态字段须在该单据类型可用字段内）
     *
     * @return 校验失败原因；合法时返回 null
     */
    public static String validate(String json, String bizType) {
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
            return "画布尺寸须在 0 < width <= " + MAX_WIDTH_MM + "mm、0 < height <= " + MAX_HEIGHT_MM + "mm 范围内";
        }
        JsonNode elements = root.get("elements");
        if (elements == null || !elements.isArray()) {
            return "缺少 elements 数组";
        }
        if (elements.size() > MAX_ELEMENTS) {
            return "元素数量超过上限 " + MAX_ELEMENTS;
        }
        Set<String> allowedFields = new HashSet<>(getAllowedFields(bizType));
        String manualErr = collectManualFields(root, allowedFields);
        if (manualErr != null) {
            return manualErr;
        }
        for (int i = 0; i < elements.size(); i++) {
            String err = validateElement(elements.get(i), i, width, height, allowedFields);
            if (err != null) {
                return err;
            }
        }
        return null;
    }

    /** 校验自定义表单字段定义，并将其 form:<id> 绑定键加入允许字段集合 */
    private static String collectManualFields(JsonNode root, Set<String> allowedFields) {
        JsonNode manualFields = root.get("manualFields");
        if (manualFields == null || manualFields.isNull()) {
            return null;
        }
        if (!manualFields.isArray()) {
            return "manualFields 必须是数组";
        }
        if (manualFields.size() > MAX_MANUAL_FIELDS) {
            return "自定义表单字段数量超过上限 " + MAX_MANUAL_FIELDS;
        }
        Set<String> ids = new HashSet<>();
        for (int i = 0; i < manualFields.size(); i++) {
            String prefix = "第 " + (i + 1) + " 个自定义表单字段";
            JsonNode mf = manualFields.get(i);
            if (mf == null || !mf.isObject()) {
                return prefix + " 必须是 JSON 对象";
            }
            String id = text(mf, "id");
            if (StrUtil.isBlank(id) || !id.matches("[A-Za-z0-9_-]{1,40}")) {
                return prefix + " id 须为 1~40 位字母/数字/下划线/短横线";
            }
            if (!ids.add(id)) {
                return prefix + " id 重复：" + id;
            }
            String label = text(mf, "label");
            if (StrUtil.isBlank(label) || label.length() > 50) {
                return prefix + " label 须为 1~50 个字符";
            }
            String control = text(mf, "control");
            if (!MANUAL_CONTROL_TYPES.contains(control)) {
                return prefix + " control 非法：" + control;
            }
            JsonNode options = mf.get("options");
            if (options != null && !options.isNull()) {
                if (!options.isArray() || options.size() > 50) {
                    return prefix + " options 须为不超过 50 项的数组";
                }
                for (JsonNode opt : options) {
                    if (opt == null || !opt.isTextual() || opt.asText().length() > 100) {
                        return prefix + " options 项须为不超过 100 字符的字符串";
                    }
                }
            }
            allowedFields.add(MANUAL_FIELD_PREFIX + id);
        }
        return null;
    }

    private static String validateElement(JsonNode el, int index, BigDecimal width, BigDecimal height,
                                          Set<String> allowedFields) {
        String prefix = "第 " + (index + 1) + " 个元素";
        if (el == null || !el.isObject()) {
            return prefix + " 必须是 JSON 对象";
        }
        String type = text(el, "type");
        if (!ELEMENT_TYPES.contains(type)) {
            return prefix + " 类型非法（仅支持 TEXT / IMAGE / BARCODE / QRCODE / LINE / RECT / ELLIPSE / FORM）";
        }
        for (String sizeKey : new String[]{"fontSize", "labelFontSize"}) {
            JsonNode size = el.get(sizeKey);
            if (size != null && !size.isNull()) {
                if (!size.isNumber() || size.decimalValue().compareTo(new BigDecimal("6")) < 0
                        || size.decimalValue().compareTo(new BigDecimal("32")) > 0) {
                    return prefix + " " + sizeKey + " 须在 6~32 之间";
                }
            }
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
            return prefix + " 超出画布边界";
        }
        String field = text(el, "field");
        if (StrUtil.isNotBlank(field) && !allowedFields.contains(field)) {
            return prefix + " 绑定字段不在当前单据类型可用字段白名单：" + field;
        }
        if (("BARCODE".equals(type) || "QRCODE".equals(type)) && StrUtil.isBlank(field)
                && StrUtil.isBlank(text(el, "value"))) {
            return prefix + " 条码/二维码须绑定字段或提供固定内容";
        }
        if ("FORM".equals(type) && (StrUtil.isBlank(field) || !field.startsWith(MANUAL_FIELD_PREFIX))) {
            return prefix + " 表单元素必须绑定手动表单字段";
        }
        if ("TEXT".equals(type) && StrUtil.isBlank(field) && StrUtil.isBlank(text(el, "text"))) {
            return prefix + " 文字元素须提供固定文本或绑定字段";
        }
        if ("IMAGE".equals(type) && StrUtil.isBlank(field) && StrUtil.isBlank(text(el, "src"))) {
            return prefix + " 图片元素须提供 src 或绑定字段";
        }
        // 旋转 / 翻转 / 线宽（可选）
        JsonNode rotation = el.get("rotation");
        if (rotation != null && !rotation.isNull()) {
            if (!rotation.isNumber()) {
                return prefix + " rotation 须为数值";
            }
            BigDecimal deg = rotation.decimalValue();
            if (deg.compareTo(BigDecimal.ZERO) < 0 || deg.compareTo(new BigDecimal("360")) > 0) {
                return prefix + " rotation 须在 0~360 之间";
            }
        }
        for (String flipKey : new String[]{"flipH", "flipV"}) {
            JsonNode flip = el.get(flipKey);
            if (flip != null && !flip.isNull() && !flip.isBoolean()) {
                return prefix + " " + flipKey + " 须为布尔值";
            }
        }
        JsonNode strokeWidth = el.get("strokeWidth");
        if (strokeWidth != null && !strokeWidth.isNull()) {
            if (!strokeWidth.isNumber() || strokeWidth.decimalValue().compareTo(BigDecimal.ZERO) <= 0
                    || strokeWidth.decimalValue().compareTo(new BigDecimal("5")) > 0) {
                return prefix + " strokeWidth 须在 0~5 之间";
            }
        }
        // 图片地址：允许站内相对路径、http(s) 与用户本地选择的 data:image base64（<= 2MB）
        String src = text(el, "src");
        if (StrUtil.isNotBlank(src)) {
            if (src.startsWith("data:")) {
                if (!src.startsWith("data:image/") || !src.contains(";base64,")) {
                    return prefix + " 内嵌图片仅支持 data:image base64";
                }
                if (src.length() > MAX_IMAGE_DATA_URL_LENGTH) {
                    return prefix + " 内嵌图片超过 2MB 上限";
                }
            } else if (src.contains(":") && !src.startsWith("http://") && !src.startsWith("https://")) {
                return prefix + " 图片地址协议不支持";
            }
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
