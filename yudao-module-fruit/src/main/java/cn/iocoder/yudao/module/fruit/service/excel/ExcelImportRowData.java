package cn.iocoder.yudao.module.fruit.service.excel;

import java.util.Map;

/**
 * Excel 导入解析后的单行数据（物理行号从 2 起，表头为第 1 行）
 *
 * @author team-lead
 */
final class ExcelImportRowData {

    final int rowNum;
    final Map<String, String> values;

    ExcelImportRowData(int rowNum, Map<String, String> values) {
        this.rowNum = rowNum;
        this.values = values;
    }

    String get(String header) {
        return values.get(header);
    }

}
