package cn.iocoder.yudao.module.fruit.service.sales;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.fruit.controller.admin.sales.vo.claim.ClaimPageReqVO;
import cn.iocoder.yudao.module.fruit.controller.admin.sales.vo.claim.ClaimSaveReqVO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.sales.ClaimDO;

import javax.validation.Valid;
import java.util.List;

/**
 * 客户质量索赔单 Service 接口
 *
 * @author backend-dev
 */
public interface ClaimService {

    Long createClaim(@Valid ClaimSaveReqVO createReqVO);

    void updateClaim(@Valid ClaimSaveReqVO updateReqVO);

    void deleteClaim(Long id);

    void deleteClaimList(List<Long> ids);

    ClaimDO getClaim(Long id);

    PageResult<ClaimDO> getClaimPage(ClaimPageReqVO pageReqVO);

    void confirmClaim(Long id);

    void cancelClaim(Long id);

}
