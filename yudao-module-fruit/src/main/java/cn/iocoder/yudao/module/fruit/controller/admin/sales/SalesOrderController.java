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

import cn.iocoder.yudao.module.fruit.controller.admin.sales.vo.order.*;
import cn.iocoder.yudao.module.fruit.dal.dataobject.sales.SalesOrderDO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.sales.SalesOrderItemDO;
import cn.iocoder.yudao.module.fruit.dal.mysql.sales.SalesOrderItemMapper;
import cn.iocoder.yudao.module.fruit.service.sales.SalesOrderService;

@Tag(name = "管理后台 - 销售订单")
@RestController
@RequestMapping("/fruit/sales-order")
@Validated
public class SalesOrderController {

    @Resource
    private SalesOrderService orderService;
    @Resource
    private SalesOrderItemMapper itemMapper;

    @PostMapping("/create")
    @Operation(summary = "创建销售订单（草稿）")
    @PreAuthorize("@ss.hasPermission('fruit:sales-order:create')")
    public CommonResult<Long> createOrder(@Valid @RequestBody SalesOrderSaveReqVO createReqVO) {
        return success(orderService.createOrder(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新销售订单（仅草稿可改）")
    @PreAuthorize("@ss.hasPermission('fruit:sales-order:update')")
    public CommonResult<Boolean> updateOrder(@Valid @RequestBody SalesOrderSaveReqVO updateReqVO) {
        orderService.updateOrder(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除销售订单（仅草稿可删）")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('fruit:sales-order:delete')")
    public CommonResult<Boolean> deleteOrder(@RequestParam("id") Long id) {
        orderService.deleteOrder(id);
        return success(true);
    }

    @DeleteMapping("/delete-list")
    @Parameter(name = "ids", description = "编号", required = true)
    @Operation(summary = "批量删除销售订单")
    @PreAuthorize("@ss.hasPermission('fruit:sales-order:delete')")
    public CommonResult<Boolean> deleteOrderList(@RequestParam("ids") List<Long> ids) {
        orderService.deleteOrderList(ids);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得销售订单（含明细）")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('fruit:sales-order:query')")
    public CommonResult<SalesOrderRespVO> getOrder(@RequestParam("id") Long id) {
        SalesOrderDO order = orderService.getOrder(id);
        SalesOrderRespVO resp = BeanUtils.toBean(order, SalesOrderRespVO.class);
        if (order != null) {
            List<SalesOrderItemDO> items = itemMapper.selectListByOrderId(id);
            resp.setItems(BeanUtils.toBean(items, SalesOrderItemRespVO.class));
        }
        return success(resp);
    }

    @GetMapping("/page")
    @Operation(summary = "获得销售订单分页")
    @PreAuthorize("@ss.hasPermission('fruit:sales-order:query')")
    public CommonResult<PageResult<SalesOrderRespVO>> getOrderPage(@Valid SalesOrderPageReqVO pageReqVO) {
        PageResult<SalesOrderDO> pageResult = orderService.getOrderPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, SalesOrderRespVO.class));
    }

    @PostMapping("/confirm")
    @Operation(summary = "确认销售订单（条件 UPDATE 乐观并发，汇总明细金额）")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('fruit:sales-order:confirm')")
    public CommonResult<Boolean> confirmOrder(@RequestParam("id") Long id) {
        orderService.confirmOrder(id);
        return success(true);
    }

    @PostMapping("/cancel")
    @Operation(summary = "取消销售订单（仅草稿可取消）")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('fruit:sales-order:cancel')")
    public CommonResult<Boolean> cancelOrder(@RequestParam("id") Long id,
            @RequestParam(value = "cancelReason", required = false) String cancelReason) {
        orderService.cancelOrder(id, cancelReason);
        return success(true);
    }

}
