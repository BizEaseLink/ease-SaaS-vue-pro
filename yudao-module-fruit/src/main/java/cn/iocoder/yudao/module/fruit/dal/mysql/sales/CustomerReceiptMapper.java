package cn.iocoder.yudao.module.fruit.dal.mysql.sales;

import java.util.*;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.fruit.controller.admin.sales.vo.receipt.CustomerReceiptPageReqVO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.sales.CustomerReceiptDO;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 客户收款单（头）Mapper
 *
 * @author backend-dev
 */
@Mapper
public interface CustomerReceiptMapper extends BaseMapperX<CustomerReceiptDO> {

    default PageResult<CustomerReceiptDO> selectPage(CustomerReceiptPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<CustomerReceiptDO>()
                .eqIfPresent(CustomerReceiptDO::getReceiptNo, reqVO.getReceiptNo())
                .eqIfPresent(CustomerReceiptDO::getCustomerId, reqVO.getCustomerId())
                .eqIfPresent(CustomerReceiptDO::getStatus, reqVO.getStatus())
                .geIfPresent(CustomerReceiptDO::getReceiptTime, reqVO.getReceiptTimeStart())
                .leIfPresent(CustomerReceiptDO::getReceiptTime, reqVO.getReceiptTimeEnd())
                .orderByDesc(CustomerReceiptDO::getId));
    }

    default CustomerReceiptDO selectByReceiptNo(String receiptNo) {
        return selectOne(CustomerReceiptDO::getReceiptNo, receiptNo);
    }

    // [D13-A] 含已删除行的收款单号查询（绕过逻辑删除）
    @org.apache.ibatis.annotations.Select("SELECT * FROM fruit_customer_receipt WHERE receipt_no = #{receiptNo} LIMIT 1")
    CustomerReceiptDO selectByReceiptNoIncludeDeleted(@org.apache.ibatis.annotations.Param("receiptNo") String receiptNo);

    default int updateByIdAndStatus(@Param("id") Long id,
                                    @Param("expectedStatus") String expectedStatus,
                                    @Param("updateObj") CustomerReceiptDO updateObj) {
        return update(updateObj, new LambdaUpdateWrapper<CustomerReceiptDO>()
                .eq(CustomerReceiptDO::getId, id)
                .eq(CustomerReceiptDO::getStatus, expectedStatus));
    }

    /** 看板：已确认收款金额合计（按确认时间，D36 收款按核销日） */
    @org.apache.ibatis.annotations.Select("SELECT CAST(SUM(receipt_amount) AS DECIMAL(14,2)) "
            + "FROM fruit_customer_receipt WHERE status = 'CONFIRMED' AND deleted = 0 "
            + "AND confirm_time BETWEEN #{start} AND #{end}")
    java.math.BigDecimal sumConfirmedAmountByTimeRange(@org.apache.ibatis.annotations.Param("start") java.time.LocalDateTime start,
            @org.apache.ibatis.annotations.Param("end") java.time.LocalDateTime end);

}
