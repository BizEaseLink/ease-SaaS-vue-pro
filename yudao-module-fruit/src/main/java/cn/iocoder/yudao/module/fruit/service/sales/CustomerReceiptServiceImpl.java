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
import cn.iocoder.yudao.module.fruit.controller.admin.sales.vo.receipt.*;
import cn.iocoder.yudao.module.fruit.dal.dataobject.sales.AccountsReceivableDO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.sales.CustomerReceiptDO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.sales.ReceiptAllocationDO;
import cn.iocoder.yudao.module.fruit.dal.mysql.sales.AccountsReceivableMapper;
import cn.iocoder.yudao.module.fruit.dal.mysql.sales.CustomerReceiptMapper;
import cn.iocoder.yudao.module.fruit.dal.mysql.sales.ReceiptAllocationMapper;
import cn.iocoder.yudao.module.fruit.dal.mysql.customer.CustomerMapper;
import cn.iocoder.yudao.module.fruit.enums.coderule.CodeRuleBizTypeEnum;
import cn.iocoder.yudao.module.fruit.service.coderule.CodeRuleService;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.fruit.enums.ErrorCodeConstants.*;

/**
 * 客户收款单 Service 实现类
 *
 * @author backend-dev
 */
@Service
@Validated
public class CustomerReceiptServiceImpl implements CustomerReceiptService {

    private static final String STATUS_DRAFT = "DRAFT";
    private static final String STATUS_CONFIRMED = "CONFIRMED";
    private static final String STATUS_CANCELLED = "CANCELLED";
    /** 应收状态 */
    private static final String AR_OPEN = "OPEN";
    private static final String AR_PARTIAL = "PARTIAL";
    private static final String AR_FULLY_SETTLED = "FULLY_SETTLED";

    @Resource
    private CustomerReceiptMapper receiptMapper;
    @Resource
    private ReceiptAllocationMapper allocationMapper;
    @Resource
    private AccountsReceivableMapper arMapper;
    @Resource
    private CustomerMapper customerMapper;
    @Resource
    private CodeRuleService codeRuleService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createReceipt(CustomerReceiptSaveReqVO createReqVO) {
        if (StrUtil.isBlank(createReqVO.getReceiptNo())) {
            createReqVO.setReceiptNo(codeRuleService.createCodeUnique(
                    CodeRuleBizTypeEnum.CUSTOMER_RECEIPT.getBizType(),
                    code -> validateReceiptNoUnique(null, code)));
        }
        validateReceiptNoUnique(null, createReqVO.getReceiptNo());
        validateCustomerExists(createReqVO.getCustomerId());
        validateReceiptAmount(createReqVO.getReceiptAmount());

        CustomerReceiptDO receipt = BeanUtils.toBean(createReqVO, CustomerReceiptDO.class);
        receipt.setAllocatedAmount(BigDecimal.ZERO);
        receipt.setStatus(STATUS_DRAFT);
        try {
            receiptMapper.insert(receipt);
        } catch (DuplicateKeyException e) {
            throw exception(CUSTOMER_RECEIPT_NO_DUPLICATE);
        }
        return receipt.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateReceipt(CustomerReceiptSaveReqVO updateReqVO) {
        CustomerReceiptDO receipt = validateReceiptExists(updateReqVO.getId());
        if (!STATUS_DRAFT.equals(receipt.getStatus())) {
            throw exception(CUSTOMER_RECEIPT_STATUS_INVALID); // INV-9：已确认不可直接改
        }
        validateReceiptNoUnique(updateReqVO.getId(), updateReqVO.getReceiptNo());
        validateCustomerExists(updateReqVO.getCustomerId());
        validateReceiptAmount(updateReqVO.getReceiptAmount());

        CustomerReceiptDO updateObj = BeanUtils.toBean(updateReqVO, CustomerReceiptDO.class);
        try {
            receiptMapper.updateById(updateObj);
        } catch (DuplicateKeyException e) {
            throw exception(CUSTOMER_RECEIPT_NO_DUPLICATE);
        }
    }

    @Override
    public void deleteReceipt(Long id) {
        CustomerReceiptDO receipt = validateReceiptExists(id);
        if (!STATUS_DRAFT.equals(receipt.getStatus())) {
            throw exception(CUSTOMER_RECEIPT_STATUS_INVALID); // INV-9：已确认不可直接删
        }
        receiptMapper.deleteById(id);
        allocationMapper.deleteByReceiptId(id);
    }

    @Override
    public void deleteReceiptList(List<Long> ids) {
        for (Long id : ids) {
            deleteReceipt(id);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void confirmReceipt(Long id) {
        CustomerReceiptDO receipt = validateReceiptExists(id);
        if (!STATUS_DRAFT.equals(receipt.getStatus())) {
            throw exception(CUSTOMER_RECEIPT_STATUS_INVALID);
        }
        CustomerReceiptDO updateObj = new CustomerReceiptDO();
        updateObj.setStatus(STATUS_CONFIRMED);
        updateObj.setConfirmUser(getCurrentUserName());
        updateObj.setConfirmTime(LocalDateTime.now());
        int affected = receiptMapper.updateByIdAndStatus(id, STATUS_DRAFT, updateObj);
        if (affected == 0) {
            throw exception(CUSTOMER_RECEIPT_STATUS_CHANGED);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancelReceipt(Long id, String cancelReason) {
        CustomerReceiptDO receipt = validateReceiptExists(id);
        if (!STATUS_CONFIRMED.equals(receipt.getStatus())) {
            throw exception(CUSTOMER_RECEIPT_STATUS_INVALID);
        }
        // 已核销的收款单不可直接反确认（须先冲销核销），INV-9
        if (receipt.getAllocatedAmount() != null && receipt.getAllocatedAmount().compareTo(BigDecimal.ZERO) > 0) {
            throw exception(CUSTOMER_RECEIPT_STATUS_INVALID);
        }
        CustomerReceiptDO updateObj = new CustomerReceiptDO();
        updateObj.setStatus(STATUS_CANCELLED);
        updateObj.setCancelReason(cancelReason);
        int affected = receiptMapper.updateByIdAndStatus(id, STATUS_CONFIRMED, updateObj);
        if (affected == 0) {
            throw exception(CUSTOMER_RECEIPT_STATUS_CHANGED);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void allocate(ReceiptAllocateReqVO reqVO) {
        CustomerReceiptDO receipt = validateReceiptExists(reqVO.getReceiptId());
        if (!STATUS_CONFIRMED.equals(receipt.getStatus())) {
            throw exception(CUSTOMER_RECEIPT_STATUS_INVALID); // 仅已确认收款单可核销
        }
        List<ReceiptAllocationSaveReqVO> allocations = reqVO.getAllocations();

        // 校验：核销合计 ≤ 实收金额
        BigDecimal totalAlloc = BigDecimal.ZERO;
        for (ReceiptAllocationSaveReqVO a : allocations) {
            validateAllocateAmount(a.getAllocatedAmount());
            totalAlloc = totalAlloc.add(a.getAllocatedAmount());
        }
        if (totalAlloc.compareTo(receipt.getReceiptAmount()) > 0) {
            throw exception(CUSTOMER_RECEIPT_ALLOCATE_EXCEED);
        }
        // 校验：单条 ≤ 该应收可核销余额，且应收未 FULLY_SETTLED
        Map<Long, BigDecimal> allocByAr = new LinkedHashMap<>();
        for (ReceiptAllocationSaveReqVO a : allocations) {
            AccountsReceivableDO ar = arMapper.selectById(a.getReceivableId());
            if (ar == null) {
                throw exception(ACCOUNTS_RECEIVABLE_NOT_EXISTS);
            }
            // H-1：应收客户须与收款单客户一致，禁止跨客户核销（INV-2）
            if (receipt.getCustomerId() == null || !receipt.getCustomerId().equals(ar.getCustomerId())) {
                throw exception(CUSTOMER_RECEIPT_ALLOCATE_CUSTOMER_MISMATCH);
            }
            if (AR_FULLY_SETTLED.equals(ar.getStatus())) {
                throw exception(ACCOUNTS_RECEIVABLE_ALREADY_SETTLED);
            }
            BigDecimal allocatable = ar.getOriginalAmount()
                    .subtract(nullToZero(ar.getDiscountedAmount()))
                    .subtract(nullToZero(ar.getAdjustedAmount()))
                    .subtract(nullToZero(ar.getAllocatedAmount()));
            if (a.getAllocatedAmount().compareTo(allocatable) > 0) {
                throw exception(ACCOUNTS_RECEIVABLE_ALLOCATE_EXCEED);
            }
            allocByAr.merge(a.getReceivableId(), a.getAllocatedAmount(), BigDecimal::add);
        }

        // 落库核销分配（同收同应收 uk 兜底并发）
        for (ReceiptAllocationSaveReqVO a : allocations) {
            ReceiptAllocationDO alloc = new ReceiptAllocationDO();
            alloc.setReceiptId(receipt.getId());
            alloc.setReceivableId(a.getReceivableId());
            alloc.setAllocatedAmount(a.getAllocatedAmount());
            try {
                allocationMapper.insert(alloc);
            } catch (DuplicateKeyException e) {
                throw exception(CUSTOMER_RECEIPT_STATUS_INVALID);
            }
        }
        // 更新应收 allocated_amount + 重算 balance + 状态
        for (Map.Entry<Long, BigDecimal> e : allocByAr.entrySet()) {
            arMapper.increaseAllocatedAmount(e.getKey(), e.getValue());
            arMapper.recalcBalanceAndStatus(e.getKey());
        }
        // 更新收款单已核销合计
        CustomerReceiptDO updateObj = new CustomerReceiptDO();
        updateObj.setId(receipt.getId());
        updateObj.setAllocatedAmount(nullToZero(receipt.getAllocatedAmount()).add(totalAlloc));
        receiptMapper.updateById(updateObj);
    }

    @Override
    public Map<Long, BigDecimal> autoAllocate(Long receiptId) {
        CustomerReceiptDO receipt = validateReceiptExists(receiptId);
        // 已核销余额 = 实收 − 已核销
        BigDecimal remain = nullToZero(receipt.getReceiptAmount())
                .subtract(nullToZero(receipt.getAllocatedAmount()));
        Map<Long, BigDecimal> result = new LinkedHashMap<>();
        if (remain.compareTo(BigDecimal.ZERO) <= 0) {
            return result;
        }
        // 最早应收优先（按 id 升序）
        List<AccountsReceivableDO> openList = arMapper.selectOpenListByCustomerId(receipt.getCustomerId());
        BigDecimal left = remain;
        for (AccountsReceivableDO ar : openList) {
            if (left.compareTo(BigDecimal.ZERO) <= 0) {
                break;
            }
            BigDecimal allocatable = ar.getOriginalAmount()
                    .subtract(nullToZero(ar.getDiscountedAmount()))
                    .subtract(nullToZero(ar.getAdjustedAmount()))
                    .subtract(nullToZero(ar.getAllocatedAmount()));
            if (allocatable.compareTo(BigDecimal.ZERO) <= 0) {
                continue;
            }
            BigDecimal alloc = allocatable.min(left);
            result.put(ar.getId(), alloc);
            left = left.subtract(alloc);
        }
        return result;
    }

    @Override
    public CustomerReceiptDO getReceipt(Long id) {
        return receiptMapper.selectById(id);
    }

    @Override
    public PageResult<CustomerReceiptDO> getReceiptPage(CustomerReceiptPageReqVO pageReqVO) {
        return receiptMapper.selectPage(pageReqVO);
    }

    // ==================== 校验与工具 ====================

    private void validateReceiptAmount(BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw exception(CUSTOMER_RECEIPT_AMOUNT_INVALID);
        }
    }

    private void validateAllocateAmount(BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw exception(CUSTOMER_RECEIPT_AMOUNT_INVALID);
        }
    }

    private void validateReceiptNoUnique(Long id, String receiptNo) {
        CustomerReceiptDO receipt = receiptMapper.selectByReceiptNoIncludeDeleted(receiptNo);
        if (receipt == null) {
            return;
        }
        if (id == null || !id.equals(receipt.getId())) {
            throw exception(CUSTOMER_RECEIPT_NO_DUPLICATE);
        }
    }

    private CustomerReceiptDO validateReceiptExists(Long id) {
        CustomerReceiptDO receipt = receiptMapper.selectById(id);
        if (receipt == null) {
            throw exception(CUSTOMER_RECEIPT_NOT_EXISTS);
        }
        return receipt;
    }

    private void validateCustomerExists(Long customerId) {
        if (customerMapper.selectById(customerId) == null) {
            throw exception(CUSTOMER_NOT_EXISTS);
        }
    }

    private BigDecimal nullToZero(BigDecimal v) {
        return v == null ? BigDecimal.ZERO : v;
    }

    private String getCurrentUserName() {
        String nickname = SecurityFrameworkUtils.getLoginUserNickname();
        return nickname != null ? nickname : "system";
    }

}
