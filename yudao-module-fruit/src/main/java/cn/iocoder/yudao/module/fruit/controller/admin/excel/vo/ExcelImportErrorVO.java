package cn.iocoder.yudao.module.fruit.controller.admin.excel.vo;

import lombok.Data;

/**
 * Excel 导入错误明细 VO
 *
 * 行级校验失败时返回，定位到具体行与字段。
 *
 * @author backend-dev
 */
@Data
public class ExcelImportErrorVO {

    /** 物理行号（表头为第 1 行，数据从第 2 行起） */
    private Integer row;

    /** 出错字段名（中文表头，若为整行错误可为 null） */
    private String field;

    /** 错误原因 */
    private String message;

    public ExcelImportErrorVO() {
    }

    public ExcelImportErrorVO(Integer row, String field, String message) {
        this.row = row;
        this.field = field;
        this.message = message;
    }

}
