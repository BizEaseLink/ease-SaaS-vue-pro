package cn.iocoder.yudao.module.fruit.controller.admin.payroll;

import org.springframework.web.bind.annotation.*;
import javax.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.security.access.prepost.PreAuthorize;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;

import javax.validation.Valid;

import java.util.List;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

import cn.iocoder.yudao.module.fruit.controller.admin.payroll.vo.*;
import cn.iocoder.yudao.module.fruit.dal.dataobject.payroll.FruitPayrollAdjustmentDO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.payroll.FruitPayrollAdjustmentItemDO;
import cn.iocoder.yudao.module.fruit.service.payroll.FruitPayrollAdjustmentService;

@Tag(name = "管理后台 - 工资调整单")
@RestController
@RequestMapping("/fruit/payroll-adjustment")
@Validated
public class FruitPayrollAdjustmentController {

    @Resource
    private FruitPayrollAdjustmentService adjustmentService;

    @GetMapping("/page")
    @Operation(summary = "获得工资调整单分页")
    @PreAuthorize("@ss.hasPermission('fruit:payroll-adjustment:query')")
    public CommonResult<PageResult<FruitPayrollAdjustmentRespVO>> getAdjustmentPage(@Valid FruitPayrollAdjustmentPageReqVO pageReqVO) {
        PageResult<FruitPayrollAdjustmentDO> pageResult = adjustmentService.getAdjustmentPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, FruitPayrollAdjustmentRespVO.class));
    }

    @PostMapping("/create")
    @Operation(summary = "创建工资调整单（补差/冲销）")
    @PreAuthorize("@ss.hasPermission('fruit:payroll-adjustment:create')")
    public CommonResult<Long> createAdjustment(@Valid @RequestBody FruitPayrollAdjustmentSaveReqVO createReqVO) {
        return success(adjustmentService.createAdjustment(createReqVO));
    }

    @GetMapping("/list-by-payroll")
    @Operation(summary = "获得某结算单下的全部补差明细（工资条展示用）")
    @PreAuthorize("@ss.hasPermission('fruit:payroll-adjustment:query')")
    public CommonResult<List<FruitPayrollAdjustmentItemRespVO>> getAdjustmentItemsByPayroll(@RequestParam("payrollId") Long payrollId) {
        List<FruitPayrollAdjustmentItemDO> items = adjustmentService.getAdjustmentItemsByPayroll(payrollId);
        return success(BeanUtils.toBean(items, FruitPayrollAdjustmentItemRespVO.class));
    }

}
