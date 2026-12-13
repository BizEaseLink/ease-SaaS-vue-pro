package cn.iocoder.yudao.module.fruit.dal.mysql.warehouse;

import java.util.*;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.fruit.dal.dataobject.warehouse.WarehouseDO;
import org.apache.ibatis.annotations.Mapper;
import cn.iocoder.yudao.module.fruit.controller.admin.warehouse.vo.*;

/**
 * 仓库 Mapper
 *
 * @author backend-dev
 */
@Mapper
public interface WarehouseMapper extends BaseMapperX<WarehouseDO> {

    default PageResult<WarehouseDO> selectPage(WarehousePageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<WarehouseDO>()
                .eqIfPresent(WarehouseDO::getCode, reqVO.getCode())
                .likeIfPresent(WarehouseDO::getName, reqVO.getName())
                .eqIfPresent(WarehouseDO::getType, reqVO.getType())
                .eqIfPresent(WarehouseDO::getSort, reqVO.getSort())
                .eqIfPresent(WarehouseDO::getStatus, reqVO.getStatus())
                .eqIfPresent(WarehouseDO::getRemark, reqVO.getRemark())
                .betweenIfPresent(WarehouseDO::getCreateTime, reqVO.getCreateTime())
                .orderByDesc(WarehouseDO::getId));
    }



    // [D13-A] 含已删除行的编码查询（raw SQL 绕过逻辑删除，租户拦截器自动追加 tenant_id）
    @org.apache.ibatis.annotations.Select("SELECT * FROM fruit_warehouse WHERE code = #{code} LIMIT 1")
    WarehouseDO selectByCodeIncludeDeleted(@org.apache.ibatis.annotations.Param("code") String code);

    default WarehouseDO selectByCode(String code) {
        return selectOne(WarehouseDO::getCode, code);
    }

}
