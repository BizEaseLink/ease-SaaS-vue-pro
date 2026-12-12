package cn.iocoder.yudao.module.fruit.service.attribute;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.iocoder.yudao.framework.common.enums.CommonStatusEnum;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;

import java.util.*;
import org.springframework.stereotype.Service;
import org.springframework.dao.DuplicateKeyException;
import javax.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import cn.iocoder.yudao.module.fruit.controller.admin.attribute.vo.*;
import cn.iocoder.yudao.module.fruit.dal.dataobject.attribute.ProductAttributeDO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.attribute.ProductAttributeValueDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;

import cn.iocoder.yudao.module.fruit.dal.mysql.attribute.ProductAttributeMapper;
import cn.iocoder.yudao.module.fruit.dal.mysql.attribute.ProductAttributeValueMapper;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.framework.common.util.collection.CollectionUtils.convertList;
import static cn.iocoder.yudao.framework.common.util.collection.CollectionUtils.diffList;
import static cn.iocoder.yudao.framework.common.util.collection.CollectionUtils.convertMap;
import static cn.iocoder.yudao.module.fruit.enums.ErrorCodeConstants.*;

/**
 * 产品属性定义 Service 实现类
 *
 * @author backend-dev
 */
@Service
@Validated
public class ProductAttributeServiceImpl implements ProductAttributeService {

    @Resource
    private ProductAttributeMapper productAttributeMapper;
    @Resource
    private cn.iocoder.yudao.module.fruit.service.coderule.CodeRuleService codeRuleService;
    @Resource
    private ProductAttributeValueMapper productAttributeValueMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createProductAttribute(ProductAttributeSaveReqVO createReqVO) {
        // 校验编码唯一
                // 编码为空时按编码规则自动生成（方案 §6.1）
        if (cn.hutool.core.util.StrUtil.isBlank(createReqVO.getCode())) {
            createReqVO.setCode(codeRuleService.createCodeUnique(cn.iocoder.yudao.module.fruit.enums.coderule.CodeRuleBizTypeEnum.PRODUCT_ATTRIBUTE.getBizType(),
                    code -> validateProductAttributeCodeUnique(null, code)));
        }
        // 校验编码唯一
        validateProductAttributeCodeUnique(null, createReqVO.getCode());
        // 插入
        ProductAttributeDO productAttribute = BeanUtils.toBean(createReqVO, ProductAttributeDO.class);
        try {
            productAttributeMapper.insert(productAttribute);
        } catch (DuplicateKeyException e) { // [D13-C′] 并发兜底
            throw exception(PRODUCT_ATTRIBUTE_CODE_DUPLICATE);
        }


        // 插入子表
        createProductAttributeValueList(productAttribute.getId(), createReqVO.getProductAttributeValues());
        // 返回
        return productAttribute.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateProductAttribute(ProductAttributeSaveReqVO updateReqVO) {
        // 校验存在
        validateProductAttributeExists(updateReqVO.getId());
        // 校验编码唯一
        validateProductAttributeCodeUnique(updateReqVO.getId(), updateReqVO.getCode());
        // 更新
        ProductAttributeDO updateObj = BeanUtils.toBean(updateReqVO, ProductAttributeDO.class);
        try {
            productAttributeMapper.updateById(updateObj);
        } catch (DuplicateKeyException e) { // [D13-C′] 并发兜底
            throw exception(PRODUCT_ATTRIBUTE_CODE_DUPLICATE);
        }

        // 更新子表（[REVIEW-FIX MEDIUM-1] 不传 productAttributeValues = 不动子表；传空列表 = 清空子表）
        if (updateReqVO.getProductAttributeValues() != null) {
            updateProductAttributeValueList(updateReqVO.getId(), updateReqVO.getProductAttributeValues());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteProductAttribute(Long id) {
        // 校验存在
        validateProductAttributeExists(id);
        // 删除
        productAttributeMapper.deleteById(id);

        // 删除子表
        deleteProductAttributeValueByAttributeId(id);
    }

    @Override
        @Transactional(rollbackFor = Exception.class)
    public void deleteProductAttributeList(List<Long> ids) {
        // 删除
        productAttributeMapper.deleteByIds(ids);
    
    // 删除子表
            deleteProductAttributeValueByAttributeIds(ids);
    }



    private void validateProductAttributeCodeUnique(Long id, String code) {
        ProductAttributeDO attribute = productAttributeMapper.selectByCodeIncludeDeleted(code);
        if (attribute == null) {
            return;
        }
        if (id == null || !id.equals(attribute.getId())) {
            throw exception(PRODUCT_ATTRIBUTE_CODE_DUPLICATE);
        }
    }

    private void validateProductAttributeExists(Long id) {
        if (productAttributeMapper.selectById(id) == null) {
            throw exception(PRODUCT_ATTRIBUTE_NOT_EXISTS);
        }
    }

    @Override
    public ProductAttributeDO getProductAttribute(Long id) {
        return productAttributeMapper.selectById(id);
    }

    @Override
    public PageResult<ProductAttributeDO> getProductAttributePage(ProductAttributePageReqVO pageReqVO) {
        return productAttributeMapper.selectPage(pageReqVO);
    }

    // ==================== 子表（产品属性值） ====================

    @Override
    public List<ProductAttributeValueDO> getProductAttributeValueListByAttributeId(Long attributeId) {
        return productAttributeValueMapper.selectListByAttributeId(attributeId);
    }

    private void createProductAttributeValueList(Long attributeId, List<ProductAttributeValueDO> list) {
        if (CollUtil.isEmpty(list)) {
            return;
        }
        list.forEach(o -> o.setAttributeId(attributeId).clean());
        try {
            productAttributeValueMapper.insertBatch(list);
        } catch (DuplicateKeyException e) { // [D13-C′] 属性值重复兜底
            throw exception(PRODUCT_ATTRIBUTE_VALUE_DUPLICATE);
        }
    }

    private void updateProductAttributeValueList(Long attributeId, List<ProductAttributeValueDO> list) {
	    list.forEach(o -> o.setAttributeId(attributeId).clean());
	    List<ProductAttributeValueDO> oldList = productAttributeValueMapper.selectListByAttributeId(attributeId);
	    List<List<ProductAttributeValueDO>> diffList = diffList(oldList, list, (oldVal, newVal) -> {
            boolean same = ObjectUtil.equal(oldVal.getId(), newVal.getId());
            if (same) {
                newVal.setId(oldVal.getId()).clean(); // 解决更新情况下：updateTime 不更新
            }
            return same;
	    });

	    // 第二步，批量添加、修改、删除
	    if (CollUtil.isNotEmpty(diffList.get(0))) {
	        try {
	            productAttributeValueMapper.insertBatch(diffList.get(0));
	        } catch (DuplicateKeyException e) { // [D13-C′] 属性值重复兜底
	            throw exception(PRODUCT_ATTRIBUTE_VALUE_DUPLICATE);
	        }
	    }
	    if (CollUtil.isNotEmpty(diffList.get(1))) {
	        productAttributeValueMapper.updateBatch(diffList.get(1));
	    }
	    if (CollUtil.isNotEmpty(diffList.get(2))) {
	        productAttributeValueMapper.deleteByIds(convertList(diffList.get(2), ProductAttributeValueDO::getId));
	    }
    }

    private void deleteProductAttributeValueByAttributeId(Long attributeId) {
        productAttributeValueMapper.deleteByAttributeId(attributeId);
    }

	private void deleteProductAttributeValueByAttributeIds(List<Long> attributeIds) {
        productAttributeValueMapper.deleteByAttributeIds(attributeIds);
	}


    @Override
    public List<ProductAttributeDO> getProductAttributeList() {
        return productAttributeMapper.selectList();
    }


    @Override
    public List<ProductAttributeValueSimpleRespVO> getProductAttributeValueSimpleList() {
        List<ProductAttributeValueDO> values = productAttributeValueMapper.selectList(
                new LambdaQueryWrapperX<ProductAttributeValueDO>()
                        .eq(ProductAttributeValueDO::getStatus, CommonStatusEnum.ENABLE.getStatus())
                        .orderByAsc(ProductAttributeValueDO::getAttributeId)
                        .orderByAsc(ProductAttributeValueDO::getSort));
        Map<Long, ProductAttributeDO> attrMap = convertMap(productAttributeMapper.selectList(),
                ProductAttributeDO::getId);
        List<ProductAttributeValueSimpleRespVO> result = new ArrayList<>();
        for (ProductAttributeValueDO value : values) {
            ProductAttributeValueSimpleRespVO vo = BeanUtils.toBean(value, ProductAttributeValueSimpleRespVO.class);
            ProductAttributeDO attr = attrMap.get(value.getAttributeId());
            vo.setAttributeName(attr != null ? attr.getName() : "");
            result.add(vo);
        }
        return result;
    }

}
