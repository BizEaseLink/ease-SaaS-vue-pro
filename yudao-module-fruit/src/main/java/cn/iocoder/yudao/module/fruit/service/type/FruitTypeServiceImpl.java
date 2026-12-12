package cn.iocoder.yudao.module.fruit.service.type;

import cn.hutool.core.collection.CollUtil;
import org.springframework.stereotype.Service;
import org.springframework.dao.DuplicateKeyException;
import javax.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import cn.iocoder.yudao.module.fruit.controller.admin.type.vo.*;
import cn.iocoder.yudao.module.fruit.dal.dataobject.type.FruitTypeDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;

import cn.iocoder.yudao.module.fruit.dal.mysql.type.FruitTypeMapper;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.framework.common.util.collection.CollectionUtils.convertList;
import static cn.iocoder.yudao.framework.common.util.collection.CollectionUtils.diffList;
import static cn.iocoder.yudao.module.fruit.enums.ErrorCodeConstants.*;

/**
 * 水果品种 Service 实现类
 *
 * @author backend-dev
 */
@Service
@Validated
public class FruitTypeServiceImpl implements FruitTypeService {

    @Resource
    private FruitTypeMapper typeMapper;
    @Resource
    private cn.iocoder.yudao.module.fruit.service.coderule.CodeRuleService codeRuleService;

    @Override
    public Long createType(FruitTypeSaveReqVO createReqVO) {
        // 校验编码唯一
                // 编码为空时按编码规则自动生成（方案 §6.1）
        if (cn.hutool.core.util.StrUtil.isBlank(createReqVO.getCode())) {
            createReqVO.setCode(codeRuleService.createCodeUnique(cn.iocoder.yudao.module.fruit.enums.coderule.CodeRuleBizTypeEnum.FRUIT_TYPE.getBizType(),
                    code -> validateTypeCodeUnique(null, code)));
        }
        // 校验编码唯一
        validateTypeCodeUnique(null, createReqVO.getCode());
        // 插入
        FruitTypeDO type = BeanUtils.toBean(createReqVO, FruitTypeDO.class);
        try {
            typeMapper.insert(type);
        } catch (DuplicateKeyException e) { // [D13-C′] 并发兜底
            throw exception(TYPE_CODE_DUPLICATE);
        }

        // 返回
        return type.getId();
    }

    @Override
    public void updateType(FruitTypeSaveReqVO updateReqVO) {
        // 校验存在
        validateTypeExists(updateReqVO.getId());
        // 校验编码唯一
        validateTypeCodeUnique(updateReqVO.getId(), updateReqVO.getCode());
        // 更新
        FruitTypeDO updateObj = BeanUtils.toBean(updateReqVO, FruitTypeDO.class);
        try {
            typeMapper.updateById(updateObj);
        } catch (DuplicateKeyException e) { // [D13-C′] 并发兜底
            throw exception(TYPE_CODE_DUPLICATE);
        }
    }

    @Override
    public void deleteType(Long id) {
        // 校验存在
        validateTypeExists(id);
        // 删除
        typeMapper.deleteById(id);
    }

    @Override
        public void deleteTypeList(List<Long> ids) {
        // 删除
        typeMapper.deleteByIds(ids);
        }



    private void validateTypeCodeUnique(Long id, String code) {
        FruitTypeDO type = typeMapper.selectByCodeIncludeDeleted(code);
        if (type == null) {
            return;
        }
        if (id == null || !id.equals(type.getId())) {
            throw exception(TYPE_CODE_DUPLICATE);
        }
    }

    private void validateTypeExists(Long id) {
        if (typeMapper.selectById(id) == null) {
            throw exception(TYPE_NOT_EXISTS);
        }
    }

    @Override
    public FruitTypeDO getType(Long id) {
        return typeMapper.selectById(id);
    }

    @Override
    public PageResult<FruitTypeDO> getTypePage(FruitTypePageReqVO pageReqVO) {
        return typeMapper.selectPage(pageReqVO);
    }

    @Override
    public List<FruitTypeDO> getTypeList() {
        return typeMapper.selectList();
    }

}
