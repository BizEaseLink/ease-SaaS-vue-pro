package cn.iocoder.yudao.module.fruit.service.sales;

import cn.hutool.core.util.StrUtil;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import javax.annotation.Resource;
import java.math.BigDecimal;

import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.fruit.controller.admin.sales.vo.claim.ClaimPaymentSaveReqVO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.sales.ClaimPaymentDO;
import cn.iocoder.yudao.module.fruit.dal.mysql.sales.ClaimMapper;
import cn.iocoder.yudao.module.fruit.dal.mysql.sales.ClaimPaymentMapper;
import cn.iocoder.yudao.module.fruit.enums.coderule.CodeRuleBizTypeEnum;
import cn.iocoder.yudao.module.fruit.service.coderule.CodeRuleService;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.fruit.enums.ErrorCodeConstants.*;

/**
 * 索赔赔偿付款 Service 实现类
 *
 * <p>独立记录，不冲应收（INV-10）：仅登记付款金额/时间/方式，关联索赔单，不写核销分配、不改应收余额。
 *
 * @author backend-dev
 */
@Service
@Validated
public class ClaimPaymentServiceImpl implements ClaimPaymentService {

    @Resource
    private ClaimPaymentMapper paymentMapper;
    @Resource
    private ClaimMapper claimMapper;
    @Resource
    private CodeRuleService codeRuleService;

    @Override
    public Long createPayment(ClaimPaymentSaveReqVO createReqVO) {
        validateClaimExists(createReqVO.getClaimId());
        validatePaymentAmount(createReqVO.getPaymentAmount());

        ClaimPaymentDO payment = BeanUtils.toBean(createReqVO, ClaimPaymentDO.class);
        // 付款单号由服务端按编码规则生成（VO 不暴露 paymentNo 字段，直接补到 DO）
        payment.setPaymentNo(codeRuleService.createCodeUnique(
                CodeRuleBizTypeEnum.CLAIM_PAYMENT.getBizType(),
                code -> {}));
        try {
            paymentMapper.insert(payment);
        } catch (DuplicateKeyException e) {
            throw exception(CLAIM_PAYMENT_NO_DUPLICATE);
        }
        return payment.getId();
    }

    private void validatePaymentAmount(BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw exception(CLAIM_PAYMENT_AMOUNT_INVALID);
        }
    }

    private void validateClaimExists(Long claimId) {
        if (claimMapper.selectById(claimId) == null) {
            throw exception(CLAIM_NOT_EXISTS);
        }
    }

}
