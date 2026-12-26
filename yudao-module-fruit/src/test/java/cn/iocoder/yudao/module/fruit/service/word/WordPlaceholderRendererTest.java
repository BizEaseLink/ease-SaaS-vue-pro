package cn.iocoder.yudao.module.fruit.service.word;

import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;
import org.apache.poi.xwpf.usermodel.XWPFTable;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Word 占位符渲染单测（BE-8.4）
 */
class WordPlaceholderRendererTest {

    @Test
    void testRender_replacesSplitRunAndTablePlaceholders() throws Exception {
        XWPFDocument doc = new XWPFDocument();
        XWPFParagraph paragraph = doc.createParagraph();
        paragraph.createRun().setText("批次：{{batch");
        paragraph.createRun().setText("No}} 日期：{{reportDate}}");
        XWPFTable table = doc.createTable(1, 1);
        table.getRow(0).getCell(0).setText("产品：{{productName}} 金额：{{amount}}");

        Map<String, String> fields = new HashMap<>();
        fields.put("batchNo", "B20261226001");
        fields.put("reportDate", "2026-12-26");
        fields.put("productName", "冻干草莓");
        fields.put("amount", "");

        byte[] result = WordPlaceholderRenderer.render(doc, fields);
        doc.close();

        try (XWPFDocument rendered = new XWPFDocument(new ByteArrayInputStream(result))) {
            assertEquals("批次：B20261226001 日期：2026-12-26", rendered.getParagraphs().get(0).getText());
            assertEquals("产品：冻干草莓 金额：", rendered.getTables().get(0).getRow(0).getCell(0).getText());
        }
    }

}
