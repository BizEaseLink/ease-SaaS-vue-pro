package cn.iocoder.yudao.module.fruit.service.word;

import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.common.util.json.JsonUtils;
import cn.iocoder.yudao.framework.security.core.service.SecurityFrameworkService;
import cn.iocoder.yudao.module.fruit.controller.admin.word.vo.CustomerStatementReqVO;
import cn.iocoder.yudao.module.fruit.controller.admin.word.vo.CustomerStatementRespVO;
import cn.iocoder.yudao.module.fruit.controller.admin.word.vo.DeliveryNoteReqVO;
import cn.iocoder.yudao.module.fruit.controller.admin.word.vo.DeliveryNoteRespVO;
import cn.iocoder.yudao.module.fruit.controller.admin.word.vo.FruitWordReportRecordRespVO;
import cn.iocoder.yudao.module.fruit.controller.admin.word.vo.QuotationProductOptionRespVO;
import cn.iocoder.yudao.module.fruit.controller.admin.word.vo.QuotationSaveReqVO;
import org.apache.poi.xwpf.usermodel.ParagraphAlignment;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import javax.annotation.Resource;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.fruit.enums.ErrorCodeConstants.WORD_REPORT_GENERATE_FAILED;
import static cn.iocoder.yudao.module.fruit.enums.ErrorCodeConstants.WORD_REPORT_NOT_EXISTS;
import static cn.iocoder.yudao.module.fruit.enums.ErrorCodeConstants.WORD_REPORT_PARAM_INVALID;
import static cn.iocoder.yudao.module.fruit.enums.ErrorCodeConstants.WORD_REPORT_TEMPLATE_INVALID;

/**
 * Word 单据报告服务实现（客户对账表 / 出货单 / 检验报告 / 报价单）
 *
 * 检验报告复用现有 {{field}} 占位符模板：可通过 fruit.word-report.template-path 指向企业现有 .docx，
 * 未配置时使用内置默认检验报告模板；金额字段按 INV-17 服务端剔除。
 * 其余业务单据按通用单据模板排版，直接读取销售/应收/收款数据生成。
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
    private static final DateTimeFormatter DATE_TIME_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    @Value("${fruit.word-report.template-path:}")
    private String templatePath;

    @Resource
    private SecurityFrameworkService securityFrameworkService;
    @Resource
    private FruitWordReportDataService wordReportDataService;
    @Resource
    private FruitWordReportRecordService wordReportRecordService;

    @Override
    public byte[] generateInspectionReport(Map<String, Object> data) {
        Map<String, String> fields = buildInspectionFields(data);
        wordReportRecordService.saveRecord("INSPECTION", fields.get("reportNo"), "成品检验报告", null,
                fields.get("companyName"), data, fields);
        return renderInspectionReport(fields);
    }

    @Override
    public byte[] generateInspectionReportWithTemplate(byte[] templateBytes, Map<String, Object> data) {
        if (templateBytes == null || templateBytes.length == 0) {
            throw exception(WORD_REPORT_TEMPLATE_INVALID, "模板文件为空");
        }
        Map<String, String> fields = buildInspectionFields(data);
        Map<String, Object> params = new HashMap<>(data == null ? Collections.emptyMap() : data);
        params.put("_template", "uploaded");
        wordReportRecordService.saveRecord("INSPECTION", fields.get("reportNo"), "成品检验报告（自有模板）", null,
                fields.get("companyName"), params, fields);
        try (XWPFDocument document = new XWPFDocument(new ByteArrayInputStream(templateBytes))) {
            return WordPlaceholderRenderer.render(document, fields);
        } catch (IOException e) {
            throw exception(WORD_REPORT_TEMPLATE_INVALID, e.getMessage());
        }
    }

    private byte[] renderInspectionReport(Map<String, String> fields) {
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

    @Override
    public byte[] generateCustomerStatement(CustomerStatementReqVO reqVO) {
        CustomerStatementRespVO data = wordReportDataService.buildCustomerStatement(reqVO);
        String bizNo = reqVO.getStartDate() + "~" + reqVO.getEndDate();
        wordReportRecordService.saveRecord("STATEMENT", bizNo, "客户对账表", reqVO.getCustomerId(),
                data.getCustomerName(), reqVO, data);
        return renderCustomerStatement(data, reqVO);
    }

    @Override
    public byte[] generateDeliveryNote(DeliveryNoteReqVO reqVO) {
        DeliveryNoteRespVO data = wordReportDataService.buildDeliveryNote(reqVO);
        wordReportRecordService.saveRecord("DELIVERY", data.getDeliveryNo(), "出货单", null,
                data.getCustomerName(), reqVO, data);
        return renderDeliveryNote(data);
    }

    @Override
    public byte[] generateQuotation(QuotationSaveReqVO reqVO) {
        LocalDate quoteDate = reqVO.getQuotationDate() == null ? LocalDate.now() : reqVO.getQuotationDate();
        String quoteNo = StrUtil.isBlank(reqVO.getQuotationNo())
                ? "Q-" + quoteDate.format(DateTimeFormatter.BASIC_ISO_DATE) + "-" + LocalDateTime.now().format(REPORT_NO_FMT)
                : reqVO.getQuotationNo();
        reqVO.setQuotationNo(quoteNo);
        reqVO.setQuotationDate(quoteDate);
        wordReportRecordService.saveRecord("QUOTATION", quoteNo, "报价单", reqVO.getCustomerId(),
                reqVO.getCustomerName(), reqVO, reqVO);
        return renderQuotation(reqVO, quoteNo, quoteDate);
    }

    @Override
    public byte[] generateFromRecord(Long recordId) {
        FruitWordReportRecordRespVO record = wordReportRecordService.getRecord(recordId);
        String type = record.getReportType();
        String dataJson = record.getDataJson();
        String paramsJson = record.getParamsJson();
        if (StrUtil.isBlank(dataJson)) {
            throw exception(WORD_REPORT_NOT_EXISTS);
        }
        if ("STATEMENT".equals(type)) {
            CustomerStatementRespVO data = JsonUtils.parseObject(dataJson, CustomerStatementRespVO.class);
            CustomerStatementReqVO params = StrUtil.isBlank(paramsJson) ? new CustomerStatementReqVO()
                    : JsonUtils.parseObject(paramsJson, CustomerStatementReqVO.class);
            return renderCustomerStatement(data, params);
        }
        if ("DELIVERY".equals(type)) {
            return renderDeliveryNote(JsonUtils.parseObject(dataJson, DeliveryNoteRespVO.class));
        }
        if ("QUOTATION".equals(type)) {
            QuotationSaveReqVO data = JsonUtils.parseObject(dataJson, QuotationSaveReqVO.class);
            return renderQuotation(data, data.getQuotationNo(),
                    data.getQuotationDate() == null ? LocalDate.now() : data.getQuotationDate());
        }
        if ("INSPECTION".equals(type)) {
            @SuppressWarnings("unchecked")
            Map<String, String> fields = JsonUtils.parseObject(dataJson, Map.class);
            return renderInspectionReport(fields);
        }
        throw exception(WORD_REPORT_PARAM_INVALID, "未知报告类型：" + type);
    }

    @Override
    public CustomerStatementRespVO getCustomerStatementData(CustomerStatementReqVO reqVO) {
        return wordReportDataService.buildCustomerStatement(reqVO);
    }

    private byte[] renderCustomerStatement(CustomerStatementRespVO data, CustomerStatementReqVO reqVO) {
        try (XWPFDocument doc = WordDocumentBuilder.newDocument()) {
            WordDocumentBuilder.addTitle(doc, "客户对账表");
            WordDocumentBuilder.addInfoTable(doc, Arrays.asList(
                    new String[]{"客户名称", text(data.getCustomerName())},
                    new String[]{"客户编码", text(data.getCustomerCode())},
                    new String[]{"对账期间", text(data.getStartDate()) + " 至 " + text(data.getEndDate())},
                    new String[]{"联系人 / 电话", text(data.getContactName()) + " " + text(data.getContactMobile())},
                    new String[]{"客户地址", text(data.getAddress())},
                    new String[]{"制表日期", LocalDate.now().format(DATE_FMT)}
            ), 2);

            List<String[]> summary = new ArrayList<>();
            if (showStatementSection(reqVO.getSummaryItems(), "opening")) {
                summary.add(new String[]{"期初应收余额", money(data.getOpeningBalance())});
            }
            if (showStatementSection(reqVO.getSummaryItems(), "delivery")) {
                summary.add(new String[]{"本期发货金额", money(data.getDeliveryAmount())});
            }
            if (showStatementSection(reqVO.getSummaryItems(), "adjustment")) {
                summary.add(new String[]{"本期退货冲减", "- " + money(data.getReturnAmount())});
                summary.add(new String[]{"本期折让冲减", "- " + money(data.getDiscountAmount())});
            }
            if (showStatementSection(reqVO.getSummaryItems(), "paid")) {
                summary.add(new String[]{"本期已收货款（核销）", "- " + money(data.getPaidAmount())});
            }
            if (showStatementSection(reqVO.getSummaryItems(), "closing")) {
                summary.add(new String[]{"期末欠款余额", money(data.getClosingBalance()), "true"});
            }
            if (!summary.isEmpty()) {
                WordDocumentBuilder.addParagraph(doc, "一、本期往来汇总（单位：元）", true, 11,
                        ParagraphAlignment.LEFT, 4);
                WordDocumentBuilder.addSummaryTable(doc, summary);
            }

            if (showStatementSection(reqVO.getSections(), "delivery")) {
                WordDocumentBuilder.addParagraph(doc, "二、本期发货明细", true, 11, ParagraphAlignment.LEFT, 4);
                String[] headers = {"日期", "发货单号", "订单号", "产品名称", "规格", "数量/重量", "单价(元)", "金额(元)", "已付(元)", "欠款(元)", "备注"};
                int[] widths = {650, 950, 900, 1200, 850, 950, 800, 850, 850, 850, 788};
                ParagraphAlignment[] aligns = {
                        ParagraphAlignment.CENTER, ParagraphAlignment.CENTER, ParagraphAlignment.CENTER,
                        ParagraphAlignment.LEFT, ParagraphAlignment.LEFT,
                        ParagraphAlignment.RIGHT, ParagraphAlignment.RIGHT, ParagraphAlignment.RIGHT,
                        ParagraphAlignment.RIGHT, ParagraphAlignment.RIGHT, ParagraphAlignment.LEFT};
                List<String[]> rows = new ArrayList<>();
                for (CustomerStatementRespVO.DeliveryLine line : data.getDeliveryLines()) {
                    rows.add(new String[]{
                            text(line.getDeliveryDate()), text(line.getDeliveryNo()), text(line.getOrderNo()),
                            text(line.getProductName()), text(line.getSpec()),
                            qty(line.getQuantity()) + " " + text(line.getUnit()),
                            money(line.getUnitPrice()), money(line.getAmount()),
                            money(line.getPaidAmount()), money(line.getUnpaidAmount()),
                            text(line.getRemark())});
                }
                rows.add(new String[]{"合计", "", "", "", "", qty(data.getTotalWeight()), "",
                        money(data.getDeliveryAmount()), money(data.getTotalPaidAmount()),
                        money(data.getTotalUnpaidAmount()), ""});
                WordDocumentBuilder.addDataTable(doc, headers, rows, widths, aligns);
            }

            if (showStatementSection(reqVO.getSections(), "adjustment")) {
                WordDocumentBuilder.addParagraph(doc, "三、退货 / 折让明细", true, 11, ParagraphAlignment.LEFT, 4);
                WordDocumentBuilder.addDataTable(doc,
                        new String[]{"日期", "单据号", "类型", "原因 / 备注", "冲减金额(元)"},
                        toAdjustmentRows(data.getAdjustmentLines()),
                        new int[]{1200, 1700, 1000, 3538, 2200},
                        new ParagraphAlignment[]{ParagraphAlignment.CENTER, ParagraphAlignment.CENTER,
                                ParagraphAlignment.CENTER, ParagraphAlignment.LEFT, ParagraphAlignment.RIGHT});
            }

            if (showStatementSection(reqVO.getSections(), "payment")) {
                WordDocumentBuilder.addParagraph(doc, "四、收款明细", true, 11, ParagraphAlignment.LEFT, 4);
                WordDocumentBuilder.addDataTable(doc,
                        new String[]{"收款日期", "收款单号", "收款金额(元)", "已核销金额(元)", "备注"},
                        toPaymentRows(data.getPaymentLines()),
                        new int[]{1200, 1900, 1900, 1900, 2738},
                        new ParagraphAlignment[]{ParagraphAlignment.CENTER, ParagraphAlignment.CENTER,
                                ParagraphAlignment.RIGHT, ParagraphAlignment.RIGHT, ParagraphAlignment.LEFT});
            }

            WordDocumentBuilder.addParagraph(doc,
                    "请核对上述期间供货、退货折让、回款及期末欠款余额，核对无误后签章确认；如有差异请注明具体单号及金额。",
                    false, 9, ParagraphAlignment.LEFT, 12);
            WordDocumentBuilder.addSignatureRow(doc,
                    "供货方（盖章）：____________________\n经办人：____________    日期：____________",
                    "客户方（盖章）：____________________\n确认人：____________    日期：____________");
            return WordDocumentBuilder.toBytes(doc);
        } catch (IOException e) {
            throw exception(WORD_REPORT_GENERATE_FAILED, e.getMessage());
        }
    }

    private static boolean showStatementSection(List<String> sections, String key) {
        return sections == null || sections.isEmpty() || sections.contains(key);
    }

    @Override
    public DeliveryNoteRespVO getDeliveryNoteData(DeliveryNoteReqVO reqVO) {
        return wordReportDataService.buildDeliveryNote(reqVO);
    }

    private byte[] renderDeliveryNote(DeliveryNoteRespVO data) {
        try (XWPFDocument doc = WordDocumentBuilder.newDocument()) {
            WordDocumentBuilder.addTitle(doc, "出货单");
            WordDocumentBuilder.addInfoTable(doc, Arrays.asList(
                    new String[]{"出货单号", text(data.getDeliveryNo())},
                    new String[]{"出货日期", formatDateTime(data.getDeliveryTime())},
                    new String[]{"客户名称", text(data.getCustomerName())},
                    new String[]{"关联订单号", text(data.getOrderNo())},
                    new String[]{"联系人", text(data.getContactName())},
                    new String[]{"联系电话", text(data.getContactMobile())},
                    new String[]{"收货地址", text(data.getAddress())}
            ), 2);
            // 司机信息由纸质出货单现场手填，系统只预留空白栏
            WordDocumentBuilder.addParagraph(doc,
                    "司机姓名：________________　司机电话：________________　车牌号：________________",
                    false, 10.5, ParagraphAlignment.LEFT, 6);

            WordDocumentBuilder.addParagraph(doc, "一、出货明细", true, 11, ParagraphAlignment.LEFT, 4);
            String[] headers = {"序号", "产品编码", "产品名称", "规格", "生产批次", "数量", "重量(kg)"};
            int[] widths = {550, 1250, 1900, 1550, 2000, 1100, 1323};
            ParagraphAlignment[] aligns = {
                    ParagraphAlignment.CENTER, ParagraphAlignment.CENTER, ParagraphAlignment.LEFT,
                    ParagraphAlignment.LEFT, ParagraphAlignment.CENTER,
                    ParagraphAlignment.RIGHT, ParagraphAlignment.RIGHT};
            List<String[]> rows = new ArrayList<>();
            int idx = 1;
            for (DeliveryNoteRespVO.DeliveryLine line : data.getLines()) {
                rows.add(new String[]{String.valueOf(idx++), text(line.getProductCode()),
                        text(line.getProductName()), text(line.getSpec()), text(line.getBatchNo()),
                        qty(line.getPackCount()) + (StrUtil.isBlank(line.getUnitName()) ? ""
                                : " " + line.getUnitName()),
                        qty(line.getQuantity()) + " kg"});
            }
            rows.add(new String[]{"合计", "", "", "", "",
                    qty(data.getTotalQuantity()), qty(data.getTotalWeight()) + " kg"});
            WordDocumentBuilder.addDataTable(doc, headers, rows, widths, aligns);

            if (StrUtil.isNotBlank(data.getRemark())) {
                WordDocumentBuilder.addParagraph(doc, "备注：" + data.getRemark(), false, 9,
                        ParagraphAlignment.LEFT, 8);
            }
            WordDocumentBuilder.addParagraph(doc,
                    "收货方签收时请当场核对产品名称、规格、重量及外包装情况；如有短少或破损请在签收栏注明。",
                    false, 9, ParagraphAlignment.LEFT, 12);
            WordDocumentBuilder.addSignatureRow(doc,
                    "发货方（盖章）：____________________\n制单人：____________    发货日期：____________",
                    "收货方签收（盖章）：____________________\n签收人：____________    签收日期：____________");
            return WordDocumentBuilder.toBytes(doc);
        } catch (IOException e) {
            throw exception(WORD_REPORT_GENERATE_FAILED, e.getMessage());
        }
    }

    @Override
    public List<QuotationProductOptionRespVO> getQuotationProductOptions() {
        return wordReportDataService.buildQuotationProductOptions();
    }

    private byte[] renderQuotation(QuotationSaveReqVO reqVO, String quoteNo, LocalDate quoteDate) {
        try (XWPFDocument doc = WordDocumentBuilder.newDocument()) {
            WordDocumentBuilder.addTitle(doc, "报价单");
            WordDocumentBuilder.addInfoTable(doc, Arrays.asList(
                    new String[]{"报价单号", quoteNo},
                    new String[]{"报价日期", quoteDate.format(DATE_FMT)},
                    new String[]{"有效期至", text(reqVO.getValidUntil())},
                    new String[]{"报价人", text(reqVO.getQuoter())},
                    new String[]{"客户名称", text(reqVO.getCustomerName())},
                    new String[]{"联系人", text(reqVO.getContactName())},
                    new String[]{"联系电话", text(reqVO.getContactMobile())},
                    new String[]{"客户地址", text(reqVO.getAddress())}
            ), 2);

            WordDocumentBuilder.addParagraph(doc, "一、报价明细", true, 11, ParagraphAlignment.LEFT, 4);
            String[] headers = {"序号", "产品名称", "规格", "单位", "数量", "重量(kg)", "单价(元/kg)", "金额(元)", "备注"};
            int[] widths = {550, 1550, 1250, 800, 800, 950, 1050, 1150, 1538};
            ParagraphAlignment[] aligns = {
                    ParagraphAlignment.CENTER, ParagraphAlignment.LEFT, ParagraphAlignment.LEFT,
                    ParagraphAlignment.CENTER, ParagraphAlignment.RIGHT, ParagraphAlignment.RIGHT,
                    ParagraphAlignment.RIGHT, ParagraphAlignment.RIGHT, ParagraphAlignment.LEFT};
            List<String[]> rows = new ArrayList<>();
            BigDecimal total = BigDecimal.ZERO;
            int idx = 1;
            for (QuotationSaveReqVO.QuotationItemVO item : reqVO.getItems()) {
                BigDecimal weight = item.getWeight() != null ? item.getWeight() : item.getQuantity();
                BigDecimal amount = item.getAmount() != null ? item.getAmount()
                        : safeMul(weight, item.getUnitPrice());
                total = total.add(nullToZero(amount));
                rows.add(new String[]{String.valueOf(idx++), text(item.getProductName()), text(item.getSpec()),
                        StrUtil.isBlank(item.getUnit()) ? "kg" : item.getUnit(),
                        qty(item.getQuantity()), qty(weight),
                        money(item.getUnitPrice()), money(amount),
                        text(item.getRemark())});
            }
            rows.add(new String[]{"合计", "", "", "", "", "", "", money(total), ""});
            WordDocumentBuilder.addDataTable(doc, headers, rows, widths, aligns);

            WordDocumentBuilder.addParagraph(doc, "报价总金额（小写）：¥ " + money(total) + " 元",
                    true, 10, ParagraphAlignment.RIGHT, 8);
            String terms = StrUtil.isBlank(reqVO.getTerms())
                    ? "1. 本报价在有效期内有效，价格以实际发货规格与重量为准；\n"
                      + "2. 原料行情波动时价格另行商议，最终以双方确认的订单为准；\n"
                      + "3. 结算方式：按实际发货重量结算。"
                    : reqVO.getTerms();
            WordDocumentBuilder.addParagraph(doc, "二、报价说明与条款", true, 11, ParagraphAlignment.LEFT, 4);
            for (String line : terms.split("\\r?\\n")) {
                WordDocumentBuilder.addParagraph(doc, line, false, 9, ParagraphAlignment.LEFT, 2);
            }
            WordDocumentBuilder.addSignatureRow(doc,
                    "报价方（盖章）：____________________\n报价人：____________    日期：____________",
                    "客户确认（盖章）：____________________\n经办人：____________    日期：____________");
            return WordDocumentBuilder.toBytes(doc);
        } catch (IOException e) {
            throw exception(WORD_REPORT_GENERATE_FAILED, e.getMessage());
        }
    }

    private Map<String, String> buildInspectionFields(Map<String, Object> data) {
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
        return fields;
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
            org.apache.poi.xwpf.usermodel.XWPFTable table = doc.createTable(11, 2);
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
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            doc.write(out);
            return out.toByteArray();
        }
    }

    private static List<String[]> toAdjustmentRows(List<CustomerStatementRespVO.AdjustmentLine> lines) {
        List<String[]> rows = new ArrayList<>();
        if (lines != null) {
            for (CustomerStatementRespVO.AdjustmentLine line : lines) {
                rows.add(new String[]{text(line.getBizDate()), text(line.getBizNo()), text(line.getType()),
                        text(line.getReason()), money(line.getAmount())});
            }
        }
        if (rows.isEmpty()) {
            rows.add(new String[]{"", "", "", "本期无退货 / 折让", ""});
        }
        return rows;
    }

    private static List<String[]> toPaymentRows(List<CustomerStatementRespVO.PaymentLine> lines) {
        List<String[]> rows = new ArrayList<>();
        if (lines != null) {
            for (CustomerStatementRespVO.PaymentLine line : lines) {
                rows.add(new String[]{text(line.getReceiptDate()), text(line.getReceiptNo()),
                        money(line.getReceiptAmount()), money(line.getAllocatedAmount()), text(line.getRemark())});
            }
        }
        if (rows.isEmpty()) {
            rows.add(new String[]{"", "", "", "", "本期无收款记录"});
        }
        return rows;
    }

    private static String text(Object value) {
        if (value == null) {
            return "";
        }
        if (value instanceof LocalDate) {
            return ((LocalDate) value).format(DATE_FMT);
        }
        if (value instanceof LocalDateTime) {
            return ((LocalDateTime) value).format(DATE_FMT);
        }
        return String.valueOf(value);
    }

    private static String formatDateTime(LocalDateTime time) {
        return time == null ? "" : time.format(DATE_TIME_FMT);
    }

    private static String money(BigDecimal value) {
        return value == null ? "0.00" : value.setScale(2, RoundingMode.HALF_UP).toPlainString();
    }

    private static String qty(BigDecimal value) {
        return value == null ? "" : value.stripTrailingZeros().toPlainString();
    }

    private static BigDecimal nullToZero(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }

    private static BigDecimal safeMul(BigDecimal q, BigDecimal p) {
        return nullToZero(q).multiply(nullToZero(p));
    }

}
