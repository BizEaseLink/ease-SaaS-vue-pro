package cn.iocoder.yudao.module.fruit.service.label;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 标签模板 JSON 校验单测（BE-8.2）
 */
class LabelTemplateJsonValidatorTest {

    private static final String VALID = "{\"width\":80,\"height\":90,\"elements\":["
            + "{\"type\":\"TEXT\",\"x\":5,\"y\":5,\"w\":40,\"h\":10,\"field\":\"productName\"},"
            + "{\"type\":\"BARCODE\",\"x\":5,\"y\":20,\"w\":50,\"h\":20,\"field\":\"batchNo\"},"
            + "{\"type\":\"QRCODE\",\"x\":60,\"y\":20,\"w\":15,\"h\":15,\"field\":\"orderNo\"},"
            + "{\"type\":\"TEXT\",\"x\":5,\"y\":50,\"w\":30,\"h\":8,\"text\":\"合格\"},"
            + "{\"type\":\"IMAGE\",\"x\":40,\"y\":50,\"w\":20,\"h\":20,\"src\":\"/logo.png\"}]}";

    @Test
    void testValid() {
        assertNull(LabelTemplateJsonValidator.validate(VALID));
    }

    @Test
    void testOutOfCanvasBounds() {
        String json = "{\"width\":80,\"height\":90,\"elements\":["
                + "{\"type\":\"TEXT\",\"x\":60,\"y\":5,\"w\":30,\"h\":10,\"text\":\"越界\"}]}";
        String error = LabelTemplateJsonValidator.validate(json);
        assertNotNull(error);
        assertTrue(error.contains("超出"));
    }

    @Test
    void testInvalidFieldBinding() {
        String json = "{\"width\":80,\"height\":90,\"elements\":["
                + "{\"type\":\"TEXT\",\"x\":5,\"y\":5,\"w\":40,\"h\":10,\"field\":\"secretField\"}]}";
        String error = LabelTemplateJsonValidator.validate(json);
        assertNotNull(error);
        assertTrue(error.contains("白名单"));
    }

    @Test
    void testBarcodeRequiresField() {
        String json = "{\"width\":80,\"height\":90,\"elements\":["
                + "{\"type\":\"BARCODE\",\"x\":5,\"y\":5,\"w\":40,\"h\":10,\"text\":\"无绑定\"}]}";
        String error = LabelTemplateJsonValidator.validate(json);
        assertNotNull(error);
        assertTrue(error.contains("必须绑定"));
    }

    @Test
    void testCanvasSizeLimit() {
        String json = "{\"width\":90,\"height\":90,\"elements\":[]}";
        assertNotNull(LabelTemplateJsonValidator.validate(json));
    }

    @Test
    void testInvalidSyntax() {
        assertNotNull(LabelTemplateJsonValidator.validate("{bad json"));
    }

}
