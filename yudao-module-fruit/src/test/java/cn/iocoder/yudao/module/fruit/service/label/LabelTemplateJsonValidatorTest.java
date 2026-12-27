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
    void testBarcodeRequiresFieldOrFixedValue() {
        String json = "{\"width\":80,\"height\":90,\"elements\":["
                + "{\"type\":\"BARCODE\",\"x\":5,\"y\":5,\"w\":40,\"h\":10,\"text\":\"无绑定\"}]}";
        String error = LabelTemplateJsonValidator.validate(json);
        assertNotNull(error);
        assertTrue(error.contains("须绑定字段或提供固定内容"));

        String fixedJson = "{\"width\":80,\"height\":90,\"elements\":["
                + "{\"type\":\"BARCODE\",\"x\":5,\"y\":5,\"w\":40,\"h\":10,\"value\":\"FIXED-CODE-001\"}]}";
        assertNull(LabelTemplateJsonValidator.validate(fixedJson));
    }

    @Test
    void testCanvasSizeLimit() {
        String json = "{\"width\":301,\"height\":90,\"elements\":[]}";
        assertNotNull(LabelTemplateJsonValidator.validate(json));
    }

    @Test
    void testCustomCanvasSize() {
        String json = "{\"width\":100,\"height\":150,\"elements\":["
                + "{\"type\":\"TEXT\",\"x\":5,\"y\":5,\"w\":40,\"h\":10,\"text\":\"大标签\"}]}";
        assertNull(LabelTemplateJsonValidator.validate(json));
    }

    @Test
    void testInvalidSyntax() {
        assertNotNull(LabelTemplateJsonValidator.validate("{bad json"));
    }

    @Test
    void testShapesRotationFlipAndEmbeddedImage() {
        String json = "{\"width\":80,\"height\":90,\"elements\":["
                + "{\"type\":\"LINE\",\"x\":5,\"y\":5,\"w\":40,\"h\":0.5,\"rotation\":90,\"flipH\":true,\"strokeWidth\":1},"
                + "{\"type\":\"RECT\",\"x\":5,\"y\":10,\"w\":30,\"h\":15,\"rotation\":180,\"flipV\":true},"
                + "{\"type\":\"ELLIPSE\",\"x\":40,\"y\":10,\"w\":20,\"h\":20},"
                + "{\"type\":\"IMAGE\",\"x\":5,\"y\":40,\"w\":20,\"h\":20,\"src\":\"data:image/png;base64,iVBORw0KGgo=\"}]}";
        assertNull(LabelTemplateJsonValidator.validate(json));
    }

    @Test
    void testInvalidRotationAndImageProtocol() {
        String badRotation = "{\"width\":80,\"height\":90,\"elements\":["
                + "{\"type\":\"TEXT\",\"x\":5,\"y\":5,\"w\":40,\"h\":10,\"text\":\"A\",\"rotation\":400}]}";
        assertTrue(LabelTemplateJsonValidator.validate(badRotation).contains("rotation"));

        String badSrc = "{\"width\":80,\"height\":90,\"elements\":["
                + "{\"type\":\"IMAGE\",\"x\":5,\"y\":5,\"w\":20,\"h\":20,\"src\":\"javascript:alert(1)\"}]}";
        assertTrue(LabelTemplateJsonValidator.validate(badSrc).contains("协议"));
    }

    @Test
    void testBizTypeAllowedFields() {
        assertTrue(LabelTemplateJsonValidator.isValidBizType("RAW_RECEIPT"));
        assertTrue(LabelTemplateJsonValidator.isValidBizType(null));
        assertFalse(LabelTemplateJsonValidator.isValidBizType("UNKNOWN_TYPE"));
        assertTrue(LabelTemplateJsonValidator.getAllowedFields("RAW_RECEIPT").contains("receiptNo"));
        assertTrue(LabelTemplateJsonValidator.getAllowedFields("RAW_RECEIPT").contains("item.productName"));
        assertTrue(LabelTemplateJsonValidator.getAllowedFields("RAW_RECEIPT").contains("item.acceptedWeight"));
        assertFalse(LabelTemplateJsonValidator.getAllowedFields("RAW_RECEIPT").contains("orderNo"));
        assertTrue(LabelTemplateJsonValidator.getAllowedFields("SALES_ORDER").contains("orderNo"));
        assertTrue(LabelTemplateJsonValidator.getAllowedFields("SALES_DELIVERY").contains("deliveryTime"));
        assertTrue(LabelTemplateJsonValidator.getAllowedFields("SALES_DELIVERY").contains("item.productName"));
        assertTrue(LabelTemplateJsonValidator.getAllowedFields("SALES_DELIVERY").contains("item.quantity"));
        assertTrue(LabelTemplateJsonValidator.getAllowedFields("SALES_DELIVERY").contains("orderNo"));

        String receiptJson = "{\"width\":80,\"height\":90,\"elements\":["
                + "{\"type\":\"TEXT\",\"x\":5,\"y\":5,\"w\":40,\"h\":10,\"field\":\"receiptNo\"}]}";
        assertNull(LabelTemplateJsonValidator.validate(receiptJson, "RAW_RECEIPT"));
        String error = LabelTemplateJsonValidator.validate(receiptJson, "SALES_ORDER");
        assertNotNull(error);
        assertTrue(error.contains("白名单"));
    }

    @Test
    void testManualFormFields() {
        String json = "{\"width\":80,\"height\":90,"
                + "\"manualFields\":["
                + "{\"id\":\"mf_1\",\"label\":\"质检结果\",\"control\":\"input\"},"
                + "{\"id\":\"mf_2\",\"label\":\"检验时段\",\"control\":\"timerange\"},"
                + "{\"id\":\"mf_3\",\"label\":\"等级\",\"control\":\"select\",\"options\":[\"A\",\"B\"]}],"
                + "\"elements\":["
                + "{\"type\":\"TEXT\",\"x\":5,\"y\":5,\"w\":40,\"h\":10,\"field\":\"form:mf_1\"},"
                + "{\"type\":\"TEXT\",\"x\":5,\"y\":20,\"w\":40,\"h\":10,\"field\":\"form:mf_2\"},"
                + "{\"type\":\"TEXT\",\"x\":5,\"y\":35,\"w\":40,\"h\":10,\"field\":\"form:mf_3\"}]}";
        assertNull(LabelTemplateJsonValidator.validate(json, "RAW_RECEIPT"));

        String unknownId = "{\"width\":80,\"height\":90,\"elements\":["
                + "{\"type\":\"TEXT\",\"x\":5,\"y\":5,\"w\":40,\"h\":10,\"field\":\"form:mf_unknown\"}]}";
        assertTrue(LabelTemplateJsonValidator.validate(unknownId).contains("白名单"));

        String badControl = "{\"width\":80,\"height\":90,"
                + "\"manualFields\":[{\"id\":\"mf_1\",\"label\":\"测试\",\"control\":\"unknown\"}],\"elements\":[]}";
        assertTrue(LabelTemplateJsonValidator.validate(badControl).contains("control 非法"));

        String badLabel = "{\"width\":80,\"height\":90,"
                + "\"manualFields\":[{\"id\":\"mf_1\",\"label\":\"\",\"control\":\"input\"}],\"elements\":[]}";
        assertTrue(LabelTemplateJsonValidator.validate(badLabel).contains("label"));
    }

    @Test
    void testFormElementWithSeparateFontSizes() {
        String json = "{\"width\":80,\"height\":90,"
                + "\"manualFields\":[{\"id\":\"mf_1\",\"label\":\"质检结果\",\"control\":\"input\"}],"
                + "\"elements\":[{\"type\":\"FORM\",\"x\":5,\"y\":5,\"w\":48,\"h\":10,"
                + "\"field\":\"form:mf_1\",\"labelFontSize\":12,\"fontSize\":9}]}";
        assertNull(LabelTemplateJsonValidator.validate(json, "RAW_RECEIPT"));

        String unbound = "{\"width\":80,\"height\":90,\"elements\":["
                + "{\"type\":\"FORM\",\"x\":5,\"y\":5,\"w\":48,\"h\":10,\"labelFontSize\":12}]}";
        assertTrue(LabelTemplateJsonValidator.validate(unbound).contains("必须绑定手动表单字段"));

        String badSize = "{\"width\":80,\"height\":90,"
                + "\"manualFields\":[{\"id\":\"mf_1\",\"label\":\"质检结果\",\"control\":\"input\"}],"
                + "\"elements\":[{\"type\":\"FORM\",\"x\":5,\"y\":5,\"w\":48,\"h\":10,"
                + "\"field\":\"form:mf_1\",\"labelFontSize\":40}]}";
        assertTrue(LabelTemplateJsonValidator.validate(badSize).contains("labelFontSize"));
    }

}
