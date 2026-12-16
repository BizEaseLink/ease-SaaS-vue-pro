package cn.iocoder.yudao.module.fruit.controller.admin.sales;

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

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

import cn.iocoder.yudao.module.fruit.controller.admin.sales.vo.claim.*;
import cn.iocoder.yudao.module.fruit.dal.dataobject.sales.ClaimDO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.sales.ClaimPaymentDO;
import cn.iocoder.yudao.module.fruit.dal.mysql.sales.ClaimPaymentMapper;
import cn.iocoder.yudao.module.fruit.service.sales.ClaimService;

@Tag(name = "管理后台 - 索赔管理")
@RestController
@RequestMapping("/fruit/claim")
@Validated
public class ClaimController {

    @Resource
    private ClaimService claimService;
    @Resource
    private ClaimPaymentMapper paymentMapper;
    @Resource
    private cn.iocoder.yudao.module.fruit.service.sales.ClaimPaymentService claimPaymentService;

    @PostMapping("/create")
    @Operation(summary = "创建索赔单（草稿）")
    @PreAuthorize("@ss.hasPermission('fruit:claim:create')")
    public CommonResult<Long> createClaim(@Valid @RequestBody ClaimSaveReqVO createReqVO) {
        return success(claimService.createClaim(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新索赔单（仅草稿可改）")
    @PreAuthorize("@ss.hasPermission('fruit:claim:update')")
    public CommonResult<Boolean> updateClaim(@Valid @RequestBody ClaimSaveReqVO updateReqVO) {
        claimService.updateClaim(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除索赔单（仅草稿可删）")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('fruit:claim:delete')")
    public CommonResult<Boolean> deleteClaim(@RequestParam("id") Long id) {
        claimService.deleteClaim(id);
        return success(true);
    }

    @DeleteMapping("/delete-list")
    @Parameter(name = "ids", description = "编号", required = true)
    @Operation(summary = "批量删除索赔单")
    @PreAuthorize("@ss.hasPermission('fruit:claim:delete')")
    public CommonResult<Boolean> deleteClaimList(@RequestParam("ids") List<Long> ids) {
        claimService.deleteClaimList(ids);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得索赔单（含赔偿付款）")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('fruit:claim:query')")
    public CommonResult<ClaimRespVO> getClaim(@RequestParam("id") Long id) {
        ClaimDO claim = claimService.getClaim(id);
        ClaimRespVO resp = BeanUtils.toBean(claim, ClaimRespVO.class);
        if (claim != null) {
            List<ClaimPaymentDO> payments = paymentMapper.selectListByClaimId(id);
            resp.setPayments(BeanUtils.toBean(payments, ClaimPaymentRespVO.class));
        }
        return success(resp);
    }

    @GetMapping("/page")
    @Operation(summary = "获得索赔单分页")
    @PreAuthorize("@ss.hasPermission('fruit:claim:query')")
    public CommonResult<PageResult<ClaimRespVO>> getClaimPage(@Valid ClaimPageReqVO pageReqVO) {
        PageResult<ClaimDO> pageResult = claimService.getClaimPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, ClaimRespVO.class));
    }

    @PostMapping("/confirm")
    @Operation(summary = "确认索赔单（条件 UPDATE 乐观并发，独立留痕不改应收）")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('fruit:claim:confirm')")
    public CommonResult<Boolean> confirmClaim(@RequestParam("id") Long id) {
        claimService.confirmClaim(id);
        return success(true);
    }

    @PostMapping("/cancel")
    @Operation(summary = "取消索赔单（仅已确认可取消）")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('fruit:claim:cancel')")
    public CommonResult<Boolean> cancelClaim(@RequestParam("id") Long id) {
        claimService.cancelClaim(id);
        return success(true);
    }

    @PostMapping("/payment")
    @Operation(summary = "登记索赔赔偿付款（独立记录，不冲应收 INV-10）")
    @PreAuthorize("@ss.hasPermission('fruit:claim:payment')")
    public CommonResult<Long> createPayment(@Valid @RequestBody ClaimPaymentSaveReqVO createReqVO) {
        return success(claimPaymentService.createPayment(createReqVO));
    }

}
