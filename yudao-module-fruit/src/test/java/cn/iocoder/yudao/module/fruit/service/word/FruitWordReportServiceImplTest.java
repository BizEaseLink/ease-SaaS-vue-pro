package cn.iocoder.yudao.module.fruit.service.word;

import cn.iocoder.yudao.framework.security.core.service.SecurityFrameworkService;
import cn.iocoder.yudao.module.fruit.controller.admin.word.vo.CustomerStatementReqVO;
import cn.iocoder.yudao.module.fruit.controller.admin.word.vo.CustomerStatementRespVO;
import cn.iocoder.yudao.module.fruit.controller.admin.word.vo.DeliveryNoteReqVO;
import cn.iocoder.yudao.module.fruit.controller.admin.word.vo.DeliveryNoteRespVO;
import cn.iocoder.yudao.module.fruit.controller.admin.word.vo.FruitWordReportRecordRespVO;
import cn.iocoder.yudao.module.fruit.controller.admin.word.vo.QuotationSaveReqVO;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Word 单据报告服务单测：检验报告占位符/金额权限，以及对账表、出货单、报价单生成
 */
@ExtendWith(MockitoExtension.class)
class FruitWordReportServiceImplTest {

    @InjectMocks
    private FruitWordReportServiceImpl wordReportService;

    @Mock
    private SecurityFrameworkService securityFrameworkService;

    @Mock
    private FruitWordReportDataService wordReportDataService;

    @Mock
    private FruitWordReportRecordService wordReportRecordService;

    private static String allText(XWPFDocument doc) throws Exception {
        StringBuilder sb = new StringBuilder();
        doc.getParagraphs().forEach(p -> sb.append(p.getText()).append("\n"));
        doc.getTables().forEach(t -> t.getRows().forEach(r -> r.getTableCells().forEach(c -> sb.append(c.getText()).append(" "))));
        return sb.toString();
    }

    @Test
    void testGenerate_withAmountPermission() throws Exception {
        when(securityFrameworkService.hasPermission("fruit:cost:query-amount")).thenReturn(true);
        Map<String, Object> data = new HashMap<>();
        data.put("productName", "冻干草莓");
        data.put("batchNo", "B20261226001");
        data.put("amount", "1280.00");

        byte[] docx = wordReportService.generateInspectionReport(data);
        assertTrue(docx.length > 0);
        try (XWPFDocument doc = new XWPFDocument(new ByteArrayInputStream(docx))) {
            String allText = doc.getParagraphs().get(1).getText() + "|"
                    + doc.getTables().get(0).getRow(0).getCell(1).getText() + "|"
                    + doc.getTables().get(0).getRow(2).getCell(1).getText() + "|"
                    + doc.getTables().get(0).getRow(10).getCell(1).getText();
            assertTrue(allText.contains("冻干草莓"));
            assertTrue(allText.contains("B20261226001"));
            assertTrue(allText.contains("1280.00"));
        }
    }

    @Test
    void testGenerate_withoutAmountPermission_stripsAmount() throws Exception {
        when(securityFrameworkService.hasPermission("fruit:cost:query-amount")).thenReturn(false);
        Map<String, Object> data = new HashMap<>();
        data.put("productName", "冻干草莓");
        data.put("amount", "1280.00");

        byte[] docx = wordReportService.generateInspectionReport(data);
        try (XWPFDocument doc = new XWPFDocument(new ByteArrayInputStream(docx))) {
            String amountCell = doc.getTables().get(0).getRow(10).getCell(1).getText();
            assertEquals("", amountCell);
            assertEquals("冻干草莓", doc.getTables().get(0).getRow(0).getCell(1).getText());
        }
    }

    @Test
    void testGenerateInspectionWithCustomTemplate() throws Exception {
        when(securityFrameworkService.hasPermission("fruit:cost:query-amount")).thenReturn(false);
        byte[] template;
        try (XWPFDocument doc = new XWPFDocument()) {
            doc.createParagraph().createRun().setText("检验：{{productName}} 金额：{{amount}} 批次：{{batchNo}}");
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            doc.write(out);
            template = out.toByteArray();
        }
        Map<String, Object> data = new HashMap<>();
        data.put("productName", "冻干芒果");
        data.put("amount", "99.00");
        data.put("batchNo", "B001");

        byte[] docx = wordReportService.generateInspectionReportWithTemplate(template, data);
        try (XWPFDocument doc = new XWPFDocument(new ByteArrayInputStream(docx))) {
            String text = allText(doc);
            assertTrue(text.contains("冻干芒果"));
            assertTrue(text.contains("B001"));
            assertFalse(text.contains("99.00"));
            assertFalse(text.contains("{{amount}}"));
        }
    }

    @Test
    void testGenerateCustomerStatement() throws Exception {
        CustomerStatementReqVO req = new CustomerStatementReqVO();
        req.setCustomerId(1L);
        req.setStartDate(LocalDate.of(2026, 12, 1));
        req.setEndDate(LocalDate.of(2026, 12, 31));

        CustomerStatementRespVO data = new CustomerStatementRespVO();
        data.setCustomerName("深圳生鲜贸易");
        data.setStartDate(req.getStartDate());
        data.setEndDate(req.getEndDate());
        data.setOpeningBalance(new BigDecimal("100.00"));
        data.setDeliveryAmount(new BigDecimal("1280.00"));
        data.setReturnAmount(BigDecimal.ZERO);
        data.setDiscountAmount(new BigDecimal("20.00"));
        data.setPaidAmount(new BigDecimal("500.00"));
        data.setClosingBalance(new BigDecimal("860.00"));
        data.setTotalWeight(new BigDecimal("64.000"));
        data.setTotalPaidAmount(new BigDecimal("500.00"));
        data.setTotalUnpaidAmount(new BigDecimal("760.00"));
        CustomerStatementRespVO.DeliveryLine line = new CustomerStatementRespVO.DeliveryLine();
        line.setDeliveryDate(LocalDate.of(2026, 12, 14));
        line.setDeliveryNo("FH20261214001");
        line.setProductName("冻干草莓");
        line.setQuantity(new BigDecimal("64.000"));
        line.setUnitPrice(new BigDecimal("20.00"));
        line.setAmount(new BigDecimal("1280.00"));
        line.setPaidAmount(new BigDecimal("500.00"));
        line.setUnpaidAmount(new BigDecimal("760.00"));
        data.setDeliveryLines(Collections.singletonList(line));
        data.setAdjustmentLines(Collections.emptyList());
        CustomerStatementRespVO.PaymentLine payment = new CustomerStatementRespVO.PaymentLine();
        payment.setReceiptDate(LocalDate.of(2026, 12, 20));
        payment.setReceiptNo("SK20261220001");
        payment.setAllocatedAmount(new BigDecimal("500.00"));
        data.setPaymentLines(Collections.singletonList(payment));
        when(wordReportDataService.buildCustomerStatement(any())).thenReturn(data);

        byte[] docx = wordReportService.generateCustomerStatement(req);
        try (XWPFDocument doc = new XWPFDocument(new ByteArrayInputStream(docx))) {
            String text = allText(doc);
            assertTrue(text.contains("客户对账表"));
            assertTrue(text.contains("深圳生鲜贸易"));
            assertTrue(text.contains("2026-12-01 至 2026-12-31"));
            assertTrue(text.contains("FH20261214001"));
            assertTrue(text.contains("1280.00"));
            assertTrue(text.contains("860.00"));
            assertTrue(text.contains("SK20261220001"));
            assertTrue(text.contains("已付(元)"));
            assertTrue(text.contains("欠款(元)"));
            assertTrue(text.contains("备注"));
            assertTrue(text.contains("500.00"));
            assertTrue(text.contains("760.00"));
        }
        // 只选发货明细时，不输出退货折让与收款明细章节
        req.setSections(Collections.singletonList("delivery"));
        try (XWPFDocument doc = new XWPFDocument(new ByteArrayInputStream(wordReportService.generateCustomerStatement(req)))) {
            String text = allText(doc);
            assertTrue(text.contains("二、本期发货明细"));
            assertFalse(text.contains("三、退货 / 折让明细"));
            assertFalse(text.contains("四、收款明细"));
            assertFalse(text.contains("SK20261220001"));
        }
        // 汇总项只选期末欠款时，不输出其他汇总行
        req.setSummaryItems(Collections.singletonList("closing"));
        try (XWPFDocument doc = new XWPFDocument(new ByteArrayInputStream(wordReportService.generateCustomerStatement(req)))) {
            String text = allText(doc);
            assertTrue(text.contains("期末欠款余额"));
            assertFalse(text.contains("期初应收余额"));
            assertFalse(text.contains("本期发货金额"));
            assertTrue(text.contains("备注"));
        }
    }

    @Test
    void testGenerateDeliveryNote() throws Exception {
        DeliveryNoteReqVO req = new DeliveryNoteReqVO();
        req.setDeliveryId(7L);
        DeliveryNoteRespVO data = new DeliveryNoteRespVO();
        data.setDeliveryNo("FH20261214001");
        data.setDeliveryTime(LocalDateTime.of(2026, 12, 14, 10, 30));
        data.setCustomerName("深圳生鲜贸易");
        data.setOrderNo("SO20261213001");
        data.setDriverName("李师傅");
        data.setDriverPhone("13800000000");
        data.setVehicleNo("粤B12345");
        data.setTotalAmount(new BigDecimal("1280.00"));
        data.setTotalWeight(new BigDecimal("64.000"));
        data.setTotalQuantity(new BigDecimal("4.000"));
        DeliveryNoteRespVO.DeliveryLine line = new DeliveryNoteRespVO.DeliveryLine();
        line.setProductName("冻干草莓");
        line.setBatchNo("B20261210001");
        line.setQuantity(new BigDecimal("64.000"));
        line.setPackCount(new BigDecimal("4.000"));
        line.setUnitPrice(new BigDecimal("20.00"));
        line.setAmount(new BigDecimal("1280.00"));
        data.setLines(Collections.singletonList(line));
        when(wordReportDataService.buildDeliveryNote(any())).thenReturn(data);

        byte[] docx = wordReportService.generateDeliveryNote(req);
        try (XWPFDocument doc = new XWPFDocument(new ByteArrayInputStream(docx))) {
            String text = allText(doc);
            assertTrue(text.contains("出货单"));
            assertTrue(text.contains("FH20261214001"));
            assertTrue(text.contains("B20261210001"));
            // 司机信息留空白手填栏，不输出系统里的司机数据
            assertTrue(text.contains("司机姓名：________________"));
            assertTrue(text.contains("司机电话：________________"));
            assertTrue(text.contains("车牌号：________________"));
            assertFalse(text.contains("发货仓库"));
            assertFalse(text.contains("李师傅"));
            assertFalse(text.contains("粤B12345"));
            assertTrue(text.contains("数量"));
            assertTrue(text.contains("重量(kg)"));
            // 出货单不展示单价与金额
            assertFalse(text.contains("单价"));
            assertFalse(text.contains("金额"));
            assertFalse(text.contains("1280.00"));
            assertTrue(text.contains("收货方签收"));
        }
    }

    @Test
    void testGenerateQuotation() throws Exception {
        QuotationSaveReqVO req = new QuotationSaveReqVO();
        req.setQuotationNo("Q-20261226-001");
        req.setQuotationDate(LocalDate.of(2026, 12, 26));
        req.setCustomerName("广州果品批发");
        QuotationSaveReqVO.QuotationItemVO item1 = new QuotationSaveReqVO.QuotationItemVO();
        item1.setProductName("冻干草莓");
        item1.setQuantity(new BigDecimal("1"));
        item1.setWeight(new BigDecimal("10"));
        item1.setUnitPrice(new BigDecimal("38.50"));
        item1.setAmount(new BigDecimal("385.00"));
        QuotationSaveReqVO.QuotationItemVO item2 = new QuotationSaveReqVO.QuotationItemVO();
        item2.setProductName("冻干芒果");
        item2.setQuantity(new BigDecimal("20"));
        item2.setUnitPrice(new BigDecimal("30.00"));
        // 不传 amount，服务端按重量×单价计算
        req.setItems(Arrays.asList(item1, item2));

        byte[] docx = wordReportService.generateQuotation(req);
        try (XWPFDocument doc = new XWPFDocument(new ByteArrayInputStream(docx))) {
            String text = allText(doc);
            assertTrue(text.contains("报价单"));
            assertTrue(text.contains("Q-20261226-001"));
            assertTrue(text.contains("广州果品批发"));
            assertTrue(text.contains("冻干草莓"));
            assertTrue(text.contains("冻干芒果"));
            assertTrue(text.contains("重量(kg)"));
            assertTrue(text.contains("985.00"));
        }
    }

    @Test
    void testGetTemplateFields() {
        assertTrue(wordReportService.getTemplateFields().contains("batchNo"));
        assertTrue(wordReportService.getTemplateFields().contains("amount"));
    }

    @Test
    void testGenerateFromRecordSnapshot() throws Exception {
        FruitWordReportRecordRespVO record = new FruitWordReportRecordRespVO();
        record.setReportType("QUOTATION");
        record.setDataJson("{\"quotationNo\":\"Q-SNAP-001\",\"customerName\":\"快照客户\","
                + "\"items\":[{\"productName\":\"冻干草莓\",\"quantity\":1,\"weight\":10,\"unitPrice\":20}]}");
        when(wordReportRecordService.getRecord(99L)).thenReturn(record);

        byte[] docx = wordReportService.generateFromRecord(99L);
        try (XWPFDocument doc = new XWPFDocument(new ByteArrayInputStream(docx))) {
            String text = allText(doc);
            assertTrue(text.contains("Q-SNAP-001"));
            assertTrue(text.contains("快照客户"));
            assertTrue(text.contains("200.00"));
        }
    }

}
