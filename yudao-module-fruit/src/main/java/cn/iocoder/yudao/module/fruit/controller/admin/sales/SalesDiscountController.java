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

import cn.iocoder.yudao.module.fruit.controller.admin.sales.vo.discount.*;
import cn.iocoder.yudao.module.fruit.dal.dataobject.sales.SalesDiscountDO;
import cn.iocoder.yudao.module.fruit.service.sales.SalesDiscountService;

@Tag(name = "管理后台 - 销售折让")
@RestController
@RequestMapping("/fruit/sales-discount")
@Validated
public class SalesDiscountController {

    @Resource
    private SalesDiscountService discountService;

    @PostMapping("/create")
    @Operation(summary = "创建折让单（草稿）")
    @PreAuthorize("@ss.hasPermission('fruit:sales-discount:create')")
    public CommonResult<Long> createDiscount(@Valid @RequestBody SalesDiscountSaveReqVO createReqVO) {
        return success(discountService.createDiscount(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新折让单（仅草稿可改）")
    @PreAuthorize("@ss.hasPermission('fruit:sales-discount:update')")
    public CommonResult<Boolean> updateDiscount(@Valid @RequestBody SalesDiscountSaveReqVO updateReqVO) {
        discountService.updateDiscount(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除折让单（仅草稿可删）")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('fruit:sales-discount:delete')")
    public CommonResult<Boolean> deleteDiscount(@RequestParam("id") Long id) {
        discountService.deleteDiscount(id);
        return success(true);
    }

    @DeleteMapping("/delete-list")
    @Parameter(name = "ids", description = "编号", required = true)
    @Operation(summary = "批量删除折让单")
    @PreAuthorize("@ss.hasPermission('fruit:sales-discount:delete')")
    public CommonResult<Boolean> deleteDiscountList(@RequestParam("ids") List<Long> ids) {
        discountService.deleteDiscountList(ids);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得折让单")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('fruit:sales-discount:query')")
    public CommonResult<SalesDiscountRespVO> getDiscount(@RequestParam("id") Long id) {
        return success(BeanUtils.toBean(discountService.getDiscount(id), SalesDiscountRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得折让单分页")
    @PreAuthorize("@ss.hasPermission('fruit:sales-discount:query')")
    public CommonResult<PageResult<SalesDiscountRespVO>> getDiscountPage(@Valid SalesDiscountPageReqVO pageReqVO) {
        PageResult<SalesDiscountDO> pageResult = discountService.getDiscountPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, SalesDiscountRespVO.class));
    }

    @PostMapping("/confirm")
    @Operation(summary = "确认折让单（条件 UPDATE 乐观并发，调减应收 discounted_amount 不改原发货金额）")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('fruit:sales-discount:confirm')")
    public CommonResult<Boolean> confirmDiscount(@RequestParam("id") Long id) {
        discountService.confirmDiscount(id);
        return success(true);
    }

    @PostMapping("/cancel")
    @Operation(summary = "取消折让单（仅已确认可取消，冲回 discounted_amount）")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('fruit:sales-discount:cancel')")
    public CommonResult<Boolean> cancelDiscount(@RequestParam("id") Long id) {
        discountService.cancelDiscount(id);
        return success(true);
    }

}
