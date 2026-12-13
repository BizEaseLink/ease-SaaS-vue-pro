package cn.iocoder.yudao.module.fruit.service.location;

import java.util.*;
import javax.validation.*;
import cn.iocoder.yudao.module.fruit.controller.admin.location.vo.*;
import cn.iocoder.yudao.module.fruit.dal.dataobject.location.WarehouseLocationDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;

/**
 * 库位/冰库分区 Service 接口
 *
 * @author backend-dev
 */
public interface WarehouseLocationService {

    /**
     * 创建库位/冰库分区
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createWarehouseLocation(@Valid WarehouseLocationSaveReqVO createReqVO);

    /**
     * 更新库位/冰库分区
     *
     * @param updateReqVO 更新信息
     */
    void updateWarehouseLocation(@Valid WarehouseLocationSaveReqVO updateReqVO);

    /**
     * 删除库位/冰库分区
     *
     * @param id 编号
     */
    void deleteWarehouseLocation(Long id);

    /**
    * 批量删除库位/冰库分区
    *
    * @param ids 编号
    */
    void deleteWarehouseLocationList(List<Long> ids);

    /**
     * 获得库位/冰库分区
     *
     * @param id 编号
     * @return 库位/冰库分区
     */
    WarehouseLocationDO getWarehouseLocation(Long id);

    /**
     * 获得库位/冰库分区分页
     *
     * @param pageReqVO 分页查询
     * @return 库位/冰库分区分页
     */
    PageResult<WarehouseLocationDO> getWarehouseLocationPage(WarehouseLocationPageReqVO pageReqVO);


    /**
     * 获得库位精简列表
     *
     * @param warehouseType 仓库类型过滤（可选，RAW/PRODUCT；JOIN 仓库表按类型过滤）
     * @return 库位列表
     */
    List<WarehouseLocationDO> getWarehouseLocationList(String warehouseType);

}
