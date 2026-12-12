package cn.iocoder.yudao.module.fruit.dal.mysql.attribute;

import java.util.*;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.fruit.dal.dataobject.attribute.ProductAttributeDO;
import org.apache.ibatis.annotations.Mapper;
import cn.iocoder.yudao.module.fruit.controller.admin.attribute.vo.*;

/**
 * 产品属性定义 Mapper
 *
 * @author backend-dev
 */
@Mapper
public interface ProductAttributeMapper extends BaseMapperX<ProductAttributeDO> {

    default PageResult<ProductAttributeDO> selectPage(ProductAttributePageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<ProductAttributeDO>()
                .eqIfPresent(ProductAttributeDO::getCode, reqVO.getCode())
                .likeIfPresent(ProductAttributeDO::getName, reqVO.getName())
                .eqIfPresent(ProductAttributeDO::getSort, reqVO.getSort())
                .eqIfPresent(ProductAttributeDO::getStatus, reqVO.getStatus())
                .eqIfPresent(ProductAttributeDO::getRemark, reqVO.getRemark())
                .betweenIfPresent(ProductAttributeDO::getCreateTime, reqVO.getCreateTime())
                .orderByDesc(ProductAttributeDO::getId));
    }



    // [D13-A] 含已删除行的编码查询（raw SQL 绕过逻辑删除，租户拦截器自动追加 tenant_id）
    @org.apache.ibatis.annotations.Select("SELECT * FROM fruit_product_attribute WHERE code = #{code} LIMIT 1")
    ProductAttributeDO selectByCodeIncludeDeleted(@org.apache.ibatis.annotations.Param("code") String code);

    default ProductAttributeDO selectByCode(String code) {
        return selectOne(ProductAttributeDO::getCode, code);
    }

}
