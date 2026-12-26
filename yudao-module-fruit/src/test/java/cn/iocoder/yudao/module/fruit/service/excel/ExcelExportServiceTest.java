package cn.iocoder.yudao.module.fruit.service.excel;

import cn.iocoder.yudao.framework.security.core.service.SecurityFrameworkService;
import cn.iocoder.yudao.module.fruit.dal.dataobject.sales.SalesDeliveryDO;
import cn.iocoder.yudao.module.fruit.dal.mysql.sales.SalesDeliveryMapper;
import cn.iocoder.yudao.module.fruit.enums.ExcelExportTypeEnum;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.ByteArrayInputStream;
import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * BE-8.6 Excel 导出服务单元测试：INV-17 金额列过滤 / 表头与数据生成 / 空数据导出。
 */
@ExtendWith(MockitoExtension.class)
public class ExcelExportServiceTest {

    @InjectMocks
    private ExcelExportService excelExportService;

    @Mock
    private SecurityFrameworkService securityFrameworkService;
    @Mock
    private SalesDeliveryMapper salesDeliveryMapper;

    @Test
    void testVisibleColumnIndexes_amountColumnHiddenWithoutPermission() {
        when(securityFrameworkService.hasPermission("fruit:raw-receipt:query-amount")).thenReturn(false);
        List<Integer> indexes = excelExportService.visibleColumnIndexes(ExcelExportTypeEnum.RAW_RECEIPT);
        assertEquals(9, indexes.size());
        assertFalse(indexes.contains(8)); // totalAmount 列被剔除
    }

    @Test
    void testVisibleColumnIndexes_amountColumnShownWithPermission() {
        when(securityFrameworkService.hasPermission("fruit:raw-receipt:query-amount")).thenReturn(true);
        List<Integer> indexes = excelExportService.visibleColumnIndexes(ExcelExportTypeEnum.RAW_RECEIPT);
        assertEquals(10, indexes.size());
        assertTrue(indexes.contains(8));
    }

    @Test
    void testExport_deliveryWithAmountPermission() throws Exception {
        when(securityFrameworkService.hasPermission("fruit:sales-delivery:query-amount")).thenReturn(true);
        Page<SalesDeliveryDO> page = new Page<>(1, ExcelExportService.PAGE_SIZE, 1);
        page.setRecords(Collections.singletonList(new SalesDeliveryDO()
                .setDeliveryNo("D2026120001")
                .setTotalAmount(new BigDecimal("100.50"))));
        when(salesDeliveryMapper.selectPage(org.mockito.ArgumentMatchers.<Page<SalesDeliveryDO>>any(), any())).thenReturn(page);

        byte[] data = excelExportService.export(ExcelExportTypeEnum.SALES_DELIVERY, null, null, null);
        assertNotNull(data);
        try (Workbook wb = new XSSFWorkbook(new ByteArrayInputStream(data))) {
            Sheet sheet = wb.getSheetAt(0);
            assertEquals("销售发货单", sheet.getSheetName());
            Row header = sheet.getRow(0);
            assertEquals(9, header.getLastCellNum());
            assertEquals("发货单号", header.getCell(0).getStringCellValue());
            assertEquals("发货总金额(元)", header.getCell(5).getStringCellValue());
            Row row = sheet.getRow(1);
            assertNotNull(row);
            assertEquals("D2026120001", row.getCell(0).getStringCellValue());
            assertEquals("100.50", row.getCell(5).getStringCellValue());
        }
        verify(salesDeliveryMapper).selectPage(org.mockito.ArgumentMatchers.<Page<SalesDeliveryDO>>any(), any());
    }

    @Test
    void testExport_deliveryWithoutAmountPermission_noAmountColumn() throws Exception {
        when(securityFrameworkService.hasPermission("fruit:sales-delivery:query-amount")).thenReturn(false);
        Page<SalesDeliveryDO> page = new Page<>(1, ExcelExportService.PAGE_SIZE, 1);
        page.setRecords(Collections.singletonList(new SalesDeliveryDO()
                .setDeliveryNo("D2026120001")
                .setStatus("CONFIRMED")
                .setTotalAmount(new BigDecimal("100.50"))));
        when(salesDeliveryMapper.selectPage(org.mockito.ArgumentMatchers.<Page<SalesDeliveryDO>>any(), any())).thenReturn(page);

        byte[] data = excelExportService.export(ExcelExportTypeEnum.SALES_DELIVERY, null, null, null);
        try (Workbook wb = new XSSFWorkbook(new ByteArrayInputStream(data))) {
            Sheet sheet = wb.getSheetAt(0);
            Row header = sheet.getRow(0);
            assertEquals(8, header.getLastCellNum()); // 金额列整列剔除
            for (int i = 0; i < header.getLastCellNum(); i++) {
                assertNotEquals("发货总金额(元)", header.getCell(i).getStringCellValue());
            }
            Row row = sheet.getRow(1);
            assertEquals("D2026120001", row.getCell(0).getStringCellValue());
            assertEquals("CONFIRMED", row.getCell(5).getStringCellValue());
        }
    }

    @Test
    void testExport_emptyData_headerOnly() throws Exception {
        Page<SalesDeliveryDO> page = new Page<>(1, ExcelExportService.PAGE_SIZE, 0);
        page.setRecords(Collections.emptyList());
        when(salesDeliveryMapper.selectPage(org.mockito.ArgumentMatchers.<Page<SalesDeliveryDO>>any(), any())).thenReturn(page);

        byte[] data = excelExportService.export(ExcelExportTypeEnum.SALES_DELIVERY, null, null, null);
        try (Workbook wb = new XSSFWorkbook(new ByteArrayInputStream(data))) {
            Sheet sheet = wb.getSheetAt(0);
            assertEquals(1, sheet.getLastRowNum() + 1); // 仅表头
        }
    }
}
