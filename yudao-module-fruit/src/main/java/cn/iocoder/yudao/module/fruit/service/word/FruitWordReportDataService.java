package cn.iocoder.yudao.module.fruit.service.word;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.common.biz.system.dict.DictDataCommonApi;
import cn.iocoder.yudao.framework.common.biz.system.dict.dto.DictDataRespDTO;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.fruit.controller.admin.word.vo.CustomerStatementReqVO;
import cn.iocoder.yudao.module.fruit.controller.admin.word.vo.CustomerStatementRespVO;
import cn.iocoder.yudao.module.fruit.controller.admin.word.vo.DeliveryNoteReqVO;
import cn.iocoder.yudao.module.fruit.controller.admin.word.vo.DeliveryNoteRespVO;
import cn.iocoder.yudao.module.fruit.controller.admin.word.vo.QuotationProductOptionRespVO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.attribute.ProductAttributeValueDO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.batch.ProductionBatchDO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.customer.CustomerDO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.product.ProductDO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.sales.AccountsReceivableDO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.sales.CustomerReceiptDO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.sales.SalesDeliveryDO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.sales.SalesDeliveryItemDO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.sales.SalesDiscountDO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.sales.SalesOrderDO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.sales.SalesReturnDO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.warehouse.WarehouseDO;
import cn.iocoder.yudao.module.fruit.dal.mysql.attribute.ProductAttributeValueMapper;
import cn.iocoder.yudao.module.fruit.dal.mysql.batch.ProductionBatchMapper;
import cn.iocoder.yudao.module.fruit.dal.mysql.customer.CustomerMapper;
import cn.iocoder.yudao.module.fruit.dal.mysql.product.ProductMapper;
import cn.iocoder.yudao.module.fruit.dal.mysql.sales.*;
import cn.iocoder.yudao.module.fruit.dal.mysql.warehouse.WarehouseMapper;
import cn.iocoder.yudao.module.fruit.util.UnitConvertUtil;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;
import java.util.stream.Collectors;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.fruit.enums.ErrorCodeConstants.CUSTOMER_NOT_EXISTS;
import static cn.iocoder.yudao.module.fruit.enums.ErrorCodeConstants.SALES_DELIVERY_NOT_EXISTS;

/**
 * Word 单据报告数据聚合：从销售/应收/收款/产品/批次表汇总对账表与出货单数据
 */
@Service
public class FruitWordReportDataService {

    private static final String CONFIRMED = "CONFIRMED";

    @Resource
    private CustomerMapper customerMapper;
    @Resource
    private SalesDeliveryMapper deliveryMapper;
    @Resource
    private SalesDeliveryItemMapper deliveryItemMapper;
    @Resource
    private SalesOrderMapper orderMapper;
    @Resource
    private SalesReturnMapper returnMapper;
    @Resource
    private SalesDiscountMapper discountMapper;
    @Resource
    private CustomerReceiptMapper receiptMapper;
    @Resource
    private AccountsReceivableMapper arMapper;
    @Resource
    private ProductMapper productMapper;
    @Resource
    private ProductAttributeValueMapper attributeValueMapper;
    @Resource
    private ProductionBatchMapper batchMapper;
    @Resource
    private WarehouseMapper warehouseMapper;
    @Resource
    private DictDataCommonApi dictDataApi;

    public CustomerStatementRespVO buildCustomerStatement(CustomerStatementReqVO reqVO) {
        LocalDate start = reqVO.getStartDate();
        LocalDate end = reqVO.getEndDate();
        if (end.isBefore(start)) {
            throw exception(cn.iocoder.yudao.module.fruit.enums.ErrorCodeConstants.WORD_REPORT_PARAM_INVALID,
                    "结束日期不能早于开始日期");
        }
        CustomerDO customer = customerMapper.selectById(reqVO.getCustomerId());
        if (customer == null) {
            throw exception(CUSTOMER_NOT_EXISTS);
        }
        LocalDateTime startAt = start.atStartOfDay();
        LocalDateTime endExclusive = end.plusDays(1).atStartOfDay();

        CustomerStatementRespVO resp = new CustomerStatementRespVO();
        resp.setCustomerName(customer.getName());
        resp.setCustomerCode(customer.getCode());
        resp.setContactName(customer.getContactName());
        resp.setContactMobile(customer.getContactMobile());
        resp.setAddress(customer.getAddress());
        resp.setStartDate(start);
        resp.setEndDate(end);

        // 1. 期间已确认发货单及明细
        List<SalesDeliveryDO> deliveries = deliveryMapper.selectList(new LambdaQueryWrapperX<SalesDeliveryDO>()
                .eq(SalesDeliveryDO::getCustomerId, reqVO.getCustomerId())
                .eq(SalesDeliveryDO::getStatus, CONFIRMED)
                .betweenIfPresent(SalesDeliveryDO::getDeliveryTime, startAt, endExclusive.minusNanos(1))
                .orderByAsc(SalesDeliveryDO::getDeliveryTime)
                .orderByAsc(SalesDeliveryDO::getId));
        Map<Long, String> orderNoMap = orderNoMap(deliveries.stream()
                .map(SalesDeliveryDO::getOrderId).filter(Objects::nonNull).collect(Collectors.toSet()));
        Map<Long, SalesDeliveryDO> deliveryMap = deliveries.stream()
                .collect(Collectors.toMap(SalesDeliveryDO::getId, d -> d, (a, b) -> a));
        List<SalesDeliveryItemDO> items = CollUtil.isEmpty(deliveries) ? Collections.emptyList()
                : deliveryItemMapper.selectList(new LambdaQueryWrapperX<SalesDeliveryItemDO>()
                        .in(SalesDeliveryItemDO::getDeliveryId, deliveryMap.keySet())
                        .orderByAsc(SalesDeliveryItemDO::getId));
        Map<Long, ProductDO> productMap = productMap(items.stream()
                .map(SalesDeliveryItemDO::getProductId).collect(Collectors.toSet()));
        Map<Long, String> specMap = productSpecMap(productMap.keySet());
        // 客户全部应收单（用于按发货单取已付款/欠款，以及期初/期末余额）
        List<AccountsReceivableDO> allAr = arMapper.selectList(new LambdaQueryWrapperX<AccountsReceivableDO>()
                .eq(AccountsReceivableDO::getCustomerId, reqVO.getCustomerId()));
        Map<Long, AccountsReceivableDO> arByDelivery = allAr.stream()
                .filter(ar -> ar.getDeliveryId() != null)
                .collect(Collectors.toMap(AccountsReceivableDO::getDeliveryId, ar -> ar, (a, b) -> a));
        List<CustomerStatementRespVO.DeliveryLine> lines = new ArrayList<>();
        Map<Long, List<CustomerStatementRespVO.DeliveryLine>> linesByDelivery = new HashMap<>();
        BigDecimal deliveryAmount = BigDecimal.ZERO;
        BigDecimal totalWeight = BigDecimal.ZERO;
        for (SalesDeliveryItemDO item : items) {
            SalesDeliveryDO delivery = deliveryMap.get(item.getDeliveryId());
            if (delivery == null) {
                continue;
            }
            ProductDO product = productMap.get(item.getProductId());
            CustomerStatementRespVO.DeliveryLine line = new CustomerStatementRespVO.DeliveryLine();
            line.setDeliveryDate(toDate(delivery.getDeliveryTime()));
            line.setDeliveryNo(delivery.getDeliveryNo());
            line.setOrderNo(orderNoMap.get(delivery.getOrderId()));
            line.setProductCode(product == null ? "" : product.getCode());
            line.setProductName(product == null ? "" : product.getName());
            line.setSpec(specMap.get(item.getProductId()));
            line.setUnit(unitLabel(product == null ? null : product.getUnit()));
            line.setQuantity(item.getQuantity());
            line.setUnitPrice(item.getUnitPrice());
            line.setAmount(item.getAmount());
            lines.add(line);
            linesByDelivery.computeIfAbsent(item.getDeliveryId(), k -> new ArrayList<>()).add(line);
            deliveryAmount = deliveryAmount.add(nullToZero(item.getAmount()));
            totalWeight = totalWeight.add(nullToZero(item.getQuantity()));
        }
        // 按发货单应收已核销/未结余额分摊到每条明细行，末行补尾差保证合计与应收账一致
        BigDecimal totalPaidAmount = BigDecimal.ZERO;
        BigDecimal totalUnpaidAmount = BigDecimal.ZERO;
        for (Map.Entry<Long, List<CustomerStatementRespVO.DeliveryLine>> entry : linesByDelivery.entrySet()) {
            AccountsReceivableDO ar = arByDelivery.get(entry.getKey());
            List<CustomerStatementRespVO.DeliveryLine> group = entry.getValue();
            BigDecimal groupAmount = BigDecimal.ZERO;
            for (CustomerStatementRespVO.DeliveryLine line : group) {
                groupAmount = groupAmount.add(nullToZero(line.getAmount()));
            }
            BigDecimal paidTarget = ar == null ? BigDecimal.ZERO : nullToZero(ar.getAllocatedAmount());
            BigDecimal unpaidTarget = ar == null ? groupAmount : nullToZero(ar.getBalanceAmount());
            BigDecimal paidSum = BigDecimal.ZERO;
            BigDecimal unpaidSum = BigDecimal.ZERO;
            for (int i = 0; i < group.size(); i++) {
                CustomerStatementRespVO.DeliveryLine line = group.get(i);
                BigDecimal ratio = groupAmount.compareTo(BigDecimal.ZERO) > 0
                        ? nullToZero(line.getAmount()).divide(groupAmount, 6, RoundingMode.HALF_UP)
                        : BigDecimal.ZERO;
                BigDecimal paid = i == group.size() - 1 ? paidTarget.subtract(paidSum)
                        : paidTarget.multiply(ratio).setScale(2, RoundingMode.HALF_UP);
                BigDecimal unpaid = i == group.size() - 1 ? unpaidTarget.subtract(unpaidSum)
                        : unpaidTarget.multiply(ratio).setScale(2, RoundingMode.HALF_UP);
                line.setPaidAmount(paid);
                line.setUnpaidAmount(unpaid);
                paidSum = paidSum.add(paid);
                unpaidSum = unpaidSum.add(unpaid);
            }
            totalPaidAmount = totalPaidAmount.add(paidSum);
            totalUnpaidAmount = totalUnpaidAmount.add(unpaidSum);
        }
        resp.setDeliveryLines(lines);
        resp.setDeliveryAmount(deliveryAmount);
        resp.setTotalWeight(totalWeight);
        resp.setTotalPaidAmount(totalPaidAmount);
        resp.setTotalUnpaidAmount(totalUnpaidAmount);

        // 2. 期间已确认退货 / 折让
        List<CustomerStatementRespVO.AdjustmentLine> adjustments = new ArrayList<>();
        BigDecimal returnAmount = BigDecimal.ZERO;
        BigDecimal discountAmount = BigDecimal.ZERO;
        List<SalesReturnDO> returns = returnMapper.selectList(new LambdaQueryWrapperX<SalesReturnDO>()
                .eq(SalesReturnDO::getCustomerId, reqVO.getCustomerId())
                .eq(SalesReturnDO::getStatus, CONFIRMED)
                .betweenIfPresent(SalesReturnDO::getReturnTime, startAt, endExclusive.minusNanos(1))
                .orderByAsc(SalesReturnDO::getReturnTime));
        for (SalesReturnDO r : returns) {
            CustomerStatementRespVO.AdjustmentLine line = new CustomerStatementRespVO.AdjustmentLine();
            line.setBizDate(toDate(r.getReturnTime()));
            line.setBizNo(r.getReturnNo());
            line.setType("退货");
            line.setReason(r.getRemark());
            line.setAmount(r.getReturnAmount());
            adjustments.add(line);
            returnAmount = returnAmount.add(nullToZero(r.getReturnAmount()));
        }
        List<SalesDiscountDO> discounts = discountMapper.selectList(new LambdaQueryWrapperX<SalesDiscountDO>()
                .eq(SalesDiscountDO::getCustomerId, reqVO.getCustomerId())
                .eq(SalesDiscountDO::getStatus, CONFIRMED));
        for (SalesDiscountDO d : discounts) {
            LocalDateTime bizTime = d.getConfirmTime() != null ? d.getConfirmTime() : d.getCreateTime();
            if (bizTime == null || bizTime.isBefore(startAt) || !bizTime.isBefore(endExclusive)) {
                continue;
            }
            CustomerStatementRespVO.AdjustmentLine line = new CustomerStatementRespVO.AdjustmentLine();
            line.setBizDate(toDate(bizTime));
            line.setBizNo(d.getDiscountNo());
            line.setType("折让");
            line.setReason(d.getReason());
            line.setAmount(d.getDiscountAmount());
            adjustments.add(line);
            discountAmount = discountAmount.add(nullToZero(d.getDiscountAmount()));
        }
        adjustments.sort(Comparator.comparing(CustomerStatementRespVO.AdjustmentLine::getBizDate,
                Comparator.nullsLast(Comparator.naturalOrder())));
        resp.setAdjustmentLines(adjustments);
        resp.setReturnAmount(returnAmount);
        resp.setDiscountAmount(discountAmount);

        // 3. 期间已确认收款单（已核销金额为本期实际冲抵应收）
        List<CustomerReceiptDO> receipts = receiptMapper.selectList(new LambdaQueryWrapperX<CustomerReceiptDO>()
                .eq(CustomerReceiptDO::getCustomerId, reqVO.getCustomerId())
                .eq(CustomerReceiptDO::getStatus, CONFIRMED)
                .betweenIfPresent(CustomerReceiptDO::getReceiptTime, startAt, endExclusive.minusNanos(1))
                .orderByAsc(CustomerReceiptDO::getReceiptTime));
        List<CustomerStatementRespVO.PaymentLine> paymentLines = new ArrayList<>();
        BigDecimal paidAmount = BigDecimal.ZERO;
        for (CustomerReceiptDO r : receipts) {
            CustomerStatementRespVO.PaymentLine line = new CustomerStatementRespVO.PaymentLine();
            line.setReceiptDate(toDate(r.getReceiptTime()));
            line.setReceiptNo(r.getReceiptNo());
            line.setReceiptAmount(r.getReceiptAmount());
            line.setAllocatedAmount(r.getAllocatedAmount());
            line.setRemark(r.getRemark());
            paymentLines.add(line);
            paidAmount = paidAmount.add(nullToZero(r.getAllocatedAmount()));
        }
        resp.setPaymentLines(paymentLines);
        resp.setPaidAmount(paidAmount);

        // 4. 期初 / 期末应收余额（以应收单未结余额为准）
        BigDecimal openingBalance = BigDecimal.ZERO;
        BigDecimal closingBalance = BigDecimal.ZERO;
        for (AccountsReceivableDO ar : allAr) {
            LocalDateTime created = ar.getCreateTime();
            BigDecimal balance = nullToZero(ar.getBalanceAmount());
            if (created != null && created.isBefore(startAt)) {
                openingBalance = openingBalance.add(balance);
            }
            if (created == null || created.isBefore(endExclusive)) {
                closingBalance = closingBalance.add(balance);
            }
        }
        resp.setOpeningBalance(openingBalance);
        resp.setClosingBalance(closingBalance);
        return resp;
    }

    public DeliveryNoteRespVO buildDeliveryNote(DeliveryNoteReqVO reqVO) {
        SalesDeliveryDO delivery = deliveryMapper.selectById(reqVO.getDeliveryId());
        if (delivery == null) {
            throw exception(SALES_DELIVERY_NOT_EXISTS);
        }
        DeliveryNoteRespVO resp = new DeliveryNoteRespVO();
        resp.setDeliveryNo(delivery.getDeliveryNo());
        resp.setDeliveryTime(delivery.getDeliveryTime());
        resp.setRemark(delivery.getRemark());
        resp.setTotalAmount(delivery.getTotalAmount());
        resp.setDriverName(delivery.getDriverName());
        resp.setDriverPhone(delivery.getDriverPhone());
        resp.setVehicleNo(delivery.getVehicleNo());

        SalesOrderDO order = delivery.getOrderId() == null ? null : orderMapper.selectById(delivery.getOrderId());
        resp.setOrderNo(order == null ? "" : order.getOrderNo());
        CustomerDO customer = customerMapper.selectById(delivery.getCustomerId());
        if (customer != null) {
            resp.setCustomerName(customer.getName());
            resp.setContactName(customer.getContactName());
            resp.setContactMobile(customer.getContactMobile());
            resp.setAddress(customer.getAddress());
        }
        WarehouseDO warehouse = delivery.getWarehouseId() == null ? null
                : warehouseMapper.selectById(delivery.getWarehouseId());
        resp.setWarehouseName(warehouse == null ? "" : warehouse.getName());

        List<SalesDeliveryItemDO> items = deliveryItemMapper.selectList(new LambdaQueryWrapperX<SalesDeliveryItemDO>()
                .eq(SalesDeliveryItemDO::getDeliveryId, delivery.getId())
                .orderByAsc(SalesDeliveryItemDO::getId));
        Map<Long, ProductDO> productMap = productMap(items.stream()
                .map(SalesDeliveryItemDO::getProductId).collect(Collectors.toSet()));
        Map<Long, String> specMap = productSpecMap(productMap.keySet());
        Set<Long> batchIds = items.stream().map(SalesDeliveryItemDO::getBatchId)
                .filter(Objects::nonNull).collect(Collectors.toSet());
        Map<Long, String> batchNoMap = batchNoMap(batchIds);
        List<DeliveryNoteRespVO.DeliveryLine> lines = new ArrayList<>();
        BigDecimal totalWeight = BigDecimal.ZERO;
        BigDecimal totalQuantity = BigDecimal.ZERO;
        BigDecimal totalAmount = BigDecimal.ZERO;
        for (SalesDeliveryItemDO item : items) {
            ProductDO product = productMap.get(item.getProductId());
            DeliveryNoteRespVO.DeliveryLine line = new DeliveryNoteRespVO.DeliveryLine();
            line.setProductCode(product == null ? "" : product.getCode());
            line.setProductName(product == null ? "" : product.getName());
            line.setSpec(specMap.get(item.getProductId()));
            line.setUnit(unitLabel(product == null ? null : product.getUnit()));
            line.setUnitName(unitShortName(product == null ? null : product.getUnit()));
            line.setBatchNo(batchNoMap.get(item.getBatchId()));
            line.setQuantity(item.getQuantity());
            line.setPackCount(packCountOf(item.getQuantity(), product == null ? null : product.getUnit()));
            line.setUnitPrice(item.getUnitPrice());
            line.setAmount(item.getAmount());
            lines.add(line);
            totalWeight = totalWeight.add(nullToZero(item.getQuantity()));
            totalQuantity = totalQuantity.add(nullToZero(line.getPackCount()));
            totalAmount = totalAmount.add(nullToZero(item.getAmount()));
        }
        resp.setLines(lines);
        resp.setTotalWeight(totalWeight);
        resp.setTotalQuantity(totalQuantity);
        resp.setTotalAmount(totalAmount);
        return resp;
    }

    /** 报价单产品下拉：仅成品且开启的产品，带出规格（属性值组合）与计量单位 */
    public List<QuotationProductOptionRespVO> buildQuotationProductOptions() {
        List<ProductDO> products = productMapper.selectList(new LambdaQueryWrapperX<ProductDO>()
                .eq(ProductDO::getCategory, "FINISHED")
                .eq(ProductDO::getStatus, 0)
                .orderByAsc(ProductDO::getId));
        if (CollUtil.isEmpty(products)) {
            return new ArrayList<>();
        }
        Map<Long, String> specMap = productSpecMap(products.stream()
                .map(ProductDO::getId).collect(Collectors.toSet()));
        List<QuotationProductOptionRespVO> options = new ArrayList<>();
        for (ProductDO product : products) {
            QuotationProductOptionRespVO option = new QuotationProductOptionRespVO();
            option.setId(product.getId());
            option.setCode(product.getCode());
            option.setName(product.getName());
            option.setSpec(specMap.get(product.getId()));
            option.setUnit(product.getUnit());
            options.add(option);
        }
        return options;
    }

    /** 数量短单位名（包装单位取「箱/袋」等，避免与重量 kg 混淆） */
    private static String unitShortName(String unit) {
        if (StrUtil.isBlank(unit)) {
            return "kg";
        }
        switch (unit) {
            case "kg":
                return "kg";
            case "jin":
                return "斤";
            case "ton":
                return "吨";
            case "box_12_5":
            case "box_10":
                return "箱";
            case "bag_20":
                return "袋";
            case "piece":
                return "件";
            case "basket":
                return "筐";
            default:
                return unit;
        }
    }

    /** 重量(kg)按产品包装单位折算件数(数量)；计数单位或未知单位直接取原重量值 */
    private static BigDecimal packCountOf(BigDecimal weightKg, String unitCode) {
        if (weightKg == null) {
            return null;
        }
        if (StrUtil.isBlank(unitCode)) {
            return weightKg;
        }
        try {
            if (UnitConvertUtil.TYPE_COUNT.equals(UnitConvertUtil.getType(unitCode))) {
                return weightKg;
            }
            return UnitConvertUtil.fromKg(weightKg, unitCode);
        } catch (Exception e) {
            return weightKg;
        }
    }

    private Map<Long, String> orderNoMap(Set<Long> orderIds) {
        if (CollUtil.isEmpty(orderIds)) {
            return Collections.emptyMap();
        }
        return orderMapper.selectBatchIds(orderIds).stream()
                .collect(Collectors.toMap(SalesOrderDO::getId,
                        o -> StrUtil.nullToEmpty(o.getOrderNo()), (a, b) -> a));
    }

    private Map<Long, ProductDO> productMap(Set<Long> productIds) {
        if (CollUtil.isEmpty(productIds)) {
            return Collections.emptyMap();
        }
        return productMapper.selectBatchIds(productIds).stream()
                .collect(Collectors.toMap(ProductDO::getId, p -> p, (a, b) -> a));
    }

    private Map<Long, String> productSpecMap(Set<Long> productIds) {
        if (CollUtil.isEmpty(productIds)) {
            return Collections.emptyMap();
        }
        Map<Long, ProductDO> map = productMap(productIds);
        Set<Long> valueIds = new LinkedHashSet<>();
        for (ProductDO p : map.values()) {
            if (StrUtil.isNotBlank(p.getAttrValueIds())) {
                for (String s : p.getAttrValueIds().split(",")) {
                    if (StrUtil.isNumeric(s.trim())) {
                        valueIds.add(Long.valueOf(s.trim()));
                    }
                }
            }
        }
        Map<Long, String> valueMap = CollUtil.isEmpty(valueIds) ? Collections.emptyMap()
                : attributeValueMapper.selectBatchIds(valueIds).stream()
                        .collect(Collectors.toMap(ProductAttributeValueDO::getId,
                                v -> StrUtil.nullToEmpty(v.getValue()), (a, b) -> a));
        Map<Long, String> specMap = new HashMap<>();
        map.forEach((id, p) -> {
            if (StrUtil.isNotBlank(p.getAttrValueIds())) {
                String spec = Arrays.stream(p.getAttrValueIds().split(","))
                        .map(String::trim)
                        .filter(StrUtil::isNumeric)
                        .map(Long::valueOf)
                        .map(valueMap::get)
                        .filter(StrUtil::isNotBlank)
                        .collect(Collectors.joining(" / "));
                specMap.put(id, spec);
            }
        });
        return specMap;
    }

    private Map<Long, String> batchNoMap(Set<Long> batchIds) {
        if (CollUtil.isEmpty(batchIds)) {
            return Collections.emptyMap();
        }
        return batchMapper.selectBatchIds(batchIds).stream()
                .collect(Collectors.toMap(ProductionBatchDO::getId,
                        b -> StrUtil.nullToEmpty(b.getBatchNo()), (a, b) -> a));
    }

    private String unitLabel(String unit) {
        if (StrUtil.isBlank(unit)) {
            return "kg";
        }
        try {
            List<DictDataRespDTO> dictList = dictDataApi.getDictDataList("FRUIT_UNIT");
            if (CollUtil.isNotEmpty(dictList)) {
                for (DictDataRespDTO d : dictList) {
                    if (unit.equals(d.getValue()) && StrUtil.isNotBlank(d.getLabel())) {
                        return d.getLabel();
                    }
                }
            }
        } catch (Exception ignored) {
            // 字典不可用时回退原始单位编码
        }
        return unit;
    }

    private static LocalDate toDate(LocalDateTime time) {
        return time == null ? null : time.toLocalDate();
    }

    private static BigDecimal nullToZero(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }

}
