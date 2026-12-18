package cn.iocoder.yudao.module.fruit.controller.admin.cost;

import org.springframework.web.bind.annotation.*;
import javax.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.security.access.prepost.PreAuthorize;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Operation;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.module.fruit.controller.admin.cost.vo.BatchCostDetailRespVO;
import cn.iocoder.yudao.module.fruit.service.cost.BatchCostService;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - 批次成本")
@RestController
@RequestMapping("/fruit/batch-cost")
@Validated
public class BatchCostController {

    @Resource
    private BatchCostService batchCostService;

    @GetMapping("/detail")
    @Operation(summary = "获得批次成本明细（原料全额 + 计件已结算 + 单位成本分摊 + 待核算判断）")
    @Parameter(name = "batchId", description = "生产批次编号", required = true, example = "2048")
    @PreAuthorize("@ss.hasPermission('fruit:batch-cost:query')")
    public CommonResult<BatchCostDetailRespVO> getBatchCostDetail(@RequestParam("batchId") Long batchId) {
        return success(batchCostService.getBatchCostDetail(batchId));
    }

    @PostMapping("/calculate")
    @Operation(summary = "手动触发批次成本重算（写快照 + PENDING→ESTIMATED 级联重算销售成本）")
    @Parameter(name = "batchId", description = "生产批次编号", required = true, example = "2048")
    @PreAuthorize("@ss.hasPermission('fruit:batch-cost:calculate')")
    public CommonResult<BatchCostDetailRespVO> calculateBatchCost(@RequestParam("batchId") Long batchId) {
        return success(batchCostService.calculateBatchCost(batchId));
    }

}
