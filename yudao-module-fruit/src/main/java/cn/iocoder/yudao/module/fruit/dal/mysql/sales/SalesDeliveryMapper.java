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

    /** 已确认发货金额合计（净销售收入基数，INV-16） */
    @org.apache.ibatis.annotations.Select(
            "SELECT COALESCE(SUM(total_amount), 0) FROM fruit_sales_delivery " +
            "WHERE status = 'CONFIRMED' AND deleted = 0")
    java.math.BigDecimal sumConfirmedTotalAmount();

    /** 看板：已确认发货金额合计（按确认时间，D36 销售额按发货日） */
    @org.apache.ibatis.annotations.Select("SELECT CAST(SUM(total_amount) AS DECIMAL(14,2)) "
            + "FROM fruit_sales_delivery WHERE status = 'CONFIRMED' AND deleted = 0 "
            + "AND confirm_time BETWEEN #{start} AND #{end}")
    java.math.BigDecimal sumConfirmedAmountByTimeRange(@org.apache.ibatis.annotations.Param("start") java.time.LocalDateTime start,
            @org.apache.ibatis.annotations.Param("end") java.time.LocalDateTime end);

    /** 看板排名：按客户汇总已确认发货金额（按确认时间，D36），返回 customer_id/amount */
    @org.apache.ibatis.annotations.Select("SELECT customer_id AS targetId, "
            + "CAST(SUM(total_amount) AS DECIMAL(14,2)) AS amount "
            + "FROM fruit_sales_delivery WHERE status = 'CONFIRMED' AND deleted = 0 "
            + "AND confirm_time BETWEEN #{start} AND #{end} AND customer_id IS NOT NULL "
            + "GROUP BY customer_id ORDER BY amount DESC")
    List<java.util.Map<String, Object>> selectCustomerRank(@org.apache.ibatis.annotations.Param("start") java.time.LocalDateTime start,
            @org.apache.ibatis.annotations.Param("end") java.time.LocalDateTime end);

}
