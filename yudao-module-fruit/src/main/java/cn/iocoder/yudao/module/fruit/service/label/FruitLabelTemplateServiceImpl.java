package cn.iocoder.yudao.module.fruit.service.label;

import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils;
import cn.iocoder.yudao.module.fruit.controller.admin.label.vo.FruitLabelTemplateMetaUpdateReqVO;
import cn.iocoder.yudao.module.fruit.controller.admin.label.vo.FruitLabelTemplatePageReqVO;
import cn.iocoder.yudao.module.fruit.controller.admin.label.vo.FruitLabelTemplateRespVO;
import cn.iocoder.yudao.module.fruit.controller.admin.label.vo.FruitLabelTemplateSaveReqVO;
import cn.iocoder.yudao.module.fruit.controller.admin.label.vo.FruitLabelTemplateVersionRespVO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.label.FruitLabelTemplateDO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.label.FruitLabelTemplateVersionDO;
import cn.iocoder.yudao.module.fruit.dal.mysql.label.FruitLabelTemplateMapper;
import cn.iocoder.yudao.module.fruit.dal.mysql.label.FruitLabelTemplateVersionMapper;
import cn.iocoder.yudao.module.fruit.enums.coderule.CodeRuleBizTypeEnum;
import cn.iocoder.yudao.module.fruit.service.coderule.CodeRuleService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.fruit.enums.ErrorCodeConstants.*;

/**
 * 标签模板与版本服务实现（BE-8.2）
 *
 * 模板编辑时 JSON 变化生成新版本，历史版本不可变；打印快照由 BE-8.3 冻结版本 JSON。
 *
 * @author team-lead
 */
@Service
@Validated
public class FruitLabelTemplateServiceImpl implements FruitLabelTemplateService {

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();
    private static final String STATUS_ENABLED = "ENABLED";
    private static final String STATUS_DISABLED = "DISABLED";

    @Resource
    private FruitLabelTemplateMapper templateMapper;
    @Resource
    private FruitLabelTemplateVersionMapper versionMapper;
    @Resource
    private CodeRuleService codeRuleService;

    @Override
    public Long createLabelTemplate(FruitLabelTemplateSaveReqVO createReqVO) {
        validateBizType(createReqVO.getBizType());
        String jsonError = LabelTemplateJsonValidator.validate(createReqVO.getTemplateJson(), createReqVO.getBizType());
        if (jsonError != null) {
            throw exception(LABEL_TEMPLATE_JSON_INVALID, jsonError);
        }
        validateStatus(createReqVO.getStatus());
        if (StrUtil.isBlank(createReqVO.getTemplateCode())) {
            createReqVO.setTemplateCode(generateTemplateCode(null));
        }
        validateCodeUnique(createReqVO.getTemplateCode(), null);

        FruitLabelTemplateDO template = BeanUtils.toBean(createReqVO, FruitLabelTemplateDO.class);
        BigDecimal[] size = resolveSize(createReqVO.getTemplateJson());
        template.setSizeWidth(size[0]);
        template.setSizeHeight(size[1]);
        template.setPrinterType(StrUtil.blankToDefault(createReqVO.getPrinterType(), "THERMAL"));
        template.setStatus(StrUtil.blankToDefault(createReqVO.getStatus(), STATUS_ENABLED));
        template.setCurrentVersion(1);
        templateMapper.insert(template);

        insertVersion(template.getId(), 1, createReqVO.getTemplateJson(),
                StrUtil.blankToDefault(createReqVO.getChangeLog(), "初始版本"));
        return template.getId();
    }

    @Override
    public void updateLabelTemplate(FruitLabelTemplateSaveReqVO updateReqVO) {
        FruitLabelTemplateDO existing = templateMapper.selectById(updateReqVO.getId());
        if (existing == null) {
            throw exception(LABEL_TEMPLATE_NOT_EXISTS);
        }
        validateBizType(updateReqVO.getBizType());
        String jsonError = LabelTemplateJsonValidator.validate(updateReqVO.getTemplateJson(), updateReqVO.getBizType());
        if (jsonError != null) {
            throw exception(LABEL_TEMPLATE_JSON_INVALID, jsonError);
        }
        validateStatus(updateReqVO.getStatus());
        // 更新时编码留空则沿用原编码，避免覆盖已按规则生成的编码
        updateReqVO.setTemplateCode(StrUtil.blankToDefault(updateReqVO.getTemplateCode(), existing.getTemplateCode()));
        validateCodeUnique(updateReqVO.getTemplateCode(), existing.getId());

        FruitLabelTemplateDO update = BeanUtils.toBean(updateReqVO, FruitLabelTemplateDO.class);
        BigDecimal[] size = resolveSize(updateReqVO.getTemplateJson());
        update.setSizeWidth(size[0]);
        update.setSizeHeight(size[1]);
        update.setPrinterType(StrUtil.blankToDefault(updateReqVO.getPrinterType(), existing.getPrinterType()));
        update.setStatus(StrUtil.blankToDefault(updateReqVO.getStatus(), existing.getStatus()));
        update.setBizType(StrUtil.blankToDefault(updateReqVO.getBizType(), existing.getBizType()));
        templateMapper.updateById(update);

        FruitLabelTemplateVersionDO current = versionMapper.selectByTemplateIdAndVersion(
                existing.getId(), existing.getCurrentVersion());
        boolean jsonChanged = current == null || !Objects.equals(current.getTemplateJson(), updateReqVO.getTemplateJson());
        if (jsonChanged && !Boolean.FALSE.equals(updateReqVO.getCreateVersion())) {
            int nextVersion = existing.getCurrentVersion() + 1;
            insertVersion(existing.getId(), nextVersion, updateReqVO.getTemplateJson(),
                    StrUtil.blankToDefault(updateReqVO.getChangeLog(), "模板设计变更"));
            FruitLabelTemplateDO versionUpdate = new FruitLabelTemplateDO();
            versionUpdate.setId(existing.getId());
            versionUpdate.setCurrentVersion(nextVersion);
            templateMapper.updateById(versionUpdate);
        }
    }

    @Override
    public void updateLabelTemplateMeta(FruitLabelTemplateMetaUpdateReqVO updateReqVO) {
        FruitLabelTemplateDO existing = templateMapper.selectById(updateReqVO.getId());
        if (existing == null) {
            throw exception(LABEL_TEMPLATE_NOT_EXISTS);
        }
        String nextBizType = StrUtil.blankToDefault(updateReqVO.getBizType(), existing.getBizType());
        validateBizType(nextBizType);
        validateStatus(updateReqVO.getStatus());
        String nextCode = StrUtil.blankToDefault(updateReqVO.getTemplateCode(), existing.getTemplateCode());
        validateCodeUnique(nextCode, existing.getId());
        // 切换单据类型时，校验当前版本 JSON 是否仍在新单据类型字段白名单内
        if (!Objects.equals(StrUtil.blankToDefault(existing.getBizType(), ""), StrUtil.blankToDefault(nextBizType, ""))) {
            FruitLabelTemplateVersionDO current = versionMapper.selectByTemplateIdAndVersion(
                    existing.getId(), existing.getCurrentVersion());
            String jsonError = LabelTemplateJsonValidator.validate(
                    current == null ? null : current.getTemplateJson(), nextBizType);
            if (jsonError != null) {
                throw exception(LABEL_TEMPLATE_JSON_INVALID, jsonError);
            }
        }
        FruitLabelTemplateDO update = new FruitLabelTemplateDO();
        update.setId(existing.getId());
        update.setTemplateName(updateReqVO.getTemplateName());
        update.setTemplateCode(nextCode);
        update.setBizType(nextBizType);
        update.setStatus(StrUtil.blankToDefault(updateReqVO.getStatus(), existing.getStatus()));
        update.setPrinterType(StrUtil.blankToDefault(updateReqVO.getPrinterType(), existing.getPrinterType()));
        update.setRemark(updateReqVO.getRemark());
        templateMapper.updateById(update);
    }

    @Override
    public Long copyLabelTemplate(Long sourceId, String templateName, String templateCode) {
        FruitLabelTemplateDO source = getTemplateOrThrow(sourceId);
        if (StrUtil.isBlank(templateCode)) {
            templateCode = generateTemplateCode(null);
        }
        validateCodeUnique(templateCode, null);
        FruitLabelTemplateVersionDO sourceVersion = versionMapper.selectByTemplateIdAndVersion(
                source.getId(), source.getCurrentVersion());
        if (sourceVersion == null) {
            throw exception(LABEL_TEMPLATE_VERSION_NOT_EXISTS);
        }
        FruitLabelTemplateDO copy = new FruitLabelTemplateDO();
        copy.setTemplateName(templateName);
        copy.setTemplateCode(templateCode);
        copy.setBizType(source.getBizType());
        copy.setSizeWidth(source.getSizeWidth());
        copy.setSizeHeight(source.getSizeHeight());
        copy.setPrinterType(source.getPrinterType());
        copy.setStatus(source.getStatus());
        copy.setRemark(source.getRemark());
        copy.setCurrentVersion(1);
        templateMapper.insert(copy);
        insertVersion(copy.getId(), 1, sourceVersion.getTemplateJson(), "复制自 " + source.getTemplateCode());
        return copy.getId();
    }

    @Override
    public void updateLabelTemplateStatus(Long id, String status) {
        FruitLabelTemplateDO existing = getTemplateOrThrow(id);
        if (StrUtil.isBlank(status)) {
            throw exception(LABEL_TEMPLATE_STATUS_INVALID);
        }
        validateStatus(status);
        FruitLabelTemplateDO update = new FruitLabelTemplateDO();
        update.setId(existing.getId());
        update.setStatus(status);
        templateMapper.updateById(update);
    }

    @Override
    public void deleteLabelTemplate(Long id) {
        getTemplateOrThrow(id);
        templateMapper.deleteById(id);
        versionMapper.delete(new LambdaQueryWrapperX<FruitLabelTemplateVersionDO>()
                .eq(FruitLabelTemplateVersionDO::getTemplateId, id));
    }

    @Override
    public FruitLabelTemplateRespVO getLabelTemplate(Long id) {
        FruitLabelTemplateDO template = getTemplateOrThrow(id);
        FruitLabelTemplateRespVO resp = BeanUtils.toBean(template, FruitLabelTemplateRespVO.class);
        FruitLabelTemplateVersionDO version = versionMapper.selectByTemplateIdAndVersion(
                id, template.getCurrentVersion());
        resp.setTemplateJson(version == null ? null : version.getTemplateJson());
        return resp;
    }

    @Override
    public PageResult<FruitLabelTemplateRespVO> getLabelTemplatePage(FruitLabelTemplatePageReqVO pageReqVO) {
        return BeanUtils.toBean(templateMapper.selectPage(pageReqVO), FruitLabelTemplateRespVO.class);
    }

    @Override
    public List<FruitLabelTemplateVersionRespVO> getVersionList(Long templateId) {
        getTemplateOrThrow(templateId);
        return BeanUtils.toBean(versionMapper.selectListByTemplateId(templateId), FruitLabelTemplateVersionRespVO.class);
    }

    @Override
    public FruitLabelTemplateVersionRespVO getVersion(Long id) {
        FruitLabelTemplateVersionDO version = versionMapper.selectById(id);
        if (version == null) {
            throw exception(LABEL_TEMPLATE_VERSION_NOT_EXISTS);
        }
        return BeanUtils.toBean(version, FruitLabelTemplateVersionRespVO.class);
    }

    @Override
    public FruitLabelTemplateVersionDO getVersionSnapshot(Long templateId, Integer version) {
        FruitLabelTemplateVersionDO snapshot = version == null
                ? versionMapper.selectByTemplateIdAndVersion(templateId,
                        getTemplateOrThrow(templateId).getCurrentVersion())
                : versionMapper.selectByTemplateIdAndVersion(templateId, version);
        if (snapshot == null) {
            throw exception(LABEL_TEMPLATE_VERSION_NOT_EXISTS);
        }
        return snapshot;
    }

    @Override
    public String getCurrentTemplateJson(Long templateId) {
        return getVersionSnapshot(templateId, null).getTemplateJson();
    }

    /** 按 LABEL_TEMPLATE 编码规则生成唯一编码，自动跳过含已删除记录占用的冲突号 */
    private String generateTemplateCode(Long excludeId) {
        return codeRuleService.createCodeUnique(CodeRuleBizTypeEnum.LABEL_TEMPLATE.getBizType(),
                code -> validateCodeUnique(code, excludeId));
    }

    private void validateCodeUnique(String code, Long excludeId) {
        FruitLabelTemplateDO exists = templateMapper.selectByCodeIncludeDeleted(code);
        if (exists != null && !Objects.equals(exists.getId(), excludeId)) {
            throw exception(LABEL_TEMPLATE_CODE_DUPLICATE);
        }
    }

    private void validateStatus(String status) {
        if (StrUtil.isBlank(status)) {
            return;
        }
        if (!STATUS_ENABLED.equals(status) && !STATUS_DISABLED.equals(status)) {
            throw exception(LABEL_TEMPLATE_STATUS_INVALID);
        }
    }

    private void validateBizType(String bizType) {
        if (!LabelTemplateJsonValidator.isValidBizType(bizType)) {
            throw exception(LABEL_TEMPLATE_BIZ_TYPE_INVALID, bizType);
        }
    }

    private FruitLabelTemplateDO getTemplateOrThrow(Long id) {
        FruitLabelTemplateDO template = templateMapper.selectById(id);
        if (template == null) {
            throw exception(LABEL_TEMPLATE_NOT_EXISTS);
        }
        return template;
    }

    private void insertVersion(Long templateId, int version, String templateJson, String changeLog) {
        FruitLabelTemplateVersionDO versionDO = new FruitLabelTemplateVersionDO();
        versionDO.setTemplateId(templateId);
        versionDO.setVersion(version);
        versionDO.setTemplateJson(templateJson);
        versionDO.setChangeLog(changeLog);
        if (SecurityFrameworkUtils.getLoginUser() != null) {
            versionDO.setCreatorId(SecurityFrameworkUtils.getLoginUserId());
        }
        versionMapper.insert(versionDO);
    }

    private BigDecimal[] resolveSize(String json) {
        BigDecimal width = LabelTemplateJsonValidator.MAX_WIDTH_MM;
        BigDecimal height = LabelTemplateJsonValidator.MAX_HEIGHT_MM;
        try {
            JsonNode root = OBJECT_MAPPER.readTree(json);
            if (root != null && root.get("width") != null && root.get("width").isNumber()) {
                width = root.get("width").decimalValue();
            }
            if (root != null && root.get("height") != null && root.get("height").isNumber()) {
                height = root.get("height").decimalValue();
            }
        } catch (Exception ignored) {
            // 已通过 LabelTemplateJsonValidator 校验，此处仅作尺寸兜底
        }
        return new BigDecimal[]{width, height};
    }

}
