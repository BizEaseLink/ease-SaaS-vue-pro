package cn.iocoder.yudao.module.fruit.controller.admin.record;

import org.springframework.web.bind.annotation.*;
import javax.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.security.access.prepost.PreAuthorize;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;

import javax.validation.Valid;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

import cn.iocoder.yudao.module.fruit.controller.admin.record.vo.ProductionLaborDetailPageReqVO;
import cn.iocoder.yudao.module.fruit.controller.admin.record.vo.ProductionLaborDetailRespVO;
import cn.iocoder.yudao.module.fruit.controller.admin.record.vo.ProductionLaborDetailSummaryRespVO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.record.ProductionLaborDetailDO;
import cn.iocoder.yudao.module.fruit.service.record.ProductionLaborDetailService;

import java.util.List;

@Tag(name = "管理后台 - 生产计件明细")
@RestController
@RequestMapping("/fruit/production-labor-detail")
@Validated
public class ProductionLaborDetailController {

    @Resource
    private ProductionLaborDetailService laborDetailService;

    @GetMapping("/page")
    @Operation(summary = "获得生产计件明细分页")
    @PreAuthorize("@ss.hasPermission('fruit:production-labor-detail:query')")
    public CommonResult<PageResult<ProductionLaborDetailRespVO>> getLaborDetailPage(
            @Valid ProductionLaborDetailPageReqVO pageReqVO) {
        PageResult<ProductionLaborDetailDO> pageResult = laborDetailService.getLaborDetailPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, ProductionLaborDetailRespVO.class));
    }

    @GetMapping("/summary")
    @Operation(summary = "获得生产计件明细汇总（按员工/品种/工序/日期分组）")
    @Parameter(name = "employeeId", description = "员工编号（可选）")
    @Parameter(name = "processTypeId", description = "工序编号（可选）")
    @Parameter(name = "settlementStatus", description = "结算状态（可选）")
    @PreAuthorize("@ss.hasPermission('fruit:production-labor-detail:query')")
    public CommonResult<List<ProductionLaborDetailSummaryRespVO>> getLaborDetailSummary(
            @RequestParam(value = "employeeId", required = false) Long employeeId,
            @RequestParam(value = "processTypeId", required = false) Long processTypeId,
            @RequestParam(value = "settlementStatus", required = false) String settlementStatus) {
        return success(laborDetailService.getLaborDetailSummary(employeeId, processTypeId, settlementStatus));
    }

}
