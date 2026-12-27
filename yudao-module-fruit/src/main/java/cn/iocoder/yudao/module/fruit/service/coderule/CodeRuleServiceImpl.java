package cn.iocoder.yudao.module.fruit.service.coderule;

import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.tenant.core.context.TenantContextHolder;
import cn.iocoder.yudao.module.fruit.controller.admin.coderule.vo.CodeRulePageReqVO;
import cn.iocoder.yudao.module.fruit.controller.admin.coderule.vo.CodeRuleSaveReqVO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.coderule.CodeRuleDO;
import cn.iocoder.yudao.module.fruit.dal.mysql.coderule.CodeRuleMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;
import java.util.Objects;
import java.util.regex.Pattern;

import cn.iocoder.yudao.framework.common.exception.ServiceException;
import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.framework.common.util.collection.CollectionUtils.convertList;
import static cn.iocoder.yudao.module.fruit.enums.ErrorCodeConstants.*;

/**
 * 编码规则 Service 实现类
 *
 * @author backend-dev
 */
@Service
@Validated
@Slf4j
public class CodeRuleServiceImpl implements CodeRuleService {

    /** 模板参数（小写，与 SPMS 语义一致：mm=月） */
    private static final Pattern TEMPLATE_PATTERN = Pattern.compile("[\\s]+");

    @Resource
    private CodeRuleMapper codeRuleMapper;

    // ==================== 取号（核心） ====================

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String createCode(String bizType) {
        return createCode(bizType, null);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String createCode(String bizType, String prefixOverride) {
        // 行锁取规则（同 biz_type 取号串行化；不同 biz_type 互不阻塞）
        CodeRuleDO rule = codeRuleMapper.selectByBizTypeForUpdate(bizType, TenantContextHolder.getRequiredTenantId());
        if (rule == null) {
            throw exception(CODE_RULE_NOT_EXISTS, bizType);
        }
        // [SPMS 缺陷修正] 周期跨期时真正归 1：last_reset_key 与当前周期键不一致则清零
        String resetKey = buildResetKey(rule.getSnType());
        if (!resetKey.equals(rule.getLastResetKey())) {
            rule.setLastResetKey(resetKey);
            rule.setCurrentSn(0);
        }
        rule.setCurrentSn(rule.getCurrentSn() + 1);
        codeRuleMapper.updateById(rule);
        return renderCode(rule, prefixOverride);
    }

    @Override
    public String createCodeUnique(String bizType, Consumer<String> occupancyCheck) {
        return createCodeUnique(bizType, null, occupancyCheck);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String createCodeUnique(String bizType, String prefixOverride, Consumer<String> occupancyCheck) {
        int maxAttempts = 20;
        for (int attempt = 1; attempt <= maxAttempts; attempt++) {
            String code = createCode(bizType, prefixOverride);
            try {
                occupancyCheck.accept(code); // 冲突（含已删行占用）抛 ServiceException
                return code;
            } catch (ServiceException e) {
                if (!isDuplicateCodeException(e)) {
                    throw e; // 非占用类错误原样上抛
                }
                // 占用 → 顺延取下一个
            }
        }
        throw exception(CODE_RULE_GENERATE_MAX_RETRY);
    }

    /** 编码占用类错误码集合（D13 预检抛出） */
    private static final Set<Integer> DUPLICATE_CODE_ERRORS = new HashSet<>(Arrays.asList(
            TYPE_CODE_DUPLICATE.getCode(), SUPPLIER_CODE_DUPLICATE.getCode(), CUSTOMER_CODE_DUPLICATE.getCode(),
            EMPLOYEE_CODE_DUPLICATE.getCode(), WAREHOUSE_CODE_DUPLICATE.getCode(), WAREHOUSE_LOCATION_CODE_DUPLICATE.getCode(),
            PRODUCT_CODE_DUPLICATE.getCode(), PROCESS_TYPE_CODE_DUPLICATE.getCode(), PRODUCT_ATTRIBUTE_CODE_DUPLICATE.getCode(),
            SETTLEMENT_ACCOUNT_CODE_DUPLICATE.getCode(), PIECEWORK_PRICE_DUPLICATE.getCode(), CODE_RULE_DUPLICATE.getCode(),
            BATCH_NO_DUPLICATE.getCode(), LABEL_TEMPLATE_CODE_DUPLICATE.getCode()));

    private boolean isDuplicateCodeException(ServiceException e) {
        return DUPLICATE_CODE_ERRORS.contains(e.getCode());
    }

    @Override
    public String previewCode(Long id) {
        CodeRuleDO rule = codeRuleMapper.selectById(id);
        if (rule == null) {
            throw exception(CODE_RULE_NOT_EXISTS, rule == null ? "?" : String.valueOf(id));
        }
        // 预览不消费序号：按周期键推演"下一个"
        String resetKey = buildResetKey(rule.getSnType());
        int nextSn = resetKey.equals(rule.getLastResetKey()) ? rule.getCurrentSn() + 1 : 1;
        CodeRuleDO snapshot = BeanUtils.toBean(rule, CodeRuleDO.class);
        snapshot.setCurrentSn(nextSn);
        return renderCode(snapshot, null);
    }

    // ==================== CRUD ====================

    @Override
    public Long createCodeRule(CodeRuleSaveReqVO createReqVO) {
        validateBizTypeUnique(null, createReqVO.getBizType());
        validateTemplate(createReqVO.getTemplate());
        CodeRuleDO codeRule = BeanUtils.toBean(createReqVO, CodeRuleDO.class);
        codeRule.setBizType(createReqVO.getBizType());
        codeRule.setCurrentSn(0);
        codeRule.setLastResetKey("");
        codeRule.setIsSystem(false);
        try {
            codeRuleMapper.insert(codeRule);
        } catch (DuplicateKeyException e) { // [D13-C′] 并发兜底
            throw exception(CODE_RULE_DUPLICATE);
        }
        return codeRule.getId();
    }

    @Override
    public void updateCodeRule(CodeRuleSaveReqVO updateReqVO) {
        CodeRuleDO exists = validateCodeRuleExists(updateReqVO.getId());
        validateTemplate(updateReqVO.getTemplate());
        // bizType 不可改；currentSn/lastResetKey 不允许通过更新接口改写（防绕过取号）
        CodeRuleDO updateObj = BeanUtils.toBean(updateReqVO, CodeRuleDO.class);
        updateObj.setBizType(exists.getBizType());
        updateObj.setCurrentSn(null);
        updateObj.setLastResetKey(null);
        updateObj.setIsSystem(null);
        codeRuleMapper.updateById(updateObj);
    }

    @Override
    public void deleteCodeRule(Long id) {
        validateCodeRuleExists(id);
        validateNotSystem(id);
        codeRuleMapper.deleteById(id);
    }

    @Override
    public void deleteCodeRuleList(List<Long> ids) {
        for (Long id : ids) {
            validateNotSystem(id);
        }
        codeRuleMapper.deleteByIds(ids);
    }

    @Override
    public CodeRuleDO getCodeRule(Long id) {
        return codeRuleMapper.selectById(id);
    }

    @Override
    public PageResult<CodeRuleDO> getCodeRulePage(CodeRulePageReqVO pageReqVO) {
        return codeRuleMapper.selectPage(pageReqVO);
    }

    // ==================== 内部方法 ====================

    /** 模板参数（小写） */
    private static final String[] TEMPLATE_PARAMS = {"yyyy", "yy", "mm", "dd", "hh"};
    /** 模板允许字符白名单：参数 + 字母/数字/`-`/`_` 字面（拒绝正则特殊字符，防正则注入风险） */
    private static final Pattern TEMPLATE_ALLOWED = Pattern.compile("[a-zA-Z0-9_-]+");

    /** 渲染编码：前缀 + 模板日期替换 + 补零流水号（字面 replace，不经 SimpleDateFormat） */
    private String renderCode(CodeRuleDO rule, String prefixOverride) {
        LocalDateTime now = LocalDateTime.now();
        String body = StrUtil.nullToEmpty(rule.getTemplate())
                .replace("yyyy", String.format("%04d", now.getYear()))
                .replace("yy", String.format("%02d", now.getYear() % 100))
                .replace("mm", String.format("%02d", now.getMonthValue()))
                .replace("dd", String.format("%02d", now.getDayOfMonth()))
                .replace("hh", String.format("%02d", now.getHour()));
        // [REVIEW-FIX LOW] 替换后校验无残留参数子串，防止模板字面含 yy/mm 等被误替换
        for (String param : TEMPLATE_PARAMS) {
            if (body.contains(param)) {
                throw exception(CODE_RULE_TEMPLATE_INVALID);
            }
        }
        String sn = String.format("%0" + rule.getSnLength() + "d", rule.getCurrentSn());
        String prefix = StrUtil.isNotBlank(prefixOverride) ? prefixOverride : StrUtil.nullToEmpty(rule.getPrefix());
        return prefix + body + sn;
    }

    /** 计算当前周期键（按日 yyyymmdd / 按月 yyyymm / 按年 yyyy / 不更新 空串） */
    private String buildResetKey(Integer snType) {
        LocalDateTime now = LocalDateTime.now();
        switch (snType) {
            case 1:
                return now.format(DateTimeFormatter.ofPattern("yyyyMMdd"));
            case 2:
                return now.format(DateTimeFormatter.ofPattern("yyyyMM"));
            case 3:
                return now.format(DateTimeFormatter.ofPattern("yyyy"));
            default:
                return "";
        }
    }

    private CodeRuleDO validateCodeRuleExists(Long id) {
        CodeRuleDO rule = codeRuleMapper.selectById(id);
        if (rule == null) {
            throw exception(CODE_RULE_NOT_EXISTS, String.valueOf(id));
        }
        return rule;
    }

    private void validateNotSystem(Long id) {
        CodeRuleDO rule = codeRuleMapper.selectById(id);
        if (rule != null && Boolean.TRUE.equals(rule.getIsSystem())) {
            throw exception(CODE_RULE_DELETE_SYSTEM);
        }
    }

    private void validateBizTypeUnique(Long id, String bizType) {
        if (StrUtil.isBlank(bizType)) {
            return;
        }
        // [D13-A] 含已删行预检：已删除的 biz_type 暂不可复用
        CodeRuleDO exists = codeRuleMapper.selectByBizTypeIncludeDeleted(bizType, TenantContextHolder.getRequiredTenantId());
        if (exists != null && (id == null || !id.equals(exists.getId()))) {
            throw exception(CODE_RULE_DUPLICATE);
        }
    }

    private void validateTemplate(String template) {
        if (StrUtil.isBlank(template)) {
            return; // 空模板合法（纯前缀+流水）
        }
        if (TEMPLATE_PATTERN.matcher(template).find()) {
            throw exception(CODE_RULE_TEMPLATE_INVALID);
        }
        // [MEDIUM-3] 模板白名单：仅 yyyy/yy/mm/dd/hh 参数与字母/数字/`-`/`_` 字面，拒绝正则特殊字符
        if (!TEMPLATE_ALLOWED.matcher(template).matches()) {
            throw exception(CODE_RULE_TEMPLATE_INVALID);
        }
    }

}
