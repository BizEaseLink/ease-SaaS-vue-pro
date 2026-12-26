package cn.iocoder.yudao.module.fruit.controller.admin.receipt;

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
import java.util.stream.Collectors;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.security.core.service.SecurityFrameworkService;
import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

import cn.iocoder.yudao.module.fruit.controller.admin.receipt.vo.*;
import cn.iocoder.yudao.module.fruit.dal.dataobject.receipt.RawMaterialReceiptDO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.receipt.RawMaterialReceiptItemDO;
import cn.iocoder.yudao.module.fruit.dal.mysql.receipt.RawMaterialReceiptItemMapper;
import cn.iocoder.yudao.module.fruit.service.receipt.RawMaterialReceiptService;
import cn.iocoder.yudao.module.fruit.util.BasicDataNameAssembler;

@Tag(name = "管理后台 - 原料验收单")
@RestController
@RequestMapping("/fruit/raw-receipt")
@Validated
public class RawMaterialReceiptController {

    private static final String PERM_QUERY_AMOUNT = "fruit:raw-receipt:query-amount";

    @Resource
    private RawMaterialReceiptService receiptService;
    @Resource
    private RawMaterialReceiptItemMapper itemMapper;
    @Resource
    private BasicDataNameAssembler nameAssembler;
    @Resource
    private SecurityFrameworkService securityFrameworkService;

    @PostMapping("/create")
    @Operation(summary = "创建原料验收单（草稿）")
    @PreAuthorize("@ss.hasPermission('fruit:raw-receipt:create')")
    public CommonResult<Long> createReceipt(@Valid @RequestBody RawMaterialReceiptSaveReqVO createReqVO) {
        return success(receiptService.createReceipt(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新原料验收单（仅草稿可改）")
    @PreAuthorize("@ss.hasPermission('fruit:raw-receipt:update')")
    public CommonResult<Boolean> updateReceipt(@Valid @RequestBody RawMaterialReceiptSaveReqVO updateReqVO) {
        receiptService.updateReceipt(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除原料验收单（仅草稿可删）")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('fruit:raw-receipt:delete')")
    public CommonResult<Boolean> deleteReceipt(@RequestParam("id") Long id) {
        receiptService.deleteReceipt(id);
        return success(true);
    }

    @DeleteMapping("/delete-list")
    @Parameter(name = "ids", description = "编号", required = true)
    @Operation(summary = "批量删除原料验收单")
    @PreAuthorize("@ss.hasPermission('fruit:raw-receipt:delete')")
    public CommonResult<Boolean> deleteReceiptList(@RequestParam("ids") List<Long> ids) {
        receiptService.deleteReceiptList(ids);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得原料验收单（含明细）")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('fruit:raw-receipt:query')")
    public CommonResult<RawMaterialReceiptRespVO> getReceipt(@RequestParam("id") Long id) {
        RawMaterialReceiptDO receipt = receiptService.getReceipt(id);
        RawMaterialReceiptRespVO resp = BeanUtils.toBean(receipt, RawMaterialReceiptRespVO.class);
        if (receipt != null) {
            List<RawMaterialReceiptItemDO> items = itemMapper.selectListByReceiptId(id);
            List<RawMaterialReceiptItemRespVO> itemVOs = BeanUtils.toBean(items, RawMaterialReceiptItemRespVO.class);
            resp.setItems(itemVOs);
            // 打印展示名称装配（供应商 + 明细品种/产品）
            if (receipt.getSupplierId() != null) {
                resp.setSupplierName(nameAssembler.getSupplierNameMap(Collections.singleton(receipt.getSupplierId()))
                        .get(receipt.getSupplierId()));
            }
            Set<Long> fruitTypeIds = itemVOs.stream().map(RawMaterialReceiptItemRespVO::getFruitTypeId)
                    .collect(Collectors.toSet());
            Set<Long> productIds = itemVOs.stream().map(RawMaterialReceiptItemRespVO::getProductId)
                    .collect(Collectors.toSet());
            Map<Long, String> fruitTypeNames = nameAssembler.getFruitTypeNameMap(fruitTypeIds);
            Map<Long, String> productNames = nameAssembler.getProductNameMap(productIds);
            itemVOs.forEach(vo -> {
                vo.setFruitTypeName(fruitTypeNames.get(vo.getFruitTypeId()));
                vo.setProductName(productNames.get(vo.getProductId()));
            });
            // INV-17：无金额权限时金额字段置空（打印数据金额列不渲染）
            if (!securityFrameworkService.hasPermission(PERM_QUERY_AMOUNT)) {
                resp.setTotalAmount(null);
                itemVOs.forEach(vo -> {
                    vo.setSettlementAmount(null);
                    vo.setUnitPrice(null);
                });
            }
        }
        return success(resp);
    }

    @GetMapping("/page")
    @Operation(summary = "获得原料验收单分页")
    @PreAuthorize("@ss.hasPermission('fruit:raw-receipt:query')")
    public CommonResult<PageResult<RawMaterialReceiptRespVO>> getReceiptPage(@Valid RawMaterialReceiptPageReqVO pageReqVO) {
        PageResult<RawMaterialReceiptDO> pageResult = receiptService.getReceiptPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, RawMaterialReceiptRespVO.class));
    }

    @PostMapping("/confirm")
    @Operation(summary = "确认验收单（后端重算净重/金额，事务写原料入库流水+余额按批次累计）")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('fruit:raw-receipt:confirm')")
    public CommonResult<Boolean> confirmReceipt(@RequestParam("id") Long id) {
        receiptService.confirmReceipt(id);
        return success(true);
    }

    @PostMapping("/cancel")
    @Operation(summary = "反确认验收单（校验批次余额≥入库量，冲回流水+余额）")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('fruit:raw-receipt:cancel')")
    public CommonResult<Boolean> cancelReceipt(@RequestParam("id") Long id) {
        receiptService.cancelReceipt(id);
        return success(true);
    }

}
