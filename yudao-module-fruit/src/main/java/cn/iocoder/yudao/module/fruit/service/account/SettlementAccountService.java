package cn.iocoder.yudao.module.fruit.service.account;

import java.util.*;
import javax.validation.*;
import cn.iocoder.yudao.module.fruit.controller.admin.account.vo.*;
import cn.iocoder.yudao.module.fruit.dal.dataobject.account.SettlementAccountDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;

/**
 * 收付款结算账户 Service 接口
 *
 * @author backend-dev
 */
public interface SettlementAccountService {

    /**
     * 创建收付款结算账户
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createSettlementAccount(@Valid SettlementAccountSaveReqVO createReqVO);

    /**
     * 更新收付款结算账户
     *
     * @param updateReqVO 更新信息
     */
    void updateSettlementAccount(@Valid SettlementAccountSaveReqVO updateReqVO);

    /**
     * 删除收付款结算账户
     *
     * @param id 编号
     */
    void deleteSettlementAccount(Long id);

    /**
    * 批量删除收付款结算账户
    *
    * @param ids 编号
    */
    void deleteSettlementAccountList(List<Long> ids);

    /**
     * 获得收付款结算账户
     *
     * @param id 编号
     * @return 收付款结算账户
     */
    SettlementAccountDO getSettlementAccount(Long id);

    /**
     * 获得收付款结算账户分页
     *
     * @param pageReqVO 分页查询
     * @return 收付款结算账户分页
     */
    PageResult<SettlementAccountDO> getSettlementAccountPage(SettlementAccountPageReqVO pageReqVO);


    /**
     * 获得结算账户精简列表
     *
     * @return 结算账户列表
     */
    List<SettlementAccountDO> getSettlementAccountList();

}
