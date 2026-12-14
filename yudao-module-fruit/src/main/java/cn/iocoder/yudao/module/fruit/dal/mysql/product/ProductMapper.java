package cn.iocoder.yudao.module.fruit.dal.mysql.product;

import java.util.*;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.fruit.dal.dataobject.product.ProductDO;
import org.apache.ibatis.annotations.Mapper;
import cn.iocoder.yudao.module.fruit.controller.admin.product.vo.*;

/**
 * 产品 SKU Mapper
 *
 * @author backend-dev
 */
@Mapper
public interface ProductMapper extends BaseMapperX<ProductDO> {

    default PageResult<ProductDO> selectPage(ProductPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<ProductDO>()
                .eqIfPresent(ProductDO::getCode, reqVO.getCode())
                .likeIfPresent(ProductDO::getName, reqVO.getName())
                .eqIfPresent(ProductDO::getFruitTypeId, reqVO.getFruitTypeId())
                .eqIfPresent(ProductDO::getAttrValueIds, reqVO.getAttrValueIds())
                .eqIfPresent(ProductDO::getUnit, reqVO.getUnit())
                .eqIfPresent(ProductDO::getCategory, reqVO.getCategory())
                .eqIfPresent(ProductDO::getStatus, reqVO.getStatus())
                .eqIfPresent(ProductDO::getRemark, reqVO.getRemark())
                .betweenIfPresent(ProductDO::getCreateTime, reqVO.getCreateTime())
                .orderByDesc(ProductDO::getId));
    }



    // [D13-A] 含已删除行的编码查询（raw SQL 绕过逻辑删除，租户拦截器自动追加 tenant_id）
    @org.apache.ibatis.annotations.Select("SELECT * FROM fruit_product WHERE code = #{code} LIMIT 1")
    ProductDO selectByCodeIncludeDeleted(@org.apache.ibatis.annotations.Param("code") String code);

    default ProductDO selectByCode(String code) {
        return selectOne(ProductDO::getCode, code);
    }

    /**
     * 按品种取原料（RAW）产品（生产投入流水挂产品用，INV-14/24）
     *
     * @param fruitTypeId 品种编号
     * @return 原料产品，无则 null
     */
    default ProductDO selectRawByFruitType(Long fruitTypeId) {
        return selectOne(new LambdaQueryWrapperX<ProductDO>()
                .eq(ProductDO::getFruitTypeId, fruitTypeId)
                .eq(ProductDO::getCategory, "RAW")
                .eq(ProductDO::getStatus, 0)
                .last("LIMIT 1"));
    }

}
