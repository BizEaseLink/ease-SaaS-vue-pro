package cn.iocoder.yudao.module.fruit.service.word;

import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.security.core.service.SecurityFrameworkService;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFTable;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import javax.annotation.Resource;
import java.io.ByteArrayInputStream;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.fruit.enums.ErrorCodeConstants.WORD_REPORT_GENERATE_FAILED;
import static cn.iocoder.yudao.module.fruit.enums.ErrorCodeConstants.WORD_REPORT_TEMPLATE_INVALID;

/**
 * Word 检验报告服务实现（BE-8.4）
 *
 * 复用现有 {{field}} 占位符模板：可通过 fruit.word-report.template-path 指向企业现有 .docx，
 * 未配置时使用内置默认检验报告模板；金额字段按 INV-17 服务端剔除。
 *
 * @author team-lead
 */
@Service
@Validated
public class FruitWordReportServiceImpl implements FruitWordReportService {

    private static final String AMOUNT_PERMISSION = "fruit:cost:query-amount";
    private static final List<String> AMOUNT_FIELDS = Arrays.asList("amount", "unitPrice", "totalAmount");
    private static final List<String> TEMPLATE_FIELDS = Arrays.asList(
            "reportNo", "reportDate", "companyName", "productName", "productSku",
            "batchNo", "productionDate", "expiryDate", "sampleWeight", "inspectionResult",
            "inspector", "reviewer", "remark", "amount", "unitPrice", "totalAmount");
    private static final DateTimeFormatter REPORT_NO_FMT = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");

    @Value("${fruit.word-report.template-path:}")
    private String templatePath;

    @Resource
    private SecurityFrameworkService securityFrameworkService;

    @Override
    public byte[] generateInspectionReport(Map<String, Object> data) {
        Map<String, String> fields = new HashMap<>();
        if (data != null) {
            for (Map.Entry<String, Object> entry : data.entrySet()) {
                if (entry.getValue() != null) {
                    fields.put(entry.getKey(), String.valueOf(entry.getValue()));
                }
            }
        }
        if (StrUtil.isBlank(fields.get("reportNo"))) {
            fields.put("reportNo", "IR" + LocalDateTime.now().format(REPORT_NO_FMT));
        }
        if (StrUtil.isBlank(fields.get("reportDate"))) {
            fields.put("reportDate", LocalDate.now().toString());
        }
        // INV-17：无金额权限时金额占位符在服务端清空，不泄露金额
        if (!securityFrameworkService.hasPermission(AMOUNT_PERMISSION)) {
            AMOUNT_FIELDS.forEach(fields::remove);
        }
        try (XWPFDocument document = loadTemplate()) {
            return WordPlaceholderRenderer.render(document, fields);
        } catch (IOException e) {
            throw exception(WORD_REPORT_GENERATE_FAILED, e.getMessage());
        }
    }

    @Override
    public List<String> getTemplateFields() {
        return new ArrayList<>(TEMPLATE_FIELDS);
    }

    private XWPFDocument loadTemplate() throws IOException {
        InputStream input;
        if (StrUtil.isNotBlank(templatePath)) {
            try {
                input = new FileInputStream(templatePath);
            } catch (IOException e) {
                throw exception(WORD_REPORT_TEMPLATE_INVALID, templatePath);
            }
        } else {
            input = new ByteArrayInputStream(buildDefaultTemplate());
        }
        try (InputStream in = input) {
            return new XWPFDocument(in);
        } catch (IOException e) {
            throw exception(WORD_REPORT_TEMPLATE_INVALID, e.getMessage());
        }
    }

    /**
     * 内置默认检验报告模板（无企业既有 .docx 时使用，占位符与真实模板一致）
     */
    private byte[] buildDefaultTemplate() throws IOException {
        try (XWPFDocument doc = new XWPFDocument()) {
            doc.createParagraph().createRun().setText("成品检验报告");
            doc.createParagraph().createRun().setText("报告编号：{{reportNo}}    检验日期：{{reportDate}}");
            doc.createParagraph().createRun().setText("企业名称：{{companyName}}");
            XWPFTable table = doc.createTable(11, 2);
            String[][] rows = {
                    {"产品名称", "{{productName}}"},
                    {"产品编码", "{{productSku}}"},
                    {"生产批次", "{{batchNo}}"},
                    {"生产日期", "{{productionDate}}"},
                    {"保质期至", "{{expiryDate}}"},
                    {"抽样重量(kg)", "{{sampleWeight}}"},
                    {"检验结论", "{{inspectionResult}}"},
                    {"检验员", "{{inspector}}"},
                    {"审核人", "{{reviewer}}"},
                    {"备注", "{{remark}}"},
                    {"金额(内部)", "{{amount}}"}
            };
            for (int i = 0; i < rows.length; i++) {
                table.getRow(i).getCell(0).setText(rows[i][0]);
                table.getRow(i).getCell(1).setText(rows[i][1]);
            }
            doc.createParagraph().createRun().setText("本报告由食品加工企业内部管理系统生成");
            java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream();
            doc.write(out);
            return out.toByteArray();
        }
    }

}
