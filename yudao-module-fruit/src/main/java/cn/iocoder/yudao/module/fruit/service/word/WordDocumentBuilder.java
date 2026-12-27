package cn.iocoder.yudao.module.fruit.service.word;

import org.apache.poi.xwpf.usermodel.*;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.*;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.math.BigInteger;
import java.util.List;

/**
 * 业务单据 Word 排版构建器（A4 纵向，宋体，统一表头/边框/合计/签章样式）
 *
 * 用于客户对账表、出货单、报价单等结构化单据的 .docx 生成；
 * 检验报告使用企业自有模板时仍由 {@link WordPlaceholderRenderer} 负责占位符替换。
 */
public final class WordDocumentBuilder {

    /** A4 宽度 210mm、高度 297mm（twips = 1/20 pt） */
    private static final int PAGE_W = 11906;
    private static final int PAGE_H = 16838;
    private static final int MARGIN = 1134;
    private static final int TABLE_W = PAGE_W - MARGIN * 2;
    private static final String FONT = "宋体";
    private static final String HEADER_BG = "DCE6F1";
    private static final String LABEL_BG = "F2F6FC";

    private WordDocumentBuilder() {
    }

    public static XWPFDocument newDocument() {
        XWPFDocument doc = new XWPFDocument();
        CTSectPr sectPr = doc.getDocument().getBody().isSetSectPr()
                ? doc.getDocument().getBody().getSectPr()
                : doc.getDocument().getBody().addNewSectPr();
        CTPageSz size = sectPr.isSetPgSz() ? sectPr.getPgSz() : sectPr.addNewPgSz();
        size.setW(BigInteger.valueOf(PAGE_W));
        size.setH(BigInteger.valueOf(PAGE_H));
        CTPageMar mar = sectPr.isSetPgMar() ? sectPr.getPgMar() : sectPr.addNewPgMar();
        mar.setLeft(BigInteger.valueOf(MARGIN));
        mar.setRight(BigInteger.valueOf(MARGIN));
        mar.setTop(BigInteger.valueOf(MARGIN));
        mar.setBottom(BigInteger.valueOf(MARGIN));
        return doc;
    }

    public static void addTitle(XWPFDocument doc, String title) {
        addParagraph(doc, title, true, 18, ParagraphAlignment.CENTER, 10);
    }

    public static XWPFParagraph addParagraph(XWPFDocument doc, String text, boolean bold,
                                             double sizePt, ParagraphAlignment align, int spaceAfterPt) {
        XWPFParagraph p = doc.createParagraph();
        p.setAlignment(align == null ? ParagraphAlignment.LEFT : align);
        p.setSpacingAfter(spaceAfterPt * 20);
        XWPFRun run = p.createRun();
        styleRun(run, text, bold, sizePt);
        return p;
    }

    /**
     * 添加「标签: 值」信息表，每行 pairsPerRow 组，标签列浅底
     */
    public static void addInfoTable(XWPFDocument doc, List<String[]> pairs, int pairsPerRow) {
        if (pairs == null || pairs.isEmpty()) {
            return;
        }
        int cols = pairsPerRow * 2;
        int rows = (pairs.size() + pairsPerRow - 1) / pairsPerRow;
        XWPFTable table = doc.createTable(rows, cols);
        initTable(table, evenlySplit(cols));
        for (int i = 0; i < rows; i++) {
            XWPFTableRow row = table.getRow(i);
            for (int j = 0; j < pairsPerRow; j++) {
                int idx = i * pairsPerRow + j;
                XWPFTableCell labelCell = row.getCell(j * 2);
                XWPFTableCell valueCell = row.getCell(j * 2 + 1);
                if (idx >= pairs.size()) {
                    setCell(labelCell, "", false, LABEL_BG, ParagraphAlignment.CENTER);
                    setCell(valueCell, "", false, null, ParagraphAlignment.LEFT);
                    continue;
                }
                setCell(labelCell, pairs.get(idx)[0], true, LABEL_BG, ParagraphAlignment.CENTER, 10.5);
                setCell(valueCell, pairs.get(idx)[1], false, null, ParagraphAlignment.LEFT, 10.5);
            }
        }
        addParagraph(doc, "", false, 6, ParagraphAlignment.LEFT, 2);
    }

    /**
     * 添加明细表格（表头跨页重复）
     *
     * @param widths  各列宽度（twips），为空则均分
     * @param aligns  各列对齐，见 {@link ParagraphAlignment}
     */
    public static void addDataTable(XWPFDocument doc, String[] headers, List<String[]> rows,
                                    int[] widths, ParagraphAlignment[] aligns) {
        int cols = headers.length;
        XWPFTable table = doc.createTable(1 + Math.max(rows == null ? 0 : rows.size(), 1), cols);
        int[] colWidths = widths != null && widths.length == cols ? widths : evenlySplit(cols);
        initTable(table, colWidths);
        markRepeatHeader(table.getRow(0));
        for (int c = 0; c < cols; c++) {
            setCell(table.getRow(0).getCell(c), headers[c], true, HEADER_BG, ParagraphAlignment.CENTER);
        }
        if (rows != null) {
            for (int r = 0; r < rows.size(); r++) {
                XWPFTableRow row = table.getRow(r + 1);
                String[] values = rows.get(r);
                for (int c = 0; c < cols; c++) {
                    String val = c < values.length && values[c] != null ? values[c] : "";
                    ParagraphAlignment align = aligns != null && c < aligns.length
                            ? aligns[c] : ParagraphAlignment.LEFT;
                    setCell(row.getCell(c), val, false, null, align);
                }
            }
        }
        addParagraph(doc, "", false, 6, ParagraphAlignment.LEFT, 2);
    }

    /**
     * 添加两列汇总表（左标签右数值，右对齐）
     */
    public static void addSummaryTable(XWPFDocument doc, List<String[]> rows) {
        if (rows == null || rows.isEmpty()) {
            return;
        }
        XWPFTable table = doc.createTable(rows.size(), 2);
        initTable(table, new int[]{TABLE_W * 2 / 3, TABLE_W / 3});
        for (int i = 0; i < rows.size(); i++) {
            boolean strong = rows.get(i).length > 2 && Boolean.parseBoolean(rows.get(i)[2]);
            setCell(table.getRow(i).getCell(0), rows.get(i)[0], strong, strong ? LABEL_BG : null,
                    ParagraphAlignment.LEFT);
            setCell(table.getRow(i).getCell(1), rows.get(i)[1], strong, strong ? LABEL_BG : null,
                    ParagraphAlignment.RIGHT);
        }
        addParagraph(doc, "", false, 6, ParagraphAlignment.LEFT, 2);
    }

    /**
     * 添加左右并排签章区（用无边框两列表格实现）
     */
    /**
     * 添加左右并排签章区（同一水平线，双方各占半页，行高留足盖章空间）
     *
     * @param leftText  左侧内容，多行用 \n 分隔
     * @param rightText 右侧内容，多行用 \n 分隔
     */
    public static void addSignatureRow(XWPFDocument doc, String leftText, String rightText) {
        // 与上方明细/条款拉开距离
        addParagraph(doc, "", false, 6, ParagraphAlignment.LEFT, 28);
        XWPFTable table = doc.createTable(1, 2);
        removeBorders(table);
        int[] widths = evenlySplit(2);
        XWPFTableRow row = table.getRow(0);
        row.setHeight(1600); // 80pt ≈ 28mm，足够盖章
        row.setHeightRule(TableRowHeightRule.AT_LEAST);
        for (int c = 0; c < 2; c++) {
            setCellWidth(row.getCell(c), widths[c]);
        }
        setCellLines(row.getCell(0), leftText, 11);
        setCellLines(row.getCell(1), rightText, 11);
    }

    public static byte[] toBytes(XWPFDocument doc) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        doc.write(out);
        return out.toByteArray();
    }

    private static void styleRun(XWPFRun run, String text, boolean bold, double sizePt) {
        run.setFontFamily(FONT);
        run.setFontSize(sizePt);
        run.setBold(bold);
        run.setText(text == null ? "" : text);
    }

    private static void setCell(XWPFTableCell cell, String text, boolean bold, String bg,
                                ParagraphAlignment align) {
        setCell(cell, text, bold, bg, align, 9);
    }

    private static void setCell(XWPFTableCell cell, String text, boolean bold, String bg,
                                ParagraphAlignment align, double sizePt) {
        if (bg != null) {
            cell.setColor(bg);
        }
        cell.setVerticalAlignment(XWPFTableCell.XWPFVertAlign.CENTER);
        XWPFParagraph p = cell.getParagraphs().isEmpty() ? cell.addParagraph() : cell.getParagraphs().get(0);
        p.setAlignment(align == null ? ParagraphAlignment.LEFT : align);
        p.setSpacingBefore(40);
        p.setSpacingAfter(40);
        XWPFRun run = p.getRuns().isEmpty() ? p.createRun() : p.getRuns().get(0);
        styleRun(run, text, bold, sizePt);
    }

    private static void setCellLines(XWPFTableCell cell, String text, double sizePt) {
        cell.setVerticalAlignment(XWPFTableCell.XWPFVertAlign.TOP);
        String[] lines = (text == null ? "" : text).split("\\r?\\n");
        for (int i = 0; i < lines.length; i++) {
            XWPFParagraph p = i == 0 && !cell.getParagraphs().isEmpty()
                    ? cell.getParagraphs().get(0) : cell.addParagraph();
            p.setAlignment(ParagraphAlignment.LEFT);
            p.setSpacingBefore(60);
            p.setSpacingAfter(160);
            XWPFRun run = p.getRuns().isEmpty() ? p.createRun() : p.getRuns().get(0);
            styleRun(run, lines[i], false, sizePt);
        }
    }

    private static void initTable(XWPFTable table, int[] widths) {
        table.setWidth(TABLE_W);
        CTTblPr tblPr = table.getCTTbl().getTblPr();
        if (tblPr == null) {
            tblPr = table.getCTTbl().addNewTblPr();
        }
        CTTblLayoutType layout = tblPr.isSetTblLayout() ? tblPr.getTblLayout() : tblPr.addNewTblLayout();
        layout.setType(STTblLayoutType.FIXED);
        CTTblBorders borders = tblPr.isSetTblBorders() ? tblPr.getTblBorders() : tblPr.addNewTblBorders();
        for (String edge : new String[]{"top", "left", "bottom", "right", "insideH", "insideV"}) {
            CTBorder border = getBorder(borders, edge);
            border.setVal(STBorder.SINGLE);
            border.setSz(BigInteger.valueOf(4));
            border.setColor("808080");
        }
        CTTblGrid grid = table.getCTTbl().getTblGrid();
        if (grid != null) {
            List<CTTblGridCol> cols = grid.getGridColList();
            for (int i = 0; i < cols.size() && i < widths.length; i++) {
                cols.get(i).setW(BigInteger.valueOf(widths[i]));
            }
        }
        for (XWPFTableRow row : table.getRows()) {
            for (int c = 0; c < row.getTableCells().size() && c < widths.length; c++) {
                setCellWidth(row.getCell(c), widths[c]);
            }
        }
    }

    private static CTBorder getBorder(CTTblBorders borders, String edge) {
        switch (edge) {
            case "top": return borders.isSetTop() ? borders.getTop() : borders.addNewTop();
            case "left": return borders.isSetLeft() ? borders.getLeft() : borders.addNewLeft();
            case "bottom": return borders.isSetBottom() ? borders.getBottom() : borders.addNewBottom();
            case "right": return borders.isSetRight() ? borders.getRight() : borders.addNewRight();
            case "insideH": return borders.isSetInsideH() ? borders.getInsideH() : borders.addNewInsideH();
            default: return borders.isSetInsideV() ? borders.getInsideV() : borders.addNewInsideV();
        }
    }

    private static void setCellWidth(XWPFTableCell cell, int width) {
        CTTcPr tcPr = cell.getCTTc().isSetTcPr() ? cell.getCTTc().getTcPr() : cell.getCTTc().addNewTcPr();
        CTTblWidth w = tcPr.isSetTcW() ? tcPr.getTcW() : tcPr.addNewTcW();
        w.setW(BigInteger.valueOf(width));
        w.setType(STTblWidth.DXA);
    }

    private static void removeBorders(XWPFTable table) {
        CTTblPr tblPr = table.getCTTbl().getTblPr();
        if (tblPr == null) {
            tblPr = table.getCTTbl().addNewTblPr();
        }
        CTTblBorders borders = tblPr.isSetTblBorders() ? tblPr.getTblBorders() : tblPr.addNewTblBorders();
        for (String edge : new String[]{"top", "left", "bottom", "right", "insideH", "insideV"}) {
            getBorder(borders, edge).setVal(STBorder.NONE);
        }
    }

    private static void markRepeatHeader(XWPFTableRow row) {
        CTTrPr trPr = row.getCtRow().isSetTrPr() ? row.getCtRow().getTrPr() : row.getCtRow().addNewTrPr();
        trPr.addNewTblHeader();
    }

    private static int[] evenlySplit(int cols) {
        int[] widths = new int[cols];
        int base = TABLE_W / cols;
        for (int i = 0; i < cols; i++) {
            widths[i] = i == cols - 1 ? TABLE_W - base * (cols - 1) : base;
        }
        return widths;
    }

}
