package cn.iocoder.yudao.module.fruit.service.record;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.fruit.controller.admin.record.vo.ProductionLaborDetailPageReqVO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.record.ProductionLaborDetailDO;

/**
 * 生产计件明细 Service（结算留阶段 4，本阶段只生成/冲销/查询）
 *
 * @author backend-dev
 */
public interface ProductionLaborDetailService {

    /**
     * 获得计件明细分页
     *
     * @param pageReqVO 分页查询
     * @return 分页
     */
    PageResult<ProductionLaborDetailDO> getLaborDetailPage(ProductionLaborDetailPageReqVO pageReqVO);

}
