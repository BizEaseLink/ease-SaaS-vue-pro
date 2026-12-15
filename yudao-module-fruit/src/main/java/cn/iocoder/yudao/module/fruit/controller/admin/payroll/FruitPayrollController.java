package cn.iocoder.yudao.module.fruit.controller.admin.payroll;

import org.springframework.web.bind.annotation.*;
import javax.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.security.access.prepost.PreAuthorize;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

import cn.iocoder.yudao.module.fruit.controller.admin.payroll.vo.*;
import cn.iocoder.yudao.module.fruit.dal.dataobject.payroll.FruitPayrollDO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.payroll.FruitPayrollDeductionDO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.payroll.FruitPayrollDetailDO;
import cn.iocoder.yudao.module.fruit.service.payroll.FruitPayrollService;

import java.util.List;

@Tag(name = "管理后台 - 工资结算单")
@RestController
@RequestMapping("/fruit/payroll")
@Validated
public class FruitPayrollController {

    @Resource
    private FruitPayrollService payrollService;

    @GetMapping("/page")
    @Operation(summary = "获得工资结算单分页")
    @PreAuthorize("@ss.hasPermission('fruit:payroll:query')")
    public CommonResult<PageResult<FruitPayrollRespVO>> getPayrollPage(@Valid FruitPayrollPageReqVO pageReqVO) {
        PageResult<FruitPayrollDO> pageResult = payrollService.getPayrollPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, FruitPayrollRespVO.class));
    }

    @GetMapping("/get")
    @Operation(summary = "获得工资结算单详情")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('fruit:payroll:query')")
    public CommonResult<FruitPayrollRespVO> getPayroll(@RequestParam("id") Long id) {
        FruitPayrollDO payroll = payrollService.getPayroll(id);
        return success(BeanUtils.toBean(payroll, FruitPayrollRespVO.class));
    }

    @GetMapping("/details")
    @Operation(summary = "获得结算明细快照列表")
    @Parameter(name = "payrollId", description = "结算单编号", required = true)
    @PreAuthorize("@ss.hasPermission('fruit:payroll:query')")
    public CommonResult<List<FruitPayrollDetailRespVO>> getPayrollDetails(@RequestParam("payrollId") Long payrollId) {
        List<FruitPayrollDetailDO> details = payrollService.getPayrollDetails(payrollId);
        return success(BeanUtils.toBean(details, FruitPayrollDetailRespVO.class));
    }

    @GetMapping("/deductions")
    @Operation(summary = "获得扣款/补助列表")
    @Parameter(name = "payrollId", description = "结算单编号", required = true)
    @PreAuthorize("@ss.hasPermission('fruit:payroll:query')")
    public CommonResult<List<FruitPayrollDeductionRespVO>> getPayrollDeductions(@RequestParam("payrollId") Long payrollId) {
        List<FruitPayrollDeductionDO> deductions = payrollService.getPayrollDeductions(payrollId);
        return success(BeanUtils.toBean(deductions, FruitPayrollDeductionRespVO.class));
    }

    @PostMapping("/preview")
    @Operation(summary = "预览：按区间带出 UNSETTLED 计件明细（不锁定）")
    @PreAuthorize("@ss.hasPermission('fruit:payroll:query')")
    public CommonResult<List<FruitPayrollPreviewRespVO>> previewPayroll(@Valid @RequestBody FruitPayrollPreviewReqVO previewReqVO) {
        return success(payrollService.previewPayroll(previewReqVO));
    }

    @PostMapping("/create")
    @Operation(summary = "创建工资结算单（草稿）")
    @PreAuthorize("@ss.hasPermission('fruit:payroll:create')")
    public CommonResult<Long> createPayroll(@Valid @RequestBody FruitPayrollSaveReqVO createReqVO) {
        return success(payrollService.createPayroll(createReqVO));
    }

    @PostMapping("/confirm")
    @Operation(summary = "确认工资结算单")
    @Parameter(name = "id", description = "结算单编号", required = true)
    @PreAuthorize("@ss.hasPermission('fruit:payroll:confirm')")
    public CommonResult<Boolean> confirmPayroll(@RequestParam("id") @NotNull(message = "编号不能为空") Long id) {
        payrollService.confirmPayroll(id);
        return success(true);
    }

    @PostMapping("/cancel")
    @Operation(summary = "反确认工资结算单")
    @Parameter(name = "id", description = "结算单编号", required = true)
    @PreAuthorize("@ss.hasPermission('fruit:payroll:cancel')")
    public CommonResult<Boolean> cancelPayroll(@RequestParam("id") @NotNull(message = "编号不能为空") Long id,
                                               @RequestParam(value = "cancelReason", required = false) String cancelReason) {
        payrollService.cancelPayroll(id, cancelReason);
        return success(true);
    }

}
