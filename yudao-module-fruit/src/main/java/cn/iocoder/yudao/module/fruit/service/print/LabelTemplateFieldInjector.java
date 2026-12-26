package cn.iocoder.yudao.module.fruit.service.print;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;

import java.util.Map;

/**
 * 标签模板动态字段注入器（BE-8.3）
 *
 * 将模板 JSON 中每个元素的 field 占位符替换为业务数据取值，输出注入后的数据快照。
 * 输入模板 JSON 不被修改，保证历史打印快照可复现（INV-9）。
 *
 * @author team-lead
 */
public final class LabelTemplateFieldInjector {

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    private LabelTemplateFieldInjector() {
    }

    /**
     * @return 注入后的数据快照 JSON（含源模板版本、绑定取值与已解析元素）
     */
    public static String inject(String templateSnapshot, Long templateId, Integer templateVersion,
                                Long bizId, String bizType, Map<String, Object> data) {
        try {
            JsonNode template = OBJECT_MAPPER.readTree(templateSnapshot);
            ObjectNode result = OBJECT_MAPPER.createObjectNode();
            result.put("templateId", templateId);
            result.put("templateVersion", templateVersion);
            result.put("bizType", bizType);
            if (bizId != null) {
                result.put("bizId", bizId);
            }
            ObjectNode fields = result.putObject("fields");
            ObjectNode resolved = OBJECT_MAPPER.createObjectNode();
            if (template != null && template.isObject()) {
                resolved.set("width", template.get("width"));
                resolved.set("height", template.get("height"));
                ArrayNode elements = resolved.putArray("elements");
                JsonNode sourceElements = template.get("elements");
                if (sourceElements != null && sourceElements.isArray()) {
                    for (JsonNode element : sourceElements) {
                        JsonNode fieldNode = element.get("field");
                        ObjectNode copy = element.deepCopy();
                        if (fieldNode != null && !fieldNode.isNull()) {
                            String field = fieldNode.asText();
                            Object value = data == null ? null : data.get(field);
                            if (value != null) {
                                String text = String.valueOf(value);
                                copy.put("value", text);
                                fields.put(field, text);
                            } else {
                                copy.put("value", "");
                            }
                        }
                        elements.add(copy);
                    }
                }
            }
            result.set("resolvedTemplate", resolved);
            return OBJECT_MAPPER.writeValueAsString(result);
        } catch (Exception e) {
            throw new IllegalStateException("标签模板字段注入失败：" + e.getMessage(), e);
        }
    }

}
