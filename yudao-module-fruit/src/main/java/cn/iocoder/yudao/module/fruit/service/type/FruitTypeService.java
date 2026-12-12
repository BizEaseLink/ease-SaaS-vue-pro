package cn.iocoder.yudao.module.fruit.service.type;

import java.util.*;
import javax.validation.*;
import cn.iocoder.yudao.module.fruit.controller.admin.type.vo.*;
import cn.iocoder.yudao.module.fruit.dal.dataobject.type.FruitTypeDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;

/**
 * 水果品种 Service 接口
 *
 * @author backend-dev
 */
public interface FruitTypeService {

    /**
     * 创建水果品种
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createType(@Valid FruitTypeSaveReqVO createReqVO);

    /**
     * 更新水果品种
     *
     * @param updateReqVO 更新信息
     */
    void updateType(@Valid FruitTypeSaveReqVO updateReqVO);

    /**
     * 删除水果品种
     *
     * @param id 编号
     */
    void deleteType(Long id);

    /**
    * 批量删除水果品种
    *
    * @param ids 编号
    */
    void deleteTypeList(List<Long> ids);

    /**
     * 获得水果品种
     *
     * @param id 编号
     * @return 水果品种
     */
    FruitTypeDO getType(Long id);

    /**
     * 获得水果品种分页
     *
     * @param pageReqVO 分页查询
     * @return 水果品种分页
     */
    PageResult<FruitTypeDO> getTypePage(FruitTypePageReqVO pageReqVO);


    /**
     * 获得水果品种精简列表
     *
     * @return 水果品种列表
     */
    List<FruitTypeDO> getTypeList();

}
