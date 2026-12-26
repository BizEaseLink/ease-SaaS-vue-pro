package cn.iocoder.yudao.module.fruit.controller.admin.excel.vo;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * Excel 导入结果 VO
 *
 * @author backend-dev
 */
@Data
public class ExcelImportRespVO {

    /** 总数据行数（不含表头） */
    private Integer total;

    /** 成功行数（有错误时恒为 0） */
    private Integer successCount;

    /** 失败行数 */
    private Integer failCount;

    /** 错误明细（有错时整体不写库，返回错误明细） */
    private List<ExcelImportErrorVO> errors = new ArrayList<>();

    /** 处理说明（如系统派生数据仅校验不写库） */
    private String notice;

}
