package cn.iocoder.yudao.module.fruit.service.excel;

import cn.iocoder.yudao.framework.common.exception.ServiceException;
import cn.iocoder.yudao.module.fruit.controller.admin.excel.vo.ExcelImportRespVO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.customer.CustomerDO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.employee.EmployeeDO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.supplier.SupplierDO;
import cn.iocoder.yudao.module.fruit.dal.mysql.customer.CustomerMapper;
import cn.iocoder.yudao.module.fruit.dal.mysql.employee.EmployeeMapper;
import cn.iocoder.yudao.module.fruit.dal.mysql.location.WarehouseLocationMapper;
import cn.iocoder.yudao.module.fruit.dal.mysql.product.ProductMapper;
import cn.iocoder.yudao.module.fruit.dal.mysql.supplier.SupplierMapper;
import cn.iocoder.yudao.module.fruit.dal.mysql.type.FruitTypeMapper;
import cn.iocoder.yudao.module.fruit.dal.mysql.warehouse.WarehouseMapper;
import cn.iocoder.yudao.module.fruit.controller.admin.inventory.vo.inbound.ProductInboundSaveReqVO;
import cn.iocoder.yudao.module.fruit.controller.admin.record.vo.ProductionRecordSaveReqVO;
import cn.iocoder.yudao.module.fruit.controller.admin.receipt.vo.RawMaterialReceiptSaveReqVO;
import cn.iocoder.yudao.module.fruit.enums.ExcelImportTypeEnum;
import cn.iocoder.yudao.module.fruit.service.coderule.CodeRuleService;
import cn.iocoder.yudao.module.fruit.service.inventory.ProductInboundService;
import cn.iocoder.yudao.module.fruit.service.inventory.ProductOutboundService;
import cn.iocoder.yudao.module.fruit.service.receipt.RawMaterialReceiptService;
import cn.iocoder.yudao.module.fruit.service.record.ProductionRecordService;
import cn.iocoder.yudao.module.fruit.service.sales.SalesDeliveryService;
import cn.iocoder.yudao.module.system.api.dict.DictDataApi;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;

import static cn.iocoder.yudao.module.fruit.enums.ErrorCodeConstants.EXCEL_IMPORT_HEADER_INVALID;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * BE-8.5 Excel 导入服务单元测试：模板生成 / 全量校验 / 部分失败不写库 / D13 编码唯一。
 */
@ExtendWith(MockitoExtension.class)
public class ExcelImportServiceTest {

    @InjectMocks
    private ExcelImportService excelImportService;

    @Mock
    private SupplierMapper supplierMapper;
    @Mock
    private CustomerMapper customerMapper;
    @Mock
    private EmployeeMapper employeeMapper;
    @Mock
    private ProductMapper productMapper;
    @Mock
    private WarehouseMapper warehouseMapper;
    @Mock
    private WarehouseLocationMapper warehouseLocationMapper;
    @Mock
    private FruitTypeMapper fruitTypeMapper;
    @Mock
    private CodeRuleService codeRuleService;
    @Mock
    private DictDataApi dictDataApi;
    @Mock
    private RawMaterialReceiptService rawMaterialReceiptService;
    @Mock
    private ProductionRecordService productionRecordService;
    @Mock
    private ProductInboundService productInboundService;
    @Mock
    private ProductOutboundService productOutboundService;
    @Mock
    private SalesDeliveryService salesDeliveryService;

    @Test
    void testGenerateTemplate_allTypes() throws IOException {
        ExcelTemplateService templateService = new ExcelTemplateService();
        for (ExcelImportTypeEnum type : ExcelImportTypeEnum.values()) {
            byte[] data = templateService.generateTemplate(type);
            assertNotNull(data);
            assertTrue(data.length > 0);
            try (Workbook wb = new XSSFWorkbook(new ByteArrayInputStream(data))) {
                assertEquals(2, wb.getNumberOfSheets(), type.getType());
                assertEquals("导入模板", wb.getSheetName(0));
                assertEquals("填写说明", wb.getSheetName(1));
                Row header = wb.getSheetAt(0).getRow(0);
                for (int i = 0; i < type.getHeaders().length; i++) {
                    assertEquals(type.getHeaders()[i], header.getCell(i).getStringCellValue());
                }
            }
        }
    }

    @Test
    void testImportSupplier_validationErrors_noWrite() throws IOException {
        String[][] rows = {
                {"S001", "", "", "", "1", ""},
                {"S002", "XX果品", "", "", "2", ""}
        };
        byte[] xlsx = buildXlsx(ExcelImportTypeEnum.SUPPLIER, rows);
        ExcelImportRespVO resp = excelImportService.importExcel(
                ExcelImportTypeEnum.SUPPLIER, new ByteArrayInputStream(xlsx));

        assertEquals(2, resp.getTotal());
        assertEquals(0, resp.getSuccessCount());
        assertEquals(2, resp.getFailCount());
        assertEquals(2, resp.getErrors().size());
        assertEquals(2, resp.getErrors().get(0).getRow());
        assertEquals("名称", resp.getErrors().get(0).getField());
        assertEquals(3, resp.getErrors().get(1).getRow());
        assertEquals("状态", resp.getErrors().get(1).getField());
        verify(supplierMapper, never()).insert((SupplierDO) any());
    }

    @Test
    void testImportSupplier_codeDuplicateInFile_noWrite() throws IOException {
        String[][] rows = {
                {"S001", "甲公司", "", "", "1", ""},
                {"S001", "乙公司", "", "", "1", ""}
        };
        byte[] xlsx = buildXlsx(ExcelImportTypeEnum.SUPPLIER, rows);
        ExcelImportRespVO resp = excelImportService.importExcel(
                ExcelImportTypeEnum.SUPPLIER, new ByteArrayInputStream(xlsx));

        assertEquals(0, resp.getSuccessCount());
        assertEquals(2, resp.getFailCount());
        assertEquals(2, resp.getErrors().size());
        assertTrue(resp.getErrors().stream().allMatch(e -> e.getField().equals("编码")));
        verifyNoInteractions(supplierMapper);
    }

    @Test
    void testImportSupplier_codeOccupiedIncludeDeleted_noWrite() throws IOException {
        when(supplierMapper.selectByCodeIncludeDeleted("S001")).thenReturn(new SupplierDO().setId(1L));
        String[][] rows = {{"S001", "甲公司", "", "", "1", ""}};
        byte[] xlsx = buildXlsx(ExcelImportTypeEnum.SUPPLIER, rows);
        ExcelImportRespVO resp = excelImportService.importExcel(
                ExcelImportTypeEnum.SUPPLIER, new ByteArrayInputStream(xlsx));

        assertEquals(0, resp.getSuccessCount());
        assertEquals(1, resp.getFailCount());
        assertEquals(1, resp.getErrors().size());
        assertTrue(resp.getErrors().get(0).getMessage().contains("含已删除记录"));
        verify(supplierMapper, never()).insert((SupplierDO) any());
    }

    @Test
    void testImportSupplier_success() throws IOException {
        when(supplierMapper.selectByCodeIncludeDeleted("S001")).thenReturn(null);
        String[][] rows = {{"S001", "甲公司", "张三", "13800000000", "1", ""}};
        byte[] xlsx = buildXlsx(ExcelImportTypeEnum.SUPPLIER, rows);
        ExcelImportRespVO resp = excelImportService.importExcel(
                ExcelImportTypeEnum.SUPPLIER, new ByteArrayInputStream(xlsx));

        assertEquals(1, resp.getTotal());
        assertEquals(1, resp.getSuccessCount());
        assertEquals(0, resp.getFailCount());
        assertTrue(resp.getErrors().isEmpty());
        verify(supplierMapper).insert((SupplierDO) any());
    }

    @Test
    void testImportMobileFormat_invalid_noWrite() throws IOException {
        String[][] supplierRows = {{"S001", "甲公司", "张三", "not-a-phone", "1", ""}};
        ExcelImportRespVO supplierResp = excelImportService.importExcel(
                ExcelImportTypeEnum.SUPPLIER, new ByteArrayInputStream(buildXlsx(ExcelImportTypeEnum.SUPPLIER, supplierRows)));
        assertEquals(0, supplierResp.getSuccessCount());
        assertEquals(1, supplierResp.getFailCount());
        assertEquals("联系电话", supplierResp.getErrors().get(0).getField());
        assertTrue(supplierResp.getErrors().get(0).getMessage().contains("11 位"));
        verify(supplierMapper, never()).insert((SupplierDO) any());

        String[][] customerRows = {{"C001", "甲客户", "李四", "12345", "XX路", "1", ""}};
        ExcelImportRespVO customerResp = excelImportService.importExcel(
                ExcelImportTypeEnum.CUSTOMER, new ByteArrayInputStream(buildXlsx(ExcelImportTypeEnum.CUSTOMER, customerRows)));
        assertEquals(0, customerResp.getSuccessCount());
        assertEquals("联系电话", customerResp.getErrors().get(0).getField());
        verify(customerMapper, never()).insert((CustomerDO) any());

        String[][] employeeRows = {{"E001", "王五", "abc", "1", ""}};
        ExcelImportRespVO employeeResp = excelImportService.importExcel(
                ExcelImportTypeEnum.EMPLOYEE, new ByteArrayInputStream(buildXlsx(ExcelImportTypeEnum.EMPLOYEE, employeeRows)));
        assertEquals(0, employeeResp.getSuccessCount());
        assertEquals("手机号", employeeResp.getErrors().get(0).getField());
        verify(employeeMapper, never()).insert((EmployeeDO) any());
    }

    @Test
    void testImportSupplier_headerMismatch() throws IOException {
        final byte[] badXlsx;
        try (Workbook wb = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Sheet sheet = wb.createSheet("导入模板");
            Row row = sheet.createRow(0);
            row.createCell(0).setCellValue("错误表头");
            wb.write(out);
            badXlsx = out.toByteArray();
        }
        ServiceException ex = assertThrows(ServiceException.class, () -> excelImportService.importExcel(
                ExcelImportTypeEnum.SUPPLIER, new ByteArrayInputStream(badXlsx)));
        assertEquals(EXCEL_IMPORT_HEADER_INVALID.getCode(), ex.getCode());
        verifyNoInteractions(supplierMapper);
    }

    @Test
    void testGenerateTemplate_statusHeaderAndSample_consistentWithExport() throws IOException {
        ExcelTemplateService templateService = new ExcelTemplateService();
        for (ExcelImportTypeEnum type : new ExcelImportTypeEnum[]{
                ExcelImportTypeEnum.SUPPLIER, ExcelImportTypeEnum.CUSTOMER, ExcelImportTypeEnum.EMPLOYEE,
                ExcelImportTypeEnum.PRODUCT, ExcelImportTypeEnum.WAREHOUSE, ExcelImportTypeEnum.WAREHOUSE_LOCATION}) {
            try (Workbook wb = new XSSFWorkbook(new ByteArrayInputStream(templateService.generateTemplate(type)))) {
                String[] headers = type.getHeaders();
                String[] sample = type.getSample();
                int statusIndex = -1;
                for (int i = 0; i < headers.length; i++) {
                    if ("状态（0开启 1停用）".equals(headers[i])) {
                        statusIndex = i;
                    }
                }
                assertTrue(statusIndex >= 0, type.getType());
                assertEquals("0", sample[statusIndex], type.getType());
                Row instruction = wb.getSheet("填写说明").getRow(statusIndex + 1);
                assertTrue(instruction.getCell(1).getStringCellValue().contains("0（开启）或 1（停用）"),
                        type.getType());
            }
        }
    }

    @Test
    void testImportSupplier_legacyHeaderAndChineseStatus() throws IOException {
        String[] headers = {"编码", "名称", "联系人", "联系电话", "状态", "备注"};
        String[][] rows = {
                {"S001", "甲公司", "张三", "13800000000", "开启", ""},
                {"S002", "乙公司", "李四", "13900000000", "停用", ""}
        };
        byte[] xlsx = buildXlsx(headers, rows);
        ExcelImportRespVO resp = excelImportService.importExcel(
                ExcelImportTypeEnum.SUPPLIER, new ByteArrayInputStream(xlsx));

        assertEquals(2, resp.getTotal());
        assertEquals(2, resp.getSuccessCount());
        assertEquals(0, resp.getFailCount());
        ArgumentCaptor<SupplierDO> captor = ArgumentCaptor.forClass(SupplierDO.class);
        verify(supplierMapper, times(2)).insert(captor.capture());
        assertEquals(0, captor.getAllValues().get(0).getStatus());
        assertEquals(1, captor.getAllValues().get(1).getStatus());
    }

    @Test
    void testImportProductionRecord_success() throws IOException {
        when(productionRecordService.createRecord(any(ProductionRecordSaveReqVO.class))).thenReturn(1L);
        String[][] rows = {{"", "1", "2", "3", "2026-12-26", "100.5", "80", ""}};
        byte[] xlsx = buildXlsx(ExcelImportTypeEnum.PRODUCTION_RECORD, rows);
        ExcelImportRespVO resp = excelImportService.importExcel(
                ExcelImportTypeEnum.PRODUCTION_RECORD, new ByteArrayInputStream(xlsx));

        assertEquals(1, resp.getTotal());
        assertEquals(1, resp.getSuccessCount());
        assertEquals(0, resp.getFailCount());
        verify(productionRecordService).createRecord(any(ProductionRecordSaveReqVO.class));
    }

    @Test
    void testImportProductionRecord_fieldErrors_noWrite() throws IOException {
        String[][] rows = {{"", "abc", "", "3", "2026-13-40", "-1", "80", ""}};
        byte[] xlsx = buildXlsx(ExcelImportTypeEnum.PRODUCTION_RECORD, rows);
        ExcelImportRespVO resp = excelImportService.importExcel(
                ExcelImportTypeEnum.PRODUCTION_RECORD, new ByteArrayInputStream(xlsx));

        assertEquals(0, resp.getSuccessCount());
        assertEquals(1, resp.getFailCount());
        assertTrue(resp.getErrors().stream().anyMatch(e -> "生产批次ID".equals(e.getField())));
        assertTrue(resp.getErrors().stream().anyMatch(e -> "生产日期".equals(e.getField())));
        assertTrue(resp.getErrors().stream().anyMatch(e -> "投入重量(kg)".equals(e.getField())));
        verifyNoInteractions(productionRecordService);
    }

    @Test
    void testImportRawReceipt_businessError_rowErrors() throws IOException {
        when(rawMaterialReceiptService.createReceipt(any(RawMaterialReceiptSaveReqVO.class)))
                .thenThrow(new ServiceException(1_100_000_001, "供应商不存在"));
        String[][] rows = {{"", "1", "2", "3", "4", "2026-12-26", "5", "6", "100", "0", "5.5", ""}};
        byte[] xlsx = buildXlsx(ExcelImportTypeEnum.RAW_RECEIPT, rows);
        ExcelImportBusinessException ex = assertThrows(ExcelImportBusinessException.class,
                () -> excelImportService.importExcel(ExcelImportTypeEnum.RAW_RECEIPT, new ByteArrayInputStream(xlsx)));

        assertEquals(1, ex.getTotal());
        assertEquals(1, ex.getErrors().size());
        assertEquals(2, ex.getErrors().get(0).getRow());
        assertTrue(ex.getErrors().get(0).getMessage().contains("供应商不存在"));
    }

    @Test
    void testImportReadOnlyType_notice_noWrite() throws IOException {
        String[][] rows = {{"TX001", "IN", "RAW_RECEIPT", "1", "2", "3", "4", "10", "2026-12-26 10:00:00"}};
        byte[] xlsx = buildXlsx(ExcelImportTypeEnum.INVENTORY_TRANSACTION, rows);
        ExcelImportRespVO resp = excelImportService.importExcel(
                ExcelImportTypeEnum.INVENTORY_TRANSACTION, new ByteArrayInputStream(xlsx));

        assertEquals(1, resp.getTotal());
        assertEquals(0, resp.getSuccessCount());
        assertEquals(0, resp.getFailCount());
        assertNotNull(resp.getNotice());
        assertTrue(resp.getNotice().contains("不写库"));
    }

    /** 按枚举表头 + 给定数据行构造 xlsx（数据物理行号从 2 起） */
    private byte[] buildXlsx(ExcelImportTypeEnum type, String[][] rows) throws IOException {
        return buildXlsx(type.getHeaders(), rows);
    }

    /** 按指定表头 + 给定数据行构造 xlsx（数据物理行号从 2 起） */
    private byte[] buildXlsx(String[] headers, String[][] rows) throws IOException {
        try (Workbook wb = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Sheet sheet = wb.createSheet("导入模板");
            Row header = sheet.createRow(0);
            for (int i = 0; i < headers.length; i++) {
                header.createCell(i).setCellValue(headers[i]);
            }
            for (int r = 0; r < rows.length; r++) {
                Row row = sheet.createRow(r + 1);
                for (int c = 0; c < rows[r].length && c < headers.length; c++) {
                    row.createCell(c).setCellValue(rows[r][c]);
                }
            }
            wb.write(out);
            return out.toByteArray();
        }
    }
}
