package cn.iocoder.yudao.module.fruit.dal.mysql.attribute;

import java.util.*;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.fruit.dal.dataobject.attribute.ProductAttributeValueDO;
import org.apache.ibatis.annotations.Mapper;

/**
 * 产品属性值 Mapper
 *
 * @author backend-dev
 */
@Mapper
public interface ProductAttributeValueMapper extends BaseMapperX<ProductAttributeValueDO> {

    default List<ProductAttributeValueDO> selectListByAttributeId(Long attributeId) {
        return selectList(ProductAttributeValueDO::getAttributeId, attributeId);
    }

    default int deleteByAttributeId(Long attributeId) {
        return delete(ProductAttributeValueDO::getAttributeId, attributeId);
    }

	default int deleteByAttributeIds(List<Long> attributeIds) {
	    return deleteBatch(ProductAttributeValueDO::getAttributeId, attributeIds);
	}

}