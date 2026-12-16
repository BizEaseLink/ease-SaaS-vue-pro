package cn.iocoder.yudao.module.fruit.dal.mysql.sales;

import java.util.*;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.fruit.controller.admin.sales.vo.claim.ClaimPageReqVO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.sales.ClaimDO;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 客户质量索赔单（头）Mapper
 *
 * @author backend-dev
 */
@Mapper
public interface ClaimMapper extends BaseMapperX<ClaimDO> {

    default PageResult<ClaimDO> selectPage(ClaimPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<ClaimDO>()
                .eqIfPresent(ClaimDO::getClaimNo, reqVO.getClaimNo())
                .eqIfPresent(ClaimDO::getCustomerId, reqVO.getCustomerId())
                .eqIfPresent(ClaimDO::getStatus, reqVO.getStatus())
                .orderByDesc(ClaimDO::getId));
    }

    default ClaimDO selectByClaimNo(String claimNo) {
        return selectOne(ClaimDO::getClaimNo, claimNo);
    }

    // [D13-A] 含已删除行的索赔单号查询（绕过逻辑删除）
    @org.apache.ibatis.annotations.Select("SELECT * FROM fruit_claim WHERE claim_no = #{claimNo} LIMIT 1")
    ClaimDO selectByClaimNoIncludeDeleted(@org.apache.ibatis.annotations.Param("claimNo") String claimNo);

    default int updateByIdAndStatus(@Param("id") Long id,
                                    @Param("expectedStatus") String expectedStatus,
                                    @Param("updateObj") ClaimDO updateObj) {
        return update(updateObj, new LambdaUpdateWrapper<ClaimDO>()
                .eq(ClaimDO::getId, id)
                .eq(ClaimDO::getStatus, expectedStatus));
    }

}
