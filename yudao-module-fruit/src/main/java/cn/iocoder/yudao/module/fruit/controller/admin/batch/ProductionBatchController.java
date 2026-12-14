package cn.iocoder.yudao.module.fruit.controller.admin.batch;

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

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

import cn.iocoder.yudao.module.fruit.controller.admin.batch.vo.*;
import cn.iocoder.yudao.module.fruit.dal.dataobject.batch.ProductionBatchDO;
import cn.iocoder.yudao.module.fruit.service.batch.ProductionBatchService;

@Tag(name = "管理后台 - 生产批次")
@RestController
@RequestMapping("/fruit/production-batch")
@Validated
public class ProductionBatchController {

    @Resource
    private ProductionBatchService batchService;

    @PostMapping("/create")
    @Operation(summary = "创建生产批次")
    @PreAuthorize("@ss.hasPermission('fruit:production-batch:create')")
    public CommonResult<Long> createBatch(@Valid @RequestBody ProductionBatchSaveReqVO createReqVO) {
        return success(batchService.createBatch(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新生产批次")
    @PreAuthorize("@ss.hasPermission('fruit:production-batch:update')")
    public CommonResult<Boolean> updateBatch(@Valid @RequestBody ProductionBatchSaveReqVO updateReqVO) {
        batchService.updateBatch(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除生产批次")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('fruit:production-batch:delete')")
    public CommonResult<Boolean> deleteBatch(@RequestParam("id") Long id) {
        batchService.deleteBatch(id);
        return success(true);
    }

    @DeleteMapping("/delete-list")
    @Parameter(name = "ids", description = "编号", required = true)
    @Operation(summary = "批量删除生产批次")
    @PreAuthorize("@ss.hasPermission('fruit:production-batch:delete')")
    public CommonResult<Boolean> deleteBatchList(@RequestParam("ids") List<Long> ids) {
        batchService.deleteBatchList(ids);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得生产批次")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('fruit:production-batch:query')")
    public CommonResult<ProductionBatchRespVO> getBatch(@RequestParam("id") Long id) {
        ProductionBatchDO batch = batchService.getBatch(id);
        return success(BeanUtils.toBean(batch, ProductionBatchRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得生产批次分页")
    @PreAuthorize("@ss.hasPermission('fruit:production-batch:query')")
    public CommonResult<PageResult<ProductionBatchRespVO>> getBatchPage(@Valid ProductionBatchPageReqVO pageReqVO) {
        PageResult<ProductionBatchDO> pageResult = batchService.getBatchPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, ProductionBatchRespVO.class));
    }

    @GetMapping("/recommend")
    @Operation(summary = "推荐批次（2 自然日推荐，INV-12）")
    @Parameter(name = "fruitTypeId", description = "品种编号", required = true)
    @Parameter(name = "productionDate", description = "基准日（计划生产日期，可空，空则取当天）")
    @PreAuthorize("@ss.hasPermission('fruit:production-batch:query')")
    public CommonResult<ProductionBatchRecommendRespVO> recommendBatch(
            @RequestParam("fruitTypeId") Long fruitTypeId,
            @RequestParam(value = "productionDate", required = false) java.time.LocalDate productionDate) {
        return success(batchService.recommendBatch(fruitTypeId, productionDate));
    }

    @PostMapping("/close")
    @Operation(summary = "关闭生产批次")
    @PreAuthorize("@ss.hasPermission('fruit:production-batch:update')")
    public CommonResult<Boolean> closeBatch(@Valid @RequestBody ProductionBatchCloseReqVO reqVO) {
        batchService.closeBatch(reqVO);
        return success(true);
    }

    @PostMapping("/reopen")
    @Operation(summary = "重开生产批次")
    @PreAuthorize("@ss.hasPermission('fruit:production-batch:update')")
    public CommonResult<Boolean> reopenBatch(@Valid @RequestBody ProductionBatchReopenReqVO reqVO) {
        batchService.reopenBatch(reqVO);
        return success(true);
    }

    @GetMapping("/statistics")
    @Operation(summary = "批次统计（累计量与损耗，D18）")
    @Parameter(name = "batchId", description = "批次编号", required = true)
    @PreAuthorize("@ss.hasPermission('fruit:production-batch:query')")
    public CommonResult<ProductionBatchStatisticsRespVO> getBatchStatistics(@RequestParam("batchId") Long batchId) {
        return success(batchService.getBatchStatistics(batchId));
    }

}
