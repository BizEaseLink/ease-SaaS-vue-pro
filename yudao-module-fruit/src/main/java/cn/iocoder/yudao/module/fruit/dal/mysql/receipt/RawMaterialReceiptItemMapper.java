package cn.iocoder.yudao.module.fruit.dal.mysql.receipt;

import java.util.*;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.fruit.dal.dataobject.receipt.RawMaterialReceiptItemDO;
import org.apache.ibatis.annotations.Mapper;

/**
 * 原料验收单（明细）Mapper
 *
 * @author backend-dev
 */
@Mapper
public interface RawMaterialReceiptItemMapper extends BaseMapperX<RawMaterialReceiptItemDO> {

    default List<RawMaterialReceiptItemDO> selectListByReceiptId(Long receiptId) {
        return selectList(RawMaterialReceiptItemDO::getReceiptId, receiptId);
    }

    default void deleteByReceiptId(Long receiptId) {
        delete(RawMaterialReceiptItemDO::getReceiptId, receiptId);
    }

}
