package cn.iocoder.yudao.module.fruit.service.word;

import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.common.util.json.JsonUtils;
import cn.iocoder.yudao.module.fruit.controller.admin.word.vo.FruitWordReportRecordPageReqVO;
import cn.iocoder.yudao.module.fruit.controller.admin.word.vo.FruitWordReportRecordRespVO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.word.FruitWordReportRecordDO;
import cn.iocoder.yudao.module.fruit.dal.mysql.word.FruitWordReportRecordMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;

import static cn.iocoder.yudao.module.fruit.enums.ErrorCodeConstants.WORD_REPORT_NOT_EXISTS;

/**
 * Word 报告生成记录服务实现
 */
@Service
public class FruitWordReportRecordServiceImpl implements FruitWordReportRecordService {

    @Resource
    private FruitWordReportRecordMapper recordMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long saveRecord(String reportType, String bizNo, String title, Long customerId, String customerName,
                           Object params, Object data) {
        String safeBizNo = StrUtil.isBlank(bizNo) ? "" : StrUtil.maxLength(bizNo, 100);
        FruitWordReportRecordDO exists = recordMapper.selectByTypeAndBizNo(reportType, safeBizNo);
        if (exists != null) {
            return exists.getId();
        }
        FruitWordReportRecordDO record = FruitWordReportRecordDO.builder()
                .reportType(reportType)
                .bizNo(safeBizNo)
                .title(StrUtil.maxLength(title, 200))
                .customerId(customerId)
                .customerName(StrUtil.maxLength(customerName, 100))
                .paramsJson(params == null ? null : JsonUtils.toJsonString(params))
                .dataJson(data == null ? null : JsonUtils.toJsonString(data))
                .build();
        recordMapper.insert(record);
        return record.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean submitRecord(String reportType, String bizNo, String title, Long customerId, String customerName,
                                String paramsJson, String dataJson) {
        String safeBizNo = StrUtil.isBlank(bizNo) ? "" : StrUtil.maxLength(bizNo, 100);
        if (recordMapper.selectByTypeAndBizNo(reportType, safeBizNo) != null) {
            return false;
        }
        FruitWordReportRecordDO record = FruitWordReportRecordDO.builder()
                .reportType(reportType)
                .bizNo(safeBizNo)
                .title(StrUtil.maxLength(title, 200))
                .customerId(customerId)
                .customerName(StrUtil.maxLength(customerName, 100))
                .paramsJson(paramsJson)
                .dataJson(dataJson)
                .build();
        recordMapper.insert(record);
        return true;
    }

    @Override
    public PageResult<FruitWordReportRecordRespVO> getRecordPage(FruitWordReportRecordPageReqVO reqVO) {
        PageResult<FruitWordReportRecordDO> page = recordMapper.selectPage(reqVO);
        return new PageResult<>(BeanUtils.toBean(page.getList(), FruitWordReportRecordRespVO.class), page.getTotal());
    }

    @Override
    public FruitWordReportRecordRespVO getRecord(Long id) {
        FruitWordReportRecordDO record = recordMapper.selectById(id);
        if (record == null) {
            throw ServiceExceptionUtil.exception(WORD_REPORT_NOT_EXISTS);
        }
        return BeanUtils.toBean(record, FruitWordReportRecordRespVO.class);
    }

    @Override
    public void deleteRecord(Long id) {
        if (recordMapper.selectById(id) == null) {
            throw ServiceExceptionUtil.exception(WORD_REPORT_NOT_EXISTS);
        }
        recordMapper.deleteById(id);
    }

}
