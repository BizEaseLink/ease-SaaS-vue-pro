package cn.iocoder.yudao.module.fruit.service.excel;

import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.module.fruit.controller.admin.excel.vo.ExcelImportErrorVO;
import cn.iocoder.yudao.module.fruit.enums.ExcelImportTypeEnum;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.*;

/**
 * 单据/派生数据导入字段规则与行级校验
 *
 * 5 类业务单据（一行 = 一张单据 + 一条明细）与 3 类系统派生数据（仅校验不写库）共用。
 * 从 ExcelImportService 拆出，保持单文件可维护性（GR-FILE-SIZE）。
 *
 * @author team-lead
 */
final class ExcelDocumentFieldRules {

    private ExcelDocumentFieldRules() {
    }

    private enum FieldKind { LONG, DECIMAL, DATE, DATETIME, TEXT }

    private static final class FieldRule {
        private final String header;
        private final FieldKind kind;
        private final boolean required;
        private final BigDecimal min;

        private FieldRule(String header, FieldKind kind, boolean required, BigDecimal min) {
            this.header = header;
            this.kind = kind;
            this.required = required;
            this.min = min;
        }

        private static FieldRule req(String header, FieldKind kind) {
            return new FieldRule(header, kind, true, null);
        }

        private static FieldRule req(String header, FieldKind kind, BigDecimal min) {
            return new FieldRule(header, kind, true, min);
        }

        private static FieldRule opt(String header, FieldKind kind, BigDecimal min) {
            return new FieldRule(header, kind, false, min);
        }
    }

    private static final Map<ExcelImportTypeEnum, List<FieldRule>> DOCUMENT_RULES = new EnumMap<>(ExcelImportTypeEnum.class);
    static {
        DOCUMENT_RULES.put(ExcelImportTypeEnum.RAW_RECEIPT, Arrays.asList(
                FieldRule.req("供应商ID", FieldKind.LONG),
                FieldRule.req("生产批次ID", FieldKind.LONG),
                FieldRule.req("仓库ID", FieldKind.LONG),
                FieldRule.req("库位ID", FieldKind.LONG),
                FieldRule.req("验收日期", FieldKind.DATE),
                FieldRule.req("品种ID", FieldKind.LONG),
                FieldRule.req("原料SKU ID", FieldKind.LONG),
                FieldRule.req("到货重量(kg)", FieldKind.DECIMAL, new BigDecimal("0.001")),
                FieldRule.opt("扣减重量(kg)", FieldKind.DECIMAL, BigDecimal.ZERO),
                FieldRule.req("单价(元/kg)", FieldKind.DECIMAL, BigDecimal.ZERO)));
        DOCUMENT_RULES.put(ExcelImportTypeEnum.PRODUCTION_RECORD, Arrays.asList(
                FieldRule.req("生产批次ID", FieldKind.LONG),
                FieldRule.req("品种ID", FieldKind.LONG),
                FieldRule.req("员工ID", FieldKind.LONG),
                FieldRule.req("生产日期", FieldKind.DATE),
                FieldRule.req("投入重量(kg)", FieldKind.DECIMAL, new BigDecimal("0.001")),
                FieldRule.req("计件数量(kg)", FieldKind.DECIMAL, BigDecimal.ZERO)));
        DOCUMENT_RULES.put(ExcelImportTypeEnum.PRODUCT_INBOUND, Arrays.asList(
                FieldRule.req("批次ID", FieldKind.LONG),
                FieldRule.req("仓库ID", FieldKind.LONG),
                FieldRule.req("库位ID", FieldKind.LONG),
                FieldRule.req("入库时间", FieldKind.DATETIME),
                FieldRule.req("产品ID", FieldKind.LONG),
                FieldRule.req("入库数量(kg)", FieldKind.DECIMAL, new BigDecimal("0.001"))));
        DOCUMENT_RULES.put(ExcelImportTypeEnum.PRODUCT_OUTBOUND, Arrays.asList(
                FieldRule.req("仓库ID", FieldKind.LONG),
                FieldRule.req("库位ID", FieldKind.LONG),
                FieldRule.req("出库时间", FieldKind.DATETIME),
                FieldRule.req("产品ID", FieldKind.LONG),
                FieldRule.opt("批次ID", FieldKind.LONG, null),
                FieldRule.req("出库数量(kg)", FieldKind.DECIMAL, new BigDecimal("0.001"))));
        DOCUMENT_RULES.put(ExcelImportTypeEnum.SALES_DELIVERY, Arrays.asList(
                FieldRule.req("订单ID", FieldKind.LONG),
                FieldRule.req("仓库ID", FieldKind.LONG),
                FieldRule.req("库位ID", FieldKind.LONG),
                FieldRule.req("发货时间", FieldKind.DATETIME),
                FieldRule.req("产品ID", FieldKind.LONG),
                FieldRule.opt("批次ID", FieldKind.LONG, null),
                FieldRule.req("发货数量(kg)", FieldKind.DECIMAL, new BigDecimal("0.001")),
                FieldRule.req("单价(元/kg)", FieldKind.DECIMAL, BigDecimal.ZERO)));
        DOCUMENT_RULES.put(ExcelImportTypeEnum.LABOR_DETAIL, Arrays.asList(
                FieldRule.req("生产记录ID", FieldKind.LONG),
                FieldRule.req("员工ID", FieldKind.LONG),
                FieldRule.req("工序ID", FieldKind.LONG),
                FieldRule.req("计件数量(kg)", FieldKind.DECIMAL, BigDecimal.ZERO),
                FieldRule.req("单价(元/kg)", FieldKind.DECIMAL, BigDecimal.ZERO)));
        DOCUMENT_RULES.put(ExcelImportTypeEnum.ACCOUNTS_RECEIVABLE, Arrays.asList(
                FieldRule.req("发货单ID", FieldKind.LONG),
                FieldRule.req("客户ID", FieldKind.LONG),
                FieldRule.req("原始金额(元)", FieldKind.DECIMAL, BigDecimal.ZERO)));
        DOCUMENT_RULES.put(ExcelImportTypeEnum.INVENTORY_TRANSACTION, Arrays.asList(
                FieldRule.req("产品ID", FieldKind.LONG),
                FieldRule.req("变动数量(kg)", FieldKind.DECIMAL, null),
                FieldRule.req("发生时间", FieldKind.DATETIME)));
    }

    /** 系统派生数据（由业务单据自动生成，上传仅校验不写库） */
    private static final Set<ExcelImportTypeEnum> READ_ONLY_TYPES = EnumSet.of(
            ExcelImportTypeEnum.LABOR_DETAIL,
            ExcelImportTypeEnum.ACCOUNTS_RECEIVABLE,
            ExcelImportTypeEnum.INVENTORY_TRANSACTION);

    static boolean isReadOnly(ExcelImportTypeEnum type) {
        return READ_ONLY_TYPES.contains(type);
    }

    static String readOnlyNotice(ExcelImportTypeEnum type) {
        return type.getLabel() + "为系统派生数据（由业务单据自动生成），上传仅完成格式校验，不写库";
    }

    static List<ExcelImportErrorVO> validateFields(ExcelImportTypeEnum type, List<ExcelImportRowData> rows) {
        List<ExcelImportErrorVO> errors = new ArrayList<>();
        List<FieldRule> rules = DOCUMENT_RULES.get(type);
        for (ExcelImportRowData row : rows) {
            for (FieldRule rule : rules) {
                String value = row.get(rule.header);
                if (StrUtil.isBlank(value)) {
                    if (rule.required) {
                        errors.add(new ExcelImportErrorVO(row.rowNum, rule.header, rule.header + "不能为空"));
                    }
                    continue;
                }
                try {
                    switch (rule.kind) {
                        case LONG:
                            if (Long.parseLong(value.trim()) <= 0) {
                                errors.add(new ExcelImportErrorVO(row.rowNum, rule.header, rule.header + "须为正整数 ID"));
                            }
                            break;
                        case DECIMAL:
                            BigDecimal dec = new BigDecimal(value.trim());
                            if (rule.min != null && dec.compareTo(rule.min) < 0) {
                                errors.add(new ExcelImportErrorVO(row.rowNum, rule.header,
                                        rule.header + "不能小于 " + rule.min.toPlainString()));
                            }
                            break;
                        case DATE:
                            parseLocalDate(value);
                            break;
                        case DATETIME:
                            parseLocalDateTime(value);
                            break;
                        default:
                            break;
                    }
                } catch (NumberFormatException | DateTimeParseException e) {
                    String expected = rule.kind == FieldKind.DATE ? "YYYY-MM-DD"
                            : rule.kind == FieldKind.DATETIME ? "YYYY-MM-DD HH:mm:ss"
                            : rule.kind == FieldKind.LONG ? "正整数 ID" : "合法数字";
                    errors.add(new ExcelImportErrorVO(row.rowNum, rule.header, rule.header + "格式错误，须为" + expected));
                }
            }
        }
        return errors;
    }

    static LocalDate parseLocalDate(String value) {
        if (StrUtil.isBlank(value)) {
            return null;
        }
        return LocalDate.parse(value.trim(), DateTimeFormatter.ISO_LOCAL_DATE);
    }

    static LocalDateTime parseLocalDateTime(String value) {
        if (StrUtil.isBlank(value)) {
            return null;
        }
        String v = value.trim();
        if (v.length() == 10) {
            return LocalDate.parse(v, DateTimeFormatter.ISO_LOCAL_DATE).atStartOfDay();
        }
        if (v.length() == 16) {
            return LocalDateTime.parse(v, DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
        }
        return LocalDateTime.parse(v, DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
    }

    static BigDecimal parseDecimalOrZero(String value, BigDecimal fallback) {
        if (StrUtil.isBlank(value)) {
            return fallback;
        }
        return new BigDecimal(value.trim());
    }

}
