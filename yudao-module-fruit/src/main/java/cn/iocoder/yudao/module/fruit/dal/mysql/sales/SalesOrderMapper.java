package cn.iocoder.yudao.module.fruit.dal.mysql.sales;

import java.util.*;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.fruit.controller.admin.sales.vo.order.SalesOrderPageReqVO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.sales.SalesOrderDO;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 销售订单（头）Mapper
 *
 * @author backend-dev
 */
@Mapper
public interface SalesOrderMapper extends BaseMapperX<SalesOrderDO> {

    default PageResult<SalesOrderDO> selectPage(SalesOrderPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<SalesOrderDO>()
                .eqIfPresent(SalesOrderDO::getOrderNo, reqVO.getOrderNo())
                .eqIfPresent(SalesOrderDO::getCustomerId, reqVO.getCustomerId())
                .eqIfPresent(SalesOrderDO::getStatus, reqVO.getStatus())
                .geIfPresent(SalesOrderDO::getOrderTime, reqVO.getOrderTimeStart())
                .leIfPresent(SalesOrderDO::getOrderTime, reqVO.getOrderTimeEnd())
                .orderByDesc(SalesOrderDO::getId));
    }

    default SalesOrderDO selectByOrderNo(String orderNo) {
        return selectOne(SalesOrderDO::getOrderNo, orderNo);
    }

    // [D13-A] 含已删除行的订单号查询（绕过逻辑删除）
    @org.apache.ibatis.annotations.Select("SELECT * FROM fruit_sales_order WHERE order_no = #{orderNo} LIMIT 1")
    SalesOrderDO selectByOrderNoIncludeDeleted(@org.apache.ibatis.annotations.Param("orderNo") String orderNo);

    default int updateByIdAndStatus(@Param("id") Long id,
                                    @Param("expectedStatus") String expectedStatus,
                                    @Param("updateObj") SalesOrderDO updateObj) {
        return update(updateObj, new LambdaUpdateWrapper<SalesOrderDO>()
                .eq(SalesOrderDO::getId, id)
                .eq(SalesOrderDO::getStatus, expectedStatus));
    }

}
