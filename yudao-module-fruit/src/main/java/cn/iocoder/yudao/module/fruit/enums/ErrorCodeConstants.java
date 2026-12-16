package cn.iocoder.yudao.module.fruit.enums;

import cn.iocoder.yudao.framework.common.exception.ErrorCode;

/**
 * fruit 模块错误码常量
 *
 * fruit 模块，占用 1_100_000_000 + 段；基础资料 001-100，后续域从 101 起递增
 *
 * @author backend-dev
 */
public interface ErrorCodeConstants {

    // ========== 基础资料 水果品种 1_100_000_0xx ==========
    ErrorCode TYPE_NOT_EXISTS = new ErrorCode(1_100_000_001, "水果品种不存在");
    ErrorCode TYPE_CODE_DUPLICATE = new ErrorCode(1_100_000_002, "水果品种编码已存在（含已删除记录，暂不可复用）");

    // ========== 基础资料 供应商 ==========
    ErrorCode SUPPLIER_NOT_EXISTS = new ErrorCode(1_100_000_003, "供应商不存在");
    ErrorCode SUPPLIER_CODE_DUPLICATE = new ErrorCode(1_100_000_004, "供应商编码已存在（含已删除记录，暂不可复用）");

    // ========== 基础资料 客户 ==========
    ErrorCode CUSTOMER_NOT_EXISTS = new ErrorCode(1_100_000_005, "客户不存在");
    ErrorCode CUSTOMER_CODE_DUPLICATE = new ErrorCode(1_100_000_006, "客户编码已存在（含已删除记录，暂不可复用）");

    // ========== 基础资料 员工档案 ==========
    ErrorCode EMPLOYEE_NOT_EXISTS = new ErrorCode(1_100_000_007, "员工不存在");
    ErrorCode EMPLOYEE_CODE_DUPLICATE = new ErrorCode(1_100_000_008, "员工编码已存在（含已删除记录，暂不可复用）");

    // ========== 基础资料 仓库 ==========
    ErrorCode WAREHOUSE_NOT_EXISTS = new ErrorCode(1_100_000_009, "仓库不存在");
    ErrorCode WAREHOUSE_CODE_DUPLICATE = new ErrorCode(1_100_000_010, "仓库编码已存在（含已删除记录，暂不可复用）");

    // ========== 基础资料 库位/冰库分区 ==========
    ErrorCode WAREHOUSE_LOCATION_NOT_EXISTS = new ErrorCode(1_100_000_011, "库位不存在");
    ErrorCode WAREHOUSE_LOCATION_CODE_DUPLICATE = new ErrorCode(1_100_000_012, "该仓库下库位编码已存在（含已删除记录，暂不可复用）");

    // ========== 基础资料 产品 SKU ==========
    ErrorCode PRODUCT_NOT_EXISTS = new ErrorCode(1_100_000_013, "产品不存在");
    ErrorCode PRODUCT_CODE_DUPLICATE = new ErrorCode(1_100_000_014, "产品编码已存在（含已删除记录，暂不可复用）");

    // ========== 基础资料 工序 ==========
    ErrorCode PROCESS_TYPE_NOT_EXISTS = new ErrorCode(1_100_000_015, "工序不存在");
    ErrorCode PROCESS_TYPE_CODE_DUPLICATE = new ErrorCode(1_100_000_016, "工序编码已存在（含已删除记录，暂不可复用）");


    // ========== 基础资料 产品属性 ==========
    ErrorCode PRODUCT_ATTRIBUTE_NOT_EXISTS = new ErrorCode(1_100_000_017, "产品属性不存在");
    ErrorCode PRODUCT_ATTRIBUTE_CODE_DUPLICATE = new ErrorCode(1_100_000_018, "产品属性编码已存在（含已删除记录，暂不可复用）");
    ErrorCode PRODUCT_ATTRIBUTE_VALUE_DUPLICATE = new ErrorCode(1_100_000_023, "产品属性值已存在（同一属性下值重复）");

    // ========== 基础资料 结算账户 ==========
    ErrorCode SETTLEMENT_ACCOUNT_NOT_EXISTS = new ErrorCode(1_100_000_019, "结算账户不存在");
    ErrorCode SETTLEMENT_ACCOUNT_CODE_DUPLICATE = new ErrorCode(1_100_000_020, "结算账户编码已存在（含已删除记录，暂不可复用）");

    // ========== 基础资料 计件默认单价 ==========
    ErrorCode PIECEWORK_PRICE_NOT_EXISTS = new ErrorCode(1_100_000_021, "计件默认单价不存在");
    ErrorCode PIECEWORK_PRICE_DUPLICATE = new ErrorCode(1_100_000_022, "该品种与工序的默认单价已存在（含已删除记录，暂不可复用）");


    // ========== 通用：唯一键冲突（D13-C′ 兜底） ==========
    ErrorCode DUPLICATE_KEY = new ErrorCode(1_100_000_024, "该编码已存在（可能属于已删除记录），请更换编码");


    // ========== 编码规则 ==========
    ErrorCode CODE_RULE_NOT_EXISTS = new ErrorCode(1_100_000_025, "编码规则不存在（业务类型：{}）");
    ErrorCode CODE_RULE_DELETE_SYSTEM = new ErrorCode(1_100_000_026, "内置编码规则不能删除");
    ErrorCode CODE_RULE_DUPLICATE = new ErrorCode(1_100_000_027, "该业务类型的编码规则已存在（含已删除记录，暂不可复用）");
    ErrorCode CODE_RULE_TEMPLATE_INVALID = new ErrorCode(1_100_000_028, "编码模板非法（只允许 yyyy/yy/mm/dd/hh 参数与字面量，不含空白）");
    ErrorCode CODE_RULE_GENERATE_MAX_RETRY = new ErrorCode(1_100_000_029, "编码生成连续冲突超过上限（20 次），请检查编码规则配置与已删编码占用");

    // ========== 库存账本 ==========
    ErrorCode INVENTORY_CHANGE_QTY_INVALID = new ErrorCode(1_100_000_030, "库存变动数量不能为 0");
    ErrorCode INVENTORY_INSUFFICIENT_STOCK = new ErrorCode(1_100_000_031, "库存不足，无法完成本次变动");
    ErrorCode INVENTORY_TX_TYPE_QTY_MISMATCH = new ErrorCode(1_100_000_034, "流水类型与数量符号不一致（入库类须为正、出库类须为负）");

    // ========== 生产批次 ==========
    ErrorCode BATCH_NOT_EXISTS = new ErrorCode(1_100_000_032, "生产批次不存在");
    ErrorCode BATCH_NO_DUPLICATE = new ErrorCode(1_100_000_033, "批次号已存在（含已删除记录，暂不可复用）");

    // ========== 原料验收单 ==========
    ErrorCode RECEIPT_NOT_EXISTS = new ErrorCode(1_100_000_035, "原料验收单不存在");
    ErrorCode RECEIPT_NO_DUPLICATE = new ErrorCode(1_100_000_036, "验收单号已存在（含已删除记录，暂不可复用）");
    ErrorCode RECEIPT_STATUS_INVALID = new ErrorCode(1_100_000_037, "验收单当前状态不允许该操作");
    ErrorCode RECEIPT_ITEM_EMPTY = new ErrorCode(1_100_000_038, "验收明细不能为空");
    ErrorCode RECEIPT_DEDUCT_INVALID = new ErrorCode(1_100_000_039, "扣减校验失败（扣减不能为负、净重须大于 0、扣减不得等于到货，整批拒收请走独立拒收流程）");
    ErrorCode RECEIPT_MULTI_TYPE = new ErrorCode(1_100_000_040, "一次验收只能一个品种，多品种请拆成多张验收单");
    ErrorCode RECEIPT_DEDUCT_RATE_WEIGHT = new ErrorCode(1_100_000_041, "扣减比例与扣减重量须二选一必填");
    ErrorCode RECEIPT_CANCEL_BALANCE_INSUFFICIENT = new ErrorCode(1_100_000_042, "反确认失败：批次余额不足，请先冲销下游投入");

    // ========== 仓库类型与库位过滤 ==========
    ErrorCode WAREHOUSE_TYPE_INVALID = new ErrorCode(1_100_000_043, "仓库类型非法（须为 FRUIT_WAREHOUSE_TYPE 字典中的值）");
    ErrorCode LOCATION_NOT_EXISTS = new ErrorCode(1_100_000_044, "库位不存在");
    ErrorCode LOCATION_WAREHOUSE_MISMATCH = new ErrorCode(1_100_000_045, "库位不属于所选仓库");

    // ========== 批次管理增强（阶段 3） ==========
    ErrorCode BATCH_ALREADY_CLOSED = new ErrorCode(1_100_000_046, "批次已关闭，无法重复关闭");
    ErrorCode BATCH_ALREADY_OPEN = new ErrorCode(1_100_000_047, "批次未关闭，无需重开");
    ErrorCode BATCH_HAS_DRAFT_PRODUCTION = new ErrorCode(1_100_000_048, "批次存在未完成（DRAFT）生产单，不可关闭");
    ErrorCode BATCH_STATUS_CHANGED = new ErrorCode(1_100_000_054, "批次状态已变更（可能被并发操作），请刷新后重试");

    // ========== 产品分类（FRUIT_PRODUCT_CATEGORY 字典） ==========
    ErrorCode PRODUCT_CATEGORY_INVALID = new ErrorCode(1_100_000_049, "产品分类非法（须为 FRUIT_PRODUCT_CATEGORY 字典中的值）");
    ErrorCode PRODUCT_CATEGORY_NOT_RAW = new ErrorCode(1_100_000_050, "原料验收单只能选择分类为原料（RAW）的产品");
    ErrorCode PRODUCT_CATEGORY_NOT_ALLOWED = new ErrorCode(1_100_000_051, "产品分类不在当前业务单据允许的分类集合内");

    // ========== 计量单位（FRUIT_UNIT 字典） ==========
    ErrorCode UNIT_INVALID = new ErrorCode(1_100_000_052, "计量单位非法（须为 FRUIT_UNIT 字典中的值）");
    ErrorCode UNIT_NOT_CONVERTIBLE = new ErrorCode(1_100_000_053, "计数单位不可换算为重量（仅重量/包装单位可参与重量计算）");

    // ========== 生产记录（阶段 3，BE-3.2） ==========
    ErrorCode RECORD_NOT_EXISTS = new ErrorCode(1_100_000_055, "生产记录不存在");
    ErrorCode RECORD_NO_DUPLICATE = new ErrorCode(1_100_000_056, "生产记录号已存在（含已删除记录，暂不可复用）");
    ErrorCode RECORD_STATUS_INVALID = new ErrorCode(1_100_000_057, "生产记录当前状态不允许该操作");
    ErrorCode RECORD_INPUT_WEIGHT_INVALID = new ErrorCode(1_100_000_058, "投入重量必须大于 0");
    ErrorCode RECORD_PIECEWORK_QTY_INVALID = new ErrorCode(1_100_000_059, "去皮去心计件数量必须大于 0");
    ErrorCode RECORD_FRUIT_TYPE_MISMATCH = new ErrorCode(1_100_000_060, "生产记录品种与批次品种不一致");

    // ========== 工资结算（阶段 4，BE-4） ==========
    ErrorCode PAYROLL_NOT_EXISTS = new ErrorCode(1_100_000_061, "工资结算单不存在");
    ErrorCode PAYROLL_NO_DUPLICATE = new ErrorCode(1_100_000_062, "结算单号已存在（含已删除记录，暂不可复用）");
    ErrorCode PAYROLL_STATUS_INVALID = new ErrorCode(1_100_000_063, "工资结算单当前状态不允许该操作");
    ErrorCode PAYROLL_STATUS_CHANGED = new ErrorCode(1_100_000_064, "工资结算单状态已变更（可能被并发操作），请刷新后重试");
    ErrorCode PAYROLL_DETAIL_EMPTY = new ErrorCode(1_100_000_065, "结算明细不能为空");
    ErrorCode PAYROLL_DETAIL_ALREADY_SETTLED = new ErrorCode(1_100_000_066, "部分计件明细已结算，不可重复结算");
    ErrorCode PAYROLL_LABOR_DETAIL_NOT_FOUND = new ErrorCode(1_100_000_067, "计件明细不存在");
    ErrorCode PAYROLL_CANCEL_BATCH_CLOSED = new ErrorCode(1_100_000_069, "反确认失败：关联生产批次已关闭，不可反确认生产记录");
    ErrorCode PAYROLL_ADJUSTMENT_NOT_CONFIRMED = new ErrorCode(1_100_000_070, "调整单只能针对已确认的工资结算单");
    ErrorCode PAYROLL_DEDUCT_AMOUNT_INVALID = new ErrorCode(1_100_000_071, "扣款/补助金额必须大于 0");
    ErrorCode PAYROLL_ADJUSTMENT_TYPE_INVALID = new ErrorCode(1_100_000_072, "调整单类型非法（须为 SUPPLEMENT 补差或 REVERSE 冲销）");
    ErrorCode PAYROLL_PERIOD_INVALID = new ErrorCode(1_100_000_073, "结算区间不合法：起止不能为空且起始不得晚于结束");
    ErrorCode PAYROLL_DEDUCT_TYPE_INVALID = new ErrorCode(1_100_000_074, "扣款/补助类型非法（须为 DEDUCTION 扣款或 SUBSIDY 补助）");
    ErrorCode PAYROLL_DEDUCT_EMPLOYEE_INVALID = new ErrorCode(1_100_000_077, "扣款/补助员工编号不能为空");
    ErrorCode PAYROLL_ADJUSTMENT_AMOUNT_INVALID = new ErrorCode(1_100_000_076, "冲销调整额必须为负数");
    ErrorCode PAYROLL_ADJUSTMENT_ITEMS_EMPTY = new ErrorCode(1_100_000_078, "补差必须填写明细（扣款/补助项）");
    ErrorCode PAYROLL_ADJUSTMENT_ITEM_TYPE_INVALID = new ErrorCode(1_100_000_079, "补差明细类型非法（须为 DEDUCTION 扣款或 SUBSIDY 补助）");

    // ========== 成品与库存作业（阶段 5，BE-5.x） ==========
    // 通用：四类单据共用
    ErrorCode INBOUND_NOT_EXISTS = new ErrorCode(1_100_000_080, "成品入库单不存在");
    ErrorCode INBOUND_NO_DUPLICATE = new ErrorCode(1_100_000_081, "入库单号已存在（含已删除记录，暂不可复用）");
    ErrorCode INBOUND_STATUS_INVALID = new ErrorCode(1_100_000_082, "成品入库单当前状态不允许该操作");
    ErrorCode INBOUND_STATUS_CHANGED = new ErrorCode(1_100_000_083, "成品入库单状态已变更（可能被并发操作），请刷新后重试");
    ErrorCode INBOUND_ITEM_EMPTY = new ErrorCode(1_100_000_084, "入库明细不能为空");
    ErrorCode INBOUND_PRODUCT_DUPLICATE = new ErrorCode(1_100_000_085, "同一入库单内产品重复，请合并明细");
    ErrorCode INBOUND_WAREHOUSE_NOT_PRODUCT = new ErrorCode(1_100_000_086, "成品入库仓库类型非法（须为产品库 PRODUCT）");
    ErrorCode INBOUND_QUANTITY_INVALID = new ErrorCode(1_100_000_087, "入库数量必须大于 0");

    ErrorCode OUTBOUND_NOT_EXISTS = new ErrorCode(1_100_000_088, "成品出库单不存在");
    ErrorCode OUTBOUND_NO_DUPLICATE = new ErrorCode(1_100_000_089, "出库单号已存在（含已删除记录，暂不可复用）");
    ErrorCode OUTBOUND_STATUS_INVALID = new ErrorCode(1_100_000_090, "成品出库单当前状态不允许该操作");
    ErrorCode OUTBOUND_STATUS_CHANGED = new ErrorCode(1_100_000_091, "成品出库单状态已变更（可能被并发操作），请刷新后重试");
    ErrorCode OUTBOUND_ITEM_EMPTY = new ErrorCode(1_100_000_092, "出库明细不能为空");
    ErrorCode OUTBOUND_QUANTITY_INVALID = new ErrorCode(1_100_000_093, "出库数量必须大于 0");
    ErrorCode OUTBOUND_BATCH_NOT_FOUND = new ErrorCode(1_100_000_094, "出库候选批次不存在或不可用");
    ErrorCode OUTBOUND_WAREHOUSE_NOT_PRODUCT = new ErrorCode(1_100_000_110, "成品出库仓库类型非法（须为产品库 PRODUCT）");
    ErrorCode OUTBOUND_ITEM_DUPLICATE = new ErrorCode(1_100_000_111, "同一出库单内产品+批次重复，请合并明细");

    ErrorCode TRANSFER_NOT_EXISTS = new ErrorCode(1_100_000_095, "库存调拨单不存在");
    ErrorCode TRANSFER_NO_DUPLICATE = new ErrorCode(1_100_000_096, "调拨单号已存在（含已删除记录，暂不可复用）");
    ErrorCode TRANSFER_STATUS_INVALID = new ErrorCode(1_100_000_097, "库存调拨单当前状态不允许该操作");
    ErrorCode TRANSFER_STATUS_CHANGED = new ErrorCode(1_100_000_098, "库存调拨单状态已变更（可能被并发操作），请刷新后重试");
    ErrorCode TRANSFER_ITEM_EMPTY = new ErrorCode(1_100_000_099, "调拨明细不能为空");
    ErrorCode TRANSFER_QUANTITY_INVALID = new ErrorCode(1_100_000_100, "调拨数量必须大于 0");
    ErrorCode TRANSFER_WAREHOUSE_SAME = new ErrorCode(1_100_000_101, "调出仓库与调入仓库不能相同");
    ErrorCode TRANSFER_LOCATION_WAREHOUSE_MISMATCH = new ErrorCode(1_100_000_102, "调出/调入库位不属于所选仓库");
    ErrorCode TRANSFER_ITEM_DUPLICATE = new ErrorCode(1_100_000_112, "同一调拨单内产品+批次重复，请合并明细");
    ErrorCode TRANSFER_WAREHOUSE_NOT_PRODUCT = new ErrorCode(1_100_000_114, "调拨仓库类型非法（调出/调入仓库须为产品库 PRODUCT）");

    ErrorCode CHECK_NOT_EXISTS = new ErrorCode(1_100_000_103, "库存盘点单不存在");
    ErrorCode CHECK_NO_DUPLICATE = new ErrorCode(1_100_000_104, "盘点单号已存在（含已删除记录，暂不可复用）");
    ErrorCode CHECK_STATUS_INVALID = new ErrorCode(1_100_000_105, "库存盘点单当前状态不允许该操作");
    ErrorCode CHECK_STATUS_CHANGED = new ErrorCode(1_100_000_106, "库存盘点单状态已变更（可能被并发操作），请刷新后重试");
    ErrorCode CHECK_ITEM_EMPTY = new ErrorCode(1_100_000_107, "盘点明细不能为空");
    ErrorCode CHECK_ACTUAL_QUANTITY_INVALID = new ErrorCode(1_100_000_108, "实盘数量不能为负");
    ErrorCode CHECK_WAREHOUSE_NOT_PRODUCT = new ErrorCode(1_100_000_109, "盘点仓库类型非法（须为产品库 PRODUCT）");
    ErrorCode CHECK_ITEM_DUPLICATE = new ErrorCode(1_100_000_113, "同一盘点单内产品+批次+库位重复，请合并明细");

}
