package cn.iocoder.yudao.module.fruit.service.word;

import org.apache.poi.xwpf.usermodel.*;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Word 占位符渲染器（BE-8.4 / POI-OOXML XWPF）
 *
 * 约定占位符格式 {{field}}，支持正文段落、表格单元格、页眉页脚；
 * 跨 run 拆分的占位符按段落合并后替换，保留段落首个 run 的样式。
 *
 * @author team-lead
 */
public final class WordPlaceholderRenderer {

    private static final Pattern PLACEHOLDER = Pattern.compile("\\{\\{([a-zA-Z0-9_]+)\\}\\}");

    private WordPlaceholderRenderer() {
    }

    public static byte[] render(XWPFDocument document, Map<String, String> fields) {
        try {
            for (XWPFParagraph paragraph : document.getParagraphs()) {
                replaceInParagraph(paragraph, fields);
            }
            for (XWPFTable table : document.getTables()) {
                for (XWPFTableRow row : table.getRows()) {
                    for (XWPFTableCell cell : row.getTableCells()) {
                        for (XWPFParagraph paragraph : cell.getParagraphs()) {
                            replaceInParagraph(paragraph, fields);
                        }
                    }
                }
            }
            for (XWPFHeader header : document.getHeaderList()) {
                for (XWPFParagraph paragraph : header.getParagraphs()) {
                    replaceInParagraph(paragraph, fields);
                }
            }
            for (XWPFFooter footer : document.getFooterList()) {
                for (XWPFParagraph paragraph : footer.getParagraphs()) {
                    replaceInParagraph(paragraph, fields);
                }
            }
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            document.write(out);
            return out.toByteArray();
        } catch (IOException e) {
            throw new UncheckedIOException("渲染 Word 检验报告失败", e);
        }
    }

    private static void replaceInParagraph(XWPFParagraph paragraph, Map<String, String> fields) {
        java.util.List<XWPFRun> runs = paragraph.getRuns();
        if (runs == null || runs.isEmpty()) {
            return;
        }
        StringBuilder full = new StringBuilder();
        for (XWPFRun run : runs) {
            if (run.getText(0) != null) {
                full.append(run.getText(0));
            }
        }
        String text = full.toString();
        if (!text.contains("{{")) {
            return;
        }
        Matcher matcher = PLACEHOLDER.matcher(text);
        StringBuffer replaced = new StringBuffer();
        while (matcher.find()) {
            String key = matcher.group(1);
            String value = fields.get(key);
            matcher.appendReplacement(replaced, Matcher.quoteReplacement(value == null ? "" : value));
        }
        matcher.appendTail(replaced);
        runs.get(0).setText(replaced.toString(), 0);
        for (int i = 1; i < runs.size(); i++) {
            runs.get(i).setText("", 0);
        }
    }

}
