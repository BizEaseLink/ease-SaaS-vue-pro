package cn.iocoder.yudao.module.fruit.dal.mysql.inventory.outbound;

import java.util.*;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.fruit.controller.admin.inventory.vo.outbound.ProductOutboundPageReqVO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.inventory.outbound.ProductOutboundDO;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 成品出库单（头）Mapper
 *
 * @author backend-dev
 */
@Mapper
public interface ProductOutboundMapper extends BaseMapperX<ProductOutboundDO> {

    default PageResult<ProductOutboundDO> selectPage(ProductOutboundPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<ProductOutboundDO>()
                .eqIfPresent(ProductOutboundDO::getOutboundNo, reqVO.getOutboundNo())
                .eqIfPresent(ProductOutboundDO::getWarehouseId, reqVO.getWarehouseId())
                .eqIfPresent(ProductOutboundDO::getStatus, reqVO.getStatus())
                .geIfPresent(ProductOutboundDO::getOutboundTime, reqVO.getOutboundTimeStart())
                .leIfPresent(ProductOutboundDO::getOutboundTime, reqVO.getOutboundTimeEnd())
                .orderByDesc(ProductOutboundDO::getId));
    }

    // [D13-A] 含已删除行的出库单号查询（绕过逻辑删除）
    @org.apache.ibatis.annotations.Select("SELECT * FROM fruit_product_outbound WHERE outbound_no = #{outboundNo} LIMIT 1")
    ProductOutboundDO selectByOutboundNoIncludeDeleted(@org.apache.ibatis.annotations.Param("outboundNo") String outboundNo);

    default ProductOutboundDO selectByOutboundNo(String outboundNo) {
        return selectOne(ProductOutboundDO::getOutboundNo, outboundNo);
    }

    /**
     * 条件更新：仅当状态等于 expectedStatus 时更新，影响行数=0 表示状态已被并发变更
     */
    default int updateByIdAndStatus(@Param("id") Long id,
                                    @Param("expectedStatus") String expectedStatus,
                                    @Param("updateObj") ProductOutboundDO updateObj) {
        return update(updateObj, new LambdaUpdateWrapper<ProductOutboundDO>()
                .eq(ProductOutboundDO::getId, id)
                .eq(ProductOutboundDO::getStatus, expectedStatus));
    }

}
