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

/**
 * 生产计件明细 Service 实现类
 *
 * @author backend-dev
 */
@Service
public class ProductionLaborDetailServiceImpl implements ProductionLaborDetailService {

    @Resource
    private ProductionLaborDetailMapper laborDetailMapper;

    @Override
    public PageResult<ProductionLaborDetailDO> getLaborDetailPage(ProductionLaborDetailPageReqVO pageReqVO) {
        return laborDetailMapper.selectPage(pageReqVO);
    }

    @Override
    public ProductionLaborDetailDO getLaborDetail(Long id) {
        return laborDetailMapper.selectById(id);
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

}
