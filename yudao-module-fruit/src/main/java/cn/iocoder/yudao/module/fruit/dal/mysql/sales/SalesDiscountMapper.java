package cn.iocoder.yudao.module.fruit.dal.mysql.sales;

import java.util.*;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.fruit.controller.admin.sales.vo.discount.SalesDiscountPageReqVO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.sales.SalesDiscountDO;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 销售折让单（头）Mapper
 *
 * @author backend-dev
 */
@Mapper
public interface SalesDiscountMapper extends BaseMapperX<SalesDiscountDO> {

    default PageResult<SalesDiscountDO> selectPage(SalesDiscountPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<SalesDiscountDO>()
                .eqIfPresent(SalesDiscountDO::getDiscountNo, reqVO.getDiscountNo())
                .eqIfPresent(SalesDiscountDO::getCustomerId, reqVO.getCustomerId())
                .eqIfPresent(SalesDiscountDO::getStatus, reqVO.getStatus())
                .orderByDesc(SalesDiscountDO::getId));
    }

    default SalesDiscountDO selectByDiscountNo(String discountNo) {
        return selectOne(SalesDiscountDO::getDiscountNo, discountNo);
    }

    // [D13-A] 含已删除行的折让单号查询（绕过逻辑删除）
    @org.apache.ibatis.annotations.Select("SELECT * FROM fruit_sales_discount WHERE discount_no = #{discountNo} LIMIT 1")
    SalesDiscountDO selectByDiscountNoIncludeDeleted(@org.apache.ibatis.annotations.Param("discountNo") String discountNo);

    default int updateByIdAndStatus(@Param("id") Long id,
                                    @Param("expectedStatus") String expectedStatus,
                                    @Param("updateObj") SalesDiscountDO updateObj) {
        return update(updateObj, new LambdaUpdateWrapper<SalesDiscountDO>()
                .eq(SalesDiscountDO::getId, id)
                .eq(SalesDiscountDO::getStatus, expectedStatus));
    }

    /** 已确认折让金额合计（净销售收入减项，INV-16） */
    @org.apache.ibatis.annotations.Select(
            "SELECT COALESCE(SUM(discount_amount), 0) FROM fruit_sales_discount " +
            "WHERE status = 'CONFIRMED' AND deleted = 0")
    java.math.BigDecimal sumConfirmedAmount();

    /** 看板：已确认折让金额合计（按确认时间，D36 售后维度） */
    @org.apache.ibatis.annotations.Select("SELECT CAST(SUM(discount_amount) AS DECIMAL(14,2)) "
            + "FROM fruit_sales_discount WHERE status = 'CONFIRMED' AND deleted = 0 "
            + "AND confirm_time BETWEEN #{start} AND #{end}")
    java.math.BigDecimal sumConfirmedAmountByTimeRange(@org.apache.ibatis.annotations.Param("start") java.time.LocalDateTime start,
            @org.apache.ibatis.annotations.Param("end") java.time.LocalDateTime end);

}
