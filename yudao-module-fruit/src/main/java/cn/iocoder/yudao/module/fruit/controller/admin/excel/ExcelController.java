package cn.iocoder.yudao.module.fruit.controller.admin.excel;

import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.module.fruit.controller.admin.excel.vo.ExcelImportErrorVO;
import cn.iocoder.yudao.module.fruit.controller.admin.excel.vo.ExcelImportRespVO;
import cn.iocoder.yudao.module.fruit.enums.ExcelExportTypeEnum;
import cn.iocoder.yudao.module.fruit.enums.ExcelImportTypeEnum;
import cn.iocoder.yudao.module.fruit.service.excel.ExcelExportService;
import cn.iocoder.yudao.module.fruit.service.excel.ExcelImportBusinessException;
import cn.iocoder.yudao.module.fruit.service.excel.ExcelImportService;
import cn.iocoder.yudao.module.fruit.service.excel.ExcelTemplateService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;
import static cn.iocoder.yudao.module.fruit.enums.ErrorCodeConstants.EXCEL_IMPORT_TYPE_UNKNOWN;
import static cn.iocoder.yudao.module.fruit.enums.ErrorCodeConstants.EXCEL_IMPORT_FILE_INVALID;

/**
 * Excel 导入导出 Controller（基础资料导入 + 模板下载）
 *
 * @author backend-dev
 */
@Tag(name = "管理后台 - Excel 导入")
@RestController
@RequestMapping("/fruit/excel")
@Validated
public class ExcelController {

    @Resource
    private ExcelTemplateService excelTemplateService;
    @Resource
    private ExcelImportService excelImportService;
    @Resource
    private ExcelExportService excelExportService;

    @GetMapping("/template")
    @Operation(summary = "下载导入模板")
    @Parameter(name = "type", description = "导入类型", required = true,
            example = "SUPPLIER")
    @PreAuthorize("@ss.hasPermission('fruit:excel:template')")
    public void downloadTemplate(@RequestParam("type") String type,
                                 HttpServletResponse response) throws IOException {
        ExcelImportTypeEnum typeEnum = ExcelImportTypeEnum.of(type);
        if (typeEnum == null) {
            throw exception(EXCEL_IMPORT_TYPE_UNKNOWN, type);
        }
        byte[] data = excelTemplateService.generateTemplate(typeEnum);
        String filename = URLEncoder.encode(typeEnum.getLabel() + "导入模板.xlsx", StandardCharsets.UTF_8.name())
                .replaceAll("\\+", "%20");
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.setHeader("Content-Disposition", "attachment; filename*=UTF-8''" + filename);
        response.getOutputStream().write(data);
        response.flushBuffer();
    }

    @PostMapping("/import")
    @Operation(summary = "导入基础资料 Excel")
    @Parameter(name = "type", description = "导入类型", required = true,
            example = "SUPPLIER")
    @PreAuthorize("@ss.hasPermission('fruit:excel:import')")
    public CommonResult<ExcelImportRespVO> importExcel(@RequestParam("type") String type,
                                                       @RequestParam("file") MultipartFile file) throws IOException {
        ExcelImportTypeEnum typeEnum = ExcelImportTypeEnum.of(type);
        if (typeEnum == null) {
            throw exception(EXCEL_IMPORT_TYPE_UNKNOWN, type);
        }
        if (file == null || file.isEmpty()) {
            throw exception(EXCEL_IMPORT_FILE_INVALID);
        }
        String filename = file.getOriginalFilename();
        if (filename == null || !StrUtil.endWithIgnoreCase(filename, ".xlsx")) {
            throw exception(EXCEL_IMPORT_FILE_INVALID);
        }
        try {
            return success(excelImportService.importExcel(typeEnum, file.getInputStream()));
        } catch (ExcelImportBusinessException e) {
            // 单据导入业务校验失败：事务已回滚，转为行级错误响应供前端展示
            ExcelImportRespVO resp = new ExcelImportRespVO();
            resp.setTotal(e.getTotal());
            resp.setSuccessCount(0);
            resp.setFailCount((int) e.getErrors().stream().map(ExcelImportErrorVO::getRow).distinct().count());
            resp.setErrors(e.getErrors());
            return success(resp);
        }
    }

    @GetMapping("/export")
    @Operation(summary = "导出单据/报表 Excel（按权限过滤金额列，INV-17）")
    @Parameter(name = "type", description = "导出类型", required = true, example = "RAW_RECEIPT")
    @PreAuthorize("@ss.hasPermission('fruit:excel:export')")
    public void exportExcel(@RequestParam("type") String type,
                            @RequestParam(value = "startTime", required = false) String startTime,
                            @RequestParam(value = "endTime", required = false) String endTime,
                            @RequestParam(value = "status", required = false) String status,
                            HttpServletResponse response) throws IOException {
        ExcelExportTypeEnum typeEnum = ExcelExportTypeEnum.of(type);
        if (typeEnum == null) {
            throw exception(EXCEL_IMPORT_TYPE_UNKNOWN, type);
        }
        byte[] data = excelExportService.export(typeEnum, startTime, endTime, status);
        String filename = URLEncoder.encode(typeEnum.getLabel() + ".xlsx", StandardCharsets.UTF_8.name())
                .replaceAll("\\+", "%20");
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.setHeader("Content-Disposition", "attachment; filename*=UTF-8''" + filename);
        response.getOutputStream().write(data);
        response.flushBuffer();
    }

}
