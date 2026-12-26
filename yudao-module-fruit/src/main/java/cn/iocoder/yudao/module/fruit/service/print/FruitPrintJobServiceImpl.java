package cn.iocoder.yudao.module.fruit.service.print;

import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils;
import cn.iocoder.yudao.module.fruit.controller.admin.print.vo.*;
import cn.iocoder.yudao.module.fruit.controller.admin.label.vo.FruitLabelTemplateRespVO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.label.FruitLabelTemplateVersionDO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.print.FruitPrintJobDO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.print.FruitPrintRecordDO;
import cn.iocoder.yudao.module.fruit.dal.mysql.print.FruitPrintJobMapper;
import cn.iocoder.yudao.module.fruit.dal.mysql.print.FruitPrintRecordMapper;
import cn.iocoder.yudao.module.fruit.service.label.FruitLabelTemplateService;
import cn.iocoder.yudao.module.fruit.service.print.adapter.LabelPrintAdapter;
import cn.iocoder.yudao.module.fruit.service.print.adapter.PrintAdapterFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.fruit.enums.ErrorCodeConstants.*;

/**
 * 标签打印任务与快照服务实现（BE-8.3）
 *
 * 模板与任务分离：打印时冻结模板版本 JSON 与注入后的数据快照，
 * 后续修改/删除模板不影响历史打印记录（INV-9 同源）。
 *
 * @author team-lead
 */
@Service
@Validated
public class FruitPrintJobServiceImpl implements FruitPrintJobService {

    @Resource
    private FruitPrintJobMapper printJobMapper;
    @Resource
    private FruitPrintRecordMapper printRecordMapper;
    @Resource
    private FruitLabelTemplateService templateService;
    @Resource
    private PrintAdapterFactory printAdapterFactory;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public FruitPrintJobRespVO createPrintJob(FruitPrintJobCreateReqVO createReqVO) {
        int printCount = validatePrintCount(createReqVO.getPrintCount());
        String bizType = StrUtil.blankToDefault(createReqVO.getBizType(), "LABEL");
        FruitLabelTemplateRespVO template = templateService.getLabelTemplate(createReqVO.getTemplateId());
        if (!"ENABLED".equals(template.getStatus())) {
            throw exception(PRINT_JOB_TEMPLATE_DISABLED);
        }
        Integer version = createReqVO.getTemplateVersion() == null
                ? template.getCurrentVersion() : createReqVO.getTemplateVersion();
        FruitLabelTemplateVersionDO snapshot = templateService.getVersionSnapshot(template.getId(), version);
        String templateSnapshot = snapshot.getTemplateJson();
        String dataSnapshot = LabelTemplateFieldInjector.inject(
                templateSnapshot, template.getId(), version, createReqVO.getBizId(), bizType, createReqVO.getData());

        LabelPrintAdapter adapter = printAdapterFactory.getAdapter();
        adapter.print(templateSnapshot, dataSnapshot, printCount);

        LocalDateTime now = LocalDateTime.now();
        String operator = resolveOperator();
        FruitPrintJobDO job = new FruitPrintJobDO();
        job.setBizType(bizType);
        job.setBizId(createReqVO.getBizId());
        job.setTemplateId(template.getId());
        job.setTemplateVersion(version);
        job.setPrintCount(printCount);
        job.setStatus("SUCCESS");
        job.setAdapterType(adapter.getType());
        job.setPrintTime(now);
        job.setOperator(operator);
        printJobMapper.insert(job);

        FruitPrintRecordDO record = new FruitPrintRecordDO();
        record.setPrintJobId(job.getId());
        record.setTemplateSnapshot(templateSnapshot);
        record.setDataSnapshot(dataSnapshot);
        record.setPrintCount(printCount);
        record.setPrintTime(now);
        record.setOperator(operator);
        printRecordMapper.insert(record);

        return BeanUtils.toBean(job, FruitPrintJobRespVO.class);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public List<FruitPrintJobRespVO> batchCreatePrintJobs(FruitPrintJobBatchCreateReqVO batchReqVO) {
        int printCount = validatePrintCount(batchReqVO.getPrintCount());
        List<FruitPrintJobRespVO> results = new ArrayList<>(batchReqVO.getBizIds().size());
        for (Long bizId : batchReqVO.getBizIds()) {
            FruitPrintJobCreateReqVO req = new FruitPrintJobCreateReqVO();
            req.setBizType(batchReqVO.getBizType());
            req.setBizId(bizId);
            req.setTemplateId(batchReqVO.getTemplateId());
            req.setTemplateVersion(batchReqVO.getTemplateVersion());
            req.setPrintCount(printCount);
            req.setData(batchReqVO.getData());
            results.add(createPrintJob(req));
        }
        return results;
    }

    @Override
    public PageResult<FruitPrintJobRespVO> getPrintJobPage(FruitPrintJobPageReqVO pageReqVO) {
        return BeanUtils.toBean(printJobMapper.selectPage(pageReqVO), FruitPrintJobRespVO.class);
    }

    @Override
    public FruitPrintJobRespVO getPrintJob(Long id) {
        FruitPrintJobDO job = printJobMapper.selectById(id);
        if (job == null) {
            throw exception(PRINT_JOB_NOT_EXISTS);
        }
        return BeanUtils.toBean(job, FruitPrintJobRespVO.class);
    }

    @Override
    public PageResult<FruitPrintRecordRespVO> getPrintRecordPage(FruitPrintRecordPageReqVO pageReqVO) {
        return BeanUtils.toBean(printRecordMapper.selectPage(pageReqVO), FruitPrintRecordRespVO.class);
    }

    @Override
    public FruitPrintRecordRespVO getPrintRecord(Long id) {
        FruitPrintRecordDO record = printRecordMapper.selectById(id);
        if (record == null) {
            throw exception(PRINT_JOB_NOT_EXISTS);
        }
        return BeanUtils.toBean(record, FruitPrintRecordRespVO.class);
    }

    private int validatePrintCount(Integer printCount) {
        int count = printCount == null ? 1 : printCount;
        if (count < 1 || count > 1000) {
            throw exception(PRINT_JOB_COUNT_INVALID);
        }
        return count;
    }

    private String resolveOperator() {
        return SecurityFrameworkUtils.getLoginUser() == null
                ? "system" : StrUtil.blankToDefault(SecurityFrameworkUtils.getLoginUserNickname(), "system");
    }

}
