package cn.iocoder.yudao.module.fruit.controller.admin.inventory;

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

import cn.iocoder.yudao.module.fruit.controller.admin.inventory.vo.outbound.*;
import cn.iocoder.yudao.module.fruit.dal.dataobject.inventory.outbound.ProductOutboundDO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.inventory.outbound.ProductOutboundItemDO;
import cn.iocoder.yudao.module.fruit.dal.mysql.inventory.outbound.ProductOutboundItemMapper;
import cn.iocoder.yudao.module.fruit.service.inventory.ProductOutboundService;
import cn.iocoder.yudao.module.fruit.util.BasicDataNameAssembler;

@Tag(name = "管理后台 - 成品出库单")
@RestController
@RequestMapping("/fruit/product-outbound")
@Validated
public class ProductOutboundController {

    @Resource
    private ProductOutboundService outboundService;
    @Resource
    private ProductOutboundItemMapper itemMapper;
    @Resource
    private BasicDataNameAssembler nameAssembler;

    @PostMapping("/create")
    @Operation(summary = "创建成品出库单（草稿）")
    @PreAuthorize("@ss.hasPermission('fruit:product-outbound:create')")
    public CommonResult<Long> createOutbound(@Valid @RequestBody ProductOutboundSaveReqVO createReqVO) {
        return success(outboundService.createOutbound(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新成品出库单（仅草稿可改）")
    @PreAuthorize("@ss.hasPermission('fruit:product-outbound:update')")
    public CommonResult<Boolean> updateOutbound(@Valid @RequestBody ProductOutboundSaveReqVO updateReqVO) {
        outboundService.updateOutbound(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除成品出库单（仅草稿可删）")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('fruit:product-outbound:delete')")
    public CommonResult<Boolean> deleteOutbound(@RequestParam("id") Long id) {
        outboundService.deleteOutbound(id);
        return success(true);
    }

    @DeleteMapping("/delete-list")
    @Parameter(name = "ids", description = "编号", required = true)
    @Operation(summary = "批量删除成品出库单")
    @PreAuthorize("@ss.hasPermission('fruit:product-outbound:delete')")
    public CommonResult<Boolean> deleteOutboundList(@RequestParam("ids") List<Long> ids) {
        outboundService.deleteOutboundList(ids);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得成品出库单（含明细）")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('fruit:product-outbound:query')")
    public CommonResult<ProductOutboundRespVO> getOutbound(@RequestParam("id") Long id) {
        ProductOutboundDO outbound = outboundService.getOutbound(id);
        ProductOutboundRespVO resp = BeanUtils.toBean(outbound, ProductOutboundRespVO.class);
        if (outbound != null) {
            List<ProductOutboundItemDO> items = itemMapper.selectListByOutboundId(id);
            List<ProductOutboundItemRespVO> itemVOs = BeanUtils.toBean(items, ProductOutboundItemRespVO.class);
            resp.setItems(itemVOs);
            // 打印展示名称装配（仓库 + 明细产品）
            if (outbound.getWarehouseId() != null) {
                resp.setWarehouseName(nameAssembler.getWarehouseNameMap(
                        java.util.Collections.singleton(outbound.getWarehouseId())).get(outbound.getWarehouseId()));
            }
            Set<Long> productIds = itemVOs.stream().map(ProductOutboundItemRespVO::getProductId)
                    .collect(java.util.stream.Collectors.toSet());
            Map<Long, String> productNames = nameAssembler.getProductNameMap(productIds);
            itemVOs.forEach(vo -> vo.setProductName(productNames.get(vo.getProductId())));
        }
        return success(resp);
    }

    @GetMapping("/page")
    @Operation(summary = "获得成品出库单分页")
    @PreAuthorize("@ss.hasPermission('fruit:product-outbound:query')")
    public CommonResult<PageResult<ProductOutboundRespVO>> getOutboundPage(@Valid ProductOutboundPageReqVO pageReqVO) {
        PageResult<ProductOutboundDO> pageResult = outboundService.getOutboundPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, ProductOutboundRespVO.class));
    }

    @GetMapping("/candidate-batches")
    @Operation(summary = "获得 FIFO 候选批次（按产品入库时间升序，返回可用批次+余额，D25）")
    @PreAuthorize("@ss.hasPermission('fruit:product-outbound:query')")
    public CommonResult<List<ProductOutboundCandidateBatchRespVO>> getCandidateBatches(
            @Valid ProductOutboundCandidateBatchReqVO reqVO) {
        return success(outboundService.getCandidateBatches(reqVO));
    }

    @PostMapping("/confirm")
    @Operation(summary = "确认成品出库单（条件 UPDATE 乐观并发，FIFO 解析批次，事务写出库流水+余额+行锁防负库存）")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('fruit:product-outbound:confirm')")
    public CommonResult<Boolean> confirmOutbound(@RequestParam("id") Long id) {
        outboundService.confirmOutbound(id);
        return success(true);
    }

    @PostMapping("/cancel")
    @Operation(summary = "反确认成品出库单（仅已确认可反确认，ADJUST 正数冲回余额）")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('fruit:product-outbound:cancel')")
    public CommonResult<Boolean> cancelOutbound(@RequestParam("id") Long id,
            @RequestParam(value = "cancelReason", required = false) String cancelReason) {
        outboundService.cancelOutbound(id, cancelReason);
        return success(true);
    }

}
