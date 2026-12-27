package cn.iocoder.yudao.module.fruit.service.excel;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.common.exception.ServiceException;
import cn.iocoder.yudao.module.fruit.controller.admin.excel.vo.ExcelImportErrorVO;
import cn.iocoder.yudao.module.fruit.controller.admin.excel.vo.ExcelImportRespVO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.customer.CustomerDO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.employee.EmployeeDO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.location.WarehouseLocationDO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.product.ProductDO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.supplier.SupplierDO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.type.FruitTypeDO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.warehouse.WarehouseDO;
import cn.iocoder.yudao.module.fruit.dal.mysql.customer.CustomerMapper;
import cn.iocoder.yudao.module.fruit.dal.mysql.employee.EmployeeMapper;
import cn.iocoder.yudao.module.fruit.dal.mysql.location.WarehouseLocationMapper;
import cn.iocoder.yudao.module.fruit.dal.mysql.product.ProductMapper;
import cn.iocoder.yudao.module.fruit.dal.mysql.supplier.SupplierMapper;
import cn.iocoder.yudao.module.fruit.dal.mysql.type.FruitTypeMapper;
import cn.iocoder.yudao.module.fruit.dal.mysql.warehouse.WarehouseMapper;
import cn.iocoder.yudao.module.fruit.enums.ExcelImportTypeEnum;
import cn.iocoder.yudao.module.fruit.controller.admin.inventory.vo.inbound.ProductInboundSaveReqVO;
import cn.iocoder.yudao.module.fruit.controller.admin.inventory.vo.inbound.ProductInboundItemSaveReqVO;
import cn.iocoder.yudao.module.fruit.controller.admin.inventory.vo.outbound.ProductOutboundSaveReqVO;
import cn.iocoder.yudao.module.fruit.controller.admin.inventory.vo.outbound.ProductOutboundItemSaveReqVO;
import cn.iocoder.yudao.module.fruit.controller.admin.receipt.vo.RawMaterialReceiptSaveReqVO;
import cn.iocoder.yudao.module.fruit.controller.admin.receipt.vo.RawMaterialReceiptItemSaveReqVO;
import cn.iocoder.yudao.module.fruit.controller.admin.record.vo.ProductionRecordSaveReqVO;
import cn.iocoder.yudao.module.fruit.controller.admin.sales.vo.delivery.SalesDeliverySaveReqVO;
import cn.iocoder.yudao.module.fruit.controller.admin.sales.vo.delivery.SalesDeliveryItemSaveReqVO;
import cn.iocoder.yudao.module.fruit.enums.coderule.CodeRuleBizTypeEnum;
import cn.iocoder.yudao.module.fruit.service.coderule.CodeRuleService;
import cn.iocoder.yudao.module.fruit.service.inventory.ProductInboundService;
import cn.iocoder.yudao.module.fruit.service.inventory.ProductOutboundService;
import cn.iocoder.yudao.module.fruit.service.receipt.RawMaterialReceiptService;
import cn.iocoder.yudao.module.fruit.service.record.ProductionRecordService;
import cn.iocoder.yudao.module.fruit.service.sales.SalesDeliveryService;
import cn.iocoder.yudao.module.system.api.dict.DictDataApi;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import javax.annotation.Resource;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.regex.Pattern;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.fruit.enums.ErrorCodeConstants.*;

/**
 * Excel 导入服务
 *
 * 解析 xlsx → 逐行校验（必填/类型/编码唯一 D13/引用存在/字典）→ 收集错误 →
 * 全部通过才写库（@Transactional），有错整体不写库并返回错误行定位。
 *
 * @author backend-dev
 */
@Service
@Validated
public class ExcelImportService {

    private static final String HEADER_CODE = "编码";
    private static final String HEADER_NAME = "名称";
    private static final String HEADER_NAME_EMPLOYEE = "姓名";
    private static final String HEADER_STATUS = "状态";
    /** 模板/列表导出使用的带说明状态表头，解析时归一为「状态」以兼容旧模板 */
    private static final String HEADER_STATUS_LABEL = "状态（0开启 1停用）";
    private static final String STATUS_ENABLED = "开启";
    private static final String STATUS_DISABLED = "停用";
    private static final String HEADER_REMARK = "备注";
    /** 中国大陆手机号格式：11 位，1[3-9] 开头 */
    private static final Pattern MOBILE_PATTERN = Pattern.compile("^1[3-9]\\d{9}$");

    @Resource
    private SupplierMapper supplierMapper;
    @Resource
    private CustomerMapper customerMapper;
    @Resource
    private EmployeeMapper employeeMapper;
    @Resource
    private ProductMapper productMapper;
    @Resource
    private WarehouseMapper warehouseMapper;
    @Resource
    private WarehouseLocationMapper warehouseLocationMapper;
    @Resource
    private FruitTypeMapper fruitTypeMapper;
    @Resource
    private CodeRuleService codeRuleService;
    @Resource
    private DictDataApi dictDataApi;
    @Resource
    private RawMaterialReceiptService rawMaterialReceiptService;
    @Resource
    private ProductionRecordService productionRecordService;
    @Resource
    private ProductInboundService productInboundService;
    @Resource
    private ProductOutboundService productOutboundService;
    @Resource
    private SalesDeliveryService salesDeliveryService;


    /**
     * 导入 Excel
     *
     * @param type 导入类型
     * @param in  xlsx 输入流
     * @return 导入结果（含错误明细）
     */
    @Transactional(rollbackFor = Exception.class)
    public ExcelImportRespVO importExcel(ExcelImportTypeEnum type, InputStream in) {
        List<ExcelImportRowData> rows = parseWorkbook(in, type);
        ExcelImportRespVO resp = new ExcelImportRespVO();
        resp.setTotal(rows.size());
        if (rows.isEmpty()) {
            resp.setSuccessCount(0);
            resp.setFailCount(0);
            return resp;
        }

        // 逐行校验，收集全部错误
        List<ExcelImportErrorVO> errors = validate(type, rows);
        resp.setErrors(errors);
        if (!errors.isEmpty()) {
            resp.setSuccessCount(0);
            resp.setFailCount(distinctRowCount(errors));
            return resp;
        }

        // 全部通过，写库（系统派生数据仅校验不写库，并在 notice 中说明）
        write(type, rows, resp);
        if (resp.getNotice() != null) {
            resp.setSuccessCount(0);
            resp.setFailCount(0);
            return resp;
        }
        resp.setSuccessCount(rows.size());
        resp.setFailCount(0);
        return resp;
    }

    // ==================== 解析 ====================

    private List<ExcelImportRowData> parseWorkbook(InputStream in, ExcelImportTypeEnum type) {
        try (Workbook workbook = WorkbookFactory.create(in)) {
            if (workbook.getNumberOfSheets() == 0) {
                throw exception(EXCEL_IMPORT_FILE_INVALID);
            }
            Sheet sheet = workbook.getSheetAt(0);
            Row headerRow = sheet.getRow(0);
            if (headerRow == null) {
                throw exception(EXCEL_IMPORT_FILE_INVALID);
            }
            DataFormatter formatter = new DataFormatter();

            // 校验表头：所有期望表头必须存在（状态列兼容带说明表头与旧「状态」表头）
            Set<String> expected = new LinkedHashSet<>();
            for (String header : type.getHeaders()) {
                expected.add(normalizeHeader(header));
            }
            Map<Integer, String> headerIndexMap = new HashMap<>();
            for (int i = 0; i < headerRow.getLastCellNum(); i++) {
                Cell cell = headerRow.getCell(i);
                String value = cell == null ? "" : formatter.formatCellValue(cell).trim();
                if (!value.isEmpty()) {
                    headerIndexMap.put(i, normalizeHeader(value));
                }
            }
            if (!headerIndexMap.values().containsAll(expected)) {
                throw exception(EXCEL_IMPORT_HEADER_INVALID);
            }

            // 解析数据行（表头为第 1 行，数据从第 2 行起）
            List<ExcelImportRowData> rows = new ArrayList<>();
            for (int r = 1; r <= sheet.getLastRowNum(); r++) {
                Row row = sheet.getRow(r);
                if (row == null) {
                    continue;
                }
                Map<String, String> values = new LinkedHashMap<>();
                boolean allEmpty = true;
                for (Map.Entry<Integer, String> e : headerIndexMap.entrySet()) {
                    Cell cell = row.getCell(e.getKey());
                    String value = cell == null ? "" : formatter.formatCellValue(cell).trim();
                    values.put(e.getValue(), value);
                    if (!value.isEmpty()) {
                        allEmpty = false;
                    }
                }
                if (allEmpty) {
                    continue;
                }
                rows.add(new ExcelImportRowData(r + 1, values));
            }
            return rows;
        } catch (IOException e) {
            throw exception(EXCEL_IMPORT_FILE_INVALID);
        }
    }

    /** 将带说明的状态表头归一为「状态」，兼容旧模板与列表导出文件 */
    private String normalizeHeader(String header) {
        return HEADER_STATUS_LABEL.equals(header) ? HEADER_STATUS : header;
    }

    // ==================== 校验 ====================

    private List<ExcelImportErrorVO> validate(ExcelImportTypeEnum type, List<ExcelImportRowData> rows) {
        switch (type) {
            case SUPPLIER:
                return validateSupplier(rows);
            case CUSTOMER:
                return validateCustomer(rows);
            case EMPLOYEE:
                return validateEmployee(rows);
            case PRODUCT:
                return validateProduct(rows);
            case WAREHOUSE:
                return validateWarehouse(rows);
            case WAREHOUSE_LOCATION:
                return validateWarehouseLocation(rows);
            case RAW_RECEIPT:
            case PRODUCTION_RECORD:
            case PRODUCT_INBOUND:
            case PRODUCT_OUTBOUND:
            case SALES_DELIVERY:
            case LABOR_DETAIL:
            case ACCOUNTS_RECEIVABLE:
            case INVENTORY_TRANSACTION:
                return ExcelDocumentFieldRules.validateFields(type, rows);
            default:
                throw exception(EXCEL_IMPORT_TYPE_UNKNOWN, type.getType());
        }
    }

    private List<ExcelImportErrorVO> validateSupplier(List<ExcelImportRowData> rows) {
        List<ExcelImportErrorVO> errors = new ArrayList<>();
        for (ExcelImportRowData row : rows) {
            requireText(row, HEADER_NAME, "名称", errors);
            validateMobile(row, "联系电话", errors);
            validateStatus(row, errors);
        }
        validateCodeUnique(rows, errors, HEADER_CODE,
                code -> supplierMapper.selectByCodeIncludeDeleted(code) != null);
        return errors;
    }

    private List<ExcelImportErrorVO> validateCustomer(List<ExcelImportRowData> rows) {
        List<ExcelImportErrorVO> errors = new ArrayList<>();
        for (ExcelImportRowData row : rows) {
            requireText(row, HEADER_NAME, "名称", errors);
            validateMobile(row, "联系电话", errors);
            validateStatus(row, errors);
        }
        validateCodeUnique(rows, errors, HEADER_CODE,
                code -> customerMapper.selectByCodeIncludeDeleted(code) != null);
        return errors;
    }

    private List<ExcelImportErrorVO> validateEmployee(List<ExcelImportRowData> rows) {
        List<ExcelImportErrorVO> errors = new ArrayList<>();
        for (ExcelImportRowData row : rows) {
            requireText(row, HEADER_NAME_EMPLOYEE, "姓名", errors);
            validateMobile(row, "手机号", errors);
            validateStatus(row, errors);
        }
        validateCodeUnique(rows, errors, HEADER_CODE,
                code -> employeeMapper.selectByCodeIncludeDeleted(code) != null);
        return errors;
    }

    private List<ExcelImportErrorVO> validateProduct(List<ExcelImportRowData> rows) {
        List<ExcelImportErrorVO> errors = new ArrayList<>();
        List<Long> fruitTypeIds = new ArrayList<>();
        for (ExcelImportRowData row : rows) {
            requireText(row, HEADER_NAME, "名称", errors);
            requireText(row, "水果品种ID", "水果品种ID", errors);
            requireText(row, "单位", "单位", errors);
            requireText(row, "分类", "分类", errors);
            validateStatus(row, errors);
            validateSafeStock(row, errors);
            // 字典校验
            validateDict("FRUIT_PRODUCT_CATEGORY", row.get("分类"), "分类", row, errors);
            validateDict("FRUIT_UNIT", row.get("单位"), "单位", row, errors);
            // 收集水果品种 ID
            Long fruitTypeId = parseLong(row.get("水果品种ID"));
            if (fruitTypeId != null) {
                fruitTypeIds.add(fruitTypeId);
            }
        }
        validateCodeUnique(rows, errors, HEADER_CODE,
                code -> productMapper.selectByCodeIncludeDeleted(code) != null);
        // 引用存在校验
        Set<Long> existingFruitTypeIds = CollUtil.isEmpty(fruitTypeIds) ? Collections.emptySet()
                : fruitTypeMapper.selectByIds(fruitTypeIds).stream().map(FruitTypeDO::getId).collect(Collectors.toSet());
        validateRefExists(fruitTypeIds, row -> row.get("水果品种ID"), "水果品种ID", "水果品种不存在", errors, rows,
                existingFruitTypeIds);
        return errors;
    }

    private List<ExcelImportErrorVO> validateWarehouse(List<ExcelImportRowData> rows) {
        List<ExcelImportErrorVO> errors = new ArrayList<>();
        for (ExcelImportRowData row : rows) {
            requireText(row, HEADER_NAME, "名称", errors);
            requireText(row, "类型", "类型", errors);
            validateStatus(row, errors);
            validateDict("FRUIT_WAREHOUSE_TYPE", row.get("类型"), "类型", row, errors);
        }
        validateCodeUnique(rows, errors, HEADER_CODE,
                code -> warehouseMapper.selectByCodeIncludeDeleted(code) != null);
        return errors;
    }

    private List<ExcelImportErrorVO> validateWarehouseLocation(List<ExcelImportRowData> rows) {
        List<ExcelImportErrorVO> errors = new ArrayList<>();
        List<Long> warehouseIds = new ArrayList<>();
        for (ExcelImportRowData row : rows) {
            requireText(row, "仓库ID", "仓库ID", errors);
            requireText(row, HEADER_NAME, "名称", errors);
            validateStatus(row, errors);
            Long warehouseId = parseLong(row.get("仓库ID"));
            if (warehouseId != null) {
                warehouseIds.add(warehouseId);
            }
        }
        // 库位编码唯一：仓库内唯一（复合键 仓库ID+编码）
        validateLocationCodeUnique(rows, errors);
        // 引用存在校验
        Set<Long> existingWarehouseIds = CollUtil.isEmpty(warehouseIds) ? Collections.emptySet()
                : warehouseMapper.selectByIds(warehouseIds).stream().map(WarehouseDO::getId).collect(Collectors.toSet());
        validateRefExists(warehouseIds, row -> row.get("仓库ID"), "仓库ID", "仓库不存在", errors, rows,
                existingWarehouseIds);
        return errors;
    }

    // ==================== 通用校验工具 ====================

    private void requireText(ExcelImportRowData row, String header, String fieldLabel, List<ExcelImportErrorVO> errors) {
        if (StrUtil.isBlank(row.get(header))) {
            errors.add(new ExcelImportErrorVO(row.rowNum, fieldLabel, fieldLabel + "不能为空"));
        }
    }

    /** 联系电话/手机号：留空跳过，填写则须为 11 位中国大陆手机号 */
    private void validateMobile(ExcelImportRowData row, String fieldLabel, List<ExcelImportErrorVO> errors) {
        String value = row.get(fieldLabel);
        if (StrUtil.isBlank(value)) {
            return;
        }
        if (!MOBILE_PATTERN.matcher(value.trim()).matches()) {
            errors.add(new ExcelImportErrorVO(row.rowNum, fieldLabel, fieldLabel + "须为 11 位中国大陆手机号"));
        }
    }

    private void validateStatus(ExcelImportRowData row, List<ExcelImportErrorVO> errors) {
        String value = StrUtil.trim(row.get(HEADER_STATUS));
        if (value.isEmpty()) {
            return;
        }
        if (!"0".equals(value) && !"1".equals(value)
                && !STATUS_ENABLED.equals(value) && !STATUS_DISABLED.equals(value)) {
            errors.add(new ExcelImportErrorVO(row.rowNum, HEADER_STATUS, "状态只能为 0（开启）或 1（停用）"));
        }
    }

    private void validateSafeStock(ExcelImportRowData row, List<ExcelImportErrorVO> errors) {
        String value = row.get("安全库存");
        if (StrUtil.isBlank(value)) {
            return;
        }
        try {
            if (new BigDecimal(value).compareTo(BigDecimal.ZERO) < 0) {
                errors.add(new ExcelImportErrorVO(row.rowNum, "安全库存", "安全库存不能为负数"));
            }
        } catch (NumberFormatException e) {
            errors.add(new ExcelImportErrorVO(row.rowNum, "安全库存", "安全库存须为合法数字"));
        }
    }

    private void validateDict(String dictType, String value, String fieldLabel, ExcelImportRowData row, List<ExcelImportErrorVO> errors) {
        if (StrUtil.isBlank(value)) {
            return;
        }
        try {
            dictDataApi.validateDictDataList(dictType, Collections.singletonList(value));
        } catch (ServiceException e) {
            errors.add(new ExcelImportErrorVO(row.rowNum, fieldLabel, fieldLabel + "值非法：" + value));
        }
    }

    /**
     * 编码唯一校验：行内去重 + 与库中已有编码（含已删除行，D13）比对
     */
    private void validateCodeUnique(List<ExcelImportRowData> rows, List<ExcelImportErrorVO> errors, String header,
                                    Function<String, Boolean> dbOccupied) {
        Map<String, List<ExcelImportRowData>> batchMap = new LinkedHashMap<>();
        for (ExcelImportRowData row : rows) {
            String code = row.get(header);
            if (StrUtil.isNotBlank(code)) {
                batchMap.computeIfAbsent(code, k -> new ArrayList<>()).add(row);
            }
        }
        for (Map.Entry<String, List<ExcelImportRowData>> entry : batchMap.entrySet()) {
            List<ExcelImportRowData> group = entry.getValue();
            if (group.size() > 1) {
                for (ExcelImportRowData row : group) {
                    errors.add(new ExcelImportErrorVO(row.rowNum, header, "编码重复（与导入文件内其他行重复）"));
                }
            } else if (dbOccupied.apply(entry.getKey())) {
                errors.add(new ExcelImportErrorVO(group.get(0).rowNum, header, "编码已存在（含已删除记录，暂不可复用）"));
            }
        }
    }

    /**
     * 库位编码唯一：仓库内唯一（复合键 仓库ID+编码）
     */
    private void validateLocationCodeUnique(List<ExcelImportRowData> rows, List<ExcelImportErrorVO> errors) {
        Map<String, List<ExcelImportRowData>> batchMap = new LinkedHashMap<>();
        for (ExcelImportRowData row : rows) {
            String warehouseId = row.get("仓库ID");
            String code = row.get(HEADER_CODE);
            if (StrUtil.isNotBlank(warehouseId) && StrUtil.isNotBlank(code)) {
                batchMap.computeIfAbsent(warehouseId + "" + code, k -> new ArrayList<>()).add(row);
            }
        }
        for (Map.Entry<String, List<ExcelImportRowData>> entry : batchMap.entrySet()) {
            List<ExcelImportRowData> group = entry.getValue();
            if (group.size() > 1) {
                for (ExcelImportRowData row : group) {
                    errors.add(new ExcelImportErrorVO(row.rowNum, HEADER_CODE, "该仓库下库位编码重复（与导入文件内其他行重复）"));
                }
            } else {
                ExcelImportRowData row = group.get(0);
                Long warehouseId = parseLong(row.get("仓库ID"));
                if (warehouseId != null && warehouseLocationMapper.selectByWarehouseIdAndCodeIncludeDeleted(warehouseId, row.get(HEADER_CODE)) != null) {
                    errors.add(new ExcelImportErrorVO(row.rowNum, HEADER_CODE, "该仓库下库位编码已存在（含已删除记录，暂不可复用）"));
                }
            }
        }
    }

    /**
     * 引用存在校验：批量查询存在的 ID 集合，逐行校验
     */
    private void validateRefExists(List<Long> ids, Function<ExcelImportRowData, String> idGetter, String fieldLabel,
                                   String notExistsMsg, List<ExcelImportErrorVO> errors, List<ExcelImportRowData> rows,
                                   Set<Long> existingIds) {
        Set<Long> validIds = existingIds == null ? Collections.emptySet() : existingIds;
        for (ExcelImportRowData row : rows) {
            String raw = idGetter.apply(row);
            if (StrUtil.isBlank(raw)) {
                continue;
            }
            Long id = parseLong(raw);
            if (id == null) {
                errors.add(new ExcelImportErrorVO(row.rowNum, fieldLabel, fieldLabel + "格式错误，须为数字"));
            } else if (!validIds.contains(id)) {
                errors.add(new ExcelImportErrorVO(row.rowNum, fieldLabel, notExistsMsg));
            }
        }
    }

    private Long parseLong(String value) {
        if (StrUtil.isBlank(value)) {
            return null;
        }
        try {
            return Long.parseLong(value.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private Integer distinctRowCount(List<ExcelImportErrorVO> errors) {
        return (int) errors.stream().map(ExcelImportErrorVO::getRow).distinct().count();
    }

    // ==================== 写库 ====================

    private void write(ExcelImportTypeEnum type, List<ExcelImportRowData> rows, ExcelImportRespVO resp) {
        if (ExcelDocumentFieldRules.isReadOnly(type)) {
            resp.setNotice(ExcelDocumentFieldRules.readOnlyNotice(type));
            return;
        }
        List<ExcelImportErrorVO> errors = new ArrayList<>();
        switch (type) {
            case SUPPLIER:
                for (ExcelImportRowData row : rows) writeSupplier(row);
                break;
            case CUSTOMER:
                for (ExcelImportRowData row : rows) writeCustomer(row);
                break;
            case EMPLOYEE:
                for (ExcelImportRowData row : rows) writeEmployee(row);
                break;
            case PRODUCT:
                for (ExcelImportRowData row : rows) writeProduct(row);
                break;
            case WAREHOUSE:
                for (ExcelImportRowData row : rows) writeWarehouse(row);
                break;
            case WAREHOUSE_LOCATION:
                for (ExcelImportRowData row : rows) writeWarehouseLocation(row);
                break;
            case RAW_RECEIPT:
                for (ExcelImportRowData row : rows) writeRawReceipt(row, errors);
                break;
            case PRODUCTION_RECORD:
                for (ExcelImportRowData row : rows) writeProductionRecord(row, errors);
                break;
            case PRODUCT_INBOUND:
                for (ExcelImportRowData row : rows) writeProductInbound(row, errors);
                break;
            case PRODUCT_OUTBOUND:
                for (ExcelImportRowData row : rows) writeProductOutbound(row, errors);
                break;
            case SALES_DELIVERY:
                for (ExcelImportRowData row : rows) writeSalesDelivery(row, errors);
                break;
            default:
                throw exception(EXCEL_IMPORT_TYPE_UNKNOWN, type.getType());
        }
        // 任一业务校验/写库失败，抛异常触发事务整体回滚，由 Controller 转为行级错误响应
        if (!errors.isEmpty()) {
            throw new ExcelImportBusinessException(rows.size(), errors);
        }
    }

    // ==================== 单据/派生数据字段校验与写库 ====================

    private void writeRawReceipt(ExcelImportRowData row, List<ExcelImportErrorVO> errors) {
        try {
            RawMaterialReceiptSaveReqVO req = new RawMaterialReceiptSaveReqVO();
            req.setReceiptNo(row.get("验收单号"));
            req.setSupplierId(parseLong(row.get("供应商ID")));
            req.setProductionBatchId(parseLong(row.get("生产批次ID")));
            req.setWarehouseId(parseLong(row.get("仓库ID")));
            req.setLocationId(parseLong(row.get("库位ID")));
            req.setReceiptDate(ExcelDocumentFieldRules.parseLocalDate(row.get("验收日期")));
            req.setRemark(row.get("备注"));
            RawMaterialReceiptItemSaveReqVO item = new RawMaterialReceiptItemSaveReqVO();
            item.setFruitTypeId(parseLong(row.get("品种ID")));
            item.setProductId(parseLong(row.get("原料SKU ID")));
            item.setSupplierWeight(parseDecimal(row.get("到货重量(kg)")));
            item.setDeductionWeight(ExcelDocumentFieldRules.parseDecimalOrZero(row.get("扣减重量(kg)"), BigDecimal.ZERO));
            item.setUnitPrice(parseDecimal(row.get("单价(元/kg)")));
            req.setItems(Collections.singletonList(item));
            rawMaterialReceiptService.createReceipt(req);
        } catch (Exception e) {
            errors.add(new ExcelImportErrorVO(row.rowNum, "单据", e.getMessage()));
        }
    }

    private void writeProductionRecord(ExcelImportRowData row, List<ExcelImportErrorVO> errors) {
        try {
            ProductionRecordSaveReqVO req = new ProductionRecordSaveReqVO();
            req.setRecordNo(row.get("记录号"));
            req.setProductionBatchId(parseLong(row.get("生产批次ID")));
            req.setFruitTypeId(parseLong(row.get("品种ID")));
            req.setEmployeeId(parseLong(row.get("员工ID")));
            req.setProductionDate(ExcelDocumentFieldRules.parseLocalDate(row.get("生产日期")));
            req.setInputWeight(parseDecimal(row.get("投入重量(kg)")));
            req.setPieceworkQuantity(parseDecimal(row.get("计件数量(kg)")));
            req.setRemark(row.get("备注"));
            productionRecordService.createRecord(req);
        } catch (Exception e) {
            errors.add(new ExcelImportErrorVO(row.rowNum, "单据", e.getMessage()));
        }
    }

    private void writeProductInbound(ExcelImportRowData row, List<ExcelImportErrorVO> errors) {
        try {
            ProductInboundSaveReqVO req = new ProductInboundSaveReqVO();
            req.setInboundNo(row.get("入库单号"));
            req.setBatchId(parseLong(row.get("批次ID")));
            req.setWarehouseId(parseLong(row.get("仓库ID")));
            req.setLocationId(parseLong(row.get("库位ID")));
            req.setInboundTime(ExcelDocumentFieldRules.parseLocalDateTime(row.get("入库时间")));
            req.setRemark(row.get("备注"));
            ProductInboundItemSaveReqVO item = new ProductInboundItemSaveReqVO();
            item.setProductId(parseLong(row.get("产品ID")));
            item.setQuantity(parseDecimal(row.get("入库数量(kg)")));
            req.setItems(Collections.singletonList(item));
            productInboundService.createInbound(req);
        } catch (Exception e) {
            errors.add(new ExcelImportErrorVO(row.rowNum, "单据", e.getMessage()));
        }
    }

    private void writeProductOutbound(ExcelImportRowData row, List<ExcelImportErrorVO> errors) {
        try {
            ProductOutboundSaveReqVO req = new ProductOutboundSaveReqVO();
            req.setOutboundNo(row.get("出库单号"));
            req.setWarehouseId(parseLong(row.get("仓库ID")));
            req.setLocationId(parseLong(row.get("库位ID")));
            req.setOutboundTime(ExcelDocumentFieldRules.parseLocalDateTime(row.get("出库时间")));
            req.setRemark(row.get("备注"));
            ProductOutboundItemSaveReqVO item = new ProductOutboundItemSaveReqVO();
            item.setProductId(parseLong(row.get("产品ID")));
            item.setBatchId(parseLong(row.get("批次ID")));
            item.setQuantity(parseDecimal(row.get("出库数量(kg)")));
            req.setItems(Collections.singletonList(item));
            productOutboundService.createOutbound(req);
        } catch (Exception e) {
            errors.add(new ExcelImportErrorVO(row.rowNum, "单据", e.getMessage()));
        }
    }

    private void writeSalesDelivery(ExcelImportRowData row, List<ExcelImportErrorVO> errors) {
        try {
            SalesDeliverySaveReqVO req = new SalesDeliverySaveReqVO();
            req.setDeliveryNo(row.get("发货单号"));
            req.setOrderId(parseLong(row.get("订单ID")));
            req.setWarehouseId(parseLong(row.get("仓库ID")));
            req.setLocationId(parseLong(row.get("库位ID")));
            req.setDeliveryTime(ExcelDocumentFieldRules.parseLocalDateTime(row.get("发货时间")));
            req.setRemark(row.get("备注"));
            SalesDeliveryItemSaveReqVO item = new SalesDeliveryItemSaveReqVO();
            item.setProductId(parseLong(row.get("产品ID")));
            item.setBatchId(parseLong(row.get("批次ID")));
            item.setQuantity(parseDecimal(row.get("发货数量(kg)")));
            item.setUnitPrice(parseDecimal(row.get("单价(元/kg)")));
            req.setItems(Collections.singletonList(item));
            salesDeliveryService.createDelivery(req);
        } catch (Exception e) {
            errors.add(new ExcelImportErrorVO(row.rowNum, "单据", e.getMessage()));
        }
    }

    private void writeSupplier(ExcelImportRowData row) {
        SupplierDO supplier = new SupplierDO();
        supplier.setCode(resolveCode(row.get(HEADER_CODE), CodeRuleBizTypeEnum.SUPPLIER,
                c -> supplierMapper.selectByCodeIncludeDeleted(c) != null, SUPPLIER_CODE_DUPLICATE));
        supplier.setName(row.get(HEADER_NAME));
        supplier.setContactName(row.get("联系人"));
        supplier.setContactMobile(row.get("联系电话"));
        supplier.setStatus(parseStatus(row.get(HEADER_STATUS)));
        supplier.setRemark(row.get(HEADER_REMARK));
        supplierMapper.insert(supplier);
    }

    private void writeCustomer(ExcelImportRowData row) {
        CustomerDO customer = new CustomerDO();
        customer.setCode(resolveCode(row.get(HEADER_CODE), CodeRuleBizTypeEnum.CUSTOMER,
                c -> customerMapper.selectByCodeIncludeDeleted(c) != null, CUSTOMER_CODE_DUPLICATE));
        customer.setName(row.get(HEADER_NAME));
        customer.setContactName(row.get("联系人"));
        customer.setContactMobile(row.get("联系电话"));
        customer.setAddress(row.get("地址"));
        customer.setStatus(parseStatus(row.get(HEADER_STATUS)));
        customer.setRemark(row.get(HEADER_REMARK));
        customerMapper.insert(customer);
    }

    private void writeEmployee(ExcelImportRowData row) {
        EmployeeDO employee = new EmployeeDO();
        employee.setCode(resolveCode(row.get(HEADER_CODE), CodeRuleBizTypeEnum.EMPLOYEE,
                c -> employeeMapper.selectByCodeIncludeDeleted(c) != null, EMPLOYEE_CODE_DUPLICATE));
        employee.setName(row.get(HEADER_NAME_EMPLOYEE));
        employee.setMobile(row.get("手机号"));
        employee.setStatus(parseStatus(row.get(HEADER_STATUS)));
        employee.setRemark(row.get(HEADER_REMARK));
        employeeMapper.insert(employee);
    }

    private void writeProduct(ExcelImportRowData row) {
        ProductDO product = new ProductDO();
        product.setCode(resolveCode(row.get(HEADER_CODE), CodeRuleBizTypeEnum.PRODUCT,
                c -> productMapper.selectByCodeIncludeDeleted(c) != null, PRODUCT_CODE_DUPLICATE));
        product.setName(row.get(HEADER_NAME));
        product.setFruitTypeId(parseLong(row.get("水果品种ID")));
        product.setUnit(row.get("单位"));
        product.setCategory(row.get("分类"));
        product.setStatus(parseStatus(row.get(HEADER_STATUS)));
        product.setSafeStock(parseDecimal(row.get("安全库存")));
        product.setRemark(row.get(HEADER_REMARK));
        productMapper.insert(product);
    }

    private void writeWarehouse(ExcelImportRowData row) {
        WarehouseDO warehouse = new WarehouseDO();
        warehouse.setCode(resolveCode(row.get(HEADER_CODE), CodeRuleBizTypeEnum.WAREHOUSE,
                c -> warehouseMapper.selectByCodeIncludeDeleted(c) != null, WAREHOUSE_CODE_DUPLICATE));
        warehouse.setName(row.get(HEADER_NAME));
        warehouse.setType(row.get("类型"));
        warehouse.setSort(parseInt(row.get("排序"), 0));
        warehouse.setStatus(parseStatus(row.get(HEADER_STATUS)));
        warehouse.setRemark(row.get(HEADER_REMARK));
        warehouseMapper.insert(warehouse);
    }

    private void writeWarehouseLocation(ExcelImportRowData row) {
        WarehouseLocationDO location = new WarehouseLocationDO();
        location.setWarehouseId(parseLong(row.get("仓库ID")));
        location.setCode(resolveCode(row.get(HEADER_CODE), CodeRuleBizTypeEnum.WAREHOUSE_LOCATION,
                c -> warehouseLocationMapper.selectByWarehouseIdAndCodeIncludeDeleted(location.getWarehouseId(), c) != null,
                WAREHOUSE_LOCATION_CODE_DUPLICATE));
        location.setName(row.get(HEADER_NAME));
        location.setSort(parseInt(row.get("排序"), 0));
        location.setStatus(parseStatus(row.get(HEADER_STATUS)));
        location.setRemark(row.get(HEADER_REMARK));
        warehouseLocationMapper.insert(location);
    }

    /**
     * 解析编码：非空直接使用（预检已校验唯一）；空则按编码规则自动生成（D13）
     *
     * createCodeUnique 内部逐次生成编码并回调占用检查，占用时抛异常并顺延重试
     */
    private String resolveCode(String code, CodeRuleBizTypeEnum bizType,
                               Function<String, Boolean> dbOccupied,
                               cn.iocoder.yudao.framework.common.exception.ErrorCode duplicateErrorCode) {
        if (StrUtil.isNotBlank(code)) {
            return code;
        }
        return codeRuleService.createCodeUnique(bizType.getBizType(), c -> {
            if (dbOccupied.apply(c)) {
                throw exception(duplicateErrorCode);
            }
        });
    }

    private Integer parseStatus(String value) {
        if (StrUtil.isBlank(value)) {
            return 0;
        }
        String trimmed = value.trim();
        if (STATUS_ENABLED.equals(trimmed)) {
            return 0;
        }
        if (STATUS_DISABLED.equals(trimmed)) {
            return 1;
        }
        return Integer.parseInt(trimmed);
    }

    private Integer parseInt(String value, Integer defaultValue) {
        if (StrUtil.isBlank(value)) {
            return defaultValue;
        }
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    private BigDecimal parseDecimal(String value) {
        if (StrUtil.isBlank(value)) {
            return null;
        }
        return new BigDecimal(value.trim());
    }

    // ==================== 内部数据结构 ====================

    /**
     * 一行导入数据：物理行号 + 表头→值映射
     */
}
