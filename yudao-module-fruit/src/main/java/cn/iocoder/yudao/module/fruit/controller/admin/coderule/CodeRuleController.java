package cn.iocoder.yudao.module.fruit.controller.admin.coderule;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.fruit.controller.admin.coderule.vo.CodeRulePageReqVO;
import cn.iocoder.yudao.module.fruit.controller.admin.coderule.vo.CodeRuleRespVO;
import cn.iocoder.yudao.module.fruit.controller.admin.coderule.vo.CodeRuleSaveReqVO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.coderule.CodeRuleDO;
import cn.iocoder.yudao.module.fruit.service.coderule.CodeRuleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.List;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

/**
 * 管理后台 - 编码规则
 *
 * @author backend-dev
 */
@Tag(name = "管理后台 - 编码规则")
@RestController
@RequestMapping("/fruit/code-rule")
@Validated
public class CodeRuleController {

    @Resource
    private CodeRuleService codeRuleService;

    @PostMapping("/create")
    @Operation(summary = "创建编码规则")
    @PreAuthorize("@ss.hasPermission('fruit:code-rule:create')")
    public CommonResult<Long> createCodeRule(@Valid @RequestBody CodeRuleSaveReqVO createReqVO) {
        return success(codeRuleService.createCodeRule(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新编码规则")
    @PreAuthorize("@ss.hasPermission('fruit:code-rule:update')")
    public CommonResult<Boolean> updateCodeRule(@Valid @RequestBody CodeRuleSaveReqVO updateReqVO) {
        codeRuleService.updateCodeRule(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除编码规则")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('fruit:code-rule:delete')")
    public CommonResult<Boolean> deleteCodeRule(@RequestParam("id") Long id) {
        codeRuleService.deleteCodeRule(id);
        return success(true);
    }

    @DeleteMapping("/delete-list")
    @Operation(summary = "批量删除编码规则")
    @Parameter(name = "ids", description = "编号列表", required = true)
    @PreAuthorize("@ss.hasPermission('fruit:code-rule:delete')")
    public CommonResult<Boolean> deleteCodeRuleList(@RequestParam("ids") List<Long> ids) {
        codeRuleService.deleteCodeRuleList(ids);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得编码规则")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('fruit:code-rule:query')")
    public CommonResult<CodeRuleRespVO> getCodeRule(@RequestParam("id") Long id) {
        CodeRuleDO codeRule = codeRuleService.getCodeRule(id);
        return success(BeanUtils.toBean(codeRule, CodeRuleRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得编码规则分页")
    @PreAuthorize("@ss.hasPermission('fruit:code-rule:query')")
    public CommonResult<PageResult<CodeRuleRespVO>> getCodeRulePage(@Valid CodeRulePageReqVO pageReqVO) {
        PageResult<CodeRuleDO> pageResult = codeRuleService.getCodeRulePage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, CodeRuleRespVO.class));
    }

    @GetMapping("/preview")
    @Operation(summary = "预览下一个编码（不消费序号）")
    @Parameter(name = "id", description = "规则编号", required = true)
    @PreAuthorize("@ss.hasPermission('fruit:code-rule:query')")
    public CommonResult<String> previewCode(@RequestParam("id") Long id) {
        return success(codeRuleService.previewCode(id));
    }

}
