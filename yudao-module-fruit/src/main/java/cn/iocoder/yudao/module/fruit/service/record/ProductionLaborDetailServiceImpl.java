package cn.iocoder.yudao.module.fruit.service.record;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.fruit.controller.admin.record.vo.ProductionLaborDetailPageReqVO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.record.ProductionLaborDetailDO;
import cn.iocoder.yudao.module.fruit.dal.mysql.record.ProductionLaborDetailMapper;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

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

}
