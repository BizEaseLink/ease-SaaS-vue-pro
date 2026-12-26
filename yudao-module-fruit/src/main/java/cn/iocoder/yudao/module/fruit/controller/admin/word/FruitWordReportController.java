package cn.iocoder.yudao.module.fruit.controller.admin.word;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.module.fruit.service.word.FruitWordReportService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

/**
 * Word 检验报告生成（BE-8.4）
 */
@Tag(name = "管理后台 - Word 检验报告")
@RestController
@RequestMapping("/fruit/word-report")
@Validated
public class FruitWordReportController {

    @Resource
    private FruitWordReportService wordReportService;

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
        byte[] content = wordReportService.generateInspectionReport(data);
        String filename = URLEncoder.encode("成品检验报告.docx", StandardCharsets.UTF_8.name()).replaceAll("\\+", "%20");
        response.setContentType("application/vnd.openxmlformats-officedocument.wordprocessingml.document");
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.setHeader("Content-Disposition", "attachment; filename*=UTF-8''" + filename);
        response.setContentLength(content.length);
        response.getOutputStream().write(content);
        response.flushBuffer();
    }

}
