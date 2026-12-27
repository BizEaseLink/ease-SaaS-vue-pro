package cn.iocoder.yudao.module.fruit.service.excel;

import cn.iocoder.yudao.module.fruit.enums.ExcelImportTypeEnum;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.UncheckedIOException;

/**
 * Excel 模板生成服务
 *
 * 生成 xlsx 导入模板：第 1 个 sheet「导入模板」含表头（加粗）+ 示例行；
 * 第 2 个 sheet「填写说明」含字段说明，不污染数据区，导入解析不受影响。
 *
 * @author backend-dev
 */
@Service
public class ExcelTemplateService {

    /**
     * 生成指定类型的导入模板
     *
     * @param type 导入类型枚举
     * @return xlsx 文件字节数组
     */
    public byte[] generateTemplate(ExcelImportTypeEnum type) {
        try (XSSFWorkbook workbook = new XSSFWorkbook();
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            buildDataSheet(workbook, type);
            buildInstructionSheet(workbook, type);
            workbook.write(out);
            return out.toByteArray();
        } catch (IOException e) {
            throw new UncheckedIOException("生成 Excel 模板失败", e);
        }
    }

    private void buildDataSheet(XSSFWorkbook workbook, ExcelImportTypeEnum type) {
        Sheet sheet = workbook.createSheet("导入模板");
        String[] headers = type.getHeaders();
        String[] sample = type.getSample();

        Font boldFont = workbook.createFont();
        boldFont.setBold(true);
        CellStyle headerStyle = workbook.createCellStyle();
        headerStyle.setFont(boldFont);

        // 第 1 行：表头（加粗）
        Row headerRow = sheet.createRow(0);
        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
            cell.setCellStyle(headerStyle);
        }

        // 第 2 行：示例数据（用户覆盖此行后填入真实数据）
        Row sampleRow = sheet.createRow(1);
        for (int i = 0; i < sample.length; i++) {
            sampleRow.createCell(i).setCellValue(sample[i]);
        }

        // 列宽
        for (int i = 0; i < headers.length; i++) {
            sheet.setColumnWidth(i, 20 * 256);
        }
    }

    private void buildInstructionSheet(XSSFWorkbook workbook, ExcelImportTypeEnum type) {
        Sheet sheet = workbook.createSheet("填写说明");
        String[] headers = type.getHeaders();
        String[] sample = type.getSample();

        Font boldFont = workbook.createFont();
        boldFont.setBold(true);
        CellStyle headerStyle = workbook.createCellStyle();
        headerStyle.setFont(boldFont);

        Row headerRow = sheet.createRow(0);
        headerRow.createCell(0).setCellValue("字段");
        headerRow.createCell(1).setCellValue("说明");
        headerRow.getCell(0).setCellStyle(headerStyle);
        headerRow.getCell(1).setCellStyle(headerStyle);

        for (int i = 0; i < headers.length; i++) {
            Row row = sheet.createRow(i + 1);
            String header = headers[i];
            row.createCell(0).setCellValue(header);
            row.createCell(1).setCellValue(
                    "状态（0开启 1停用）".equals(header)
                            ? "0（开启）或 1（停用），也可填「开启」「停用」；留空默认开启（与列表显示一致）"
                            : sample[i]);
        }

        // 追加通用说明
        Row tipRow = sheet.createRow(headers.length + 2);
        tipRow.createCell(0).setCellValue("通用说明");
        tipRow.createCell(1).setCellValue("1. 请在第 2 行起填写数据，覆盖示例行；2. 编码留空则系统自动生成；3. 状态填 0（开启）或 1（停用），与列表导出一致；4. 导入时全部行校验通过才会写库，任一行有错则整体不写库。");

        sheet.setColumnWidth(0, 16 * 256);
        sheet.setColumnWidth(1, 80 * 256);
    }

}
