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

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.framework.common.util.collection.CollectionUtils.convertList;
import static cn.iocoder.yudao.framework.common.util.collection.CollectionUtils.diffList;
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

    @Override
    public Long createProduct(ProductSaveReqVO createReqVO) {
        // 校验水果品种存在
        validateFruitTypeExists(createReqVO.getFruitTypeId());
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
