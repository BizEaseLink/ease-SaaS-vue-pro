package cn.iocoder.yudao.module.fruit.service.record;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.fruit.controller.admin.record.vo.ProductionLaborDetailPageReqVO;
import cn.iocoder.yudao.module.fruit.controller.admin.record.vo.ProductionLaborDetailSummaryRespVO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.record.ProductionLaborDetailDO;

import java.util.List;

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

    /**
     * 获得计件明细（按编号，供打印等明细场景）
     *
     * @param id 编号
     * @return 计件明细
     */
    ProductionLaborDetailDO getLaborDetail(Long id);


    /**
     * 计件明细汇总（按员工/品种/工序/日期分组）
     *
     * @param employeeId        员工编号（可选）
     * @param processTypeId     工序编号（可选）
     * @param settlementStatus  结算状态（可选）
     * @return 汇总列表
     */
    List<ProductionLaborDetailSummaryRespVO> getLaborDetailSummary(Long employeeId, Long processTypeId, String settlementStatus);

}
