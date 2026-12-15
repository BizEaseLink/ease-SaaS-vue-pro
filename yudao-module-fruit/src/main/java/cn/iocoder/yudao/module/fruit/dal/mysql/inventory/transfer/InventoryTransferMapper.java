package cn.iocoder.yudao.module.fruit.dal.mysql.inventory.transfer;

import java.util.*;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.fruit.controller.admin.inventory.vo.transfer.InventoryTransferPageReqVO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.inventory.transfer.InventoryTransferDO;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 库存调拨单（头）Mapper
 *
 * @author backend-dev
 */
@Mapper
public interface InventoryTransferMapper extends BaseMapperX<InventoryTransferDO> {

    default PageResult<InventoryTransferDO> selectPage(InventoryTransferPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<InventoryTransferDO>()
                .eqIfPresent(InventoryTransferDO::getTransferNo, reqVO.getTransferNo())
                .eqIfPresent(InventoryTransferDO::getFromWarehouseId, reqVO.getFromWarehouseId())
                .eqIfPresent(InventoryTransferDO::getToWarehouseId, reqVO.getToWarehouseId())
                .eqIfPresent(InventoryTransferDO::getStatus, reqVO.getStatus())
                .orderByDesc(InventoryTransferDO::getId));
    }

    // [D13-A] 含已删除行的调拨单号查询（绕过逻辑删除）
    @org.apache.ibatis.annotations.Select("SELECT * FROM fruit_inventory_transfer WHERE transfer_no = #{transferNo} LIMIT 1")
    InventoryTransferDO selectByTransferNoIncludeDeleted(@org.apache.ibatis.annotations.Param("transferNo") String transferNo);

    default InventoryTransferDO selectByTransferNo(String transferNo) {
        return selectOne(InventoryTransferDO::getTransferNo, transferNo);
    }

    /**
     * 条件更新：仅当状态等于 expectedStatus 时更新，影响行数=0 表示状态已被并发变更
     */
    default int updateByIdAndStatus(@Param("id") Long id,
                                    @Param("expectedStatus") String expectedStatus,
                                    @Param("updateObj") InventoryTransferDO updateObj) {
        return update(updateObj, new LambdaUpdateWrapper<InventoryTransferDO>()
                .eq(InventoryTransferDO::getId, id)
                .eq(InventoryTransferDO::getStatus, expectedStatus));
    }

}
