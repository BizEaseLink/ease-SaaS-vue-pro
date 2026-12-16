package cn.iocoder.yudao.module.fruit.service.sales;

import cn.hutool.core.util.StrUtil;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.List;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils;
import cn.iocoder.yudao.module.fruit.controller.admin.sales.vo.claim.ClaimPageReqVO;
import cn.iocoder.yudao.module.fruit.controller.admin.sales.vo.claim.ClaimSaveReqVO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.sales.ClaimDO;
import cn.iocoder.yudao.module.fruit.dal.mysql.sales.ClaimMapper;
import cn.iocoder.yudao.module.fruit.dal.mysql.customer.CustomerMapper;
import cn.iocoder.yudao.module.fruit.enums.coderule.CodeRuleBizTypeEnum;
import cn.iocoder.yudao.module.fruit.service.coderule.CodeRuleService;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.fruit.enums.ErrorCodeConstants.*;

/**
 * 客户质量索赔单 Service 实现类
 *
 * <p>索赔单 confirm 仅记录索赔金额/处理方式/确认人，独立留痕；赔偿付款独立记录不冲应收（INV-10）。
 *
 * @author backend-dev
 */
@Service
@Validated
public class ClaimServiceImpl implements ClaimService {

    private static final String STATUS_DRAFT = "DRAFT";
    private static final String STATUS_CONFIRMED = "CONFIRMED";
    private static final String STATUS_CANCELLED = "CANCELLED";

    @Resource
    private ClaimMapper claimMapper;
    @Resource
    private CustomerMapper customerMapper;
    @Resource
    private cn.iocoder.yudao.module.fruit.dal.mysql.sales.SalesOrderMapper salesOrderMapper;
    @Resource
    private cn.iocoder.yudao.module.fruit.dal.mysql.sales.SalesDeliveryMapper salesDeliveryMapper;
    @Resource
    private CodeRuleService codeRuleService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createClaim(ClaimSaveReqVO createReqVO) {
        if (StrUtil.isBlank(createReqVO.getClaimNo())) {
            createReqVO.setClaimNo(codeRuleService.createCodeUnique(
                    CodeRuleBizTypeEnum.CLAIM.getBizType(),
                    code -> validateClaimNoUnique(null, code)));
        }
        validateClaimNoUnique(null, createReqVO.getClaimNo());
        validateCustomerExists(createReqVO.getCustomerId());
        validateClaimAmount(createReqVO.getClaimAmount());
        validateHandleType(createReqVO.getHandleType());
        validateClaimSourceExists(createReqVO.getOrderId(), createReqVO.getDeliveryId());

        ClaimDO claim = BeanUtils.toBean(createReqVO, ClaimDO.class);
        claim.setStatus(STATUS_DRAFT);
        try {
            claimMapper.insert(claim);
        } catch (DuplicateKeyException e) {
            throw exception(CLAIM_NO_DUPLICATE);
        }
        return claim.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateClaim(ClaimSaveReqVO updateReqVO) {
        ClaimDO claim = validateClaimExists(updateReqVO.getId());
        if (!STATUS_DRAFT.equals(claim.getStatus())) {
            throw exception(CLAIM_STATUS_INVALID); // INV-9：已确认不可直接改
        }
        validateClaimNoUnique(updateReqVO.getId(), updateReqVO.getClaimNo());
        validateCustomerExists(updateReqVO.getCustomerId());
        validateClaimAmount(updateReqVO.getClaimAmount());
        validateHandleType(updateReqVO.getHandleType());
        validateClaimSourceExists(updateReqVO.getOrderId(), updateReqVO.getDeliveryId());

        ClaimDO updateObj = BeanUtils.toBean(updateReqVO, ClaimDO.class);
        try {
            claimMapper.updateById(updateObj);
        } catch (DuplicateKeyException e) {
            throw exception(CLAIM_NO_DUPLICATE);
        }
    }

    @Override
    public void deleteClaim(Long id) {
        ClaimDO claim = validateClaimExists(id);
        if (!STATUS_DRAFT.equals(claim.getStatus())) {
            throw exception(CLAIM_STATUS_INVALID); // INV-9：已确认不可直接删
        }
        claimMapper.deleteById(id);
    }

    @Override
    public void deleteClaimList(List<Long> ids) {
        for (Long id : ids) {
            deleteClaim(id);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void confirmClaim(Long id) {
        ClaimDO claim = validateClaimExists(id);
        if (!STATUS_DRAFT.equals(claim.getStatus())) {
            throw exception(CLAIM_STATUS_INVALID);
        }
        ClaimDO updateObj = new ClaimDO();
        updateObj.setStatus(STATUS_CONFIRMED);
        updateObj.setConfirmUser(getCurrentUserName());
        updateObj.setConfirmTime(LocalDateTime.now());
        int affected = claimMapper.updateByIdAndStatus(id, STATUS_DRAFT, updateObj);
        if (affected == 0) {
            throw exception(CLAIM_STATUS_CHANGED);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancelClaim(Long id) {
        ClaimDO claim = validateClaimExists(id);
        if (!STATUS_CONFIRMED.equals(claim.getStatus())) {
            throw exception(CLAIM_STATUS_INVALID);
        }
        ClaimDO updateObj = new ClaimDO();
        updateObj.setStatus(STATUS_CANCELLED);
        int affected = claimMapper.updateByIdAndStatus(id, STATUS_CONFIRMED, updateObj);
        if (affected == 0) {
            throw exception(CLAIM_STATUS_CHANGED);
        }
    }

    @Override
    public ClaimDO getClaim(Long id) {
        return claimMapper.selectById(id);
    }

    @Override
    public PageResult<ClaimDO> getClaimPage(ClaimPageReqVO pageReqVO) {
        return claimMapper.selectPage(pageReqVO);
    }

    // ==================== 校验 ====================

    private void validateClaimAmount(java.math.BigDecimal amount) {
        if (amount == null || amount.compareTo(java.math.BigDecimal.ZERO) <= 0) {
            throw exception(CLAIM_AMOUNT_INVALID);
        }
    }

    /** M-3：索赔关联的订单/发货单非空时校验存在性，防挂错单 */
    private void validateClaimSourceExists(Long orderId, Long deliveryId) {
        if (orderId != null && salesOrderMapper.selectById(orderId) == null) {
            throw exception(CLAIM_SOURCE_NOT_EXISTS);
        }
        if (deliveryId != null && salesDeliveryMapper.selectById(deliveryId) == null) {
            throw exception(CLAIM_SOURCE_NOT_EXISTS);
        }
    }

    private void validateHandleType(String handleType) {
        if (StrUtil.isBlank(handleType)) {
            throw exception(CLAIM_HANDLE_TYPE_INVALID);
        }
    }

    private void validateClaimNoUnique(Long id, String claimNo) {
        ClaimDO claim = claimMapper.selectByClaimNoIncludeDeleted(claimNo);
        if (claim == null) {
            return;
        }
        if (id == null || !id.equals(claim.getId())) {
            throw exception(CLAIM_NO_DUPLICATE);
        }
    }

    private ClaimDO validateClaimExists(Long id) {
        ClaimDO claim = claimMapper.selectById(id);
        if (claim == null) {
            throw exception(CLAIM_NOT_EXISTS);
        }
        return claim;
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
