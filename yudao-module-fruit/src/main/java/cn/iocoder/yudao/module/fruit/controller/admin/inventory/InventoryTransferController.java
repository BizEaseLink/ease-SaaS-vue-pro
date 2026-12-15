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

import cn.iocoder.yudao.module.fruit.controller.admin.inventory.vo.transfer.*;
import cn.iocoder.yudao.module.fruit.dal.dataobject.inventory.transfer.InventoryTransferDO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.inventory.transfer.InventoryTransferItemDO;
import cn.iocoder.yudao.module.fruit.dal.mysql.inventory.transfer.InventoryTransferItemMapper;
import cn.iocoder.yudao.module.fruit.service.inventory.InventoryTransferService;

@Tag(name = "管理后台 - 库存调拨单")
@RestController
@RequestMapping("/fruit/inventory-transfer")
@Validated
public class InventoryTransferController {

    @Resource
    private InventoryTransferService transferService;
    @Resource
    private InventoryTransferItemMapper itemMapper;

    @PostMapping("/create")
    @Operation(summary = "创建库存调拨单（草稿）")
    @PreAuthorize("@ss.hasPermission('fruit:inventory-transfer:create')")
    public CommonResult<Long> createTransfer(@Valid @RequestBody InventoryTransferSaveReqVO createReqVO) {
        return success(transferService.createTransfer(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新库存调拨单（仅草稿可改）")
    @PreAuthorize("@ss.hasPermission('fruit:inventory-transfer:update')")
    public CommonResult<Boolean> updateTransfer(@Valid @RequestBody InventoryTransferSaveReqVO updateReqVO) {
        transferService.updateTransfer(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除库存调拨单（仅草稿可删）")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('fruit:inventory-transfer:delete')")
    public CommonResult<Boolean> deleteTransfer(@RequestParam("id") Long id) {
        transferService.deleteTransfer(id);
        return success(true);
    }

    @DeleteMapping("/delete-list")
    @Parameter(name = "ids", description = "编号", required = true)
    @Operation(summary = "批量删除库存调拨单")
    @PreAuthorize("@ss.hasPermission('fruit:inventory-transfer:delete')")
    public CommonResult<Boolean> deleteTransferList(@RequestParam("ids") List<Long> ids) {
        transferService.deleteTransferList(ids);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得库存调拨单（含明细）")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('fruit:inventory-transfer:query')")
    public CommonResult<InventoryTransferRespVO> getTransfer(@RequestParam("id") Long id) {
        InventoryTransferDO transfer = transferService.getTransfer(id);
        InventoryTransferRespVO resp = BeanUtils.toBean(transfer, InventoryTransferRespVO.class);
        if (transfer != null) {
            List<InventoryTransferItemDO> items = itemMapper.selectListByTransferId(id);
            resp.setItems(BeanUtils.toBean(items, InventoryTransferItemRespVO.class));
        }
        return success(resp);
    }

    @GetMapping("/page")
    @Operation(summary = "获得库存调拨单分页")
    @PreAuthorize("@ss.hasPermission('fruit:inventory-transfer:query')")
    public CommonResult<PageResult<InventoryTransferRespVO>> getTransferPage(@Valid InventoryTransferPageReqVO pageReqVO) {
        PageResult<InventoryTransferDO> pageResult = transferService.getTransferPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, InventoryTransferRespVO.class));
    }

    @PostMapping("/confirm")
    @Operation(summary = "确认库存调拨单（条件 UPDATE 乐观并发，同事务调出 TRANSFER_OUT + 调入 TRANSFER_IN，INV-7）")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('fruit:inventory-transfer:confirm')")
    public CommonResult<Boolean> confirmTransfer(@RequestParam("id") Long id) {
        transferService.confirmTransfer(id);
        return success(true);
    }

    @PostMapping("/cancel")
    @Operation(summary = "反确认库存调拨单（仅已确认可反确认，同事务 ADJUST 冲回）")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('fruit:inventory-transfer:cancel')")
    public CommonResult<Boolean> cancelTransfer(@RequestParam("id") Long id,
            @RequestParam(value = "cancelReason", required = false) String cancelReason) {
        transferService.cancelTransfer(id, cancelReason);
        return success(true);
    }

}
