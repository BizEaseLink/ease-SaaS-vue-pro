package cn.iocoder.yudao.module.fruit.service.process;

import cn.hutool.core.collection.CollUtil;
import org.springframework.stereotype.Service;
import org.springframework.dao.DuplicateKeyException;
import javax.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import cn.iocoder.yudao.module.fruit.controller.admin.process.vo.*;
import cn.iocoder.yudao.module.fruit.dal.dataobject.process.ProcessTypeDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;

import cn.iocoder.yudao.module.fruit.dal.mysql.process.ProcessTypeMapper;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.framework.common.util.collection.CollectionUtils.convertList;
import static cn.iocoder.yudao.framework.common.util.collection.CollectionUtils.diffList;
import static cn.iocoder.yudao.module.fruit.enums.ErrorCodeConstants.*;

/**
 * 工序字典 Service 实现类
 *
 * @author backend-dev
 */
@Service
@Validated
public class ProcessTypeServiceImpl implements ProcessTypeService {

    @Resource
    private ProcessTypeMapper processTypeMapper;
    @Resource
    private cn.iocoder.yudao.module.fruit.service.coderule.CodeRuleService codeRuleService;

    @Override
    public Long createProcessType(ProcessTypeSaveReqVO createReqVO) {
        // 校验编码唯一
                // 编码为空时按编码规则自动生成（方案 §6.1）
        if (cn.hutool.core.util.StrUtil.isBlank(createReqVO.getCode())) {
            createReqVO.setCode(codeRuleService.createCodeUnique(cn.iocoder.yudao.module.fruit.enums.coderule.CodeRuleBizTypeEnum.PROCESS_TYPE.getBizType(),
                    code -> validateProcessTypeCodeUnique(null, code)));
        }
        // 校验编码唯一
        validateProcessTypeCodeUnique(null, createReqVO.getCode());
        // 插入
        ProcessTypeDO processType = BeanUtils.toBean(createReqVO, ProcessTypeDO.class);
        try {
            processTypeMapper.insert(processType);
        } catch (DuplicateKeyException e) { // [D13-C′] 并发兜底
            throw exception(PROCESS_TYPE_CODE_DUPLICATE);
        }

        // 返回
        return processType.getId();
    }

    @Override
    public void updateProcessType(ProcessTypeSaveReqVO updateReqVO) {
        // 校验存在
        validateProcessTypeExists(updateReqVO.getId());
        // 校验编码唯一
        validateProcessTypeCodeUnique(updateReqVO.getId(), updateReqVO.getCode());
        // 更新
        ProcessTypeDO updateObj = BeanUtils.toBean(updateReqVO, ProcessTypeDO.class);
        try {
            processTypeMapper.updateById(updateObj);
        } catch (DuplicateKeyException e) { // [D13-C′] 并发兜底
            throw exception(PROCESS_TYPE_CODE_DUPLICATE);
        }
    }

    @Override
    public void deleteProcessType(Long id) {
        // 校验存在
        validateProcessTypeExists(id);
        // 删除
        processTypeMapper.deleteById(id);
    }

    @Override
        public void deleteProcessTypeList(List<Long> ids) {
        // 删除
        processTypeMapper.deleteByIds(ids);
        }



    private void validateProcessTypeCodeUnique(Long id, String code) {
        ProcessTypeDO processType = processTypeMapper.selectByCodeIncludeDeleted(code);
        if (processType == null) {
            return;
        }
        if (id == null || !id.equals(processType.getId())) {
            throw exception(PROCESS_TYPE_CODE_DUPLICATE);
        }
    }

    private void validateProcessTypeExists(Long id) {
        if (processTypeMapper.selectById(id) == null) {
            throw exception(PROCESS_TYPE_NOT_EXISTS);
        }
    }

    @Override
    public ProcessTypeDO getProcessType(Long id) {
        return processTypeMapper.selectById(id);
    }

    @Override
    public PageResult<ProcessTypeDO> getProcessTypePage(ProcessTypePageReqVO pageReqVO) {
        return processTypeMapper.selectPage(pageReqVO);
    }

    @Override
    public List<ProcessTypeDO> getProcessTypeList() {
        return processTypeMapper.selectList();
    }

}
