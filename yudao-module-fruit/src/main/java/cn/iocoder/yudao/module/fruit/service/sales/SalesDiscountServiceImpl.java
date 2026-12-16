package cn.iocoder.yudao.module.fruit.service.sales;

import cn.hutool.core.util.StrUtil;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils;
import cn.iocoder.yudao.module.fruit.controller.admin.sales.vo.discount.SalesDiscountPageReqVO;
import cn.iocoder.yudao.module.fruit.controller.admin.sales.vo.discount.SalesDiscountSaveReqVO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.sales.AccountsReceivableDO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.sales.SalesDiscountDO;
import cn.iocoder.yudao.module.fruit.dal.mysql.sales.AccountsReceivableMapper;
import cn.iocoder.yudao.module.fruit.dal.mysql.sales.SalesDiscountMapper;
import cn.iocoder.yudao.module.fruit.dal.mysql.customer.CustomerMapper;
import cn.iocoder.yudao.module.fruit.enums.coderule.CodeRuleBizTypeEnum;
import cn.iocoder.yudao.module.fruit.service.coderule.CodeRuleService;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.fruit.enums.ErrorCodeConstants.*;

/**
 * 销售折让单 Service 实现类
 *
 * <p>confirm 更新对应应收 discounted_amount + 重算 balance（INV-10，不改原发货金额）。
 *
 * @author backend-dev
 */
@Service
@Validated
public class SalesDiscountServiceImpl implements SalesDiscountService {

    private static final String STATUS_DRAFT = "DRAFT";
    private static final String STATUS_CONFIRMED = "CONFIRMED";
    private static final String STATUS_CANCELLED = "CANCELLED";

    @Resource
    private SalesDiscountMapper discountMapper;
    @Resource
    private AccountsReceivableMapper arMapper;
    @Resource
    private CustomerMapper customerMapper;
    @Resource
    private CodeRuleService codeRuleService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createDiscount(SalesDiscountSaveReqVO createReqVO) {
        if (StrUtil.isBlank(createReqVO.getDiscountNo())) {
            createReqVO.setDiscountNo(codeRuleService.createCodeUnique(
                    CodeRuleBizTypeEnum.SALES_DISCOUNT.getBizType(),
                    code -> validateDiscountNoUnique(null, code)));
        }
        validateDiscountNoUnique(null, createReqVO.getDiscountNo());
        validateCustomerExists(createReqVO.getCustomerId());
        validateDiscountAmount(createReqVO.getDiscountAmount());

        SalesDiscountDO discount = BeanUtils.toBean(createReqVO, SalesDiscountDO.class);
        discount.setStatus(STATUS_DRAFT);
        try {
            discountMapper.insert(discount);
        } catch (DuplicateKeyException e) {
            throw exception(SALES_DISCOUNT_NO_DUPLICATE);
        }
        return discount.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateDiscount(SalesDiscountSaveReqVO updateReqVO) {
        SalesDiscountDO discount = validateDiscountExists(updateReqVO.getId());
        if (!STATUS_DRAFT.equals(discount.getStatus())) {
            throw exception(SALES_DISCOUNT_STATUS_INVALID); // INV-9：已确认不可直接改
        }
        validateDiscountNoUnique(updateReqVO.getId(), updateReqVO.getDiscountNo());
        validateCustomerExists(updateReqVO.getCustomerId());
        validateDiscountAmount(updateReqVO.getDiscountAmount());

        SalesDiscountDO updateObj = BeanUtils.toBean(updateReqVO, SalesDiscountDO.class);
        try {
            discountMapper.updateById(updateObj);
        } catch (DuplicateKeyException e) {
            throw exception(SALES_DISCOUNT_NO_DUPLICATE);
        }
    }

    @Override
    public void deleteDiscount(Long id) {
        SalesDiscountDO discount = validateDiscountExists(id);
        if (!STATUS_DRAFT.equals(discount.getStatus())) {
            throw exception(SALES_DISCOUNT_STATUS_INVALID); // INV-9：已确认不可直接删
        }
        discountMapper.deleteById(id);
    }

    @Override
    public void deleteDiscountList(List<Long> ids) {
        for (Long id : ids) {
            deleteDiscount(id);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void confirmDiscount(Long id) {
        SalesDiscountDO discount = validateDiscountExists(id);
        if (!STATUS_DRAFT.equals(discount.getStatus())) {
            throw exception(SALES_DISCOUNT_STATUS_INVALID);
        }
        // 折让金额不能超过该应收原始金额（可核销余额口径：折让 ≤ original）
        AccountsReceivableDO ar = arMapper.selectByDeliveryId(discount.getDeliveryId());
        if (ar == null) {
            throw exception(ACCOUNTS_RECEIVABLE_NOT_EXISTS);
        }
        if (discount.getDiscountAmount().compareTo(ar.getOriginalAmount()) > 0) {
            throw exception(ACCOUNTS_RECEIVABLE_ALLOCATE_EXCEED);
        }

        // 乐观并发：DRAFT → CONFIRMED
        SalesDiscountDO updateObj = new SalesDiscountDO();
        updateObj.setStatus(STATUS_CONFIRMED);
        updateObj.setConfirmUser(getCurrentUserName());
        updateObj.setConfirmTime(LocalDateTime.now());
        int affected = discountMapper.updateByIdAndStatus(id, STATUS_DRAFT, updateObj);
        if (affected == 0) {
            throw exception(SALES_DISCOUNT_STATUS_CHANGED);
        }

        // 同事务：更新应收 discounted_amount + 重算 balance（INV-10，不改原发货金额）
        int arAffected = arMapper.increaseDiscountedAmount(ar.getId(), discount.getDiscountAmount());
        if (arAffected == 0) {
            throw exception(ACCOUNTS_RECEIVABLE_ALLOCATE_EXCEED); // M-2：累计折让超 original，拒绝
        }
        arMapper.recalcBalanceAndStatus(ar.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancelDiscount(Long id) {
        SalesDiscountDO discount = validateDiscountExists(id);
        if (!STATUS_CONFIRMED.equals(discount.getStatus())) {
            throw exception(SALES_DISCOUNT_STATUS_INVALID);
        }
        SalesDiscountDO updateObj = new SalesDiscountDO();
        updateObj.setStatus(STATUS_CANCELLED);
        int affected = discountMapper.updateByIdAndStatus(id, STATUS_CONFIRMED, updateObj);
        if (affected == 0) {
            throw exception(SALES_DISCOUNT_STATUS_CHANGED);
        }

        // 同事务：冲回 discounted_amount + 重算 balance（负数累加）
        AccountsReceivableDO ar = arMapper.selectByDeliveryId(discount.getDeliveryId());
        if (ar != null) {
            arMapper.increaseDiscountedAmount(ar.getId(), discount.getDiscountAmount().negate());
            arMapper.recalcBalanceAndStatus(ar.getId());
        }
    }

    @Override
    public SalesDiscountDO getDiscount(Long id) {
        return discountMapper.selectById(id);
    }

    @Override
    public PageResult<SalesDiscountDO> getDiscountPage(SalesDiscountPageReqVO pageReqVO) {
        return discountMapper.selectPage(pageReqVO);
    }

    // ==================== 校验 ====================

    private void validateDiscountAmount(BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw exception(SALES_DISCOUNT_AMOUNT_INVALID);
        }
    }

    private void validateDiscountNoUnique(Long id, String discountNo) {
        SalesDiscountDO discount = discountMapper.selectByDiscountNoIncludeDeleted(discountNo);
        if (discount == null) {
            return;
        }
        if (id == null || !id.equals(discount.getId())) {
            throw exception(SALES_DISCOUNT_NO_DUPLICATE);
        }
    }

    private SalesDiscountDO validateDiscountExists(Long id) {
        SalesDiscountDO discount = discountMapper.selectById(id);
        if (discount == null) {
            throw exception(SALES_DISCOUNT_NOT_EXISTS);
        }
        return discount;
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
