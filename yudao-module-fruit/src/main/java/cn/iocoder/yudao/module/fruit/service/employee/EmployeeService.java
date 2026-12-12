package cn.iocoder.yudao.module.fruit.service.employee;

import java.util.*;
import javax.validation.*;
import cn.iocoder.yudao.module.fruit.controller.admin.employee.vo.*;
import cn.iocoder.yudao.module.fruit.dal.dataobject.employee.EmployeeDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;

/**
 * 员工档案（不登录） Service 接口
 *
 * @author backend-dev
 */
public interface EmployeeService {

    /**
     * 创建员工档案（不登录）
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createEmployee(@Valid EmployeeSaveReqVO createReqVO);

    /**
     * 更新员工档案（不登录）
     *
     * @param updateReqVO 更新信息
     */
    void updateEmployee(@Valid EmployeeSaveReqVO updateReqVO);

    /**
     * 删除员工档案（不登录）
     *
     * @param id 编号
     */
    void deleteEmployee(Long id);

    /**
    * 批量删除员工档案（不登录）
    *
    * @param ids 编号
    */
    void deleteEmployeeList(List<Long> ids);

    /**
     * 获得员工档案（不登录）
     *
     * @param id 编号
     * @return 员工档案（不登录）
     */
    EmployeeDO getEmployee(Long id);

    /**
     * 获得员工档案（不登录）分页
     *
     * @param pageReqVO 分页查询
     * @return 员工档案（不登录）分页
     */
    PageResult<EmployeeDO> getEmployeePage(EmployeePageReqVO pageReqVO);


    /**
     * 获得员工档案精简列表
     *
     * @return 员工档案列表
     */
    List<EmployeeDO> getEmployeeList();

}
