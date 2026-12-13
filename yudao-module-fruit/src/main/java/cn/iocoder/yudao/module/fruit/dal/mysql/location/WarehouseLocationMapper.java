package cn.iocoder.yudao.module.fruit.dal.mysql.location;

import java.util.*;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.fruit.dal.dataobject.location.WarehouseLocationDO;
import org.apache.ibatis.annotations.Mapper;
import cn.iocoder.yudao.module.fruit.controller.admin.location.vo.*;

/**
 * 库位/冰库分区 Mapper
 *
 * @author backend-dev
 */
@Mapper
public interface WarehouseLocationMapper extends BaseMapperX<WarehouseLocationDO> {

    default PageResult<WarehouseLocationDO> selectPage(WarehouseLocationPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<WarehouseLocationDO>()
                .eqIfPresent(WarehouseLocationDO::getWarehouseId, reqVO.getWarehouseId())
                .eqIfPresent(WarehouseLocationDO::getCode, reqVO.getCode())
                .likeIfPresent(WarehouseLocationDO::getName, reqVO.getName())
                .eqIfPresent(WarehouseLocationDO::getSort, reqVO.getSort())
                .eqIfPresent(WarehouseLocationDO::getStatus, reqVO.getStatus())
                .eqIfPresent(WarehouseLocationDO::getRemark, reqVO.getRemark())
                .betweenIfPresent(WarehouseLocationDO::getCreateTime, reqVO.getCreateTime())
                .orderByDesc(WarehouseLocationDO::getId));
    }


    // [D13-A] 含已删除行的查询（raw SQL 绕过逻辑删除，租户拦截器自动追加 tenant_id）
    @org.apache.ibatis.annotations.Select("SELECT * FROM fruit_warehouse_location WHERE warehouse_id = #{warehouseId} AND code = #{code} LIMIT 1")
    WarehouseLocationDO selectByWarehouseIdAndCodeIncludeDeleted(@org.apache.ibatis.annotations.Param("warehouseId") Long warehouseId, @org.apache.ibatis.annotations.Param("code") String code);

    default WarehouseLocationDO selectByWarehouseIdAndCode(Long warehouseId, String code) {
        return selectOne(new LambdaQueryWrapperX<WarehouseLocationDO>()
                .eq(WarehouseLocationDO::getWarehouseId, warehouseId)
                .eq(WarehouseLocationDO::getCode, code));
    }

    /**
     * 按所属仓库类型过滤库位（JOIN fruit_warehouse，租户拦截器自动追加 tenant_id）
     */
    @org.apache.ibatis.annotations.Select("SELECT loc.* FROM fruit_warehouse_location loc "
            + "JOIN fruit_warehouse wh ON loc.warehouse_id = wh.id AND wh.deleted = 0 "
            + "WHERE loc.deleted = 0 AND wh.type = #{warehouseType} "
            + "ORDER BY loc.sort ASC, loc.id DESC")
    List<WarehouseLocationDO> selectListByWarehouseType(@org.apache.ibatis.annotations.Param("warehouseType") String warehouseType);

}
