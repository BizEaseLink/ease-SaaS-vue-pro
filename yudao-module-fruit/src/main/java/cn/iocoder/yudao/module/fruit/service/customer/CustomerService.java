package cn.iocoder.yudao.module.fruit.service.customer;

import java.util.*;
import javax.validation.*;
import cn.iocoder.yudao.module.fruit.controller.admin.customer.vo.*;
import cn.iocoder.yudao.module.fruit.dal.dataobject.customer.CustomerDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;

/**
 * 客户 Service 接口
 *
 * @author backend-dev
 */
public interface CustomerService {

    /**
     * 创建客户
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createCustomer(@Valid CustomerSaveReqVO createReqVO);

    /**
     * 更新客户
     *
     * @param updateReqVO 更新信息
     */
    void updateCustomer(@Valid CustomerSaveReqVO updateReqVO);

    /**
     * 删除客户
     *
     * @param id 编号
     */
    void deleteCustomer(Long id);

    /**
    * 批量删除客户
    *
    * @param ids 编号
    */
    void deleteCustomerList(List<Long> ids);

    /**
     * 获得客户
     *
     * @param id 编号
     * @return 客户
     */
    CustomerDO getCustomer(Long id);

    /**
     * 获得客户分页
     *
     * @param pageReqVO 分页查询
     * @return 客户分页
     */
    PageResult<CustomerDO> getCustomerPage(CustomerPageReqVO pageReqVO);


    /**
     * 获得客户精简列表
     *
     * @return 客户列表
     */
    List<CustomerDO> getCustomerList();

}
