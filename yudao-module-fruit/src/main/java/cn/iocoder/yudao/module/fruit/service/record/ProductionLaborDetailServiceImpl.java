package cn.iocoder.yudao.module.fruit.service.record;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.fruit.controller.admin.record.vo.ProductionLaborDetailPageReqVO;
import cn.iocoder.yudao.module.fruit.controller.admin.record.vo.ProductionLaborDetailSummaryRespVO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.record.ProductionLaborDetailDO;
import cn.iocoder.yudao.module.fruit.dal.mysql.record.ProductionLaborDetailMapper;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.stream.Collectors;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.fruit.enums.ErrorCodeConstants.PAYROLL_LABOR_DETAIL_NOT_FOUND;
import static cn.iocoder.yudao.module.fruit.enums.ErrorCodeConstants.PAYROLL_LABOR_DETAIL_SETTLED_IMMUTABLE;

/**
 * 生产计件明细 Service 实现类
 *
 * @author backend-dev
 */
@Service
public class ProductionLaborDetailServiceImpl implements ProductionLaborDetailService {

    private static final String SETTLING_SETTLED = "SETTLED";

    @Resource
    private ProductionLaborDetailMapper laborDetailMapper;

    @Override
    public PageResult<ProductionLaborDetailDO> getLaborDetailPage(ProductionLaborDetailPageReqVO pageReqVO) {
        return laborDetailMapper.selectPage(pageReqVO);
    }

    @Override
    public List<ProductionLaborDetailSummaryRespVO> getLaborDetailSummary(Long employeeId, Long processTypeId, String settlementStatus) {
        List<ProductionLaborDetailMapper.ProductionLaborDetailSummaryRow> rows =
                laborDetailMapper.selectSummary(employeeId, processTypeId, settlementStatus);
        return rows.stream().map(row -> {
            ProductionLaborDetailSummaryRespVO vo = new ProductionLaborDetailSummaryRespVO();
            vo.setEmployeeId(row.getEmployeeId());
            vo.setFruitTypeId(row.getFruitTypeId());
            vo.setProcessTypeId(row.getProcessTypeId());
            vo.setProductionDate(row.getProductionDate());
            vo.setQuantity(row.getQuantity());
            vo.setAmount(row.getAmount());
            return vo;
        }).collect(Collectors.toList());
    }

    @Override
    public void updateLaborDetail(Long id, ProductionLaborDetailDO updateDO) {
        ProductionLaborDetailDO existing = laborDetailMapper.selectById(id);
        if (existing == null) {
            throw exception(PAYROLL_LABOR_DETAIL_NOT_FOUND);
        }
        // LOW-3 收口：已结算明细不可改（INV-9）
        if (SETTLING_SETTLED.equals(existing.getSettlementStatus())) {
            throw exception(PAYROLL_LABOR_DETAIL_SETTLED_IMMUTABLE);
        }
        laborDetailMapper.updateById(updateDO);
    }

}
