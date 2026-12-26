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

import cn.iocoder.yudao.module.fruit.controller.admin.inventory.vo.inbound.*;
import cn.iocoder.yudao.module.fruit.dal.dataobject.inventory.inbound.ProductInboundDO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.inventory.inbound.ProductInboundItemDO;
import cn.iocoder.yudao.module.fruit.dal.mysql.inventory.inbound.ProductInboundItemMapper;
import cn.iocoder.yudao.module.fruit.service.inventory.ProductInboundService;
import cn.iocoder.yudao.module.fruit.util.BasicDataNameAssembler;

@Tag(name = "管理后台 - 成品入库单")
@RestController
@RequestMapping("/fruit/product-inbound")
@Validated
public class ProductInboundController {

    @Resource
    private ProductInboundService inboundService;
    @Resource
    private ProductInboundItemMapper itemMapper;
    @Resource
    private BasicDataNameAssembler nameAssembler;

    @PostMapping("/create")
    @Operation(summary = "创建成品入库单（草稿）")
    @PreAuthorize("@ss.hasPermission('fruit:product-inbound:create')")
    public CommonResult<Long> createInbound(@Valid @RequestBody ProductInboundSaveReqVO createReqVO) {
        return success(inboundService.createInbound(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新成品入库单（仅草稿可改）")
    @PreAuthorize("@ss.hasPermission('fruit:product-inbound:update')")
    public CommonResult<Boolean> updateInbound(@Valid @RequestBody ProductInboundSaveReqVO updateReqVO) {
        inboundService.updateInbound(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除成品入库单（仅草稿可删）")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('fruit:product-inbound:delete')")
    public CommonResult<Boolean> deleteInbound(@RequestParam("id") Long id) {
        inboundService.deleteInbound(id);
        return success(true);
    }

    @DeleteMapping("/delete-list")
    @Parameter(name = "ids", description = "编号", required = true)
    @Operation(summary = "批量删除成品入库单")
    @PreAuthorize("@ss.hasPermission('fruit:product-inbound:delete')")
    public CommonResult<Boolean> deleteInboundList(@RequestParam("ids") List<Long> ids) {
        inboundService.deleteInboundList(ids);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得成品入库单（含明细）")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('fruit:product-inbound:query')")
    public CommonResult<ProductInboundRespVO> getInbound(@RequestParam("id") Long id) {
        ProductInboundDO inbound = inboundService.getInbound(id);
        ProductInboundRespVO resp = BeanUtils.toBean(inbound, ProductInboundRespVO.class);
        if (inbound != null) {
            List<ProductInboundItemDO> items = itemMapper.selectListByInboundId(id);
            List<ProductInboundItemRespVO> itemVOs = BeanUtils.toBean(items, ProductInboundItemRespVO.class);
            resp.setItems(itemVOs);
            // 打印展示名称装配（仓库 + 明细产品）
            if (inbound.getWarehouseId() != null) {
                resp.setWarehouseName(nameAssembler.getWarehouseNameMap(
                        java.util.Collections.singleton(inbound.getWarehouseId())).get(inbound.getWarehouseId()));
            }
            Set<Long> productIds = itemVOs.stream().map(ProductInboundItemRespVO::getProductId)
                    .collect(java.util.stream.Collectors.toSet());
            Map<Long, String> productNames = nameAssembler.getProductNameMap(productIds);
            itemVOs.forEach(vo -> vo.setProductName(productNames.get(vo.getProductId())));
        }
        return success(resp);
    }

    @GetMapping("/page")
    @Operation(summary = "获得成品入库单分页")
    @PreAuthorize("@ss.hasPermission('fruit:product-inbound:query')")
    public CommonResult<PageResult<ProductInboundRespVO>> getInboundPage(@Valid ProductInboundPageReqVO pageReqVO) {
        PageResult<ProductInboundDO> pageResult = inboundService.getInboundPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, ProductInboundRespVO.class));
    }

    @PostMapping("/confirm")
    @Operation(summary = "确认成品入库单（条件 UPDATE 乐观并发，事务写成品入库流水+余额）")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('fruit:product-inbound:confirm')")
    public CommonResult<Boolean> confirmInbound(@RequestParam("id") Long id) {
        inboundService.confirmInbound(id);
        return success(true);
    }

    @PostMapping("/cancel")
    @Operation(summary = "反确认成品入库单（仅已确认可反确认，ADJUST 负数冲回余额）")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('fruit:product-inbound:cancel')")
    public CommonResult<Boolean> cancelInbound(@RequestParam("id") Long id,
            @RequestParam(value = "cancelReason", required = false) String cancelReason) {
        inboundService.cancelInbound(id, cancelReason);
        return success(true);
    }

}
