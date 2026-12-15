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
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.security.core.service.SecurityFrameworkService;
import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

import cn.iocoder.yudao.module.fruit.controller.admin.payroll.vo.*;
import cn.iocoder.yudao.module.fruit.dal.dataobject.payroll.FruitPayrollDO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.payroll.FruitPayrollDeductionDO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.payroll.FruitPayrollDetailDO;
import cn.iocoder.yudao.module.fruit.service.payroll.FruitPayrollService;
import cn.iocoder.yudao.module.fruit.util.BasicDataNameAssembler;

@Tag(name = "管理后台 - 工资结算单")
@RestController
@RequestMapping("/fruit/payroll")
@Validated
public class FruitPayrollController {

    private static final String PERM_QUERY_AMOUNT = "fruit:payroll:query-amount";

    @Resource
    private FruitPayrollService payrollService;
    @Resource
    private BasicDataNameAssembler nameAssembler;
    @Resource
    private SecurityFrameworkService securityFrameworkService;

    @GetMapping("/page")
    @Operation(summary = "获得工资结算单分页（不含金额，金额见 page-amount）")
    @PreAuthorize("@ss.hasPermission('fruit:payroll:query')")
    public CommonResult<PageResult<FruitPayrollRespVO>> getPayrollPage(@Valid FruitPayrollPageReqVO pageReqVO) {
        PageResult<FruitPayrollDO> pageResult = payrollService.getPayrollPage(pageReqVO);
        PageResult<FruitPayrollRespVO> result = BeanUtils.toBean(pageResult, FruitPayrollRespVO.class);
        stripAmounts(result.getList());
        return success(result);
    }

    @GetMapping("/page-amount")
    @Operation(summary = "获得工资结算单分页（含金额）")
    @PreAuthorize("@ss.hasPermission('fruit:payroll:query-amount')")
    public CommonResult<PageResult<FruitPayrollRespVO>> getPayrollPageAmount(@Valid FruitPayrollPageReqVO pageReqVO) {
        PageResult<FruitPayrollDO> pageResult = payrollService.getPayrollPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, FruitPayrollRespVO.class));
    }

    @GetMapping("/get")
    @Operation(summary = "获得工资结算单详情（不含金额，金额见 detail-amount）")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('fruit:payroll:query')")
    public CommonResult<FruitPayrollRespVO> getPayroll(@RequestParam("id") Long id) {
        FruitPayrollDO payroll = payrollService.getPayroll(id);
        FruitPayrollRespVO vo = BeanUtils.toBean(payroll, FruitPayrollRespVO.class);
        stripAmounts(vo);
        return success(vo);
    }

    @GetMapping("/detail-amount")
    @Operation(summary = "获得工资结算单详情（含金额）")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('fruit:payroll:query-amount')")
    public CommonResult<FruitPayrollRespVO> getPayrollAmount(@RequestParam("id") Long id) {
        FruitPayrollDO payroll = payrollService.getPayroll(id);
        return success(BeanUtils.toBean(payroll, FruitPayrollRespVO.class));
    }

    @GetMapping("/details")
    @Operation(summary = "获得结算明细快照列表（无 query-amount 权限时金额置空，INV-17）")
    @Parameter(name = "payrollId", description = "结算单编号", required = true)
    @PreAuthorize("@ss.hasPermission('fruit:payroll:query')")
    public CommonResult<List<FruitPayrollDetailRespVO>> getPayrollDetails(@RequestParam("payrollId") Long payrollId) {
        List<FruitPayrollDetailDO> details = payrollService.getPayrollDetails(payrollId);
        List<FruitPayrollDetailRespVO> list = BeanUtils.toBean(details, FruitPayrollDetailRespVO.class);
        fillDetailNames(list);
        stripDetailAmountsIfNoAmountPerm(list);
        return success(list);
    }

    @GetMapping("/deductions")
    @Operation(summary = "获得扣款/补助列表（无 query-amount 权限时金额置空，INV-17）")
    @Parameter(name = "payrollId", description = "结算单编号", required = true)
    @PreAuthorize("@ss.hasPermission('fruit:payroll:query')")
    public CommonResult<List<FruitPayrollDeductionRespVO>> getPayrollDeductions(@RequestParam("payrollId") Long payrollId) {
        List<FruitPayrollDeductionDO> deductions = payrollService.getPayrollDeductions(payrollId);
        List<FruitPayrollDeductionRespVO> list = BeanUtils.toBean(deductions, FruitPayrollDeductionRespVO.class);
        stripDeductionAmountsIfNoAmountPerm(list);
        return success(list);
    }

    @PostMapping("/preview")
    @Operation(summary = "预览：按区间带出 UNSETTLED 计件明细（不锁定；无 query-amount 权限时金额置空，INV-17）")
    @PreAuthorize("@ss.hasPermission('fruit:payroll:query')")
    public CommonResult<List<FruitPayrollPreviewRespVO>> previewPayroll(@Valid @RequestBody FruitPayrollPreviewReqVO previewReqVO) {
        List<FruitPayrollPreviewRespVO> list = payrollService.previewPayroll(previewReqVO);
        fillPreviewNames(list);
        stripPreviewAmountsIfNoAmountPerm(list);
        return success(list);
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

    // ==================== 内部方法 ====================

    /**
     * 金额字段置空（INV-17：无 query-amount 权限的 /page、/get 端点不返回金额，防越权读取）
     */
    private void stripAmounts(FruitPayrollRespVO vo) {
        if (vo == null) {
            return;
        }
        vo.setTotalAmount(null);
        vo.setDeductionAmount(null);
        vo.setSubsidyAmount(null);
        vo.setNetAmount(null);
    }

    private void stripAmounts(List<FruitPayrollRespVO> list) {
        if (list != null) {
            list.forEach(this::stripAmounts);
        }
    }

    // ==================== INV-17：无 query-amount 权限时，明细/扣款/预览端点金额置空 ====================

    private void stripDetailAmountsIfNoAmountPerm(List<FruitPayrollDetailRespVO> list) {
        if (list == null || list.isEmpty() || hasAmountPerm()) {
            return;
        }
        list.forEach(vo -> {
            vo.setAmount(null);
            vo.setUnitPrice(null);
        });
    }

    private void stripDeductionAmountsIfNoAmountPerm(List<FruitPayrollDeductionRespVO> list) {
        if (list == null || list.isEmpty() || hasAmountPerm()) {
            return;
        }
        list.forEach(vo -> vo.setAmount(null));
    }

    private void stripPreviewAmountsIfNoAmountPerm(List<FruitPayrollPreviewRespVO> list) {
        if (list == null || list.isEmpty() || hasAmountPerm()) {
            return;
        }
        list.forEach(vo -> {
            vo.setAmount(null);
            vo.setUnitPrice(null);
        });
    }

    private boolean hasAmountPerm() {
        return securityFrameworkService.hasPermission(PERM_QUERY_AMOUNT);
    }

    private void fillPreviewNames(List<FruitPayrollPreviewRespVO> list) {
        if (list == null || list.isEmpty()) {
            return;
        }
        Set<Long> employeeIds = list.stream().map(FruitPayrollPreviewRespVO::getEmployeeId).collect(Collectors.toSet());
        Set<Long> fruitIds = list.stream().map(FruitPayrollPreviewRespVO::getFruitTypeId).collect(Collectors.toSet());
        Set<Long> processIds = list.stream().map(FruitPayrollPreviewRespVO::getProcessTypeId).collect(Collectors.toSet());
        Map<Long, String> employeeNames = nameAssembler.getEmployeeNameMap(employeeIds);
        Map<Long, String> fruitNames = nameAssembler.getFruitTypeNameMap(fruitIds);
        Map<Long, String> processNames = nameAssembler.getProcessTypeNameMap(processIds);
        for (FruitPayrollPreviewRespVO vo : list) {
            vo.setEmployeeName(employeeNames.get(vo.getEmployeeId()));
            vo.setFruitTypeName(fruitNames.get(vo.getFruitTypeId()));
            vo.setProcessTypeName(processNames.get(vo.getProcessTypeId()));
        }
    }

    private void fillDetailNames(List<FruitPayrollDetailRespVO> list) {
        if (list == null || list.isEmpty()) {
            return;
        }
        Set<Long> employeeIds = list.stream().map(FruitPayrollDetailRespVO::getEmployeeId).collect(Collectors.toSet());
        Set<Long> fruitIds = list.stream().map(FruitPayrollDetailRespVO::getFruitTypeId).collect(Collectors.toSet());
        Set<Long> processIds = list.stream().map(FruitPayrollDetailRespVO::getProcessTypeId).collect(Collectors.toSet());
        Map<Long, String> employeeNames = nameAssembler.getEmployeeNameMap(employeeIds);
        Map<Long, String> fruitNames = nameAssembler.getFruitTypeNameMap(fruitIds);
        Map<Long, String> processNames = nameAssembler.getProcessTypeNameMap(processIds);
        for (FruitPayrollDetailRespVO vo : list) {
            vo.setEmployeeName(employeeNames.get(vo.getEmployeeId()));
            vo.setFruitTypeName(fruitNames.get(vo.getFruitTypeId()));
            vo.setProcessTypeName(processNames.get(vo.getProcessTypeId()));
        }
    }

}
