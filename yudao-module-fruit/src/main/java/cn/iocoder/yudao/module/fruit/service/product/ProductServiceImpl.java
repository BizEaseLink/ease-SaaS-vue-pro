package cn.iocoder.yudao.module.fruit.service.product;

import cn.hutool.core.collection.CollUtil;
import org.springframework.stereotype.Service;
import org.springframework.dao.DuplicateKeyException;
import javax.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import cn.iocoder.yudao.module.fruit.controller.admin.product.vo.*;
import cn.iocoder.yudao.module.fruit.dal.dataobject.product.ProductDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;

import cn.iocoder.yudao.module.fruit.dal.mysql.product.ProductMapper;
import cn.iocoder.yudao.module.system.api.dict.DictDataApi;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.framework.common.util.collection.CollectionUtils.convertList;
import static cn.iocoder.yudao.framework.common.util.collection.CollectionUtils.diffList;
import static cn.iocoder.yudao.framework.common.util.collection.CollectionUtils.convertSet;
import static cn.iocoder.yudao.framework.common.util.collection.CollectionUtils.convertMap;
import static cn.iocoder.yudao.module.fruit.enums.ErrorCodeConstants.*;

/**
 * 产品 SKU Service 实现类
 *
 * @author backend-dev
 */
@Service
@Validated
public class ProductServiceImpl implements ProductService {

    @Resource
    private ProductMapper productMapper;
    @Resource
    private cn.iocoder.yudao.module.fruit.service.coderule.CodeRuleService codeRuleService;
    @Resource
    private cn.iocoder.yudao.module.fruit.dal.mysql.type.FruitTypeMapper fruitTypeMapper;
    @Resource
    private DictDataApi dictDataApi;

    @Override
    public Long createProduct(ProductSaveReqVO createReqVO) {
        // 校验水果品种存在
        validateFruitTypeExists(createReqVO.getFruitTypeId());
        // 校验分类合法
        validateProductCategory(createReqVO.getCategory());
        // 校验计量单位合法
        validateUnit(createReqVO.getUnit());
        // 校验编码唯一
                // 编码为空时按编码规则自动生成（方案 §6.1）
        if (cn.hutool.core.util.StrUtil.isBlank(createReqVO.getCode())) {
            createReqVO.setCode(codeRuleService.createCodeUnique(cn.iocoder.yudao.module.fruit.enums.coderule.CodeRuleBizTypeEnum.PRODUCT.getBizType(),
                    code -> validateProductCodeUnique(null, code)));
        }
        // 校验编码唯一
        validateProductCodeUnique(null, createReqVO.getCode());
        // 插入
        ProductDO product = BeanUtils.toBean(createReqVO, ProductDO.class);
        try {
            productMapper.insert(product);
        } catch (DuplicateKeyException e) { // [D13-C′] 并发兜底
            throw exception(PRODUCT_CODE_DUPLICATE);
        }

        // 返回
        return product.getId();
    }

    @Override
    public void updateProduct(ProductSaveReqVO updateReqVO) {
        // 校验存在
        validateProductExists(updateReqVO.getId());
        // 校验水果品种存在
        validateFruitTypeExists(updateReqVO.getFruitTypeId());
        // 校验分类合法
        validateProductCategory(updateReqVO.getCategory());
        // 校验计量单位合法
        validateUnit(updateReqVO.getUnit());
        // 校验编码唯一
        validateProductCodeUnique(updateReqVO.getId(), updateReqVO.getCode());
        // 更新
        ProductDO updateObj = BeanUtils.toBean(updateReqVO, ProductDO.class);
        try {
            productMapper.updateById(updateObj);
        } catch (DuplicateKeyException e) { // [D13-C′] 并发兜底
            throw exception(PRODUCT_CODE_DUPLICATE);
        }
    }

    @Override
    public void deleteProduct(Long id) {
        // 校验存在
        validateProductExists(id);
        // 删除
        productMapper.deleteById(id);
    }

    @Override
        public void deleteProductList(List<Long> ids) {
        // 删除
        productMapper.deleteByIds(ids);
        }




    private void validateFruitTypeExists(Long fruitTypeId) {
        if (fruitTypeMapper.selectById(fruitTypeId) == null) {
            throw exception(TYPE_NOT_EXISTS);
        }
    }

    private void validateProductCodeUnique(Long id, String code) {
        ProductDO product = productMapper.selectByCodeIncludeDeleted(code);
        if (product == null) {
            return;
        }
        if (id == null || !id.equals(product.getId())) {
            throw exception(PRODUCT_CODE_DUPLICATE);
        }
    }

    private void validateProductExists(Long id) {
        if (productMapper.selectById(id) == null) {
            throw exception(PRODUCT_NOT_EXISTS);
        }
    }

    /**
     * 校验单个产品分类是否在 FRUIT_PRODUCT_CATEGORY 字典中
     */
    private void validateProductCategory(String category) {
        if (category == null || category.trim().isEmpty()) {
            throw exception(PRODUCT_CATEGORY_INVALID);
        }
        dictDataApi.validateDictDataList("FRUIT_PRODUCT_CATEGORY", Collections.singletonList(category));
    }

    /**
     * 校验计量单位是否在 FRUIT_UNIT 字典中
     */
    private void validateUnit(String unit) {
        if (unit == null || unit.trim().isEmpty()) {
            throw exception(UNIT_INVALID);
        }
        dictDataApi.validateDictDataList("FRUIT_UNIT", Collections.singletonList(unit));
    }

    /**
     * 批量校验产品分类是否属于允许集合（供验收单/生产记录/成品入库复用）
     * <p>
     * 先校验产品存在，再校验每个产品的 category ∈ allowedCategories。
     * 任一不满足即抛错，保证服务端硬约束。
     *
     * @param productIds     待校验的产品编号集合
     * @param allowedCategories 允许的分类集合（如验收单传 {"RAW"}、生产记录传 {"SEMI_FINISHED"}、成品入库传 {"FINISHED","SEMI_FINISHED"}）
     */
    public void validateProductCategories(Collection<Long> productIds, Set<String> allowedCategories) {
        if (CollUtil.isEmpty(productIds)) {
            return;
        }
        List<ProductDO> products = productMapper.selectByIds(productIds);
        Map<Long, ProductDO> productMap = convertMap(products, ProductDO::getId);
        for (Long productId : productIds) {
            ProductDO product = productMap.get(productId);
            if (product == null) {
                throw exception(PRODUCT_NOT_EXISTS);
            }
            if (!allowedCategories.contains(product.getCategory())) {
                throw exception(PRODUCT_CATEGORY_NOT_ALLOWED);
            }
        }
    }

    @Override
    public ProductDO getProduct(Long id) {
        return productMapper.selectById(id);
    }

    @Override
    public PageResult<ProductDO> getProductPage(ProductPageReqVO pageReqVO) {
        return productMapper.selectPage(pageReqVO);
    }

    @Override
    public List<ProductDO> getProductList() {
        return productMapper.selectList();
    }

}
