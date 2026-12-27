package cn.iocoder.yudao.module.fruit.controller.admin.word;

import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.json.JsonUtils;
import cn.iocoder.yudao.module.fruit.controller.admin.word.vo.CustomerStatementReqVO;
import cn.iocoder.yudao.module.fruit.controller.admin.word.vo.CustomerStatementRespVO;
import cn.iocoder.yudao.module.fruit.controller.admin.word.vo.DeliveryNoteReqVO;
import cn.iocoder.yudao.module.fruit.controller.admin.word.vo.DeliveryNoteRespVO;
import cn.iocoder.yudao.module.fruit.controller.admin.word.vo.FruitWordReportRecordPageReqVO;
import cn.iocoder.yudao.module.fruit.controller.admin.word.vo.FruitWordReportRecordRespVO;
import cn.iocoder.yudao.module.fruit.controller.admin.word.vo.FruitWordReportRecordSubmitReqVO;
import cn.iocoder.yudao.module.fruit.controller.admin.word.vo.QuotationProductOptionRespVO;
import cn.iocoder.yudao.module.fruit.controller.admin.word.vo.QuotationSaveReqVO;
import cn.iocoder.yudao.module.fruit.service.word.FruitWordReportRecordService;
import cn.iocoder.yudao.module.fruit.service.word.FruitWordReportService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;
import static cn.iocoder.yudao.module.fruit.enums.ErrorCodeConstants.WORD_REPORT_TEMPLATE_UPLOAD_INVALID;

/**
 * Word 单据报告：客户对账表 / 出货单 / 检验报告 / 报价单
 */
@Tag(name = "管理后台 - Word 单据报告")
@RestController
@RequestMapping("/fruit/word-report")
@Validated
public class FruitWordReportController {

    @Resource
    private FruitWordReportService wordReportService;
    @Resource
    private FruitWordReportRecordService wordReportRecordService;

    @GetMapping("/template-fields")
    @Operation(summary = "获得检验报告模板可用占位符")
    @PreAuthorize("@ss.hasPermission('fruit:word-report:generate')")
    public CommonResult<List<String>> getTemplateFields() {
        return success(wordReportService.getTemplateFields());
    }

    @PostMapping("/generate")
    @Operation(summary = "生成并下载 Word 检验报告（.docx，INV-17 金额权限分离）")
    @PreAuthorize("@ss.hasPermission('fruit:word-report:generate')")
    public void generateReport(@RequestBody(required = false) Map<String, Object> data,
                               HttpServletResponse response) throws IOException {
        downloadDocx(wordReportService.generateInspectionReport(data), "成品检验报告.docx", response);
    }

    @PostMapping(value = "/generate/inspection-upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "按上传的 .docx 模板生成 Word 检验报告")
    @PreAuthorize("@ss.hasPermission('fruit:word-report:generate')")
    public void generateReportWithTemplate(@RequestParam("file") MultipartFile file,
                                           @RequestParam(value = "fields", required = false) String fieldsJson,
                                           HttpServletResponse response) throws IOException {
        if (file == null || file.isEmpty()) {
            throw exception(WORD_REPORT_TEMPLATE_UPLOAD_INVALID, "模板文件为空");
        }
        Map<String, Object> data = StrUtil.isBlank(fieldsJson)
                ? Collections.emptyMap() : JsonUtils.parseMap(fieldsJson);
        downloadDocx(wordReportService.generateInspectionReportWithTemplate(file.getBytes(), data),
                "成品检验报告.docx", response);
    }

    @GetMapping("/customer-statement/data")
    @Operation(summary = "查询客户对账表数据")
    @PreAuthorize("@ss.hasPermission('fruit:word-report:generate')")
    public CommonResult<CustomerStatementRespVO> getCustomerStatementData(@Valid CustomerStatementReqVO reqVO) {
        return success(wordReportService.getCustomerStatementData(reqVO));
    }

    @PostMapping("/customer-statement/generate")
    @Operation(summary = "生成并下载客户对账表（.docx）")
    @PreAuthorize("@ss.hasPermission('fruit:word-report:generate')")
    public void generateCustomerStatement(@Valid @RequestBody CustomerStatementReqVO reqVO,
                                          HttpServletResponse response) throws IOException {
        String filename = "客户对账表_" + reqVO.getStartDate().format(DateTimeFormatter.BASIC_ISO_DATE)
                + "-" + reqVO.getEndDate().format(DateTimeFormatter.BASIC_ISO_DATE) + ".docx";
        downloadDocx(wordReportService.generateCustomerStatement(reqVO), filename, response);
    }

    @GetMapping("/delivery-note/data")
    @Operation(summary = "查询出货单数据")
    @PreAuthorize("@ss.hasPermission('fruit:word-report:generate')")
    public CommonResult<DeliveryNoteRespVO> getDeliveryNoteData(@Valid DeliveryNoteReqVO reqVO) {
        return success(wordReportService.getDeliveryNoteData(reqVO));
    }

    @PostMapping("/delivery-note/generate")
    @Operation(summary = "生成并下载出货单（.docx）")
    @PreAuthorize("@ss.hasPermission('fruit:word-report:generate')")
    public void generateDeliveryNote(@Valid @RequestBody DeliveryNoteReqVO reqVO,
                                     HttpServletResponse response) throws IOException {
        downloadDocx(wordReportService.generateDeliveryNote(reqVO), "出货单.docx", response);
    }

    @GetMapping("/product-options")
    @Operation(summary = "获得报价单可选成品产品（含规格/单位）")
    @PreAuthorize("@ss.hasPermission('fruit:word-report:generate')")
    public CommonResult<List<QuotationProductOptionRespVO>> getQuotationProductOptions() {
        return success(wordReportService.getQuotationProductOptions());
    }

    @PostMapping("/quotation/generate")
    @Operation(summary = "生成并下载报价单（.docx）")
    @PreAuthorize("@ss.hasPermission('fruit:word-report:generate')")
    public void generateQuotation(@Valid @RequestBody QuotationSaveReqVO reqVO,
                                  HttpServletResponse response) throws IOException {
        String date = (reqVO.getQuotationDate() == null ? LocalDate.now() : reqVO.getQuotationDate())
                .format(DateTimeFormatter.BASIC_ISO_DATE);
        downloadDocx(wordReportService.generateQuotation(reqVO), "报价单_" + date + ".docx", response);
    }

    @GetMapping("/record/page")
    @Operation(summary = "查询 Word 报告生成记录分页")
    @PreAuthorize("@ss.hasPermission('fruit:word-report:generate')")
    public CommonResult<PageResult<FruitWordReportRecordRespVO>> getRecordPage(@Valid FruitWordReportRecordPageReqVO reqVO) {
        return success(wordReportRecordService.getRecordPage(reqVO));
    }

    @GetMapping("/record/get")
    @Operation(summary = "获得 Word 报告生成记录详情（含数据快照）")
    @PreAuthorize("@ss.hasPermission('fruit:word-report:generate')")
    public CommonResult<FruitWordReportRecordRespVO> getRecord(@RequestParam("id") Long id) {
        return success(wordReportRecordService.getRecord(id));
    }

    @DeleteMapping("/record/delete")
    @Operation(summary = "删除 Word 报告生成记录")
    @PreAuthorize("@ss.hasPermission('fruit:word-report:generate')")
    public CommonResult<Boolean> deleteRecord(@RequestParam("id") Long id) {
        wordReportRecordService.deleteRecord(id);
        return success(true);
    }

    @PostMapping("/record/submit")
    @Operation(summary = "打印/PDF 确认后提交生成记录（同一单据只记一次，返回是否新建）")
    @PreAuthorize("@ss.hasPermission('fruit:word-report:generate')")
    public CommonResult<Boolean> submitRecord(@Valid @RequestBody FruitWordReportRecordSubmitReqVO reqVO) {
        return success(wordReportRecordService.submitRecord(reqVO.getReportType(), reqVO.getBizNo(),
                reqVO.getTitle(), reqVO.getCustomerId(), reqVO.getCustomerName(),
                reqVO.getParamsJson(), reqVO.getDataJson()));
    }

    @PostMapping("/record/download")
    @Operation(summary = "按报告生成记录的数据快照重新生成并下载 .docx")
    @PreAuthorize("@ss.hasPermission('fruit:word-report:generate')")
    public void downloadFromRecord(@RequestParam("id") Long id, HttpServletResponse response) throws IOException {
        FruitWordReportRecordRespVO record = wordReportRecordService.getRecord(id);
        String filename = (StrUtil.isNotBlank(record.getTitle()) ? record.getTitle() : "Word报告")
                + (StrUtil.isNotBlank(record.getBizNo()) ? "_" + record.getBizNo() : "") + ".docx";
        downloadDocx(wordReportService.generateFromRecord(id), filename, response);
    }

    private static void downloadDocx(byte[] content, String filename, HttpServletResponse response) throws IOException {
        String encoded = URLEncoder.encode(filename, StandardCharsets.UTF_8.name()).replaceAll("\\+", "%20");
        response.setContentType("application/vnd.openxmlformats-officedocument.wordprocessingml.document");
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.setHeader("Content-Disposition", "attachment; filename*=UTF-8''" + encoded);
        response.setContentLength(content.length);
        response.getOutputStream().write(content);
        response.flushBuffer();
    }

}
