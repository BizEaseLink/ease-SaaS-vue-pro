package cn.iocoder.yudao.module.fruit.service.attribute;

import java.util.*;
import javax.validation.*;
import cn.iocoder.yudao.module.fruit.controller.admin.attribute.vo.*;
import cn.iocoder.yudao.module.fruit.dal.dataobject.attribute.ProductAttributeDO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.attribute.ProductAttributeValueDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;

/**
 * 产品属性定义 Service 接口
 *
 * @author backend-dev
 */
public interface ProductAttributeService {

    /**
     * 创建产品属性定义
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createProductAttribute(@Valid ProductAttributeSaveReqVO createReqVO);

    /**
     * 更新产品属性定义
     *
     * @param updateReqVO 更新信息
     */
    void updateProductAttribute(@Valid ProductAttributeSaveReqVO updateReqVO);

    /**
     * 删除产品属性定义
     *
     * @param id 编号
     */
    void deleteProductAttribute(Long id);

    /**
    * 批量删除产品属性定义
    *
    * @param ids 编号
    */
    void deleteProductAttributeList(List<Long> ids);

    /**
     * 获得产品属性定义
     *
     * @param id 编号
     * @return 产品属性定义
     */
    ProductAttributeDO getProductAttribute(Long id);

    /**
     * 获得产品属性定义分页
     *
     * @param pageReqVO 分页查询
     * @return 产品属性定义分页
     */
    PageResult<ProductAttributeDO> getProductAttributePage(ProductAttributePageReqVO pageReqVO);

    // ==================== 子表（产品属性值） ====================

    /**
     * 获得产品属性值列表
     *
     * @param attributeId 属性编号（fruit_product_attribute.id）
     * @return 产品属性值列表
     */
    List<ProductAttributeValueDO> getProductAttributeValueListByAttributeId(Long attributeId);


    /**
     * 获得产品属性精简列表
     *
     * @return 产品属性列表
     */
    List<ProductAttributeDO> getProductAttributeList();


    /**
     * 获得产品属性值精简列表（仅开启项，供前端按属性分组多选）
     *
     * @return 产品属性值精简列表
     */
    List<ProductAttributeValueSimpleRespVO> getProductAttributeValueSimpleList();

}
