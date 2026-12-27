package cn.iocoder.yudao.module.fruit.controller.admin.attribute;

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

import cn.iocoder.yudao.module.fruit.controller.admin.attribute.vo.*;
import cn.iocoder.yudao.module.fruit.dal.dataobject.attribute.ProductAttributeDO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.attribute.ProductAttributeValueDO;
import cn.iocoder.yudao.module.fruit.service.attribute.ProductAttributeService;

@Tag(name = "管理后台 - 产品属性定义")
@RestController
@RequestMapping("/fruit/product-attribute")
@Validated
public class ProductAttributeController {

    @Resource
    private ProductAttributeService productAttributeService;

    @PostMapping("/create")
    @Operation(summary = "创建产品属性定义")
    @PreAuthorize("@ss.hasPermission('fruit:product-attribute:create')")
    public CommonResult<Long> createProductAttribute(@Valid @RequestBody ProductAttributeSaveReqVO createReqVO) {
        return success(productAttributeService.createProductAttribute(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新产品属性定义")
    @PreAuthorize("@ss.hasPermission('fruit:product-attribute:update')")
    public CommonResult<Boolean> updateProductAttribute(@Valid @RequestBody ProductAttributeSaveReqVO updateReqVO) {
        productAttributeService.updateProductAttribute(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除产品属性定义")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('fruit:product-attribute:delete')")
    public CommonResult<Boolean> deleteProductAttribute(@RequestParam("id") Long id) {
        productAttributeService.deleteProductAttribute(id);
        return success(true);
    }

    @DeleteMapping("/delete-list")
    @Parameter(name = "ids", description = "编号", required = true)
    @Operation(summary = "批量删除产品属性定义")
                @PreAuthorize("@ss.hasPermission('fruit:product-attribute:delete')")
    public CommonResult<Boolean> deleteProductAttributeList(@RequestParam("ids") List<Long> ids) {
        productAttributeService.deleteProductAttributeList(ids);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得产品属性定义")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('fruit:product-attribute:query')")
    public CommonResult<ProductAttributeRespVO> getProductAttribute(@RequestParam("id") Long id) {
        ProductAttributeDO productAttribute = productAttributeService.getProductAttribute(id);
        return success(BeanUtils.toBean(productAttribute, ProductAttributeRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得产品属性定义分页")
    @PreAuthorize("@ss.hasPermission('fruit:product-attribute:query')")
    public CommonResult<PageResult<ProductAttributeRespVO>> getProductAttributePage(@Valid ProductAttributePageReqVO pageReqVO) {
        PageResult<ProductAttributeDO> pageResult = productAttributeService.getProductAttributePage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, ProductAttributeRespVO.class));
    }


    @GetMapping("/simple-list")
    @Operation(summary = "获得产品属性精简列表")
    @PreAuthorize("@ss.hasPermission('fruit:product-attribute:query')")
    public CommonResult<List<ProductAttributeRespVO>> getSimpleProductAttributeList() {
        List<ProductAttributeDO> list = productAttributeService.getProductAttributeList();
        return success(BeanUtils.toBean(list, ProductAttributeRespVO.class));
    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出产品属性定义 Excel")
    @PreAuthorize("@ss.hasPermission('fruit:product-attribute:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportProductAttributeExcel(@Valid ProductAttributePageReqVO pageReqVO,
              HttpServletResponse response) throws IOException {
        pageReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<ProductAttributeDO> list = productAttributeService.getProductAttributePage(pageReqVO).getList();
        // 导出 Excel
        ExcelUtils.write(response, "产品属性定义.xlsx", "数据", ProductAttributeRespVO.class,
                        BeanUtils.toBean(list, ProductAttributeRespVO.class));
    }

    // ==================== 子表（产品属性值） ====================

    @GetMapping("/product-attribute-value/list-by-attribute-id")
    @Operation(summary = "获得产品属性值列表")
    @Parameter(name = "attributeId", description = "属性编号（fruit_product_attribute.id）")
    @PreAuthorize("@ss.hasPermission('fruit:product-attribute:query')")
    public CommonResult<List<ProductAttributeValueDO>> getProductAttributeValueListByAttributeId(@RequestParam("attributeId") Long attributeId) {
        return success(productAttributeService.getProductAttributeValueListByAttributeId(attributeId));
    }

}