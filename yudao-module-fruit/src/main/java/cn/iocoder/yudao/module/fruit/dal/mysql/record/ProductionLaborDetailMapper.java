package cn.iocoder.yudao.module.fruit.dal.mysql.record;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.fruit.controller.admin.record.vo.ProductionLaborDetailPageReqVO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.record.ProductionLaborDetailDO;
import org.apache.ibatis.annotations.Mapper;

/**
 * 生产计件明细 Mapper
 *
 * @author backend-dev
 */
@Mapper
public interface ProductionLaborDetailMapper extends BaseMapperX<ProductionLaborDetailDO> {

    default PageResult<ProductionLaborDetailDO> selectPage(ProductionLaborDetailPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<ProductionLaborDetailDO>()
                .eqIfPresent(ProductionLaborDetailDO::getProductionRecordId, reqVO.getProductionRecordId())
                .eqIfPresent(ProductionLaborDetailDO::getEmployeeId, reqVO.getEmployeeId())
                .eqIfPresent(ProductionLaborDetailDO::getProcessTypeId, reqVO.getProcessTypeId())
                .eqIfPresent(ProductionLaborDetailDO::getSettlementStatus, reqVO.getSettlementStatus())
                .orderByDesc(ProductionLaborDetailDO::getId));
    }

}
