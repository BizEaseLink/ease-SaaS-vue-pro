package cn.iocoder.yudao.module.fruit.controller.admin.process;

import org.springframework.web.bind.annotation.*;
import javax.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.security.access.prepost.PreAuthorize;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Operation;

import javax.validation.constraints.*;
import javax.validation.*;
import javax.servlet.http.*;
import java.util.*;
import java.io.IOException;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

import cn.iocoder.yudao.framework.excel.core.util.ExcelUtils;

import cn.iocoder.yudao.framework.apilog.core.annotation.ApiAccessLog;
import static cn.iocoder.yudao.framework.apilog.core.enums.OperateTypeEnum.*;

import cn.iocoder.yudao.module.fruit.controller.admin.process.vo.*;
import cn.iocoder.yudao.module.fruit.dal.dataobject.process.ProcessTypeDO;
import cn.iocoder.yudao.module.fruit.service.process.ProcessTypeService;

@Tag(name = "管理后台 - 工序字典")
@RestController
@RequestMapping("/fruit/process-type")
@Validated
public class ProcessTypeController {

    @Resource
    private ProcessTypeService processTypeService;

    @PostMapping("/create")
    @Operation(summary = "创建工序字典")
    @PreAuthorize("@ss.hasPermission('fruit:process-type:create')")
    public CommonResult<Long> createProcessType(@Valid @RequestBody ProcessTypeSaveReqVO createReqVO) {
        return success(processTypeService.createProcessType(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新工序字典")
    @PreAuthorize("@ss.hasPermission('fruit:process-type:update')")
    public CommonResult<Boolean> updateProcessType(@Valid @RequestBody ProcessTypeSaveReqVO updateReqVO) {
        processTypeService.updateProcessType(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除工序字典")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('fruit:process-type:delete')")
    public CommonResult<Boolean> deleteProcessType(@RequestParam("id") Long id) {
        processTypeService.deleteProcessType(id);
        return success(true);
    }

    @DeleteMapping("/delete-list")
    @Parameter(name = "ids", description = "编号", required = true)
    @Operation(summary = "批量删除工序字典")
                @PreAuthorize("@ss.hasPermission('fruit:process-type:delete')")
    public CommonResult<Boolean> deleteProcessTypeList(@RequestParam("ids") List<Long> ids) {
        processTypeService.deleteProcessTypeList(ids);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得工序字典")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('fruit:process-type:query')")
    public CommonResult<ProcessTypeRespVO> getProcessType(@RequestParam("id") Long id) {
        ProcessTypeDO processType = processTypeService.getProcessType(id);
        return success(BeanUtils.toBean(processType, ProcessTypeRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得工序字典分页")
    @PreAuthorize("@ss.hasPermission('fruit:process-type:query')")
    public CommonResult<PageResult<ProcessTypeRespVO>> getProcessTypePage(@Valid ProcessTypePageReqVO pageReqVO) {
        PageResult<ProcessTypeDO> pageResult = processTypeService.getProcessTypePage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, ProcessTypeRespVO.class));
    }


    @GetMapping("/simple-list")
    @Operation(summary = "获得工序精简列表")
    @PreAuthorize("@ss.hasPermission('fruit:process-type:query')")
    public CommonResult<List<ProcessTypeRespVO>> getSimpleProcessTypeList() {
        List<ProcessTypeDO> list = processTypeService.getProcessTypeList();
        return success(BeanUtils.toBean(list, ProcessTypeRespVO.class));
    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出工序字典 Excel")
    @PreAuthorize("@ss.hasPermission('fruit:process-type:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportProcessTypeExcel(@Valid ProcessTypePageReqVO pageReqVO,
              HttpServletResponse response) throws IOException {
        pageReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<ProcessTypeDO> list = processTypeService.getProcessTypePage(pageReqVO).getList();
        // 导出 Excel
        ExcelUtils.write(response, "工序字典.xlsx", "数据", ProcessTypeRespVO.class,
                        BeanUtils.toBean(list, ProcessTypeRespVO.class));
    }

}