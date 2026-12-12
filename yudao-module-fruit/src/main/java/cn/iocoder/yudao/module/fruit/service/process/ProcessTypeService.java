package cn.iocoder.yudao.module.fruit.service.process;

import java.util.*;
import javax.validation.*;
import cn.iocoder.yudao.module.fruit.controller.admin.process.vo.*;
import cn.iocoder.yudao.module.fruit.dal.dataobject.process.ProcessTypeDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;

/**
 * 工序字典 Service 接口
 *
 * @author backend-dev
 */
public interface ProcessTypeService {

    /**
     * 创建工序字典
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createProcessType(@Valid ProcessTypeSaveReqVO createReqVO);

    /**
     * 更新工序字典
     *
     * @param updateReqVO 更新信息
     */
    void updateProcessType(@Valid ProcessTypeSaveReqVO updateReqVO);

    /**
     * 删除工序字典
     *
     * @param id 编号
     */
    void deleteProcessType(Long id);

    /**
    * 批量删除工序字典
    *
    * @param ids 编号
    */
    void deleteProcessTypeList(List<Long> ids);

    /**
     * 获得工序字典
     *
     * @param id 编号
     * @return 工序字典
     */
    ProcessTypeDO getProcessType(Long id);

    /**
     * 获得工序字典分页
     *
     * @param pageReqVO 分页查询
     * @return 工序字典分页
     */
    PageResult<ProcessTypeDO> getProcessTypePage(ProcessTypePageReqVO pageReqVO);


    /**
     * 获得工序精简列表
     *
     * @return 工序列表
     */
    List<ProcessTypeDO> getProcessTypeList();

}
