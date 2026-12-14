package cn.iocoder.yudao.module.fruit.controller.admin.inventory;

import cn.hutool.core.collection.CollUtil;
import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.fruit.controller.admin.inventory.vo.InventoryBalancePageReqVO;
import cn.iocoder.yudao.module.fruit.controller.admin.inventory.vo.InventoryBalanceRespVO;
import cn.iocoder.yudao.module.fruit.controller.admin.inventory.vo.InventoryChangeReqVO;
import cn.iocoder.yudao.module.fruit.controller.admin.inventory.vo.InventoryTransactionPageReqVO;
import cn.iocoder.yudao.module.fruit.controller.admin.inventory.vo.InventoryTransactionRespVO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.inventory.InventoryBalanceDO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.inventory.InventoryTransactionDO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.location.WarehouseLocationDO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.warehouse.WarehouseDO;
import cn.iocoder.yudao.module.fruit.dal.mysql.location.WarehouseLocationMapper;
import cn.iocoder.yudao.module.fruit.dal.mysql.warehouse.WarehouseMapper;
import cn.iocoder.yudao.module.fruit.service.inventory.InventoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.*;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.stream.Collectors;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

/**
 * 管理后台 - 库存账本
 *
 * @author backend-dev
 */
@Tag(name = "管理后台 - 库存账本")
@RestController
@RequestMapping("/fruit/inventory")
@Validated
public class InventoryController {

    @Resource
    private InventoryService inventoryService;
    @Resource
    private WarehouseMapper warehouseMapper;
    @Resource
    private WarehouseLocationMapper warehouseLocationMapper;

    @GetMapping("/balance/page")
    @Operation(summary = "获得库存余额分页")
    @PreAuthorize("@ss.hasPermission('fruit:inventory:query')")
    public CommonResult<PageResult<InventoryBalanceRespVO>> getBalancePage(@Valid InventoryBalancePageReqVO pageReqVO) {
        PageResult<InventoryBalanceDO> pageResult = inventoryService.getBalancePage(pageReqVO);
        PageResult<InventoryBalanceRespVO> result = BeanUtils.toBean(pageResult, InventoryBalanceRespVO.class);
        fillWarehouseLocationNames(result.getList(),
                InventoryBalanceRespVO::getWarehouseId, InventoryBalanceRespVO::setWarehouseName,
                InventoryBalanceRespVO::getLocationId, InventoryBalanceRespVO::setLocationName);
        return success(result);
    }

    @GetMapping("/transaction/page")
    @Operation(summary = "获得库存流水分页")
    @PreAuthorize("@ss.hasPermission('fruit:inventory:query')")
    public CommonResult<PageResult<InventoryTransactionRespVO>> getTransactionPage(
            @Valid InventoryTransactionPageReqVO pageReqVO) {
        PageResult<InventoryTransactionDO> pageResult = inventoryService.getTransactionPage(pageReqVO);
        PageResult<InventoryTransactionRespVO> result = BeanUtils.toBean(pageResult, InventoryTransactionRespVO.class);
        fillWarehouseLocationNames(result.getList(),
                InventoryTransactionRespVO::getWarehouseId, InventoryTransactionRespVO::setWarehouseName,
                InventoryTransactionRespVO::getLocationId, InventoryTransactionRespVO::setLocationName);
        return success(result);
    }

    @PostMapping("/change")
    @Operation(summary = "库存变动（同事务写流水 + 更新余额，INV-5/6）")
    @PreAuthorize("@ss.hasPermission('fruit:inventory:change')")
    public CommonResult<InventoryBalanceRespVO> change(@Valid @RequestBody InventoryChangeReqVO reqVO) {
        InventoryBalanceDO balance = inventoryService.change(reqVO);
        return success(BeanUtils.toBean(balance, InventoryBalanceRespVO.class));
    }

    @PostMapping("/rebuild")
    @Operation(summary = "余额重建（由 Σ流水 重建全部余额，管理工具，建议低峰期执行）")
    @PreAuthorize("@ss.hasPermission('fruit:inventory:rebuild')")
    public CommonResult<Integer> rebuildBalance() {
        return success(inventoryService.rebuildBalance());
    }

    /**
     * 批量装配仓库/库位名称到列表项（0 哨兵跳过，避免无效查询）
     */
    private <T> void fillWarehouseLocationNames(List<T> list,
            Function<T, Long> warehouseIdGetter, BiConsumer<T, String> warehouseNameSetter,
            Function<T, Long> locationIdGetter, BiConsumer<T, String> locationNameSetter) {
        if (CollUtil.isEmpty(list)) {
            return;
        }
        Set<Long> warehouseIds = list.stream().map(warehouseIdGetter)
                .filter(id -> id != null && id != 0L).collect(Collectors.toSet());
        Set<Long> locationIds = list.stream().map(locationIdGetter)
                .filter(id -> id != null && id != 0L).collect(Collectors.toSet());
        Map<Long, String> warehouseNameMap = warehouseIds.isEmpty() ? Collections.emptyMap()
                : warehouseMapper.selectByIds(warehouseIds).stream()
                .collect(Collectors.toMap(WarehouseDO::getId, WarehouseDO::getName, (a, b) -> a));
        Map<Long, String> locationNameMap = locationIds.isEmpty() ? Collections.emptyMap()
                : warehouseLocationMapper.selectByIds(locationIds).stream()
                .collect(Collectors.toMap(WarehouseLocationDO::getId, WarehouseLocationDO::getName, (a, b) -> a));
        for (T vo : list) {
            warehouseNameSetter.accept(vo, warehouseNameMap.get(warehouseIdGetter.apply(vo)));
            locationNameSetter.accept(vo, locationNameMap.get(locationIdGetter.apply(vo)));
        }
    }

}
