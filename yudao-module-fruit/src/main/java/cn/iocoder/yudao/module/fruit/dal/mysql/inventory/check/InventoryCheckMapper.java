package cn.iocoder.yudao.module.fruit.dal.mysql.inventory.check;

import java.util.*;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.fruit.controller.admin.inventory.vo.check.InventoryCheckPageReqVO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.inventory.check.InventoryCheckDO;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 库存盘点单（头）Mapper
 *
 * @author backend-dev
 */
@Mapper
public interface InventoryCheckMapper extends BaseMapperX<InventoryCheckDO> {

    default PageResult<InventoryCheckDO> selectPage(InventoryCheckPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<InventoryCheckDO>()
                .eqIfPresent(InventoryCheckDO::getCheckNo, reqVO.getCheckNo())
                .eqIfPresent(InventoryCheckDO::getWarehouseId, reqVO.getWarehouseId())
                .eqIfPresent(InventoryCheckDO::getStatus, reqVO.getStatus())
                .geIfPresent(InventoryCheckDO::getCheckTime, reqVO.getCheckTimeStart())
                .leIfPresent(InventoryCheckDO::getCheckTime, reqVO.getCheckTimeEnd())
                .orderByDesc(InventoryCheckDO::getId));
    }

    // [D13-A] 含已删除行的盘点单号查询（绕过逻辑删除）
    @org.apache.ibatis.annotations.Select("SELECT * FROM fruit_inventory_check WHERE check_no = #{checkNo} LIMIT 1")
    InventoryCheckDO selectByCheckNoIncludeDeleted(@org.apache.ibatis.annotations.Param("checkNo") String checkNo);

    default InventoryCheckDO selectByCheckNo(String checkNo) {
        return selectOne(InventoryCheckDO::getCheckNo, checkNo);
    }

    /**
     * 条件更新：仅当状态等于 expectedStatus 时更新，影响行数=0 表示状态已被并发变更
     */
    default int updateByIdAndStatus(@Param("id") Long id,
                                    @Param("expectedStatus") String expectedStatus,
                                    @Param("updateObj") InventoryCheckDO updateObj) {
        return update(updateObj, new LambdaUpdateWrapper<InventoryCheckDO>()
                .eq(InventoryCheckDO::getId, id)
                .eq(InventoryCheckDO::getStatus, expectedStatus));
    }

}
