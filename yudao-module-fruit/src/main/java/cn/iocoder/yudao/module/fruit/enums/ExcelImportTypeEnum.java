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
            new String[]{"编码", "名称", "联系人", "联系电话", "状态", "备注"},
            new String[]{"", "XX果品有限公司", "张三", "13800000000", "1", "示例：留空编码则系统自动生成"}),

    CUSTOMER("CUSTOMER", "客户",
            new String[]{"编码", "名称", "联系人", "联系电话", "地址", "状态", "备注"},
            new String[]{"", "XX商贸行", "李四", "13900000000", "XX省XX市XX路", "1", "示例：留空编码则系统自动生成"}),

    EMPLOYEE("EMPLOYEE", "员工",
            new String[]{"编码", "姓名", "手机号", "状态", "备注"},
            new String[]{"", "王五", "13700000000", "1", "示例：留空编码则系统自动生成"}),

    PRODUCT("PRODUCT", "产品SKU",
            new String[]{"编码", "名称", "水果品种ID", "单位", "分类", "状态", "安全库存", "备注"},
            new String[]{"", "示例产品", "", "斤", "成品", "1", "100", "示例：留空编码自动生成；水果品种ID须为已存在ID"}),

    WAREHOUSE("WAREHOUSE", "仓库",
            new String[]{"编码", "名称", "类型", "排序", "状态", "备注"},
            new String[]{"", "成品库", "PRODUCT", "1", "1", "示例：类型须为 FRUIT_WAREHOUSE_TYPE 字典值"}),

    WAREHOUSE_LOCATION("WAREHOUSE_LOCATION", "库位",
            new String[]{"仓库ID", "编码", "名称", "排序", "状态", "备注"},
            new String[]{"", "", "A区01位", "1", "1", "示例：仓库ID须为已存在仓库ID；留空编码自动生成"});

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
