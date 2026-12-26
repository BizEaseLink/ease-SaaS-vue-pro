package cn.iocoder.yudao.module.fruit.service.excel;

import cn.hutool.core.util.ReflectUtil;
import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.common.exception.ServiceException;
import cn.iocoder.yudao.framework.security.core.service.SecurityFrameworkService;
import cn.iocoder.yudao.module.fruit.dal.mysql.inventory.InventoryTransactionMapper;
import cn.iocoder.yudao.module.fruit.dal.mysql.inventory.inbound.ProductInboundMapper;
import cn.iocoder.yudao.module.fruit.dal.mysql.inventory.outbound.ProductOutboundMapper;
import cn.iocoder.yudao.module.fruit.dal.mysql.receipt.RawMaterialReceiptMapper;
import cn.iocoder.yudao.module.fruit.dal.mysql.record.ProductionLaborDetailMapper;
import cn.iocoder.yudao.module.fruit.dal.mysql.record.ProductionRecordMapper;
import cn.iocoder.yudao.module.fruit.dal.mysql.sales.AccountsReceivableMapper;
import cn.iocoder.yudao.module.fruit.dal.mysql.sales.SalesDeliveryMapper;
import cn.iocoder.yudao.module.fruit.enums.ExcelExportTypeEnum;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.fruit.enums.ErrorCodeConstants.EXCEL_IMPORT_TYPE_UNKNOWN;

/**
 * Excel 导出服务（BE-8.6）
 *
 * 按导出类型分页查询单据/流水/应收数据并生成 xlsx。
 * INV-17：金额列按 query-amount 权限在服务端整列剔除（非前端隐藏、非返回 0）。
 *
 * @author team-lead
 */
@Service
public class ExcelExportService {

    /** 分页导出批次大小，避免大数据量一次性装载 */
    public static final int PAGE_SIZE = 1000;

    @Resource
    private RawMaterialReceiptMapper receiptMapper;
    @Resource
    private ProductionRecordMapper productionRecordMapper;
    @Resource
    private ProductionLaborDetailMapper laborDetailMapper;
    @Resource
    private ProductInboundMapper productInboundMapper;
    @Resource
    private ProductOutboundMapper productOutboundMapper;
    @Resource
    private SalesDeliveryMapper salesDeliveryMapper;
    @Resource
    private AccountsReceivableMapper accountsReceivableMapper;
    @Resource
    private InventoryTransactionMapper inventoryTransactionMapper;
    @Resource
    private SecurityFrameworkService securityFrameworkService;

    /**
     * 导出 xlsx 字节数组
     *
     * @param type      导出类型
     * @param startTime 起始时间（YYYY-MM-DD 或 YYYY-MM-DD HH:mm:ss，可空）
     * @param endTime   结束时间（同上，可空）
     * @param status    状态过滤（可空）
     * @return xlsx 文件字节数组
     */
    public byte[] export(ExcelExportTypeEnum type, String startTime, String endTime, String status) {
        BaseMapper mapper = resolveMapper(type);
        List<Integer> columns = visibleColumnIndexes(type);
        QueryWrapper<Object> wrapper = buildWrapper(type, startTime, endTime, status);

        try (XSSFWorkbook workbook = new XSSFWorkbook();
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Sheet sheet = workbook.createSheet(type.getLabel());
            CellStyle headerStyle = workbook.createCellStyle();
            Font boldFont = workbook.createFont();
            boldFont.setBold(true);
            headerStyle.setFont(boldFont);

            Row headerRow = sheet.createRow(0);
            for (int c = 0; c < columns.size(); c++) {
                int colIdx = columns.get(c);
                Cell cell = headerRow.createCell(c);
                cell.setCellValue(type.getHeaders()[colIdx]);
                cell.setCellStyle(headerStyle);
                sheet.setColumnWidth(c, 20 * 256);
            }

            int rowIdx = 1;
            int pageNo = 1;
            while (true) {
                Page<?> page = (Page<?>) mapper.selectPage(new Page<>(pageNo, PAGE_SIZE), wrapper);
                List<?> records = page.getRecords();
                for (Object record : records) {
                    Row row = sheet.createRow(rowIdx++);
                    for (int c = 0; c < columns.size(); c++) {
                        String field = type.getFields()[columns.get(c)];
                        row.createCell(c).setCellValue(formatValue(ReflectUtil.getFieldValue(record, field)));
                    }
                }
                if (records.size() < PAGE_SIZE || pageNo >= page.getPages() || (page.getPages() == 0)) {
                    break;
                }
                pageNo++;
            }
            workbook.write(out);
            return out.toByteArray();
        } catch (IOException e) {
            throw new UncheckedIOException("生成 Excel 导出文件失败", e);
        }
    }

    /** 按 INV-17 过滤无权限金额列，返回可见列索引 */
    public List<Integer> visibleColumnIndexes(ExcelExportTypeEnum type) {
        List<Integer> indexes = new ArrayList<>();
        String[] perms = type.getAmountPermissions();
        for (int i = 0; i < perms.length; i++) {
            if (StrUtil.isBlank(perms[i]) || securityFrameworkService.hasPermission(perms[i])) {
                indexes.add(i);
            }
        }
        return indexes;
    }

    private QueryWrapper<Object> buildWrapper(ExcelExportTypeEnum type, String startTime, String endTime, String status) {
        QueryWrapper<Object> wrapper = new QueryWrapper<>();
        if (StrUtil.isNotBlank(type.getDateField())) {
            if (StrUtil.isNotBlank(startTime)) {
                wrapper.ge(type.getDateField(), normalizeTime(startTime, false));
            }
            if (StrUtil.isNotBlank(endTime)) {
                wrapper.le(type.getDateField(), normalizeTime(endTime, true));
            }
        }
        if (StrUtil.isNotBlank(type.getStatusField()) && StrUtil.isNotBlank(status)) {
            wrapper.eq(type.getStatusField(), status);
        }
        return wrapper;
    }

    /** 仅日期时：起始补 00:00:00，结束补 23:59:59，避免漏掉当天数据 */
    private String normalizeTime(String value, boolean endOfDay) {
        String v = value.trim();
        if (v.length() == 10) {
            return endOfDay ? v + " 23:59:59" : v + " 00:00:00";
        }
        return v;
    }

    private BaseMapper resolveMapper(ExcelExportTypeEnum type) {
        switch (type) {
            case RAW_RECEIPT: return receiptMapper;
            case PRODUCTION_RECORD: return productionRecordMapper;
            case LABOR_DETAIL: return laborDetailMapper;
            case PRODUCT_INBOUND: return productInboundMapper;
            case PRODUCT_OUTBOUND: return productOutboundMapper;
            case SALES_DELIVERY: return salesDeliveryMapper;
            case ACCOUNTS_RECEIVABLE: return accountsReceivableMapper;
            case INVENTORY_TRANSACTION: return inventoryTransactionMapper;
            default: throw exception(EXCEL_IMPORT_TYPE_UNKNOWN, type.getType());
        }
    }

    private String formatValue(Object value) {
        if (value == null) return "";
        if (value instanceof BigDecimal) return ((BigDecimal) value).toPlainString();
        return String.valueOf(value);
    }
}
