package cn.iocoder.yudao.module.fruit.controller.admin.attribute;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.module.fruit.controller.admin.attribute.vo.ProductAttributeValueSimpleRespVO;
import cn.iocoder.yudao.module.fruit.service.attribute.ProductAttributeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.List;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

/**
 * 管理后台 - 产品属性值（下拉精简）
 *
 * @author backend-dev
 */
@Tag(name = "管理后台 - 产品属性值")
@RestController
@RequestMapping("/fruit/product-attribute-value")
@Validated
public class ProductAttributeValueController {

    @Resource
    private ProductAttributeService productAttributeService;

    @GetMapping("/simple-list")
    @Operation(summary = "获得产品属性值精简列表（按属性分组多选，仅返回开启项）")
    @PreAuthorize("@ss.hasPermission('fruit:product-attribute:query')")
    public CommonResult<List<ProductAttributeValueSimpleRespVO>> getSimpleProductAttributeValueList() {
        return success(productAttributeService.getProductAttributeValueSimpleList());
    }

}
