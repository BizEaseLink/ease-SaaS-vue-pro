package cn.iocoder.yudao.module.fruit.controller.admin.type;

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

import cn.iocoder.yudao.module.fruit.controller.admin.type.vo.*;
import cn.iocoder.yudao.module.fruit.dal.dataobject.type.FruitTypeDO;
import cn.iocoder.yudao.module.fruit.service.type.FruitTypeService;

@Tag(name = "管理后台 - 水果品种")
@RestController
@RequestMapping("/fruit/fruit-type")
@Validated
public class FruitTypeController {

    @Resource
    private FruitTypeService typeService;

    @PostMapping("/create")
    @Operation(summary = "创建水果品种")
    @PreAuthorize("@ss.hasPermission('fruit:fruit-type:create')")
    public CommonResult<Long> createType(@Valid @RequestBody FruitTypeSaveReqVO createReqVO) {
        return success(typeService.createType(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新水果品种")
    @PreAuthorize("@ss.hasPermission('fruit:fruit-type:update')")
    public CommonResult<Boolean> updateType(@Valid @RequestBody FruitTypeSaveReqVO updateReqVO) {
        typeService.updateType(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除水果品种")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('fruit:fruit-type:delete')")
    public CommonResult<Boolean> deleteType(@RequestParam("id") Long id) {
        typeService.deleteType(id);
        return success(true);
    }

    @DeleteMapping("/delete-list")
    @Parameter(name = "ids", description = "编号", required = true)
    @Operation(summary = "批量删除水果品种")
                @PreAuthorize("@ss.hasPermission('fruit:fruit-type:delete')")
    public CommonResult<Boolean> deleteTypeList(@RequestParam("ids") List<Long> ids) {
        typeService.deleteTypeList(ids);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得水果品种")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('fruit:fruit-type:query')")
    public CommonResult<FruitTypeRespVO> getType(@RequestParam("id") Long id) {
        FruitTypeDO type = typeService.getType(id);
        return success(BeanUtils.toBean(type, FruitTypeRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得水果品种分页")
    @PreAuthorize("@ss.hasPermission('fruit:fruit-type:query')")
    public CommonResult<PageResult<FruitTypeRespVO>> getTypePage(@Valid FruitTypePageReqVO pageReqVO) {
        PageResult<FruitTypeDO> pageResult = typeService.getTypePage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, FruitTypeRespVO.class));
    }


    @GetMapping("/simple-list")
    @Operation(summary = "获得水果品种精简列表")
    @PreAuthorize("@ss.hasPermission('fruit:fruit-type:query')")
    public CommonResult<List<FruitTypeRespVO>> getSimpleTypeList() {
        List<FruitTypeDO> list = typeService.getTypeList();
        return success(BeanUtils.toBean(list, FruitTypeRespVO.class));
    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出水果品种 Excel")
    @PreAuthorize("@ss.hasPermission('fruit:fruit-type:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportTypeExcel(@Valid FruitTypePageReqVO pageReqVO,
              HttpServletResponse response) throws IOException {
        pageReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<FruitTypeDO> list = typeService.getTypePage(pageReqVO).getList();
        // 导出 Excel
        ExcelUtils.write(response, "水果品种.xlsx", "数据", FruitTypeRespVO.class,
                        BeanUtils.toBean(list, FruitTypeRespVO.class));
    }

}