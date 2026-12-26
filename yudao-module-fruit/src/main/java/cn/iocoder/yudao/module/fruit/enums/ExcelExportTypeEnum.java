package cn.iocoder.yudao.module.fruit.enums;

import lombok.Getter;

import java.util.Arrays;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Excel 导出类型枚举（BE-8.6）
 *
 * 定义导出表头、DO 字段与金额列权限点（INV-17）。
 * 字段名为 DO 属性名（反射取值），金额权限点非空时由服务端按权限隐藏整列。
 *
 * @author team-lead
 */
@Getter
public enum ExcelExportTypeEnum {

    RAW_RECEIPT("RAW_RECEIPT", "原料验收单", "receiptDate", "status",
            new String[]{"验收单号", "供应商ID", "生产批次ID", "验收日期", "状态", "到货总重(kg)", "扣减总重(kg)", "净重合计(kg)", "结算总金额(元)", "备注"},
            new String[]{"receiptNo", "supplierId", "productionBatchId", "receiptDate", "status", "totalSupplierWeight", "totalDeductionWeight", "totalAcceptedWeight", "totalAmount", "remark"},
            new String[]{"", "", "", "", "", "", "", "", "fruit:raw-receipt:query-amount", ""}),

    PRODUCTION_RECORD("PRODUCTION_RECORD", "生产记录", "productionDate", "status",
            new String[]{"记录号", "生产批次ID", "水果品种ID", "员工ID", "生产日期", "投入重量(kg)", "计件数量(kg)", "状态", "备注"},
            new String[]{"recordNo", "productionBatchId", "fruitTypeId", "employeeId", "productionDate", "inputWeight", "pieceworkQuantity", "status", "remark"},
            new String[]{"", "", "", "", "", "", "", "", ""}),

    LABOR_DETAIL("LABOR_DETAIL", "计件明细", "createTime", "settlementStatus",
            new String[]{"生产记录ID", "员工ID", "工序ID", "计件数量(kg)", "单价(元/kg)", "结算状态", "备注"},
            new String[]{"productionRecordId", "employeeId", "processTypeId", "quantity", "unitPrice", "settlementStatus", "remark"},
            new String[]{"", "", "", "", "fruit:production-labor-detail:query-amount", "", ""}),

    PRODUCT_INBOUND("PRODUCT_INBOUND", "成品入库单", "inboundTime", "status",
            new String[]{"入库单号", "批次ID", "仓库ID", "库位ID", "入库时间", "状态", "确认人", "备注"},
            new String[]{"inboundNo", "batchId", "warehouseId", "locationId", "inboundTime", "status", "confirmUser", "remark"},
            new String[]{"", "", "", "", "", "", "", ""}),

    PRODUCT_OUTBOUND("PRODUCT_OUTBOUND", "成品出库单", "outboundTime", "status",
            new String[]{"出库单号", "仓库ID", "库位ID", "出库时间", "状态", "确认人", "备注"},
            new String[]{"outboundNo", "warehouseId", "locationId", "outboundTime", "status", "confirmUser", "remark"},
            new String[]{"", "", "", "", "", "", ""}),

    SALES_DELIVERY("SALES_DELIVERY", "销售发货单", "deliveryTime", "status",
            new String[]{"发货单号", "订单ID", "客户ID", "仓库ID", "发货时间", "发货总金额(元)", "状态", "确认人", "备注"},
            new String[]{"deliveryNo", "orderId", "customerId", "warehouseId", "deliveryTime", "totalAmount", "status", "confirmUser", "remark"},
            new String[]{"", "", "", "", "", "fruit:sales-delivery:query-amount", "", "", ""}),

    ACCOUNTS_RECEIVABLE("ACCOUNTS_RECEIVABLE", "应收查询", "createTime", "status",
            new String[]{"应收单号", "发货单ID", "客户ID", "原始金额(元)", "折让金额(元)", "调整金额(元)", "已核销(元)", "余额(元)", "状态"},
            new String[]{"arNo", "deliveryId", "customerId", "originalAmount", "discountedAmount", "adjustedAmount", "allocatedAmount", "balanceAmount", "status"},
            new String[]{"", "", "", "fruit:accounts-receivable:query-amount", "fruit:accounts-receivable:query-amount",
                    "fruit:accounts-receivable:query-amount", "fruit:accounts-receivable:query-amount", "fruit:accounts-receivable:query-amount", ""}),

    INVENTORY_TRANSACTION("INVENTORY_TRANSACTION", "库存流水", "occurredAt", "",
            new String[]{"流水号", "事务类型", "业务类型", "来源类型", "来源ID", "产品ID", "批次ID", "仓库ID", "库位ID", "变动数量(kg)", "变动后余额(kg)", "发生时间"},
            new String[]{"transactionNo", "transactionType", "bizType", "sourceType", "sourceId", "productId", "batchId", "warehouseId", "locationId", "quantity", "balanceAfter", "occurredAt"},
            new String[]{"", "", "", "", "", "", "", "", "", "", "", ""});

    /** 类型编码（请求参数） */
    private final String type;
    /** 中文名（导出文件名与 sheet 名） */
    private final String label;
    /** 日期过滤字段（DO 属性名，供范围过滤；空表示不按时间过滤） */
    private final String dateField;
    /** 状态过滤字段（DO 属性名；空表示不支持状态过滤） */
    private final String statusField;
    private final String[] headers;
    private final String[] fields;
    /** 金额列权限点（空字符串表示非金额列；非空时无权限隐藏整列，INV-17） */
    private final String[] amountPermissions;

    ExcelExportTypeEnum(String type, String label, String dateField, String statusField,
                        String[] headers, String[] fields, String[] amountPermissions) {
        if (headers.length != fields.length || headers.length != amountPermissions.length) {
            throw new IllegalArgumentException("导出列定义长度不一致: " + type);
        }
        this.type = type;
        this.label = label;
        this.dateField = dateField;
        this.statusField = statusField;
        this.headers = headers;
        this.fields = fields;
        this.amountPermissions = amountPermissions;
    }

    private static final Map<String, ExcelExportTypeEnum> TYPE_MAP = Arrays.stream(values())
            .collect(Collectors.toMap(ExcelExportTypeEnum::getType, Function.identity()));

    public static ExcelExportTypeEnum of(String type) {
        return type == null ? null : TYPE_MAP.get(type.trim().toUpperCase());
    }
}
