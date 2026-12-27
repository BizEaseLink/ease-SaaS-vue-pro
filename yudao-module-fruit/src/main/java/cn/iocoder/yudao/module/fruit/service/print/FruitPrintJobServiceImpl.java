package cn.iocoder.yudao.module.fruit.service.print;

import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.json.JsonUtils;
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
import java.util.Collections;
import java.util.List;
import java.util.Map;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.fruit.enums.ErrorCodeConstants.*;

/**
 * 标签打印任务与快照服务实现（BE-8.3）
 *
 * 模板与任务分离：打印时冻结模板版本 JSON 与注入后的数据快照，
 * 后续修改/删除模板不影响历史打印记录（INV-9 同源）。
 *
 * 当前任务列表：勾选来源单据点击打印 → 先创建 PENDING 待打印任务（可改份数、编辑表单/页面、预览）
 * → 预览确认后执行打印才冻结快照并置为 SUCCESS，已打印任务不可再改。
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
        FruitLabelTemplateRespVO template = validateTemplate(createReqVO.getTemplateId(), bizType);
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
        job.setDataJson(toJson(createReqVO.getData()));
        job.setStatus("SUCCESS");
        job.setAdapterType(adapter.getType());
        job.setPrintTime(now);
        job.setOperator(operator);
        printJobMapper.insert(job);

        insertRecord(job.getId(), templateSnapshot, dataSnapshot, printCount,
                adapter.getType(), null, null, null, now, operator);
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
    @Transactional(rollbackFor = Exception.class)
    public List<FruitPrintJobRespVO> createDraftPrintJobs(FruitPrintJobDraftBatchCreateReqVO batchReqVO) {
        List<FruitPrintJobDraftCreateReqVO> items = batchReqVO.getItems();
        if (items == null || items.isEmpty()) {
            throw exception(PRINT_JOB_ITEMS_EMPTY);
        }
        String operator = resolveOperator();
        List<FruitPrintJobRespVO> results = new ArrayList<>(items.size());
        for (FruitPrintJobDraftCreateReqVO item : items) {
            int printCount = validatePrintCount(item.getPrintCount());
            String bizType = StrUtil.blankToDefault(item.getBizType(), "LABEL");
            FruitLabelTemplateRespVO template = validateTemplate(item.getTemplateId(), bizType);
            Integer version = item.getTemplateVersion() == null
                    ? template.getCurrentVersion() : item.getTemplateVersion();
            templateService.getVersionSnapshot(template.getId(), version);

            FruitPrintJobDO job = new FruitPrintJobDO();
            job.setBizType(bizType);
            job.setBizId(item.getBizId());
            job.setLabelTitle(item.getLabelTitle());
            job.setTemplateId(template.getId());
            job.setTemplateVersion(version);
            job.setPrintCount(printCount);
            job.setDataJson(toJson(item.getData()));
            job.setStatus("PENDING");
            job.setAdapterType("BROWSER");
            job.setOperator(operator);
            printJobMapper.insert(job);
            results.add(BeanUtils.toBean(job, FruitPrintJobRespVO.class));
        }
        return results;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public FruitPrintJobRespVO updatePrintJob(FruitPrintJobUpdateReqVO updateReqVO) {
        FruitPrintJobDO job = getPendingJob(updateReqVO.getId());
        if (updateReqVO.getPrintCount() != null) {
            job.setPrintCount(validatePrintCount(updateReqVO.getPrintCount()));
        }
        if (updateReqVO.getLabelTitle() != null) {
            job.setLabelTitle(updateReqVO.getLabelTitle());
        }
        if (updateReqVO.getData() != null) {
            job.setDataJson(toJson(updateReqVO.getData()));
        }
        printJobMapper.updateById(job);
        return BeanUtils.toBean(job, FruitPrintJobRespVO.class);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public FruitPrintJobRespVO executePrintJob(FruitPrintJobExecuteReqVO executeReqVO) {
        FruitPrintJobDO job = getPendingJob(executeReqVO.getId());
        if (executeReqVO.getPrintCount() != null) {
            job.setPrintCount(validatePrintCount(executeReqVO.getPrintCount()));
        }
        if (executeReqVO.getData() != null) {
            job.setDataJson(toJson(executeReqVO.getData()));
        }
        String bizType = StrUtil.blankToDefault(job.getBizType(), "LABEL");
        FruitLabelTemplateRespVO template = validateTemplate(job.getTemplateId(), bizType);
        Integer version = job.getTemplateVersion() == null ? template.getCurrentVersion() : job.getTemplateVersion();
        String templateSnapshot = templateService.getVersionSnapshot(template.getId(), version).getTemplateJson();
        Map<String, Object> data = parseData(job.getDataJson());
        String dataSnapshot = LabelTemplateFieldInjector.inject(
                templateSnapshot, template.getId(), version, job.getBizId(), bizType, data);

        LabelPrintAdapter adapter = printAdapterFactory.getAdapter(executeReqVO.getAdapterType());
        adapter.print(templateSnapshot, dataSnapshot, job.getPrintCount());

        LocalDateTime now = LocalDateTime.now();
        String operator = resolveOperator();
        job.setStatus("SUCCESS");
        job.setAdapterType(adapter.getType());
        job.setPrintDpi(executeReqVO.getDpi());
        job.setPrintCommand(executeReqVO.getCommand());
        job.setDeviceName(executeReqVO.getDeviceName());
        job.setPrintTime(now);
        job.setOperator(operator);
        printJobMapper.updateById(job);
        insertRecord(job.getId(), templateSnapshot, dataSnapshot, job.getPrintCount(),
                adapter.getType(), executeReqVO.getDpi(), executeReqVO.getCommand(),
                executeReqVO.getDeviceName(), now, operator);
        return BeanUtils.toBean(job, FruitPrintJobRespVO.class);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deletePrintJob(Long id) {
        getPendingJob(id);
        printJobMapper.deleteById(id);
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

    private FruitPrintJobDO getPendingJob(Long id) {
        FruitPrintJobDO job = printJobMapper.selectById(id);
        if (job == null) {
            throw exception(PRINT_JOB_NOT_EXISTS);
        }
        if (!"PENDING".equals(job.getStatus())) {
            throw exception(PRINT_JOB_NOT_EDITABLE);
        }
        return job;
    }

    private FruitLabelTemplateRespVO validateTemplate(Long templateId, String bizType) {
        FruitLabelTemplateRespVO template = templateService.getLabelTemplate(templateId);
        if (!"ENABLED".equals(template.getStatus())) {
            throw exception(PRINT_JOB_TEMPLATE_DISABLED);
        }
        if (StrUtil.isNotBlank(template.getBizType()) && !template.getBizType().equals(bizType)) {
            throw exception(PRINT_JOB_TEMPLATE_BIZ_TYPE_MISMATCH, template.getBizType(), bizType);
        }
        return template;
    }

    private void insertRecord(Long jobId, String templateSnapshot, String dataSnapshot,
                              int printCount, String adapterType, String dpi, String command,
                              String deviceName, LocalDateTime printTime, String operator) {
        FruitPrintRecordDO record = new FruitPrintRecordDO();
        record.setPrintJobId(jobId);
        record.setTemplateSnapshot(templateSnapshot);
        record.setDataSnapshot(dataSnapshot);
        record.setPrintCount(printCount);
        record.setAdapterType(adapterType);
        record.setPrintDpi(dpi);
        record.setPrintCommand(command);
        record.setDeviceName(deviceName);
        record.setPrintTime(printTime);
        record.setOperator(operator);
        printRecordMapper.insert(record);
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> parseData(String dataJson) {
        if (StrUtil.isBlank(dataJson)) {
            return Collections.emptyMap();
        }
        Map<String, Object> data = JsonUtils.parseObject(dataJson, Map.class);
        return data == null ? Collections.emptyMap() : data;
    }

    private String toJson(Map<String, Object> data) {
        return data == null ? null : JsonUtils.toJsonString(data);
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
