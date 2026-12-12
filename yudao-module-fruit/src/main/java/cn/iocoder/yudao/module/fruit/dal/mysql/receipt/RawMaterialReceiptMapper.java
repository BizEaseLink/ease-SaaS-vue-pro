package cn.iocoder.yudao.module.fruit.dal.mysql.receipt;

import java.util.*;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.fruit.dal.dataobject.receipt.RawMaterialReceiptDO;
import org.apache.ibatis.annotations.Mapper;
import cn.iocoder.yudao.module.fruit.controller.admin.receipt.vo.*;

/**
 * 原料验收单（头）Mapper
 *
 * @author backend-dev
 */
@Mapper
public interface RawMaterialReceiptMapper extends BaseMapperX<RawMaterialReceiptDO> {

    default PageResult<RawMaterialReceiptDO> selectPage(RawMaterialReceiptPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<RawMaterialReceiptDO>()
                .eqIfPresent(RawMaterialReceiptDO::getReceiptNo, reqVO.getReceiptNo())
                .eqIfPresent(RawMaterialReceiptDO::getSupplierId, reqVO.getSupplierId())
                .eqIfPresent(RawMaterialReceiptDO::getProductionBatchId, reqVO.getProductionBatchId())
                .eqIfPresent(RawMaterialReceiptDO::getStatus, reqVO.getStatus())
                .betweenIfPresent(RawMaterialReceiptDO::getReceiptDate, reqVO.getReceiptDate())
                .orderByDesc(RawMaterialReceiptDO::getId));
    }

    // [D13-A] 含已删除行的验收单号查询（raw SQL 绕过逻辑删除，租户拦截器自动追加 tenant_id）
    @org.apache.ibatis.annotations.Select("SELECT * FROM fruit_raw_material_receipt WHERE receipt_no = #{receiptNo} LIMIT 1")
    RawMaterialReceiptDO selectByReceiptNoIncludeDeleted(@org.apache.ibatis.annotations.Param("receiptNo") String receiptNo);

    default RawMaterialReceiptDO selectByReceiptNo(String receiptNo) {
        return selectOne(RawMaterialReceiptDO::getReceiptNo, receiptNo);
    }

}
