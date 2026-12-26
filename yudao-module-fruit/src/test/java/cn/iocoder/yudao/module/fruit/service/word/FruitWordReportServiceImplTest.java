package cn.iocoder.yudao.module.fruit.service.word;

import cn.iocoder.yudao.framework.security.core.service.SecurityFrameworkService;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.ByteArrayInputStream;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

/**
 * Word 检验报告服务单测（BE-8.4）：占位符填充与 INV-17 金额权限分离
 */
@ExtendWith(MockitoExtension.class)
class FruitWordReportServiceImplTest {

    @InjectMocks
    private FruitWordReportServiceImpl wordReportService;

    @Mock
    private SecurityFrameworkService securityFrameworkService;

    @Test
    void testGenerate_withAmountPermission() throws Exception {
        when(securityFrameworkService.hasPermission("fruit:cost:query-amount")).thenReturn(true);
        Map<String, Object> data = new HashMap<>();
        data.put("productName", "冻干草莓");
        data.put("batchNo", "B20261226001");
        data.put("amount", "1280.00");

        byte[] docx = wordReportService.generateInspectionReport(data);
        assertTrue(docx.length > 0);
        try (XWPFDocument doc = new XWPFDocument(new ByteArrayInputStream(docx))) {
            String allText = doc.getParagraphs().get(1).getText() + "|"
                    + doc.getTables().get(0).getRow(0).getCell(1).getText() + "|"
                    + doc.getTables().get(0).getRow(2).getCell(1).getText() + "|"
                    + doc.getTables().get(0).getRow(10).getCell(1).getText();
            assertTrue(allText.contains("冻干草莓"));
            assertTrue(allText.contains("B20261226001"));
            assertTrue(allText.contains("1280.00"));
        }
    }

    @Test
    void testGenerate_withoutAmountPermission_stripsAmount() throws Exception {
        when(securityFrameworkService.hasPermission("fruit:cost:query-amount")).thenReturn(false);
        Map<String, Object> data = new HashMap<>();
        data.put("productName", "冻干草莓");
        data.put("amount", "1280.00");

        byte[] docx = wordReportService.generateInspectionReport(data);
        try (XWPFDocument doc = new XWPFDocument(new ByteArrayInputStream(docx))) {
            String amountCell = doc.getTables().get(0).getRow(10).getCell(1).getText();
            assertEquals("", amountCell);
            assertEquals("冻干草莓", doc.getTables().get(0).getRow(0).getCell(1).getText());
        }
    }

    @Test
    void testGetTemplateFields() {
        assertTrue(wordReportService.getTemplateFields().contains("batchNo"));
        assertTrue(wordReportService.getTemplateFields().contains("amount"));
    }

}
