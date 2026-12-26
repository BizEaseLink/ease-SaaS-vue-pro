package cn.iocoder.yudao.module.fruit.service.excel;

import cn.iocoder.yudao.module.fruit.controller.admin.excel.vo.ExcelImportErrorVO;
import lombok.Getter;

import java.util.List;

/**
 * 单据导入业务校验异常
 *
 * 携带行级错误明细并触发 @Transactional 回滚；
 * 由 ExcelController 捕获后转为 ExcelImportRespVO 返回，前端展示错误行表格。
 *
 * @author team-lead
 */
@Getter
public class ExcelImportBusinessException extends RuntimeException {

    private final Integer total;
    private final List<ExcelImportErrorVO> errors;

    public ExcelImportBusinessException(Integer total, List<ExcelImportErrorVO> errors) {
        super("单据导入业务校验失败，整体未写库");
        this.total = total;
        this.errors = errors;
    }

}
