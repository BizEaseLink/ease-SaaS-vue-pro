package cn.iocoder.yudao.module.fruit.enums.coderule;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 编码规则业务类型（内置候选，与 fruit_code_rule 种子一一对应；可扩展自定义）
 *
 * @author backend-dev
 */
@Getter
@AllArgsConstructor
public enum CodeRuleBizTypeEnum {

    // ========== 基础资料（code 字段，create 空则自动生成） ==========
    FRUIT_TYPE("FRUIT_TYPE", "水果品种"),
    SUPPLIER("SUPPLIER", "供应商"),
    CUSTOMER("CUSTOMER", "客户"),
    EMPLOYEE("EMPLOYEE", "员工"),
    WAREHOUSE("WAREHOUSE", "仓库"),
    WAREHOUSE_LOCATION("WAREHOUSE_LOCATION", "库位"),
    PRODUCT("PRODUCT", "产品"),
    PRODUCT_ATTRIBUTE("PRODUCT_ATTRIBUTE", "产品属性"),
    PROCESS_TYPE("PROCESS_TYPE", "工序"),
    SETTLEMENT_ACCOUNT("SETTLEMENT_ACCOUNT", "结算账户"),
    PIECEWORK_PRICE("PIECEWORK_PRICE", "计件单价（无 code 字段，仅保留种子）"),
    LABEL_TEMPLATE("LABEL_TEMPLATE", "标签模板编码"),

    // ========== 单据（no 编号，阶段 2+ 逐单接入） ==========
    PURCHASE_ORDER("PURCHASE_ORDER", "采购单"),
    RAW_RECEIPT("RAW_RECEIPT", "验收单"),
    PRODUCTION_BATCH("PRODUCTION_BATCH", "生产批次（前缀=品种码动态覆盖）"),
    PRODUCTION_RECORD("PRODUCTION_RECORD", "生产记录"),
    FINISHED_RECEIPT("FINISHED_RECEIPT", "成品入库单"),
    // ========== 单据（阶段 5 成品与库存作业） ==========
    PRODUCT_INBOUND("PRODUCT_INBOUND", "成品入库单（阶段 5）"),
    PRODUCT_OUTBOUND("PRODUCT_OUTBOUND", "成品出库单（阶段 5）"),
    INVENTORY_TRANSFER("INVENTORY_TRANSFER", "库存调拨单（阶段 5）"),
    INVENTORY_CHECK("INVENTORY_CHECK", "库存盘点单（阶段 5）"),
    PAYROLL("PAYROLL", "工资单"),
    SALES_ORDER("SALES_ORDER", "销售订单"),
    SALES_DELIVERY("SALES_DELIVERY", "发货单（阶段 6）"),
    DELIVERY_ORDER("DELIVERY_ORDER", "发货单"),
    CUSTOMER_RECEIPT("CUSTOMER_RECEIPT", "收款单"),
    CLAIM("CLAIM", "索赔单"),
    SALES_DISCOUNT("SALES_DISCOUNT", "折让单"),
    STOCK_TRANSFER("STOCK_TRANSFER", "调拨单"),
    STOCK_ADJUSTMENT("STOCK_ADJUSTMENT", "盘点单"),
    SALES_RETURN("SALES_RETURN", "退货单"),
    CLAIM_PAYMENT("CLAIM_PAYMENT", "索赔付款"),
    SUPPLIER_PAYMENT("SUPPLIER_PAYMENT", "供应商付款");

    private final String bizType;
    private final String name;

}
