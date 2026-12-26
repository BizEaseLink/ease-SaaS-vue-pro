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
import cn.iocoder.yudao.framework.security.core.service.SecurityFrameworkService;
import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

import cn.iocoder.yudao.module.fruit.controller.admin.sales.vo.delivery.*;
import cn.iocoder.yudao.module.fruit.dal.dataobject.sales.SalesDeliveryDO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.sales.SalesDeliveryItemDO;
import cn.iocoder.yudao.module.fruit.dal.mysql.sales.SalesDeliveryItemMapper;
import cn.iocoder.yudao.module.fruit.service.sales.SalesDeliveryService;
import cn.iocoder.yudao.module.fruit.util.BasicDataNameAssembler;

@Tag(name = "管理后台 - 销售发货单")
@RestController
@RequestMapping("/fruit/delivery-order")
@Validated
public class SalesDeliveryController {

    private static final String PERM_QUERY_AMOUNT = "fruit:sales-delivery:query-amount";

    @Resource
    private SalesDeliveryService deliveryService;
    @Resource
    private SalesDeliveryItemMapper itemMapper;
    @Resource
    private BasicDataNameAssembler nameAssembler;
    @Resource
    private SecurityFrameworkService securityFrameworkService;

    @PostMapping("/create")
    @Operation(summary = "创建发货单（草稿）")
    @PreAuthorize("@ss.hasPermission('fruit:sales-delivery:create')")
    public CommonResult<Long> createDelivery(@Valid @RequestBody SalesDeliverySaveReqVO createReqVO) {
        return success(deliveryService.createDelivery(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新发货单（仅草稿可改）")
    @PreAuthorize("@ss.hasPermission('fruit:sales-delivery:update')")
    public CommonResult<Boolean> updateDelivery(@Valid @RequestBody SalesDeliverySaveReqVO updateReqVO) {
        deliveryService.updateDelivery(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除发货单（仅草稿可删）")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('fruit:sales-delivery:delete')")
    public CommonResult<Boolean> deleteDelivery(@RequestParam("id") Long id) {
        deliveryService.deleteDelivery(id);
        return success(true);
    }

    @DeleteMapping("/delete-list")
    @Parameter(name = "ids", description = "编号", required = true)
    @Operation(summary = "批量删除发货单")
    @PreAuthorize("@ss.hasPermission('fruit:sales-delivery:delete')")
    public CommonResult<Boolean> deleteDeliveryList(@RequestParam("ids") List<Long> ids) {
        deliveryService.deleteDeliveryList(ids);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得发货单（含明细）")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('fruit:sales-delivery:query')")
    public CommonResult<SalesDeliveryRespVO> getDelivery(@RequestParam("id") Long id) {
        SalesDeliveryDO delivery = deliveryService.getDelivery(id);
        SalesDeliveryRespVO resp = BeanUtils.toBean(delivery, SalesDeliveryRespVO.class);
        if (delivery != null) {
            List<SalesDeliveryItemDO> items = itemMapper.selectListByDeliveryId(id);
            List<SalesDeliveryItemRespVO> itemVOs = BeanUtils.toBean(items, SalesDeliveryItemRespVO.class);
            resp.setItems(itemVOs);
            // 打印展示名称装配（客户 + 仓库 + 明细产品）
            if (delivery.getCustomerId() != null) {
                resp.setCustomerName(nameAssembler.getCustomerNameMap(
                        java.util.Collections.singleton(delivery.getCustomerId())).get(delivery.getCustomerId()));
            }
            if (delivery.getWarehouseId() != null) {
                resp.setWarehouseName(nameAssembler.getWarehouseNameMap(
                        java.util.Collections.singleton(delivery.getWarehouseId())).get(delivery.getWarehouseId()));
            }
            Set<Long> productIds = itemVOs.stream().map(SalesDeliveryItemRespVO::getProductId)
                    .collect(java.util.stream.Collectors.toSet());
            Map<Long, String> productNames = nameAssembler.getProductNameMap(productIds);
            itemVOs.forEach(vo -> vo.setProductName(productNames.get(vo.getProductId())));
            // INV-17：无金额权限时金额字段置空（打印数据金额列不渲染）
            if (!securityFrameworkService.hasPermission(PERM_QUERY_AMOUNT)) {
                resp.setTotalAmount(null);
                itemVOs.forEach(vo -> {
                    vo.setUnitPrice(null);
                    vo.setAmount(null);
                });
            }
        }
        return success(resp);
    }

    @GetMapping("/page")
    @Operation(summary = "获得发货单分页")
    @PreAuthorize("@ss.hasPermission('fruit:sales-delivery:query')")
    public CommonResult<PageResult<SalesDeliveryRespVO>> getDeliveryPage(@Valid SalesDeliveryPageReqVO pageReqVO) {
        PageResult<SalesDeliveryDO> pageResult = deliveryService.getDeliveryPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, SalesDeliveryRespVO.class));
    }

    @GetMapping("/candidate-batches")
    @Operation(summary = "获得发货 FIFO 候选批次（按订单产品聚合，入库时间升序）")
    @PreAuthorize("@ss.hasPermission('fruit:sales-delivery:query')")
    public CommonResult<List<SalesDeliveryCandidateBatchRespVO>> getCandidateBatches(
            @Valid SalesDeliveryCandidateBatchReqVO reqVO) {
        return success(deliveryService.getCandidateBatches(reqVO));
    }

    @PostMapping("/confirm")
    @Operation(summary = "确认发货单（条件 UPDATE 乐观并发，扣库存+生成应收+防超发）")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('fruit:sales-delivery:confirm')")
    public CommonResult<Boolean> confirmDelivery(@RequestParam("id") Long id) {
        deliveryService.confirmDelivery(id);
        return success(true);
    }

    @PostMapping("/cancel")
    @Operation(summary = "反确认发货单（仅已确认可反确认，冲回库存+应收调整）")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('fruit:sales-delivery:cancel')")
    public CommonResult<Boolean> cancelDelivery(@RequestParam("id") Long id,
            @RequestParam(value = "cancelReason", required = false) String cancelReason) {
        deliveryService.cancelDelivery(id, cancelReason);
        return success(true);
    }

}
