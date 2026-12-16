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

import cn.iocoder.yudao.module.fruit.controller.admin.sales.vo.receipt.*;
import cn.iocoder.yudao.module.fruit.dal.dataobject.sales.CustomerReceiptDO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.sales.ReceiptAllocationDO;
import cn.iocoder.yudao.module.fruit.dal.mysql.sales.ReceiptAllocationMapper;
import cn.iocoder.yudao.module.fruit.service.sales.CustomerReceiptService;

@Tag(name = "管理后台 - 客户收款单")
@RestController
@RequestMapping("/fruit/customer-receipt")
@Validated
public class CustomerReceiptController {

    @Resource
    private CustomerReceiptService receiptService;
    @Resource
    private ReceiptAllocationMapper allocationMapper;

    @PostMapping("/create")
    @Operation(summary = "创建收款单（草稿）")
    @PreAuthorize("@ss.hasPermission('fruit:customer-receipt:create')")
    public CommonResult<Long> createReceipt(@Valid @RequestBody CustomerReceiptSaveReqVO createReqVO) {
        return success(receiptService.createReceipt(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新收款单（仅草稿可改）")
    @PreAuthorize("@ss.hasPermission('fruit:customer-receipt:update')")
    public CommonResult<Boolean> updateReceipt(@Valid @RequestBody CustomerReceiptSaveReqVO updateReqVO) {
        receiptService.updateReceipt(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除收款单（仅草稿可删）")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('fruit:customer-receipt:delete')")
    public CommonResult<Boolean> deleteReceipt(@RequestParam("id") Long id) {
        receiptService.deleteReceipt(id);
        return success(true);
    }

    @DeleteMapping("/delete-list")
    @Parameter(name = "ids", description = "编号", required = true)
    @Operation(summary = "批量删除收款单")
    @PreAuthorize("@ss.hasPermission('fruit:customer-receipt:delete')")
    public CommonResult<Boolean> deleteReceiptList(@RequestParam("ids") List<Long> ids) {
        receiptService.deleteReceiptList(ids);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得收款单（含核销分配）")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('fruit:customer-receipt:query')")
    public CommonResult<CustomerReceiptRespVO> getReceipt(@RequestParam("id") Long id) {
        CustomerReceiptDO receipt = receiptService.getReceipt(id);
        CustomerReceiptRespVO resp = BeanUtils.toBean(receipt, CustomerReceiptRespVO.class);
        if (receipt != null) {
            List<ReceiptAllocationDO> allocations = allocationMapper.selectListByReceiptId(id);
            resp.setAllocations(BeanUtils.toBean(allocations, ReceiptAllocationRespVO.class));
        }
        return success(resp);
    }

    @GetMapping("/page")
    @Operation(summary = "获得收款单分页")
    @PreAuthorize("@ss.hasPermission('fruit:customer-receipt:query')")
    public CommonResult<PageResult<CustomerReceiptRespVO>> getReceiptPage(@Valid CustomerReceiptPageReqVO pageReqVO) {
        PageResult<CustomerReceiptDO> pageResult = receiptService.getReceiptPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, CustomerReceiptRespVO.class));
    }

    @PostMapping("/confirm")
    @Operation(summary = "确认收款单（条件 UPDATE 乐观并发）")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('fruit:customer-receipt:confirm')")
    public CommonResult<Boolean> confirmReceipt(@RequestParam("id") Long id) {
        receiptService.confirmReceipt(id);
        return success(true);
    }

    @PostMapping("/cancel")
    @Operation(summary = "反确认收款单（仅已确认且未核销可反确认）")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('fruit:customer-receipt:cancel')")
    public CommonResult<Boolean> cancelReceipt(@RequestParam("id") Long id,
            @RequestParam(value = "cancelReason", required = false) String cancelReason) {
        receiptService.cancelReceipt(id, cancelReason);
        return success(true);
    }

    @PostMapping("/allocate")
    @Operation(summary = "手工核销（一笔收款核销多单应收，校验不超可核销余额）")
    @PreAuthorize("@ss.hasPermission('fruit:customer-receipt:allocate')")
    public CommonResult<Boolean> allocate(@Valid @RequestBody ReceiptAllocateReqVO reqVO) {
        receiptService.allocate(reqVO);
        return success(true);
    }

    @PostMapping("/auto-allocate")
    @Operation(summary = "自动分配（按最早应收优先，返回方案不落库）")
    @Parameter(name = "receiptId", description = "收款单编号", required = true)
    @PreAuthorize("@ss.hasPermission('fruit:customer-receipt:allocate')")
    public CommonResult<Map<Long, java.math.BigDecimal>> autoAllocate(@RequestParam("receiptId") Long receiptId) {
        return success(receiptService.autoAllocate(receiptId));
    }

}
