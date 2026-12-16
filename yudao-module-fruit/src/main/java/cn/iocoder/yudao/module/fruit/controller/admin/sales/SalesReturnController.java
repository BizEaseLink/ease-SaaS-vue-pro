package cn.iocoder.yudao.module.fruit.controller.admin.sales;

import org.springframework.web.bind.annotation.*;
import javax.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.security.access.prepost.PreAuthorize;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Operation;

import javax.validation.constraints.*;
import javax.validation.*;
import java.util.*;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

import cn.iocoder.yudao.module.fruit.controller.admin.sales.vo.returns.*;
import cn.iocoder.yudao.module.fruit.dal.dataobject.sales.SalesReturnDO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.sales.SalesReturnItemDO;
import cn.iocoder.yudao.module.fruit.dal.mysql.sales.SalesReturnItemMapper;
import cn.iocoder.yudao.module.fruit.service.sales.SalesReturnService;

@Tag(name = "管理后台 - 退货管理")
@RestController
@RequestMapping("/fruit/sales-return")
@Validated
public class SalesReturnController {

    @Resource
    private SalesReturnService returnService;
    @Resource
    private SalesReturnItemMapper itemMapper;

    @PostMapping("/create")
    @Operation(summary = "创建退货单（草稿）")
    @PreAuthorize("@ss.hasPermission('fruit:sales-return:create')")
    public CommonResult<Long> createReturn(@Valid @RequestBody SalesReturnSaveReqVO createReqVO) {
        return success(returnService.createReturn(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新退货单（仅草稿可改）")
    @PreAuthorize("@ss.hasPermission('fruit:sales-return:update')")
    public CommonResult<Boolean> updateReturn(@Valid @RequestBody SalesReturnSaveReqVO updateReqVO) {
        returnService.updateReturn(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除退货单（仅草稿可删）")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('fruit:sales-return:delete')")
    public CommonResult<Boolean> deleteReturn(@RequestParam("id") Long id) {
        returnService.deleteReturn(id);
        return success(true);
    }

    @DeleteMapping("/delete-list")
    @Parameter(name = "ids", description = "编号", required = true)
    @Operation(summary = "批量删除退货单")
    @PreAuthorize("@ss.hasPermission('fruit:sales-return:delete')")
    public CommonResult<Boolean> deleteReturnList(@RequestParam("ids") List<Long> ids) {
        returnService.deleteReturnList(ids);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得退货单（含明细）")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('fruit:sales-return:query')")
    public CommonResult<SalesReturnRespVO> getReturn(@RequestParam("id") Long id) {
        SalesReturnDO returnDO = returnService.getReturn(id);
        SalesReturnRespVO resp = BeanUtils.toBean(returnDO, SalesReturnRespVO.class);
        if (returnDO != null) {
            List<SalesReturnItemDO> items = itemMapper.selectListByReturnId(id);
            resp.setItems(BeanUtils.toBean(items, SalesReturnItemRespVO.class));
        }
        return success(resp);
    }

    @GetMapping("/page")
    @Operation(summary = "获得退货单分页")
    @PreAuthorize("@ss.hasPermission('fruit:sales-return:query')")
    public CommonResult<PageResult<SalesReturnRespVO>> getReturnPage(@Valid SalesReturnPageReqVO pageReqVO) {
        PageResult<SalesReturnDO> pageResult = returnService.getReturnPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, SalesReturnRespVO.class));
    }

    @PostMapping("/confirm")
    @Operation(summary = "确认退货单（条件 UPDATE 乐观并发，库存回流 IN 流水+应收 adjusted 调整）")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('fruit:sales-return:confirm')")
    public CommonResult<Boolean> confirmReturn(@RequestParam("id") Long id) {
        returnService.confirmReturn(id);
        return success(true);
    }

    @PostMapping("/cancel")
    @Operation(summary = "反确认退货单（仅已确认可反确认，冲回库存+应收调整）")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('fruit:sales-return:cancel')")
    public CommonResult<Boolean> cancelReturn(@RequestParam("id") Long id,
            @RequestParam(value = "cancelReason", required = false) String cancelReason) {
        returnService.cancelReturn(id, cancelReason);
        return success(true);
    }

}
