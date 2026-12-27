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

    // ========== 销售、收款与售后（阶段 6，BE-6.x） ==========
    // 通用：销售订单
    ErrorCode SALES_ORDER_NOT_EXISTS = new ErrorCode(1_100_000_115, "销售订单不存在");
    ErrorCode SALES_ORDER_NO_DUPLICATE = new ErrorCode(1_100_000_116, "订单号已存在（含已删除记录，暂不可复用）");
    ErrorCode SALES_ORDER_STATUS_INVALID = new ErrorCode(1_100_000_117, "销售订单当前状态不允许该操作");
    ErrorCode SALES_ORDER_STATUS_CHANGED = new ErrorCode(1_100_000_118, "销售订单状态已变更（可能被并发操作），请刷新后重试");
    ErrorCode SALES_ORDER_ITEM_EMPTY = new ErrorCode(1_100_000_119, "订单明细不能为空");
    ErrorCode SALES_ORDER_QUANTITY_INVALID = new ErrorCode(1_100_000_120, "订单明细数量必须大于 0");
    ErrorCode SALES_ORDER_UNIT_PRICE_INVALID = new ErrorCode(1_100_000_121, "订单明细单价不能为负");
    ErrorCode SALES_ORDER_PRODUCT_DUPLICATE = new ErrorCode(1_100_000_122, "同一订单内产品重复，请合并明细");

    // 通用：发货单
    ErrorCode SALES_DELIVERY_NOT_EXISTS = new ErrorCode(1_100_000_123, "发货单不存在");
    ErrorCode SALES_DELIVERY_NO_DUPLICATE = new ErrorCode(1_100_000_124, "发货单号已存在（含已删除记录，暂不可复用）");
    ErrorCode SALES_DELIVERY_STATUS_INVALID = new ErrorCode(1_100_000_125, "发货单当前状态不允许该操作");
    ErrorCode SALES_DELIVERY_STATUS_CHANGED = new ErrorCode(1_100_000_126, "发货单状态已变更（可能被并发操作），请刷新后重试");
    ErrorCode SALES_DELIVERY_ITEM_EMPTY = new ErrorCode(1_100_000_127, "发货明细不能为空");
    ErrorCode SALES_DELIVERY_QUANTITY_INVALID = new ErrorCode(1_100_000_128, "发货数量必须大于 0");
    ErrorCode SALES_DELIVERY_PRODUCT_DUPLICATE = new ErrorCode(1_100_000_129, "同一发货单内产品重复，请合并明细");
    ErrorCode SALES_DELIVERY_WAREHOUSE_NOT_PRODUCT = new ErrorCode(1_100_000_130, "发货仓库类型非法（须为产品库 PRODUCT）");
    ErrorCode SALES_DELIVERY_OVER_DELIVER = new ErrorCode(1_100_000_131, "发货数量超过订单未发数量（防超发）");
    ErrorCode SALES_DELIVERY_ORDER_NOT_CONFIRMED = new ErrorCode(1_100_000_132, "关联销售订单未确认，不可发货");
    ErrorCode SALES_DELIVERY_ALLOCATED_CANNOT_CANCEL = new ErrorCode(1_100_000_167, "应收已核销，发货单不可反确认（须先冲销核销）");

    // 通用：应收
    ErrorCode ACCOUNTS_RECEIVABLE_NOT_EXISTS = new ErrorCode(1_100_000_133, "应收记录不存在");
    ErrorCode ACCOUNTS_RECEIVABLE_ALREADY_SETTLED = new ErrorCode(1_100_000_134, "应收已全部核销，不可再核销");
    ErrorCode ACCOUNTS_RECEIVABLE_ALLOCATE_EXCEED = new ErrorCode(1_100_000_135, "核销金额超过该应收可核销余额");

    // 通用：收款核销
    ErrorCode CUSTOMER_RECEIPT_NOT_EXISTS = new ErrorCode(1_100_000_136, "收款单不存在");
    ErrorCode CUSTOMER_RECEIPT_NO_DUPLICATE = new ErrorCode(1_100_000_137, "收款单号已存在（含已删除记录，暂不可复用）");
    ErrorCode CUSTOMER_RECEIPT_STATUS_INVALID = new ErrorCode(1_100_000_138, "收款单当前状态不允许该操作");
    ErrorCode CUSTOMER_RECEIPT_STATUS_CHANGED = new ErrorCode(1_100_000_139, "收款单状态已变更（可能被并发操作），请刷新后重试");
    ErrorCode CUSTOMER_RECEIPT_AMOUNT_INVALID = new ErrorCode(1_100_000_140, "实收金额必须大于 0");
    ErrorCode CUSTOMER_RECEIPT_ALLOCATE_EXCEED = new ErrorCode(1_100_000_141, "核销合计超过实收金额");
    ErrorCode CUSTOMER_RECEIPT_ALLOCATE_CUSTOMER_MISMATCH = new ErrorCode(1_100_000_166, "核销应收客户与收款单客户不一致，不可跨客户核销");

    // 通用：索赔
    ErrorCode CLAIM_NOT_EXISTS = new ErrorCode(1_100_000_142, "索赔单不存在");
    ErrorCode CLAIM_NO_DUPLICATE = new ErrorCode(1_100_000_143, "索赔单号已存在（含已删除记录，暂不可复用）");
    ErrorCode CLAIM_STATUS_INVALID = new ErrorCode(1_100_000_144, "索赔单当前状态不允许该操作");
    ErrorCode CLAIM_STATUS_CHANGED = new ErrorCode(1_100_000_145, "索赔单状态已变更（可能被并发操作），请刷新后重试");
    ErrorCode CLAIM_AMOUNT_INVALID = new ErrorCode(1_100_000_146, "索赔金额必须大于 0");
    ErrorCode CLAIM_HANDLE_TYPE_INVALID = new ErrorCode(1_100_000_147, "索赔处理方式非法");

    // 通用：索赔赔偿付款
    ErrorCode CLAIM_PAYMENT_NOT_EXISTS = new ErrorCode(1_100_000_148, "索赔赔偿付款不存在");
    ErrorCode CLAIM_PAYMENT_NO_DUPLICATE = new ErrorCode(1_100_000_149, "赔偿付款单号已存在（含已删除记录，暂不可复用）");
    ErrorCode CLAIM_PAYMENT_AMOUNT_INVALID = new ErrorCode(1_100_000_150, "赔偿付款金额必须大于 0");

    // 通用：销售折让
    ErrorCode SALES_DISCOUNT_NOT_EXISTS = new ErrorCode(1_100_000_151, "销售折让单不存在");
    ErrorCode SALES_DISCOUNT_NO_DUPLICATE = new ErrorCode(1_100_000_152, "折让单号已存在（含已删除记录，暂不可复用）");
    ErrorCode SALES_DISCOUNT_STATUS_INVALID = new ErrorCode(1_100_000_153, "销售折让单当前状态不允许该操作");
    ErrorCode SALES_DISCOUNT_STATUS_CHANGED = new ErrorCode(1_100_000_154, "销售折让单状态已变更（可能被并发操作），请刷新后重试");
    ErrorCode SALES_DISCOUNT_AMOUNT_INVALID = new ErrorCode(1_100_000_155, "折让金额必须大于 0");

    // 通用：销售退货
    ErrorCode SALES_RETURN_NOT_EXISTS = new ErrorCode(1_100_000_156, "退货单不存在");
    ErrorCode SALES_RETURN_NO_DUPLICATE = new ErrorCode(1_100_000_157, "退货单号已存在（含已删除记录，暂不可复用）");
    ErrorCode SALES_RETURN_STATUS_INVALID = new ErrorCode(1_100_000_158, "退货单当前状态不允许该操作");
    ErrorCode SALES_RETURN_STATUS_CHANGED = new ErrorCode(1_100_000_159, "退货单状态已变更（可能被并发操作），请刷新后重试");
    ErrorCode SALES_RETURN_ITEM_EMPTY = new ErrorCode(1_100_000_160, "退货明细不能为空");
    ErrorCode SALES_RETURN_QUANTITY_INVALID = new ErrorCode(1_100_000_161, "退货数量必须大于 0");
    ErrorCode SALES_RETURN_PRODUCT_DUPLICATE = new ErrorCode(1_100_000_162, "同一退货单内产品重复，请合并明细");
    ErrorCode SALES_RETURN_WAREHOUSE_NOT_PRODUCT = new ErrorCode(1_100_000_163, "退货入库仓库类型非法（须为产品库 PRODUCT）");
    ErrorCode SALES_RETURN_OVER_DELIVERED = new ErrorCode(1_100_000_164, "退货数量超过原发货已发数量");
    ErrorCode SALES_RETURN_DELIVERY_NOT_CONFIRMED = new ErrorCode(1_100_000_165, "关联发货单未确认，不可退货");
    ErrorCode SALES_RETURN_CUSTOMER_MISMATCH = new ErrorCode(1_100_000_168, "退货单客户与来源发货单客户不一致");
    ErrorCode CLAIM_SOURCE_NOT_EXISTS = new ErrorCode(1_100_000_169, "索赔单关联的订单/发货单不存在");

    // ========== 成本与经营看板（阶段 7，BE-7.x） ==========
    // 批次成本
    ErrorCode BATCH_COST_BATCH_NOT_EXISTS = new ErrorCode(1_100_000_170, "生产批次不存在，无法归集成本");
    ErrorCode BATCH_COST_CALC_INVALID = new ErrorCode(1_100_000_171, "批次成本计算失败：原料采购金额缺失或计件未结算，无法核算");
    ErrorCode BATCH_COST_OUTPUT_WEIGHT_INVALID = new ErrorCode(1_100_000_172, "批次成品产出重量为 0，单位估算成本无法计算");
    // 销售成本
    ErrorCode SALES_COST_SNAPSHOT_DUPLICATE = new ErrorCode(1_100_000_173, "销售成本快照已存在（该发货明细已写快照）");
    // 毛利/看板
    ErrorCode DASHBOARD_QUERY_PARAM_INVALID = new ErrorCode(1_100_000_174, "看板查询参数非法");

    // ========== Excel 导入 1_100_000_175xx ==========
    ErrorCode EXCEL_IMPORT_TYPE_UNKNOWN = new ErrorCode(1_100_000_175, "未知的导入类型：{}");
    ErrorCode EXCEL_IMPORT_FILE_INVALID = new ErrorCode(1_100_000_176, "Excel 文件格式错误，请使用系统提供的模板生成 xlsx 文件");
    ErrorCode EXCEL_IMPORT_HEADER_INVALID = new ErrorCode(1_100_000_177, "Excel 表头不匹配，请使用系统提供的模板生成文件");

    // ========== 标签模板与版本（阶段 8，BE-8.2） ==========
    ErrorCode LABEL_TEMPLATE_NOT_EXISTS = new ErrorCode(1_100_000_178, "标签模板不存在");
    ErrorCode LABEL_TEMPLATE_CODE_DUPLICATE = new ErrorCode(1_100_000_179, "标签模板编码已存在（含已删除记录，暂不可复用）");
    ErrorCode LABEL_TEMPLATE_JSON_INVALID = new ErrorCode(1_100_000_180, "标签模板 JSON 非法：{}");
    ErrorCode LABEL_TEMPLATE_VERSION_NOT_EXISTS = new ErrorCode(1_100_000_181, "标签模板版本不存在");
    ErrorCode LABEL_TEMPLATE_STATUS_INVALID = new ErrorCode(1_100_000_182, "标签模板状态非法（仅支持 ENABLED / DISABLED）");

    // ========== 标签打印任务与快照（阶段 8，BE-8.3） ==========
    ErrorCode PRINT_JOB_TEMPLATE_DISABLED = new ErrorCode(1_100_000_183, "标签模板已停用，不可打印");
    ErrorCode PRINT_JOB_COUNT_INVALID = new ErrorCode(1_100_000_184, "打印份数须在 1-1000 之间");
    ErrorCode PRINT_JOB_BIZ_IDS_EMPTY = new ErrorCode(1_100_000_185, "批量打印的业务单据列表不能为空");
    ErrorCode PRINT_JOB_NOT_EXISTS = new ErrorCode(1_100_000_186, "打印任务不存在");
    ErrorCode PRINT_ADAPTER_UNSUPPORTED = new ErrorCode(1_100_000_187, "打印适配器未配置或不可用：{}");

    // ========== Word 检验报告（阶段 8，BE-8.4） ==========
    ErrorCode WORD_REPORT_TEMPLATE_INVALID = new ErrorCode(1_100_000_188, "Word 检验报告模板非法或不可读：{}");
    ErrorCode WORD_REPORT_GENERATE_FAILED = new ErrorCode(1_100_000_189, "Word 检验报告生成失败：{}");

    // ========== 标签模板单据类型绑定 ==========
    ErrorCode LABEL_TEMPLATE_BIZ_TYPE_INVALID = new ErrorCode(1_100_000_190, "标签模板单据类型非法：{}");
    ErrorCode PRINT_JOB_TEMPLATE_BIZ_TYPE_MISMATCH = new ErrorCode(1_100_000_191, "标签模板绑定单据类型与打印单据类型不一致（模板：{}，打印：{}）");
    ErrorCode PRINT_JOB_NOT_EDITABLE = new ErrorCode(1_100_000_192, "仅待打印任务可编辑或删除，已打印任务不可修改");
    ErrorCode PRINT_JOB_ITEMS_EMPTY = new ErrorCode(1_100_000_193, "待打印任务列表不能为空");

    // ========== Word 单据报告（对账表 / 出货单 / 检验报告 / 报价单） ==========
    ErrorCode WORD_REPORT_PARAM_INVALID = new ErrorCode(1_100_000_194, "Word 单据报告参数错误：{}");
    ErrorCode WORD_REPORT_TEMPLATE_UPLOAD_INVALID = new ErrorCode(1_100_000_195, "上传的 Word 模板非法或不可读：{}");
    ErrorCode WORD_REPORT_NOT_EXISTS = new ErrorCode(1_100_000_196, "Word 报告生成记录不存在");

}
