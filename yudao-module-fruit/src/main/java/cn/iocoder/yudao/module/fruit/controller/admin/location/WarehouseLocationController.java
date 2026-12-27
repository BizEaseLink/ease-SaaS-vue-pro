package cn.iocoder.yudao.module.fruit.controller.admin.location;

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

import cn.iocoder.yudao.module.fruit.controller.admin.location.vo.*;
import cn.iocoder.yudao.module.fruit.dal.dataobject.location.WarehouseLocationDO;
import cn.iocoder.yudao.module.fruit.service.location.WarehouseLocationService;

@Tag(name = "管理后台 - 库位/冰库分区")
@RestController
@RequestMapping("/fruit/warehouse-location")
@Validated
public class WarehouseLocationController {

    @Resource
    private WarehouseLocationService warehouseLocationService;

    @PostMapping("/create")
    @Operation(summary = "创建库位/冰库分区")
    @PreAuthorize("@ss.hasPermission('fruit:warehouse-location:create')")
    public CommonResult<Long> createWarehouseLocation(@Valid @RequestBody WarehouseLocationSaveReqVO createReqVO) {
        return success(warehouseLocationService.createWarehouseLocation(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新库位/冰库分区")
    @PreAuthorize("@ss.hasPermission('fruit:warehouse-location:update')")
    public CommonResult<Boolean> updateWarehouseLocation(@Valid @RequestBody WarehouseLocationSaveReqVO updateReqVO) {
        warehouseLocationService.updateWarehouseLocation(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除库位/冰库分区")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('fruit:warehouse-location:delete')")
    public CommonResult<Boolean> deleteWarehouseLocation(@RequestParam("id") Long id) {
        warehouseLocationService.deleteWarehouseLocation(id);
        return success(true);
    }

    @DeleteMapping("/delete-list")
    @Parameter(name = "ids", description = "编号", required = true)
    @Operation(summary = "批量删除库位/冰库分区")
                @PreAuthorize("@ss.hasPermission('fruit:warehouse-location:delete')")
    public CommonResult<Boolean> deleteWarehouseLocationList(@RequestParam("ids") List<Long> ids) {
        warehouseLocationService.deleteWarehouseLocationList(ids);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得库位/冰库分区")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('fruit:warehouse-location:query')")
    public CommonResult<WarehouseLocationRespVO> getWarehouseLocation(@RequestParam("id") Long id) {
        WarehouseLocationDO warehouseLocation = warehouseLocationService.getWarehouseLocation(id);
        return success(BeanUtils.toBean(warehouseLocation, WarehouseLocationRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得库位/冰库分区分页")
    @PreAuthorize("@ss.hasPermission('fruit:warehouse-location:query')")
    public CommonResult<PageResult<WarehouseLocationRespVO>> getWarehouseLocationPage(@Valid WarehouseLocationPageReqVO pageReqVO) {
        PageResult<WarehouseLocationDO> pageResult = warehouseLocationService.getWarehouseLocationPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, WarehouseLocationRespVO.class));
    }


    @GetMapping("/simple-list")
    @Operation(summary = "获得库位精简列表")
    @PreAuthorize("@ss.hasPermission('fruit:warehouse-location:query')")
    public CommonResult<List<WarehouseLocationRespVO>> getSimpleWarehouseLocationList(
            @RequestParam(value = "warehouseType", required = false) String warehouseType) {
        List<WarehouseLocationDO> list = warehouseLocationService.getWarehouseLocationList(warehouseType);
        return success(BeanUtils.toBean(list, WarehouseLocationRespVO.class));
    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出库位/冰库分区 Excel")
    @PreAuthorize("@ss.hasPermission('fruit:warehouse-location:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportWarehouseLocationExcel(@Valid WarehouseLocationPageReqVO pageReqVO,
              HttpServletResponse response) throws IOException {
        pageReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<WarehouseLocationDO> list = warehouseLocationService.getWarehouseLocationPage(pageReqVO).getList();
        // 导出 Excel
        ExcelUtils.write(response, "库位/冰库分区.xlsx", "数据", WarehouseLocationRespVO.class,
                        BeanUtils.toBean(list, WarehouseLocationRespVO.class));
    }

}