package cn.iocoder.yudao.module.fruit.controller.admin.price;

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

import cn.iocoder.yudao.module.fruit.controller.admin.price.vo.*;
import cn.iocoder.yudao.module.fruit.dal.dataobject.price.PieceworkPriceDO;
import cn.iocoder.yudao.module.fruit.service.price.PieceworkPriceService;

@Tag(name = "管理后台 - 计件默认单价")
@RestController
@RequestMapping("/fruit/piecework-price")
@Validated
public class PieceworkPriceController {

    @Resource
    private PieceworkPriceService pieceworkPriceService;

    @PostMapping("/create")
    @Operation(summary = "创建计件默认单价")
    @PreAuthorize("@ss.hasPermission('fruit:piecework-price:create')")
    public CommonResult<Long> createPieceworkPrice(@Valid @RequestBody PieceworkPriceSaveReqVO createReqVO) {
        return success(pieceworkPriceService.createPieceworkPrice(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新计件默认单价")
    @PreAuthorize("@ss.hasPermission('fruit:piecework-price:update')")
    public CommonResult<Boolean> updatePieceworkPrice(@Valid @RequestBody PieceworkPriceSaveReqVO updateReqVO) {
        pieceworkPriceService.updatePieceworkPrice(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除计件默认单价")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('fruit:piecework-price:delete')")
    public CommonResult<Boolean> deletePieceworkPrice(@RequestParam("id") Long id) {
        pieceworkPriceService.deletePieceworkPrice(id);
        return success(true);
    }

    @DeleteMapping("/delete-list")
    @Parameter(name = "ids", description = "编号", required = true)
    @Operation(summary = "批量删除计件默认单价")
                @PreAuthorize("@ss.hasPermission('fruit:piecework-price:delete')")
    public CommonResult<Boolean> deletePieceworkPriceList(@RequestParam("ids") List<Long> ids) {
        pieceworkPriceService.deletePieceworkPriceList(ids);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得计件默认单价")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('fruit:piecework-price:query')")
    public CommonResult<PieceworkPriceRespVO> getPieceworkPrice(@RequestParam("id") Long id) {
        PieceworkPriceDO pieceworkPrice = pieceworkPriceService.getPieceworkPrice(id);
        return success(BeanUtils.toBean(pieceworkPrice, PieceworkPriceRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得计件默认单价分页")
    @PreAuthorize("@ss.hasPermission('fruit:piecework-price:query')")
    public CommonResult<PageResult<PieceworkPriceRespVO>> getPieceworkPricePage(@Valid PieceworkPricePageReqVO pageReqVO) {
        PageResult<PieceworkPriceDO> pageResult = pieceworkPriceService.getPieceworkPricePage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, PieceworkPriceRespVO.class));
    }


    @GetMapping("/simple-list")
    @Operation(summary = "获得计件默认单价精简列表")
    @PreAuthorize("@ss.hasPermission('fruit:piecework-price:query')")
    public CommonResult<List<PieceworkPriceRespVO>> getSimplePieceworkPriceList(
            @RequestParam(value = "fruitTypeId", required = false) Long fruitTypeId,
            @RequestParam(value = "processTypeId", required = false) Long processTypeId) {
        List<PieceworkPriceDO> list = pieceworkPriceService.getPieceworkPriceList(fruitTypeId, processTypeId);
        return success(BeanUtils.toBean(list, PieceworkPriceRespVO.class));
    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出计件默认单价 Excel")
    @PreAuthorize("@ss.hasPermission('fruit:piecework-price:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportPieceworkPriceExcel(@Valid PieceworkPricePageReqVO pageReqVO,
              HttpServletResponse response) throws IOException {
        pageReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<PieceworkPriceDO> list = pieceworkPriceService.getPieceworkPricePage(pageReqVO).getList();
        // 导出 Excel
        ExcelUtils.write(response, "计件默认单价.xlsx", "数据", PieceworkPriceRespVO.class,
                        BeanUtils.toBean(list, PieceworkPriceRespVO.class));
    }

}