package cn.iocoder.yudao.module.fruit.dal.mysql.sales;

import java.util.*;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.fruit.controller.admin.sales.vo.returns.SalesReturnPageReqVO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.sales.SalesReturnDO;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 销售退货单（头）Mapper
 *
 * @author backend-dev
 */
@Mapper
public interface SalesReturnMapper extends BaseMapperX<SalesReturnDO> {

    default PageResult<SalesReturnDO> selectPage(SalesReturnPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<SalesReturnDO>()
                .eqIfPresent(SalesReturnDO::getReturnNo, reqVO.getReturnNo())
                .eqIfPresent(SalesReturnDO::getCustomerId, reqVO.getCustomerId())
                .eqIfPresent(SalesReturnDO::getDeliveryId, reqVO.getDeliveryId())
                .eqIfPresent(SalesReturnDO::getStatus, reqVO.getStatus())
                .geIfPresent(SalesReturnDO::getReturnTime, reqVO.getReturnTimeStart())
                .leIfPresent(SalesReturnDO::getReturnTime, reqVO.getReturnTimeEnd())
                .orderByDesc(SalesReturnDO::getId));
    }

    default SalesReturnDO selectByReturnNo(String returnNo) {
        return selectOne(SalesReturnDO::getReturnNo, returnNo);
    }

    // [D13-A] 含已删除行的退货单号查询（绕过逻辑删除）
    @org.apache.ibatis.annotations.Select("SELECT * FROM fruit_sales_return WHERE return_no = #{returnNo} LIMIT 1")
    SalesReturnDO selectByReturnNoIncludeDeleted(@org.apache.ibatis.annotations.Param("returnNo") String returnNo);

    default int updateByIdAndStatus(@Param("id") Long id,
                                    @Param("expectedStatus") String expectedStatus,
                                    @Param("updateObj") SalesReturnDO updateObj) {
        return update(updateObj, new LambdaUpdateWrapper<SalesReturnDO>()
                .eq(SalesReturnDO::getId, id)
                .eq(SalesReturnDO::getStatus, expectedStatus));
    }

}
