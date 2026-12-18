package cn.iocoder.yudao.module.fruit.dal.mysql.sales;

import java.util.*;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.fruit.controller.admin.sales.vo.receivable.AccountsReceivablePageReqVO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.sales.AccountsReceivableDO;
import org.apache.ibatis.annotations.Mapper;

/**
 * 应收记录 Mapper
 *
 * @author backend-dev
 */
@Mapper
public interface AccountsReceivableMapper extends BaseMapperX<AccountsReceivableDO> {

    default PageResult<AccountsReceivableDO> selectPage(AccountsReceivablePageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<AccountsReceivableDO>()
                .eqIfPresent(AccountsReceivableDO::getArNo, reqVO.getArNo())
                .eqIfPresent(AccountsReceivableDO::getCustomerId, reqVO.getCustomerId())
                .inIfPresent(AccountsReceivableDO::getStatus, reqVO.getStatus())
                .geIfPresent(AccountsReceivableDO::getId, reqVO.getIdStart())
                .orderByDesc(AccountsReceivableDO::getId));
    }

    default AccountsReceivableDO selectByDeliveryId(Long deliveryId) {
        return selectOne(AccountsReceivableDO::getDeliveryId, deliveryId);
    }

    /**
     * 查询某客户所有未 FULLY_SETTLED 的应收（按 id 升序，最早优先）
     */
    default List<AccountsReceivableDO> selectOpenListByCustomerId(Long customerId) {
        return selectList(new LambdaQueryWrapperX<AccountsReceivableDO>()
                .eq(AccountsReceivableDO::getCustomerId, customerId)
                .ne(AccountsReceivableDO::getStatus, "FULLY_SETTLED")
                .orderByAsc(AccountsReceivableDO::getId));
    }

    /**
     * 累加折让金额（conditional increment，累计折让 ≤ 可扣减上限防负余额，M-2）
     */
    default int increaseDiscountedAmount(Long id, java.math.BigDecimal delta) {
        return update(null, new com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper<AccountsReceivableDO>()
                .eq(AccountsReceivableDO::getId, id)
                .apply("discounted_amount + {0} <= original_amount", delta)
                .setSql("discounted_amount = discounted_amount + " + delta.toPlainString()));
    }

    /**
     * 累加应收调整金额（退货等冲减，conditional increment，累计调整 ≤ 可扣减上限防负余额，M-2）
     */
    default int increaseAdjustedAmount(Long id, java.math.BigDecimal delta) {
        return update(null, new com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper<AccountsReceivableDO>()
                .eq(AccountsReceivableDO::getId, id)
                .apply("adjusted_amount + {0} <= original_amount", delta)
                .setSql("adjusted_amount = adjusted_amount + " + delta.toPlainString()));
    }

    /**
     * 累加核销金额（conditional increment）
     */
    default int increaseAllocatedAmount(Long id, java.math.BigDecimal delta) {
        return update(null, new com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper<AccountsReceivableDO>()
                .eq(AccountsReceivableDO::getId, id)
                .setSql("allocated_amount = allocated_amount + " + delta.toPlainString()));
    }

    /**
     * 重算应收余额与状态：balance = original − discounted − adjusted − allocated
     */
    default int recalcBalanceAndStatus(Long id) {
        return update(null, new com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper<AccountsReceivableDO>()
                .eq(AccountsReceivableDO::getId, id)
                .setSql("balance_amount = original_amount - discounted_amount - adjusted_amount - allocated_amount")
                .setSql("status = CASE WHEN original_amount - discounted_amount - adjusted_amount - allocated_amount <= 0 "
                        + "THEN 'FULLY_SETTLED' "
                        + "WHEN allocated_amount > 0 THEN 'PARTIAL' "
                        + "ELSE 'OPEN' END"));
    }

    /** 看板：应收余额合计（待收款全量，D36） */
    @org.apache.ibatis.annotations.Select("SELECT CAST(COALESCE(SUM(balance_amount), 0) AS DECIMAL(14,2)) "
            + "FROM fruit_accounts_receivable WHERE deleted = 0")
    java.math.BigDecimal sumBalanceAmount();

}
