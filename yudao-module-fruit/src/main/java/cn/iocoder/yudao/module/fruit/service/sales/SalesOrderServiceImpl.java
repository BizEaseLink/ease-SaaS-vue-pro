package cn.iocoder.yudao.module.fruit.service.sales;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils;
import cn.iocoder.yudao.module.fruit.controller.admin.sales.vo.order.SalesOrderItemSaveReqVO;
import cn.iocoder.yudao.module.fruit.controller.admin.sales.vo.order.SalesOrderPageReqVO;
import cn.iocoder.yudao.module.fruit.controller.admin.sales.vo.order.SalesOrderSaveReqVO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.sales.SalesOrderDO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.sales.SalesOrderItemDO;
import cn.iocoder.yudao.module.fruit.dal.mysql.sales.SalesOrderItemMapper;
import cn.iocoder.yudao.module.fruit.dal.mysql.sales.SalesOrderMapper;
import cn.iocoder.yudao.module.fruit.dal.mysql.customer.CustomerMapper;
import cn.iocoder.yudao.module.fruit.enums.coderule.CodeRuleBizTypeEnum;
import cn.iocoder.yudao.module.fruit.service.coderule.CodeRuleService;
import cn.iocoder.yudao.module.fruit.service.product.ProductService;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.fruit.enums.ErrorCodeConstants.*;

/**
 * 销售订单 Service 实现类
 *
 * @author backend-dev
 */
@Service
@Validated
public class SalesOrderServiceImpl implements SalesOrderService {

    private static final String STATUS_DRAFT = "DRAFT";
    private static final String STATUS_CONFIRMED = "CONFIRMED";
    private static final String STATUS_CANCELLED = "CANCELLED";
    /** 销售订单产品允许分类（INV-24：销售订单产品 category=FINISHED） */
    private static final Set<String> ALLOWED_CATEGORIES_FINISHED =
            new HashSet<>(Collections.singletonList("FINISHED"));

    @Resource
    private SalesOrderMapper orderMapper;
    @Resource
    private SalesOrderItemMapper itemMapper;
    @Resource
    private CustomerMapper customerMapper;
    @Resource
    private CodeRuleService codeRuleService;
    @Resource
    private ProductService productService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createOrder(SalesOrderSaveReqVO createReqVO) {
        if (StrUtil.isBlank(createReqVO.getOrderNo())) {
            createReqVO.setOrderNo(codeRuleService.createCodeUnique(
                    CodeRuleBizTypeEnum.SALES_ORDER.getBizType(),
                    code -> validateOrderNoUnique(null, code)));
        }
        validateOrderNoUnique(null, createReqVO.getOrderNo());
        validateCustomerExists(createReqVO.getCustomerId());
        List<SalesOrderItemDO> items = buildItems(createReqVO.getItems());
        validateProductCategories(items);

        SalesOrderDO order = BeanUtils.toBean(createReqVO, SalesOrderDO.class);
        order.setOrderAmount(calcTotalAmount(items));
        order.setStatus(STATUS_DRAFT);
        try {
            orderMapper.insert(order);
        } catch (DuplicateKeyException e) {
            throw exception(SALES_ORDER_NO_DUPLICATE);
        }
        for (SalesOrderItemDO item : items) {
            item.setOrderId(order.getId());
            item.setDeliveredQuantity(BigDecimal.ZERO);
            itemMapper.insert(item);
        }
        return order.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateOrder(SalesOrderSaveReqVO updateReqVO) {
        SalesOrderDO order = validateOrderExists(updateReqVO.getId());
        if (!STATUS_DRAFT.equals(order.getStatus())) {
            throw exception(SALES_ORDER_STATUS_INVALID); // INV-9：已确认不可直接改
        }
        validateOrderNoUnique(updateReqVO.getId(), updateReqVO.getOrderNo());
        validateCustomerExists(updateReqVO.getCustomerId());
        List<SalesOrderItemDO> items = buildItems(updateReqVO.getItems());
        validateProductCategories(items);

        SalesOrderDO updateObj = BeanUtils.toBean(updateReqVO, SalesOrderDO.class);
        updateObj.setOrderAmount(calcTotalAmount(items));
        try {
            orderMapper.updateById(updateObj);
        } catch (DuplicateKeyException e) {
            throw exception(SALES_ORDER_NO_DUPLICATE);
        }
        // 物理删除明细再插入：软删行仍占用 uk(tenant_id,order_id,product_id)（KP-6）
        itemMapper.physicalDeleteByOrderId(updateReqVO.getId());
        for (SalesOrderItemDO item : items) {
            item.setOrderId(updateReqVO.getId());
            item.setDeliveredQuantity(BigDecimal.ZERO);
            itemMapper.insert(item);
        }
    }

    @Override
    public void deleteOrder(Long id) {
        SalesOrderDO order = validateOrderExists(id);
        if (!STATUS_DRAFT.equals(order.getStatus())) {
            throw exception(SALES_ORDER_STATUS_INVALID); // INV-9：已确认不可直接删
        }
        orderMapper.deleteById(id);
        itemMapper.deleteByOrderId(id);
    }

    @Override
    public void deleteOrderList(List<Long> ids) {
        for (Long id : ids) {
            deleteOrder(id);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void confirmOrder(Long id) {
        SalesOrderDO order = validateOrderExists(id);
        if (!STATUS_DRAFT.equals(order.getStatus())) {
            throw exception(SALES_ORDER_STATUS_INVALID);
        }
        List<SalesOrderItemDO> items = itemMapper.selectListByOrderId(id);
        if (CollUtil.isEmpty(items)) {
            throw exception(SALES_ORDER_ITEM_EMPTY);
        }
        // 服务端重校验（不信任存量数据）：数量>0、单价≥0、产品分类 FINISHED
        for (SalesOrderItemDO item : items) {
            validateItemQuantity(item);
            validateItemUnitPrice(item);
        }
        validateProductCategories(items);

        // 汇总订单金额
        BigDecimal totalAmount = calcTotalAmount(items);
        SalesOrderDO updateObj = new SalesOrderDO();
        updateObj.setOrderAmount(totalAmount);
        updateObj.setStatus(STATUS_CONFIRMED);
        updateObj.setConfirmUser(getCurrentUserName());
        updateObj.setConfirmTime(LocalDateTime.now());
        int affected = orderMapper.updateByIdAndStatus(id, STATUS_DRAFT, updateObj);
        if (affected == 0) {
            throw exception(SALES_ORDER_STATUS_CHANGED);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancelOrder(Long id, String cancelReason) {
        SalesOrderDO order = validateOrderExists(id);
        if (!STATUS_DRAFT.equals(order.getStatus())) {
            throw exception(SALES_ORDER_STATUS_INVALID);
        }
        SalesOrderDO updateObj = new SalesOrderDO();
        updateObj.setStatus(STATUS_CANCELLED);
        updateObj.setCancelReason(cancelReason);
        int affected = orderMapper.updateByIdAndStatus(id, STATUS_DRAFT, updateObj);
        if (affected == 0) {
            throw exception(SALES_ORDER_STATUS_CHANGED);
        }
    }

    @Override
    public SalesOrderDO getOrder(Long id) {
        return orderMapper.selectById(id);
    }

    @Override
    public PageResult<SalesOrderDO> getOrderPage(SalesOrderPageReqVO pageReqVO) {
        return orderMapper.selectPage(pageReqVO);
    }

    // ==================== 校验与构建 ====================

    /** 构建明细并校验：明细非空、数量>0、单价≥0、同单同产品不重复（uk 兜底并发） */
    private List<SalesOrderItemDO> buildItems(List<SalesOrderItemSaveReqVO> itemVOs) {
        if (CollUtil.isEmpty(itemVOs)) {
            throw exception(SALES_ORDER_ITEM_EMPTY);
        }
        List<SalesOrderItemDO> items = new ArrayList<>(itemVOs.size());
        Set<Long> seenProductIds = new HashSet<>();
        for (SalesOrderItemSaveReqVO vo : itemVOs) {
            SalesOrderItemDO item = BeanUtils.toBean(vo, SalesOrderItemDO.class);
            validateItemQuantity(item);
            validateItemUnitPrice(item);
            // 同单同产品不重复（显式校验，DB uk(tenant_id,order_id,product_id) 兜底并发）
            if (!seenProductIds.add(item.getProductId())) {
                throw exception(SALES_ORDER_PRODUCT_DUPLICATE);
            }
            // 金额 = 数量 × 单价
            item.setAmount(item.getQuantity().multiply(item.getUnitPrice()));
            items.add(item);
        }
        return items;
    }

    private void validateItemQuantity(SalesOrderItemDO item) {
        if (item.getQuantity() == null || item.getQuantity().compareTo(BigDecimal.ZERO) <= 0) {
            throw exception(SALES_ORDER_QUANTITY_INVALID);
        }
    }

    private void validateItemUnitPrice(SalesOrderItemDO item) {
        if (item.getUnitPrice() == null || item.getUnitPrice().compareTo(BigDecimal.ZERO) < 0) {
            throw exception(SALES_ORDER_UNIT_PRICE_INVALID);
        }
    }

    /** 产品分类校验（INV-24）：销售订单产品 category 必须为 FINISHED */
    private void validateProductCategories(List<SalesOrderItemDO> items) {
        Set<Long> productIds = new HashSet<>();
        for (SalesOrderItemDO item : items) {
            productIds.add(item.getProductId());
        }
        productService.validateProductCategories(productIds, ALLOWED_CATEGORIES_FINISHED);
    }

    private BigDecimal calcTotalAmount(List<SalesOrderItemDO> items) {
        BigDecimal total = BigDecimal.ZERO;
        for (SalesOrderItemDO item : items) {
            total = total.add(item.getAmount());
        }
        return total;
    }

    private void validateOrderNoUnique(Long id, String orderNo) {
        SalesOrderDO order = orderMapper.selectByOrderNoIncludeDeleted(orderNo);
        if (order == null) {
            return;
        }
        if (id == null || !id.equals(order.getId())) {
            throw exception(SALES_ORDER_NO_DUPLICATE);
        }
    }

    private SalesOrderDO validateOrderExists(Long id) {
        SalesOrderDO order = orderMapper.selectById(id);
        if (order == null) {
            throw exception(SALES_ORDER_NOT_EXISTS);
        }
        return order;
    }

    private void validateCustomerExists(Long customerId) {
        if (customerMapper.selectById(customerId) == null) {
            throw exception(CUSTOMER_NOT_EXISTS);
        }
    }

    private String getCurrentUserName() {
        String nickname = SecurityFrameworkUtils.getLoginUserNickname();
        return nickname != null ? nickname : "system";
    }

}
