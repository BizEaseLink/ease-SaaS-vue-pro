package cn.iocoder.yudao.module.fruit.controller.admin.account;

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

import cn.iocoder.yudao.module.fruit.controller.admin.account.vo.*;
import cn.iocoder.yudao.module.fruit.dal.dataobject.account.SettlementAccountDO;
import cn.iocoder.yudao.module.fruit.service.account.SettlementAccountService;

@Tag(name = "管理后台 - 收付款结算账户")
@RestController
@RequestMapping("/fruit/settlement-account")
@Validated
public class SettlementAccountController {

    @Resource
    private SettlementAccountService settlementAccountService;

    @PostMapping("/create")
    @Operation(summary = "创建收付款结算账户")
    @PreAuthorize("@ss.hasPermission('fruit:settlement-account:create')")
    public CommonResult<Long> createSettlementAccount(@Valid @RequestBody SettlementAccountSaveReqVO createReqVO) {
        return success(settlementAccountService.createSettlementAccount(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新收付款结算账户")
    @PreAuthorize("@ss.hasPermission('fruit:settlement-account:update')")
    public CommonResult<Boolean> updateSettlementAccount(@Valid @RequestBody SettlementAccountSaveReqVO updateReqVO) {
        settlementAccountService.updateSettlementAccount(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除收付款结算账户")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('fruit:settlement-account:delete')")
    public CommonResult<Boolean> deleteSettlementAccount(@RequestParam("id") Long id) {
        settlementAccountService.deleteSettlementAccount(id);
        return success(true);
    }

    @DeleteMapping("/delete-list")
    @Parameter(name = "ids", description = "编号", required = true)
    @Operation(summary = "批量删除收付款结算账户")
                @PreAuthorize("@ss.hasPermission('fruit:settlement-account:delete')")
    public CommonResult<Boolean> deleteSettlementAccountList(@RequestParam("ids") List<Long> ids) {
        settlementAccountService.deleteSettlementAccountList(ids);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得收付款结算账户")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('fruit:settlement-account:query')")
    public CommonResult<SettlementAccountRespVO> getSettlementAccount(@RequestParam("id") Long id) {
        SettlementAccountDO settlementAccount = settlementAccountService.getSettlementAccount(id);
        return success(BeanUtils.toBean(settlementAccount, SettlementAccountRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得收付款结算账户分页")
    @PreAuthorize("@ss.hasPermission('fruit:settlement-account:query')")
    public CommonResult<PageResult<SettlementAccountRespVO>> getSettlementAccountPage(@Valid SettlementAccountPageReqVO pageReqVO) {
        PageResult<SettlementAccountDO> pageResult = settlementAccountService.getSettlementAccountPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, SettlementAccountRespVO.class));
    }


    @GetMapping("/simple-list")
    @Operation(summary = "获得结算账户精简列表")
    @PreAuthorize("@ss.hasPermission('fruit:settlement-account:query')")
    public CommonResult<List<SettlementAccountRespVO>> getSimpleSettlementAccountList() {
        List<SettlementAccountDO> list = settlementAccountService.getSettlementAccountList();
        return success(BeanUtils.toBean(list, SettlementAccountRespVO.class));
    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出收付款结算账户 Excel")
    @PreAuthorize("@ss.hasPermission('fruit:settlement-account:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportSettlementAccountExcel(@Valid SettlementAccountPageReqVO pageReqVO,
              HttpServletResponse response) throws IOException {
        pageReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<SettlementAccountDO> list = settlementAccountService.getSettlementAccountPage(pageReqVO).getList();
        // 导出 Excel
        ExcelUtils.write(response, "收付款结算账户.xlsx", "数据", SettlementAccountRespVO.class,
                        BeanUtils.toBean(list, SettlementAccountRespVO.class));
    }

}