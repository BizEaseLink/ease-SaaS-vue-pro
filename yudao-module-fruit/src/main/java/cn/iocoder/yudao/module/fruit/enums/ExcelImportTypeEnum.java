package cn.iocoder.yudao.module.fruit.enums;

import lombok.Getter;

import java.util.Arrays;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Excel 导入类型枚举
 *
 * 定义 6 类基础资料的导入模板表头与示例行，供模板下载与导入解析共用。
 * 字段校验逻辑在 ExcelImportService 中按类型分发。
 *
 * @author backend-dev
 */
@Getter
public enum ExcelImportTypeEnum {

    SUPPLIER("SUPPLIER", "供应商",
            new String[]{"编码", "名称", "联系人", "联系电话", "状态（0开启 1停用）", "备注"},
            new String[]{"", "XX果品有限公司", "张三", "13800000000", "0", "示例：留空编码则系统自动生成"}),

    CUSTOMER("CUSTOMER", "客户",
            new String[]{"编码", "名称", "联系人", "联系电话", "地址", "状态（0开启 1停用）", "备注"},
            new String[]{"", "XX商贸行", "李四", "13900000000", "XX省XX市XX路", "0", "示例：留空编码则系统自动生成"}),

    EMPLOYEE("EMPLOYEE", "员工",
            new String[]{"编码", "姓名", "手机号", "状态（0开启 1停用）", "备注"},
            new String[]{"", "王五", "13700000000", "0", "示例：留空编码则系统自动生成"}),

    PRODUCT("PRODUCT", "产品SKU",
            new String[]{"编码", "名称", "水果品种ID", "单位", "分类", "状态（0开启 1停用）", "安全库存", "备注"},
            new String[]{"", "示例产品", "", "斤", "成品", "0", "100", "示例：留空编码自动生成；水果品种ID须为已存在ID"}),

    WAREHOUSE("WAREHOUSE", "仓库",
            new String[]{"编码", "名称", "类型", "排序", "状态（0开启 1停用）", "备注"},
            new String[]{"", "成品库", "PRODUCT", "1", "0", "示例：类型须为 FRUIT_WAREHOUSE_TYPE 字典值"}),

    WAREHOUSE_LOCATION("WAREHOUSE_LOCATION", "库位",
            new String[]{"仓库ID", "编码", "名称", "排序", "状态（0开启 1停用）", "备注"},
            new String[]{"", "", "A区01位", "1", "0", "示例：仓库ID须为已存在仓库ID；留空编码自动生成"}),

    // ==================== 业务单据（一行 = 一张单据 + 一条明细，走业务 Service 校验与库存流水） ====================

    RAW_RECEIPT("RAW_RECEIPT", "原料验收单",
            new String[]{"验收单号", "供应商ID", "生产批次ID", "仓库ID", "库位ID", "验收日期", "品种ID", "原料SKU ID", "到货重量(kg)", "扣减重量(kg)", "单价(元/kg)", "备注"},
            new String[]{"", "", "", "", "", "2026-12-26", "", "", "", "0", "", "每行导入一张单据（含一条明细），多条明细请在界面补录"}),

    PRODUCTION_RECORD("PRODUCTION_RECORD", "生产记录",
            new String[]{"记录号", "生产批次ID", "品种ID", "员工ID", "生产日期", "投入重量(kg)", "计件数量(kg)", "备注"},
            new String[]{"", "", "", "", "2026-12-26", "", "", "示例：留空记录号则系统自动生成"}),

    PRODUCT_INBOUND("PRODUCT_INBOUND", "成品入库单",
            new String[]{"入库单号", "批次ID", "仓库ID", "库位ID", "入库时间", "产品ID", "入库数量(kg)", "备注"},
            new String[]{"", "", "", "", "2026-12-26 10:00:00", "", "", "每行导入一张单据（含一条明细），多条明细请在界面补录"}),

    PRODUCT_OUTBOUND("PRODUCT_OUTBOUND", "成品出库单",
            new String[]{"出库单号", "仓库ID", "库位ID", "出库时间", "产品ID", "批次ID", "出库数量(kg)", "备注"},
            new String[]{"", "", "", "2026-12-26 10:00:00", "", "", "", "每行导入一张单据（含一条明细），多条明细请在界面补录"}),

    SALES_DELIVERY("SALES_DELIVERY", "销售发货单",
            new String[]{"发货单号", "订单ID", "仓库ID", "库位ID", "发货时间", "产品ID", "批次ID", "发货数量(kg)", "单价(元/kg)", "备注"},
            new String[]{"", "", "", "", "2026-12-26 10:00:00", "", "", "", "", "每行导入一张单据（含一条明细），多条明细请在界面补录"}),

    // ==================== 系统派生数据（上传仅做格式校验，不直接写库） ====================

    LABOR_DETAIL("LABOR_DETAIL", "计件明细",
            new String[]{"生产记录ID", "员工ID", "工序ID", "计件数量(kg)", "单价(元/kg)", "结算状态"},
            new String[]{"", "", "", "", "", "", "示例：计件明细由生产记录确认自动生成，上传仅校验不写库"}),

    ACCOUNTS_RECEIVABLE("ACCOUNTS_RECEIVABLE", "应收查询",
            new String[]{"应收单号", "发货单ID", "客户ID", "原始金额(元)", "状态"},
            new String[]{"", "", "", "", "", "示例：应收由发货单自动生成，上传仅校验不写库"}),

    INVENTORY_TRANSACTION("INVENTORY_TRANSACTION", "库存流水",
            new String[]{"流水号", "事务类型", "业务类型", "产品ID", "批次ID", "仓库ID", "库位ID", "变动数量(kg)", "发生时间"},
            new String[]{"", "", "", "", "", "", "", "", "2026-12-26 10:00:00", "示例：库存流水由业务单据自动生成，上传仅校验不写库"});

    /** 类型编码（请求参数） */
    private final String type;
    /** 中文名 */
    private final String label;
    /** 模板表头 */
    private final String[] headers;
    /** 示例行（与表头一一对应） */
    private final String[] sample;

    ExcelImportTypeEnum(String type, String label, String[] headers, String[] sample) {
        this.type = type;
        this.label = label;
        this.headers = headers;
        this.sample = sample;
    }

    private static final Map<String, ExcelImportTypeEnum> TYPE_MAP = Arrays.stream(values())
            .collect(Collectors.toMap(ExcelImportTypeEnum::getType, Function.identity()));

    /**
     * 根据类型编码解析枚举
     *
     * @param type 类型编码
     * @return 匹配的枚举，未匹配返回 null
     */
    public static ExcelImportTypeEnum of(String type) {
        if (type == null) {
            return null;
        }
        return TYPE_MAP.get(type.trim().toUpperCase());
    }

}
