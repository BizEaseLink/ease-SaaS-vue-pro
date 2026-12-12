package cn.iocoder.yudao.module.fruit.service.customer;

import cn.hutool.core.collection.CollUtil;
import org.springframework.stereotype.Service;
import org.springframework.dao.DuplicateKeyException;
import javax.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import cn.iocoder.yudao.module.fruit.controller.admin.customer.vo.*;
import cn.iocoder.yudao.module.fruit.dal.dataobject.customer.CustomerDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;

import cn.iocoder.yudao.module.fruit.dal.mysql.customer.CustomerMapper;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.framework.common.util.collection.CollectionUtils.convertList;
import static cn.iocoder.yudao.framework.common.util.collection.CollectionUtils.diffList;
import static cn.iocoder.yudao.module.fruit.enums.ErrorCodeConstants.*;

/**
 * 客户 Service 实现类
 *
 * @author backend-dev
 */
@Service
@Validated
public class CustomerServiceImpl implements CustomerService {

    @Resource
    private CustomerMapper customerMapper;
    @Resource
    private cn.iocoder.yudao.module.fruit.service.coderule.CodeRuleService codeRuleService;

    @Override
    public Long createCustomer(CustomerSaveReqVO createReqVO) {
        // 校验编码唯一
                // 编码为空时按编码规则自动生成（方案 §6.1）
        if (cn.hutool.core.util.StrUtil.isBlank(createReqVO.getCode())) {
            createReqVO.setCode(codeRuleService.createCodeUnique(cn.iocoder.yudao.module.fruit.enums.coderule.CodeRuleBizTypeEnum.CUSTOMER.getBizType(),
                    code -> validateCustomerCodeUnique(null, code)));
        }
        // 校验编码唯一
        validateCustomerCodeUnique(null, createReqVO.getCode());
        // 插入
        CustomerDO customer = BeanUtils.toBean(createReqVO, CustomerDO.class);
        try {
            customerMapper.insert(customer);
        } catch (DuplicateKeyException e) { // [D13-C′] 并发兜底
            throw exception(CUSTOMER_CODE_DUPLICATE);
        }

        // 返回
        return customer.getId();
    }

    @Override
    public void updateCustomer(CustomerSaveReqVO updateReqVO) {
        // 校验存在
        validateCustomerExists(updateReqVO.getId());
        // 校验编码唯一
        validateCustomerCodeUnique(updateReqVO.getId(), updateReqVO.getCode());
        // 更新
        CustomerDO updateObj = BeanUtils.toBean(updateReqVO, CustomerDO.class);
        try {
            customerMapper.updateById(updateObj);
        } catch (DuplicateKeyException e) { // [D13-C′] 并发兜底
            throw exception(CUSTOMER_CODE_DUPLICATE);
        }
    }

    @Override
    public void deleteCustomer(Long id) {
        // 校验存在
        validateCustomerExists(id);
        // 删除
        customerMapper.deleteById(id);
    }

    @Override
        public void deleteCustomerList(List<Long> ids) {
        // 删除
        customerMapper.deleteByIds(ids);
        }



    private void validateCustomerCodeUnique(Long id, String code) {
        CustomerDO customer = customerMapper.selectByCodeIncludeDeleted(code);
        if (customer == null) {
            return;
        }
        if (id == null || !id.equals(customer.getId())) {
            throw exception(CUSTOMER_CODE_DUPLICATE);
        }
    }

    private void validateCustomerExists(Long id) {
        if (customerMapper.selectById(id) == null) {
            throw exception(CUSTOMER_NOT_EXISTS);
        }
    }

    @Override
    public CustomerDO getCustomer(Long id) {
        return customerMapper.selectById(id);
    }

    @Override
    public PageResult<CustomerDO> getCustomerPage(CustomerPageReqVO pageReqVO) {
        return customerMapper.selectPage(pageReqVO);
    }

    @Override
    public List<CustomerDO> getCustomerList() {
        return customerMapper.selectList();
    }

}
