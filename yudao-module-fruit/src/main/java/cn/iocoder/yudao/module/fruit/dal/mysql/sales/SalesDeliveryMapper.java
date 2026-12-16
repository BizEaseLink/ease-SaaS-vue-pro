package cn.iocoder.yudao.module.fruit.dal.mysql.sales;

import java.util.*;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.fruit.controller.admin.sales.vo.delivery.SalesDeliveryPageReqVO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.sales.SalesDeliveryDO;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 销售发货单（头）Mapper
 *
 * @author backend-dev
 */
@Mapper
public interface SalesDeliveryMapper extends BaseMapperX<SalesDeliveryDO> {

    default PageResult<SalesDeliveryDO> selectPage(SalesDeliveryPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<SalesDeliveryDO>()
                .eqIfPresent(SalesDeliveryDO::getDeliveryNo, reqVO.getDeliveryNo())
                .eqIfPresent(SalesDeliveryDO::getOrderId, reqVO.getOrderId())
                .eqIfPresent(SalesDeliveryDO::getCustomerId, reqVO.getCustomerId())
                .eqIfPresent(SalesDeliveryDO::getStatus, reqVO.getStatus())
                .geIfPresent(SalesDeliveryDO::getDeliveryTime, reqVO.getDeliveryTimeStart())
                .leIfPresent(SalesDeliveryDO::getDeliveryTime, reqVO.getDeliveryTimeEnd())
                .orderByDesc(SalesDeliveryDO::getId));
    }

    default SalesDeliveryDO selectByDeliveryNo(String deliveryNo) {
        return selectOne(SalesDeliveryDO::getDeliveryNo, deliveryNo);
    }

    // [D13-A] 含已删除行的发货单号查询（绕过逻辑删除）
    @org.apache.ibatis.annotations.Select("SELECT * FROM fruit_sales_delivery WHERE delivery_no = #{deliveryNo} LIMIT 1")
    SalesDeliveryDO selectByDeliveryNoIncludeDeleted(@org.apache.ibatis.annotations.Param("deliveryNo") String deliveryNo);

    default int updateByIdAndStatus(@Param("id") Long id,
                                    @Param("expectedStatus") String expectedStatus,
                                    @Param("updateObj") SalesDeliveryDO updateObj) {
        return update(updateObj, new LambdaUpdateWrapper<SalesDeliveryDO>()
                .eq(SalesDeliveryDO::getId, id)
                .eq(SalesDeliveryDO::getStatus, expectedStatus));
    }

}
