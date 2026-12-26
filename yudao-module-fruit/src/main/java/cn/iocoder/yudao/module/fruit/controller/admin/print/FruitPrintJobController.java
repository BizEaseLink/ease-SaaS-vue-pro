package cn.iocoder.yudao.module.fruit.controller.admin.print;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.fruit.controller.admin.print.vo.*;
import cn.iocoder.yudao.module.fruit.service.print.FruitPrintJobService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.List;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

/**
 * 标签打印任务与记录快照（BE-8.3）
 */
@Tag(name = "管理后台 - 标签打印")
@RestController
@RequestMapping("/fruit/print")
@Validated
public class FruitPrintJobController {

    @Resource
    private FruitPrintJobService printJobService;

    @GetMapping("/job/page")
    @Operation(summary = "获得打印任务分页")
    @PreAuthorize("@ss.hasPermission('fruit:label-print:query')")
    public CommonResult<PageResult<FruitPrintJobRespVO>> pageJob(@Valid FruitPrintJobPageReqVO pageReqVO) {
        return success(printJobService.getPrintJobPage(pageReqVO));
    }

    @GetMapping("/job/get")
    @Operation(summary = "获得打印任务详情")
    @PreAuthorize("@ss.hasPermission('fruit:label-print:query')")
    public CommonResult<FruitPrintJobRespVO> getJob(@RequestParam("id") Long id) {
        return success(printJobService.getPrintJob(id));
    }

    @PostMapping("/job/create")
    @Operation(summary = "创建标签打印任务（冻结模板与数据快照）")
    @PreAuthorize("@ss.hasPermission('fruit:label-print:print')")
    public CommonResult<FruitPrintJobRespVO> createJob(@Valid @RequestBody FruitPrintJobCreateReqVO createReqVO) {
        return success(printJobService.createPrintJob(createReqVO));
    }

    @PostMapping("/job/batch-create")
    @Operation(summary = "批量创建标签打印任务")
    @PreAuthorize("@ss.hasPermission('fruit:label-print:print')")
    public CommonResult<List<FruitPrintJobRespVO>> batchCreateJob(@Valid @RequestBody FruitPrintJobBatchCreateReqVO batchReqVO) {
        return success(printJobService.batchCreatePrintJobs(batchReqVO));
    }

    @GetMapping("/record/page")
    @Operation(summary = "获得打印记录快照分页")
    @PreAuthorize("@ss.hasPermission('fruit:print-record:query')")
    public CommonResult<PageResult<FruitPrintRecordRespVO>> pageRecord(@Valid FruitPrintRecordPageReqVO pageReqVO) {
        return success(printJobService.getPrintRecordPage(pageReqVO));
    }

    @GetMapping("/record/get")
    @Operation(summary = "获得打印记录快照详情")
    @PreAuthorize("@ss.hasPermission('fruit:print-record:query')")
    public CommonResult<FruitPrintRecordRespVO> getRecord(@RequestParam("id") Long id) {
        return success(printJobService.getPrintRecord(id));
    }

}
