package cn.iocoder.yudao.module.fruit.controller.admin.sales;

import org.springframework.web.bind.annotation.*;
import javax.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.security.access.prepost.PreAuthorize;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;

import javax.validation.*;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

import cn.iocoder.yudao.module.fruit.controller.admin.sales.vo.receivable.AccountsReceivablePageReqVO;
import cn.iocoder.yudao.module.fruit.controller.admin.sales.vo.receivable.AccountsReceivableRespVO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.sales.AccountsReceivableDO;
import cn.iocoder.yudao.module.fruit.dal.mysql.sales.AccountsReceivableMapper;

@Tag(name = "管理后台 - 应收查询")
@RestController
@RequestMapping("/fruit/accounts-receivable")
@Validated
public class AccountsReceivableController {

    @Resource
    private AccountsReceivableMapper arMapper;

    @GetMapping("/page")
    @Operation(summary = "获得应收分页（不含金额，金额见 page-amount，INV-17）")
    @PreAuthorize("@ss.hasPermission('fruit:accounts-receivable:query')")
    public CommonResult<PageResult<AccountsReceivableRespVO>> getReceivablePage(
            @Valid AccountsReceivablePageReqVO pageReqVO) {
        PageResult<AccountsReceivableDO> pageResult = arMapper.selectPage(pageReqVO);
        PageResult<AccountsReceivableRespVO> result = BeanUtils.toBean(pageResult, AccountsReceivableRespVO.class);
        stripAmounts(result.getList());
        return success(result);
    }

    @GetMapping("/page-amount")
    @Operation(summary = "获得应收分页（含金额）")
    @PreAuthorize("@ss.hasPermission('fruit:accounts-receivable:query-amount')")
    public CommonResult<PageResult<AccountsReceivableRespVO>> getReceivablePageAmount(
            @Valid AccountsReceivablePageReqVO pageReqVO) {
        PageResult<AccountsReceivableDO> pageResult = arMapper.selectPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, AccountsReceivableRespVO.class));
    }

    // ==================== INV-17：无 query-amount 权限的 /page 端点金额置空 ====================

    /**
     * 金额字段置空（INV-17：/page 端点不返回金额，防越权读取；金额走 page-amount）
     */
    private void stripAmounts(java.util.List<AccountsReceivableRespVO> list) {
        if (list == null) {
            return;
        }
        list.forEach(vo -> {
            vo.setOriginalAmount(null);
            vo.setDiscountedAmount(null);
            vo.setAdjustedAmount(null);
            vo.setAllocatedAmount(null);
            vo.setBalanceAmount(null);
        });
    }

}
