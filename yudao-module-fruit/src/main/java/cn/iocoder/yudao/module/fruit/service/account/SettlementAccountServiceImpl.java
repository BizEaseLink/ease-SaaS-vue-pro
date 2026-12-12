package cn.iocoder.yudao.module.fruit.service.account;

import cn.hutool.core.collection.CollUtil;
import org.springframework.stereotype.Service;
import org.springframework.dao.DuplicateKeyException;
import javax.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import cn.iocoder.yudao.module.fruit.controller.admin.account.vo.*;
import cn.iocoder.yudao.module.fruit.dal.dataobject.account.SettlementAccountDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;

import cn.iocoder.yudao.module.fruit.dal.mysql.account.SettlementAccountMapper;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.framework.common.util.collection.CollectionUtils.convertList;
import static cn.iocoder.yudao.framework.common.util.collection.CollectionUtils.diffList;
import static cn.iocoder.yudao.module.fruit.enums.ErrorCodeConstants.*;

/**
 * 收付款结算账户 Service 实现类
 *
 * @author backend-dev
 */
@Service
@Validated
public class SettlementAccountServiceImpl implements SettlementAccountService {

    @Resource
    private SettlementAccountMapper settlementAccountMapper;
    @Resource
    private cn.iocoder.yudao.module.fruit.service.coderule.CodeRuleService codeRuleService;

    @Override
    public Long createSettlementAccount(SettlementAccountSaveReqVO createReqVO) {
        // 校验编码唯一
                // 编码为空时按编码规则自动生成（方案 §6.1）
        if (cn.hutool.core.util.StrUtil.isBlank(createReqVO.getCode())) {
            createReqVO.setCode(codeRuleService.createCodeUnique(cn.iocoder.yudao.module.fruit.enums.coderule.CodeRuleBizTypeEnum.SETTLEMENT_ACCOUNT.getBizType(),
                    code -> validateSettlementAccountCodeUnique(null, code)));
        }
        // 校验编码唯一
        validateSettlementAccountCodeUnique(null, createReqVO.getCode());
        // 插入
        SettlementAccountDO settlementAccount = BeanUtils.toBean(createReqVO, SettlementAccountDO.class);
        try {
            settlementAccountMapper.insert(settlementAccount);
        } catch (DuplicateKeyException e) { // [D13-C′] 并发兜底
            throw exception(SETTLEMENT_ACCOUNT_CODE_DUPLICATE);
        }

        // 返回
        return settlementAccount.getId();
    }

    @Override
    public void updateSettlementAccount(SettlementAccountSaveReqVO updateReqVO) {
        // 校验存在
        validateSettlementAccountExists(updateReqVO.getId());
        // 校验编码唯一
        validateSettlementAccountCodeUnique(updateReqVO.getId(), updateReqVO.getCode());
        // 更新
        SettlementAccountDO updateObj = BeanUtils.toBean(updateReqVO, SettlementAccountDO.class);
        try {
            settlementAccountMapper.updateById(updateObj);
        } catch (DuplicateKeyException e) { // [D13-C′] 并发兜底
            throw exception(SETTLEMENT_ACCOUNT_CODE_DUPLICATE);
        }
    }

    @Override
    public void deleteSettlementAccount(Long id) {
        // 校验存在
        validateSettlementAccountExists(id);
        // 删除
        settlementAccountMapper.deleteById(id);
    }

    @Override
        public void deleteSettlementAccountList(List<Long> ids) {
        // 删除
        settlementAccountMapper.deleteByIds(ids);
        }



    private void validateSettlementAccountCodeUnique(Long id, String code) {
        SettlementAccountDO account = settlementAccountMapper.selectByCodeIncludeDeleted(code);
        if (account == null) {
            return;
        }
        if (id == null || !id.equals(account.getId())) {
            throw exception(SETTLEMENT_ACCOUNT_CODE_DUPLICATE);
        }
    }

    private void validateSettlementAccountExists(Long id) {
        if (settlementAccountMapper.selectById(id) == null) {
            throw exception(SETTLEMENT_ACCOUNT_NOT_EXISTS);
        }
    }

    @Override
    public SettlementAccountDO getSettlementAccount(Long id) {
        return settlementAccountMapper.selectById(id);
    }

    @Override
    public PageResult<SettlementAccountDO> getSettlementAccountPage(SettlementAccountPageReqVO pageReqVO) {
        return settlementAccountMapper.selectPage(pageReqVO);
    }


    @Override
    public List<SettlementAccountDO> getSettlementAccountList() {
        return settlementAccountMapper.selectList();
    }

}
