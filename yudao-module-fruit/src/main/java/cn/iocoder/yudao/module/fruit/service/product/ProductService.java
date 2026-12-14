package cn.iocoder.yudao.module.fruit.service.product;

import java.util.*;
import javax.validation.*;
import cn.iocoder.yudao.module.fruit.controller.admin.product.vo.*;
import cn.iocoder.yudao.module.fruit.dal.dataobject.product.ProductDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;

/**
 * 产品 SKU Service 接口
 *
 * @author backend-dev
 */
public interface ProductService {

    /**
     * 创建产品 SKU
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createProduct(@Valid ProductSaveReqVO createReqVO);

    /**
     * 更新产品 SKU
     *
     * @param updateReqVO 更新信息
     */
    void updateProduct(@Valid ProductSaveReqVO updateReqVO);

    /**
     * 删除产品 SKU
     *
     * @param id 编号
     */
    void deleteProduct(Long id);

    /**
    * 批量删除产品 SKU
    *
    * @param ids 编号
    */
    void deleteProductList(List<Long> ids);

    /**
     * 获得产品 SKU
     *
     * @param id 编号
     * @return 产品 SKU
     */
    ProductDO getProduct(Long id);

    /**
     * 获得产品 SKU分页
     *
     * @param pageReqVO 分页查询
     * @return 产品 SKU分页
     */
    PageResult<ProductDO> getProductPage(ProductPageReqVO pageReqVO);


    /**
     * 获得产品精简列表
     *
     * @return 产品列表
     */
    List<ProductDO> getProductList();

    /**
     * 批量校验产品分类是否属于允许集合（供验收单/生产记录/成品入库复用）
     *
     * @param productIds     待校验的产品编号集合
     * @param allowedCategories 允许的分类集合（如验收单传 {"RAW"}、生产记录传 {"SEMI_FINISHED"}、成品入库传 {"FINISHED","SEMI_FINISHED"}）
     */
    void validateProductCategories(Collection<Long> productIds, Set<String> allowedCategories);

}
