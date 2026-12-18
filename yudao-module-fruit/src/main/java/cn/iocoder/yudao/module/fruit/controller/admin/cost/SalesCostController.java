package cn.iocoder.yudao.module.fruit.controller.admin.cost;

import org.springframework.web.bind.annotation.*;
import javax.annotation.Resource;
import javax.validation.Valid;
import org.springframework.validation.annotation.Validated;
import org.springframework.security.access.prepost.PreAuthorize;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.fruit.controller.admin.cost.vo.FruitSalesCostDetailPageReqVO;
import cn.iocoder.yudao.module.fruit.controller.admin.cost.vo.FruitSalesCostDetailRespVO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.cost.FruitSalesCostDetailDO;
import cn.iocoder.yudao.module.fruit.service.cost.SalesCostService;

import java.util.stream.Collectors;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - 销售成本")
@RestController
@RequestMapping("/fruit/sales-cost")
@Validated
public class SalesCostController {

    @Resource
    private SalesCostService salesCostService;

    @GetMapping("/page")
    @Operation(summary = "获得销售成本快照分页（按发货单/批次/产品/核算状态筛选）")
    @PreAuthorize("@ss.hasPermission('fruit:sales-cost:query')")
    public CommonResult<PageResult<FruitSalesCostDetailRespVO>> getSalesCostPage(
            @Valid FruitSalesCostDetailPageReqVO pageReqVO) {
        PageResult<FruitSalesCostDetailDO> page = salesCostService.getSalesCostPage(pageReqVO);
        return success(new PageResult<>(page.getList().stream().map(this::convert).collect(Collectors.toList()), page.getTotal()));
    }

    private FruitSalesCostDetailRespVO convert(FruitSalesCostDetailDO bean) {
        FruitSalesCostDetailRespVO vo = new FruitSalesCostDetailRespVO();
        vo.setId(bean.getId());
        vo.setDeliveryId(bean.getDeliveryId());
        vo.setDeliveryItemId(bean.getDeliveryItemId());
        vo.setBatchId(bean.getBatchId());
        vo.setProductId(bean.getProductId());
        vo.setSoldWeight(bean.getSoldWeight());
        vo.setUnitCost(bean.getUnitCost());
        vo.setCostAmount(bean.getCostAmount());
        vo.setCalcStatus(bean.getCalcStatus());
        vo.setRecalcTime(bean.getRecalcTime());
        return vo;
    }

}
