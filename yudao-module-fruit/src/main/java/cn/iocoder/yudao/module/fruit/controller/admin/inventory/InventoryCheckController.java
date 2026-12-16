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

import cn.iocoder.yudao.module.fruit.controller.admin.inventory.vo.check.*;
import cn.iocoder.yudao.module.fruit.dal.dataobject.inventory.check.InventoryCheckDO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.inventory.check.InventoryCheckItemDO;
import cn.iocoder.yudao.module.fruit.dal.mysql.inventory.check.InventoryCheckItemMapper;
import cn.iocoder.yudao.module.fruit.service.inventory.InventoryCheckService;

@Tag(name = "管理后台 - 库存盘点单")
@RestController
@RequestMapping("/fruit/inventory-check")
@Validated
public class InventoryCheckController {

    @Resource
    private InventoryCheckService checkService;
    @Resource
    private InventoryCheckItemMapper itemMapper;

    @PostMapping("/create")
    @Operation(summary = "创建库存盘点单（草稿）")
    @PreAuthorize("@ss.hasPermission('fruit:inventory-check:create')")
    public CommonResult<Long> createCheck(@Valid @RequestBody InventoryCheckSaveReqVO createReqVO) {
        return success(checkService.createCheck(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新库存盘点单（仅草稿可改）")
    @PreAuthorize("@ss.hasPermission('fruit:inventory-check:update')")
    public CommonResult<Boolean> updateCheck(@Valid @RequestBody InventoryCheckSaveReqVO updateReqVO) {
        checkService.updateCheck(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除库存盘点单（仅草稿可删）")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('fruit:inventory-check:delete')")
    public CommonResult<Boolean> deleteCheck(@RequestParam("id") Long id) {
        checkService.deleteCheck(id);
        return success(true);
    }

    @DeleteMapping("/delete-list")
    @Parameter(name = "ids", description = "编号", required = true)
    @Operation(summary = "批量删除库存盘点单")
    @PreAuthorize("@ss.hasPermission('fruit:inventory-check:delete')")
    public CommonResult<Boolean> deleteCheckList(@RequestParam("ids") List<Long> ids) {
        checkService.deleteCheckList(ids);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得库存盘点单（含明细）")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('fruit:inventory-check:query')")
    public CommonResult<InventoryCheckRespVO> getCheck(@RequestParam("id") Long id) {
        InventoryCheckDO check = checkService.getCheck(id);
        InventoryCheckRespVO resp = BeanUtils.toBean(check, InventoryCheckRespVO.class);
        if (check != null) {
            List<InventoryCheckItemDO> items = itemMapper.selectListByCheckId(id);
            resp.setItems(BeanUtils.toBean(items, InventoryCheckItemRespVO.class));
        }
        return success(resp);
    }

    @GetMapping("/page")
    @Operation(summary = "获得库存盘点单分页")
    @PreAuthorize("@ss.hasPermission('fruit:inventory-check:query')")
    public CommonResult<PageResult<InventoryCheckRespVO>> getCheckPage(@Valid InventoryCheckPageReqVO pageReqVO) {
        PageResult<InventoryCheckDO> pageResult = checkService.getCheckPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, InventoryCheckRespVO.class));
    }

    @PostMapping("/confirm")
    @Operation(summary = "确认库存盘点单（条件 UPDATE 乐观并发，快照系统账面 + 差异 ADJUST 调整，INV-9）")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('fruit:inventory-check:confirm')")
    public CommonResult<Boolean> confirmCheck(@RequestParam("id") Long id) {
        checkService.confirmCheck(id);
        return success(true);
    }

    @PostMapping("/cancel")
    @Operation(summary = "反确认库存盘点单（仅已确认可反确认，同事务 ADJUST 冲回）")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('fruit:inventory-check:cancel')")
    public CommonResult<Boolean> cancelCheck(@RequestParam("id") Long id,
            @RequestParam(value = "cancelReason", required = false) String cancelReason) {
        checkService.cancelCheck(id, cancelReason);
        return success(true);
    }

}
