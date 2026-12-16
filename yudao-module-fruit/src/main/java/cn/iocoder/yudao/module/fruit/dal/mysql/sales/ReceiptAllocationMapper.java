package cn.iocoder.yudao.module.fruit.dal.mysql.sales;

import java.util.*;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.fruit.dal.dataobject.sales.ReceiptAllocationDO;
import org.apache.ibatis.annotations.Mapper;

/**
 * 收款核销分配 Mapper
 *
 * @author backend-dev
 */
@Mapper
public interface ReceiptAllocationMapper extends BaseMapperX<ReceiptAllocationDO> {

    default List<ReceiptAllocationDO> selectListByReceiptId(Long receiptId) {
        return selectList(ReceiptAllocationDO::getReceiptId, receiptId);
    }

    default void deleteByReceiptId(Long receiptId) {
        delete(ReceiptAllocationDO::getReceiptId, receiptId);
    }

}
