package cn.iocoder.yudao.module.fruit.service.employee;

import cn.hutool.core.collection.CollUtil;
import org.springframework.stereotype.Service;
import org.springframework.dao.DuplicateKeyException;
import javax.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import cn.iocoder.yudao.module.fruit.controller.admin.employee.vo.*;
import cn.iocoder.yudao.module.fruit.dal.dataobject.employee.EmployeeDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;

import cn.iocoder.yudao.module.fruit.dal.mysql.employee.EmployeeMapper;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.framework.common.util.collection.CollectionUtils.convertList;
import static cn.iocoder.yudao.framework.common.util.collection.CollectionUtils.diffList;
import static cn.iocoder.yudao.module.fruit.enums.ErrorCodeConstants.*;

/**
 * 员工档案（不登录） Service 实现类
 *
 * @author backend-dev
 */
@Service
@Validated
public class EmployeeServiceImpl implements EmployeeService {

    @Resource
    private EmployeeMapper employeeMapper;
    @Resource
    private cn.iocoder.yudao.module.fruit.service.coderule.CodeRuleService codeRuleService;

    @Override
    public Long createEmployee(EmployeeSaveReqVO createReqVO) {
        // 校验编码唯一
                // 编码为空时按编码规则自动生成（方案 §6.1）
        if (cn.hutool.core.util.StrUtil.isBlank(createReqVO.getCode())) {
            createReqVO.setCode(codeRuleService.createCodeUnique(cn.iocoder.yudao.module.fruit.enums.coderule.CodeRuleBizTypeEnum.EMPLOYEE.getBizType(),
                    code -> validateEmployeeCodeUnique(null, code)));
        }
        // 校验编码唯一
        validateEmployeeCodeUnique(null, createReqVO.getCode());
        // 插入
        EmployeeDO employee = BeanUtils.toBean(createReqVO, EmployeeDO.class);
        try {
            employeeMapper.insert(employee);
        } catch (DuplicateKeyException e) { // [D13-C′] 并发兜底
            throw exception(EMPLOYEE_CODE_DUPLICATE);
        }

        // 返回
        return employee.getId();
    }

    @Override
    public void updateEmployee(EmployeeSaveReqVO updateReqVO) {
        // 校验存在
        validateEmployeeExists(updateReqVO.getId());
        // 校验编码唯一
        validateEmployeeCodeUnique(updateReqVO.getId(), updateReqVO.getCode());
        // 更新
        EmployeeDO updateObj = BeanUtils.toBean(updateReqVO, EmployeeDO.class);
        try {
            employeeMapper.updateById(updateObj);
        } catch (DuplicateKeyException e) { // [D13-C′] 并发兜底
            throw exception(EMPLOYEE_CODE_DUPLICATE);
        }
    }

    @Override
    public void deleteEmployee(Long id) {
        // 校验存在
        validateEmployeeExists(id);
        // 删除
        employeeMapper.deleteById(id);
    }

    @Override
        public void deleteEmployeeList(List<Long> ids) {
        // 删除
        employeeMapper.deleteByIds(ids);
        }



    private void validateEmployeeCodeUnique(Long id, String code) {
        EmployeeDO employee = employeeMapper.selectByCodeIncludeDeleted(code);
        if (employee == null) {
            return;
        }
        if (id == null || !id.equals(employee.getId())) {
            throw exception(EMPLOYEE_CODE_DUPLICATE);
        }
    }

    private void validateEmployeeExists(Long id) {
        if (employeeMapper.selectById(id) == null) {
            throw exception(EMPLOYEE_NOT_EXISTS);
        }
    }

    @Override
    public EmployeeDO getEmployee(Long id) {
        return employeeMapper.selectById(id);
    }

    @Override
    public PageResult<EmployeeDO> getEmployeePage(EmployeePageReqVO pageReqVO) {
        return employeeMapper.selectPage(pageReqVO);
    }

    @Override
    public List<EmployeeDO> getEmployeeList() {
        return employeeMapper.selectList();
    }

}
