package cn.iocoder.yudao.module.fruit.service.print;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 标签模板动态字段注入单测（BE-8.3）
 */
class LabelTemplateFieldInjectorTest {

    private static final String TEMPLATE = "{\"width\":80,\"height\":90,\"elements\":["
            + "{\"type\":\"TEXT\",\"x\":5,\"y\":5,\"w\":40,\"h\":10,\"field\":\"productName\"},"
            + "{\"type\":\"BARCODE\",\"x\":5,\"y\":20,\"w\":50,\"h\":20,\"field\":\"batchNo\"},"
            + "{\"type\":\"TEXT\",\"x\":5,\"y\":50,\"w\":30,\"h\":8,\"text\":\"合格\"}]}";

    @Test
    void testInject_boundAndFixedElements() throws Exception {
        Map<String, Object> data = new HashMap<>();
        data.put("productName", "冻干草莓");
        data.put("batchNo", "B20261226001");

        String snapshot = LabelTemplateFieldInjector.inject(TEMPLATE, 7L, 2, 1001L, "LABEL", data);
        JsonNode root = new ObjectMapper().readTree(snapshot);

        assertEquals(7L, root.get("templateId").asLong());
        assertEquals(2, root.get("templateVersion").asInt());
        assertEquals(1001L, root.get("bizId").asLong());
        assertEquals("冻干草莓", root.get("fields").get("productName").asText());
        assertEquals("B20261226001", root.get("fields").get("batchNo").asText());
        JsonNode elements = root.get("resolvedTemplate").get("elements");
        assertEquals("冻干草莓", elements.get(0).get("value").asText());
        assertEquals("B20261226001", elements.get(1).get("value").asText());
        assertFalse(elements.get(2).has("value"));
    }

    @Test
    void testInject_missingFieldBecomesEmpty() throws Exception {
        String snapshot = LabelTemplateFieldInjector.inject(TEMPLATE, 7L, 1, null, "LABEL", null);
        JsonNode elements = new ObjectMapper().readTree(snapshot).get("resolvedTemplate").get("elements");
        assertEquals("", elements.get(0).get("value").asText());
    }

}
