package cn.iocoder.yudao.module.fruit.service.batch;

import cn.hutool.core.util.StrUtil;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import javax.annotation.Resource;
import java.util.*;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.fruit.controller.admin.batch.vo.*;
import cn.iocoder.yudao.module.fruit.dal.dataobject.batch.ProductionBatchDO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.type.FruitTypeDO;
import cn.iocoder.yudao.module.fruit.dal.mysql.batch.ProductionBatchMapper;
import cn.iocoder.yudao.module.fruit.dal.mysql.type.FruitTypeMapper;
import cn.iocoder.yudao.module.fruit.enums.coderule.CodeRuleBizTypeEnum;
import cn.iocoder.yudao.module.fruit.service.coderule.CodeRuleService;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.fruit.enums.ErrorCodeConstants.*;

/**
 * 生产批次 Service 实现类
 *
 * @author backend-dev
 */
@Service
@Validated
public class ProductionBatchServiceImpl implements ProductionBatchService {

    /** 批次状态：一期仅 OPEN */
    private static final String STATUS_OPEN = "OPEN";

    @Resource
    private ProductionBatchMapper batchMapper;
    @Resource
    private FruitTypeMapper fruitTypeMapper;
    @Resource
    private CodeRuleService codeRuleService;

    @Override
    public Long createBatch(ProductionBatchSaveReqVO createReqVO) {
        // 校验品种存在（MEDIUM-2），并取品种码作批次号前缀
        FruitTypeDO fruitType = validateFruitTypeExists(createReqVO.getFruitTypeId());
        // 批次号为空时按编码规则自动生成（PRODUCTION_BATCH，品种码动态前缀，含占用顺延 D13）
        if (StrUtil.isBlank(createReqVO.getBatchNo())) {
            createReqVO.setBatchNo(codeRuleService.createCodeUnique(
                    CodeRuleBizTypeEnum.PRODUCTION_BATCH.getBizType(), fruitType.getCode(),
                    code -> validateBatchNoUnique(null, code)));
        }
        // 校验批次号唯一（含已删行 D13）
        validateBatchNoUnique(null, createReqVO.getBatchNo());
        // 一期状态固定 OPEN
        ProductionBatchDO batch = BeanUtils.toBean(createReqVO, ProductionBatchDO.class);
        batch.setStatus(STATUS_OPEN);
        try {
            batchMapper.insert(batch);
        } catch (DuplicateKeyException e) { // [D13-C′] 并发兜底
            throw exception(BATCH_NO_DUPLICATE);
        }
        return batch.getId();
    }

    @Override
    public void updateBatch(ProductionBatchSaveReqVO updateReqVO) {
        // 校验存在
        validateBatchExists(updateReqVO.getId());
        // 校验品种存在（MEDIUM-2）
        validateFruitTypeExists(updateReqVO.getFruitTypeId());
        // 校验批次号唯一（含已删行 D13，排除自身）
        validateBatchNoUnique(updateReqVO.getId(), updateReqVO.getBatchNo());
        // 更新（status/lastProductionDate/closeReason 一期不在此更新）
        ProductionBatchDO updateObj = BeanUtils.toBean(updateReqVO, ProductionBatchDO.class);
        try {
            batchMapper.updateById(updateObj);
        } catch (DuplicateKeyException e) { // [D13-C′] 并发兜底
            throw exception(BATCH_NO_DUPLICATE);
        }
    }

    @Override
    public void deleteBatch(Long id) {
        validateBatchExists(id);
        batchMapper.deleteById(id);
    }

    @Override
    public void deleteBatchList(List<Long> ids) {
        batchMapper.deleteByIds(ids);
    }

    private void validateBatchNoUnique(Long id, String batchNo) {
        ProductionBatchDO batch = batchMapper.selectByBatchNoIncludeDeleted(batchNo);
        if (batch == null) {
            return;
        }
        if (id == null || !id.equals(batch.getId())) {
            throw exception(BATCH_NO_DUPLICATE);
        }
    }

    private void validateBatchExists(Long id) {
        if (batchMapper.selectById(id) == null) {
            throw exception(BATCH_NOT_EXISTS);
        }
    }

    private FruitTypeDO validateFruitTypeExists(Long fruitTypeId) {
        FruitTypeDO fruitType = fruitTypeMapper.selectById(fruitTypeId);
        if (fruitType == null) {
            throw exception(TYPE_NOT_EXISTS);
        }
        return fruitType;
    }

    @Override
    public ProductionBatchDO getBatch(Long id) {
        return batchMapper.selectById(id);
    }

    @Override
    public PageResult<ProductionBatchDO> getBatchPage(ProductionBatchPageReqVO pageReqVO) {
        return batchMapper.selectPage(pageReqVO);
    }

}
