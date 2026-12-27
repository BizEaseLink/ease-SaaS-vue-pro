package cn.iocoder.yudao.module.fruit.controller.admin.label;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.fruit.controller.admin.label.vo.*;
import cn.iocoder.yudao.module.fruit.service.label.FruitLabelTemplateService;
import cn.iocoder.yudao.module.fruit.service.label.LabelTemplateJsonValidator;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.List;
import java.util.Map;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;
import static cn.iocoder.yudao.module.fruit.enums.ErrorCodeConstants.LABEL_TEMPLATE_JSON_INVALID;

/**
 * 标签模板与版本管理（BE-8.2）
 */
@Tag(name = "管理后台 - 标签模板")
@RestController
@RequestMapping("/fruit/label-template")
@Validated
public class FruitLabelTemplateController {

    @Resource
    private FruitLabelTemplateService templateService;

    @GetMapping("/page")
    @Operation(summary = "获得标签模板分页")
    @PreAuthorize("@ss.hasPermission('fruit:label-template:query')")
    public CommonResult<PageResult<FruitLabelTemplateRespVO>> pageTemplate(@Valid FruitLabelTemplatePageReqVO pageReqVO) {
        return success(templateService.getLabelTemplatePage(pageReqVO));
    }

    @GetMapping("/get")
    @Operation(summary = "获得标签模板详情（含当前版本 JSON）")
    @PreAuthorize("@ss.hasPermission('fruit:label-template:query')")
    public CommonResult<FruitLabelTemplateRespVO> getTemplate(@RequestParam("id") Long id) {
        return success(templateService.getLabelTemplate(id));
    }

    @GetMapping("/version/list")
    @Operation(summary = "获得标签模板版本列表")
    @PreAuthorize("@ss.hasPermission('fruit:label-template:query')")
    public CommonResult<List<FruitLabelTemplateVersionRespVO>> listVersions(@RequestParam("templateId") Long templateId) {
        return success(templateService.getVersionList(templateId));
    }

    @GetMapping("/version/get")
    @Operation(summary = "获得标签模板版本详情")
    @PreAuthorize("@ss.hasPermission('fruit:label-template:query')")
    public CommonResult<FruitLabelTemplateVersionRespVO> getVersion(@RequestParam("id") Long id) {
        return success(templateService.getVersion(id));
    }

    @PostMapping("/create")
    @Operation(summary = "创建标签模板")
    @PreAuthorize("@ss.hasPermission('fruit:label-template:update')")
    public CommonResult<Long> createTemplate(@Valid @RequestBody FruitLabelTemplateSaveReqVO createReqVO) {
        return success(templateService.createLabelTemplate(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新标签模板（JSON 变化自动生成新版本）")
    @PreAuthorize("@ss.hasPermission('fruit:label-template:update')")
    public CommonResult<Boolean> updateTemplate(@Valid @RequestBody FruitLabelTemplateSaveReqVO updateReqVO) {
        templateService.updateLabelTemplate(updateReqVO);
        return success(true);
    }

    @PutMapping("/update-meta")
    @Operation(summary = "更新标签模板基础信息（列表内联编辑，不生成新版本）")
    @PreAuthorize("@ss.hasPermission('fruit:label-template:update')")
    public CommonResult<Boolean> updateMeta(@Valid @RequestBody FruitLabelTemplateMetaUpdateReqVO updateReqVO) {
        templateService.updateLabelTemplateMeta(updateReqVO);
        return success(true);
    }

    @PostMapping("/copy")
    @Operation(summary = "复制标签模板")
    @PreAuthorize("@ss.hasPermission('fruit:label-template:update')")
    public CommonResult<Long> copyTemplate(@RequestParam("sourceId") Long sourceId,
                                           @RequestParam("templateName") String templateName,
                                           @RequestParam(value = "templateCode", required = false) String templateCode) {
        return success(templateService.copyLabelTemplate(sourceId, templateName, templateCode));
    }

    @PutMapping("/update-status")
    @Operation(summary = "启停用标签模板")
    @PreAuthorize("@ss.hasPermission('fruit:label-template:update')")
    public CommonResult<Boolean> updateStatus(@RequestParam("id") Long id, @RequestParam("status") String status) {
        templateService.updateLabelTemplateStatus(id, status);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除标签模板")
    @PreAuthorize("@ss.hasPermission('fruit:label-template:update')")
    public CommonResult<Boolean> deleteTemplate(@RequestParam("id") Long id) {
        templateService.deleteLabelTemplate(id);
        return success(true);
    }

    @PostMapping("/validate")
    @Operation(summary = "校验标签模板 JSON 与可用动态字段（可按单据类型校验）")
    @PreAuthorize("@ss.hasPermission('fruit:label-template:query')")
    public CommonResult<Map<String, Object>> validateJson(@RequestBody Map<String, String> body) {
        String bizType = body.get("bizType");
        String error = LabelTemplateJsonValidator.validate(body.get("templateJson"), bizType);
        if (error != null) {
            throw exception(LABEL_TEMPLATE_JSON_INVALID, error);
        }
        return success(java.util.Collections.singletonMap("allowedFields",
                LabelTemplateJsonValidator.getAllowedFields(bizType)));
    }

}
