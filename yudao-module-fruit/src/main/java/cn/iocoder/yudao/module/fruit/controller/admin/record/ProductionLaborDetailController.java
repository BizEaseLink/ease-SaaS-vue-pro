package cn.iocoder.yudao.module.fruit.controller.admin.record;

import org.springframework.web.bind.annotation.*;
import javax.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.security.access.prepost.PreAuthorize;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;

import javax.validation.Valid;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

import cn.iocoder.yudao.module.fruit.controller.admin.record.vo.ProductionLaborDetailPageReqVO;
import cn.iocoder.yudao.module.fruit.controller.admin.record.vo.ProductionLaborDetailRespVO;
import cn.iocoder.yudao.module.fruit.controller.admin.record.vo.ProductionLaborDetailSummaryRespVO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.record.ProductionLaborDetailDO;
import cn.iocoder.yudao.module.fruit.service.record.ProductionLaborDetailService;
import cn.iocoder.yudao.module.fruit.util.BasicDataNameAssembler;

@Tag(name = "管理后台 - 生产计件明细")
@RestController
@RequestMapping("/fruit/production-labor-detail")
@Validated
public class ProductionLaborDetailController {

    @Resource
    private ProductionLaborDetailService laborDetailService;
    @Resource
    private BasicDataNameAssembler nameAssembler;

    @GetMapping("/page")
    @Operation(summary = "获得生产计件明细分页")
    @PreAuthorize("@ss.hasPermission('fruit:production-labor-detail:query')")
    public CommonResult<PageResult<ProductionLaborDetailRespVO>> getLaborDetailPage(
            @Valid ProductionLaborDetailPageReqVO pageReqVO) {
        PageResult<ProductionLaborDetailDO> pageResult = laborDetailService.getLaborDetailPage(pageReqVO);
        PageResult<ProductionLaborDetailRespVO> result = BeanUtils.toBean(pageResult, ProductionLaborDetailRespVO.class);
        fillLaborDetailNames(result.getList());
        return success(result);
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
        List<ProductionLaborDetailSummaryRespVO> list =
                laborDetailService.getLaborDetailSummary(employeeId, processTypeId, settlementStatus);
        fillSummaryNames(list);
        return success(list);
    }

    private void fillLaborDetailNames(List<ProductionLaborDetailRespVO> list) {
        if (list == null || list.isEmpty()) {
            return;
        }
        Set<Long> employeeIds = list.stream().map(ProductionLaborDetailRespVO::getEmployeeId)
                .collect(Collectors.toSet());
        Set<Long> processIds = list.stream().map(ProductionLaborDetailRespVO::getProcessTypeId)
                .collect(Collectors.toSet());
        Map<Long, String> employeeNames = nameAssembler.getEmployeeNameMap(employeeIds);
        Map<Long, String> processNames = nameAssembler.getProcessTypeNameMap(processIds);
        for (ProductionLaborDetailRespVO vo : list) {
            vo.setEmployeeName(employeeNames.get(vo.getEmployeeId()));
            vo.setProcessTypeName(processNames.get(vo.getProcessTypeId()));
        }
    }

    private void fillSummaryNames(List<ProductionLaborDetailSummaryRespVO> list) {
        if (list == null || list.isEmpty()) {
            return;
        }
        Set<Long> employeeIds = list.stream().map(ProductionLaborDetailSummaryRespVO::getEmployeeId)
                .collect(Collectors.toSet());
        Set<Long> fruitIds = list.stream().map(ProductionLaborDetailSummaryRespVO::getFruitTypeId)
                .collect(Collectors.toSet());
        Set<Long> processIds = list.stream().map(ProductionLaborDetailSummaryRespVO::getProcessTypeId)
                .collect(Collectors.toSet());
        Map<Long, String> employeeNames = nameAssembler.getEmployeeNameMap(employeeIds);
        Map<Long, String> fruitNames = nameAssembler.getFruitTypeNameMap(fruitIds);
        Map<Long, String> processNames = nameAssembler.getProcessTypeNameMap(processIds);
        for (ProductionLaborDetailSummaryRespVO vo : list) {
            vo.setEmployeeName(employeeNames.get(vo.getEmployeeId()));
            vo.setFruitTypeName(fruitNames.get(vo.getFruitTypeId()));
            vo.setProcessTypeName(processNames.get(vo.getProcessTypeId()));
        }
    }

}
