package cn.iocoder.yudao.module.fruit.controller.admin.employee;

import org.springframework.web.bind.annotation.*;
import javax.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.security.access.prepost.PreAuthorize;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Operation;

import javax.validation.constraints.*;
import javax.validation.*;
import javax.servlet.http.*;
import java.util.*;
import java.io.IOException;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

import cn.iocoder.yudao.framework.excel.core.util.ExcelUtils;

import cn.iocoder.yudao.framework.apilog.core.annotation.ApiAccessLog;
import static cn.iocoder.yudao.framework.apilog.core.enums.OperateTypeEnum.*;

import cn.iocoder.yudao.module.fruit.controller.admin.employee.vo.*;
import cn.iocoder.yudao.module.fruit.dal.dataobject.employee.EmployeeDO;
import cn.iocoder.yudao.module.fruit.service.employee.EmployeeService;

@Tag(name = "管理后台 - 员工档案（不登录）")
@RestController
@RequestMapping("/fruit/employee")
@Validated
public class EmployeeController {

    @Resource
    private EmployeeService employeeService;

    @PostMapping("/create")
    @Operation(summary = "创建员工档案（不登录）")
    @PreAuthorize("@ss.hasPermission('fruit:employee:create')")
    public CommonResult<Long> createEmployee(@Valid @RequestBody EmployeeSaveReqVO createReqVO) {
        return success(employeeService.createEmployee(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新员工档案（不登录）")
    @PreAuthorize("@ss.hasPermission('fruit:employee:update')")
    public CommonResult<Boolean> updateEmployee(@Valid @RequestBody EmployeeSaveReqVO updateReqVO) {
        employeeService.updateEmployee(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除员工档案（不登录）")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('fruit:employee:delete')")
    public CommonResult<Boolean> deleteEmployee(@RequestParam("id") Long id) {
        employeeService.deleteEmployee(id);
        return success(true);
    }

    @DeleteMapping("/delete-list")
    @Parameter(name = "ids", description = "编号", required = true)
    @Operation(summary = "批量删除员工档案（不登录）")
                @PreAuthorize("@ss.hasPermission('fruit:employee:delete')")
    public CommonResult<Boolean> deleteEmployeeList(@RequestParam("ids") List<Long> ids) {
        employeeService.deleteEmployeeList(ids);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得员工档案（不登录）")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('fruit:employee:query')")
    public CommonResult<EmployeeRespVO> getEmployee(@RequestParam("id") Long id) {
        EmployeeDO employee = employeeService.getEmployee(id);
        return success(BeanUtils.toBean(employee, EmployeeRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得员工档案（不登录）分页")
    @PreAuthorize("@ss.hasPermission('fruit:employee:query')")
    public CommonResult<PageResult<EmployeeRespVO>> getEmployeePage(@Valid EmployeePageReqVO pageReqVO) {
        PageResult<EmployeeDO> pageResult = employeeService.getEmployeePage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, EmployeeRespVO.class));
    }


    @GetMapping("/simple-list")
    @Operation(summary = "获得员工档案精简列表")
    @PreAuthorize("@ss.hasPermission('fruit:employee:query')")
    public CommonResult<List<EmployeeRespVO>> getSimpleEmployeeList() {
        List<EmployeeDO> list = employeeService.getEmployeeList();
        return success(BeanUtils.toBean(list, EmployeeRespVO.class));
    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出员工档案（不登录） Excel")
    @PreAuthorize("@ss.hasPermission('fruit:employee:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportEmployeeExcel(@Valid EmployeePageReqVO pageReqVO,
              HttpServletResponse response) throws IOException {
        pageReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<EmployeeDO> list = employeeService.getEmployeePage(pageReqVO).getList();
        // 导出 Excel
        ExcelUtils.write(response, "员工档案（不登录）.xlsx", "数据", EmployeeRespVO.class,
                        BeanUtils.toBean(list, EmployeeRespVO.class));
    }

}