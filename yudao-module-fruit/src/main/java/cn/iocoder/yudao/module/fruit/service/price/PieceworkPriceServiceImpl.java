package cn.iocoder.yudao.module.fruit.service.price;

import cn.hutool.core.collection.CollUtil;
import org.springframework.stereotype.Service;
import org.springframework.dao.DuplicateKeyException;
import javax.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import cn.iocoder.yudao.module.fruit.controller.admin.price.vo.*;
import cn.iocoder.yudao.module.fruit.dal.dataobject.price.PieceworkPriceDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.common.enums.CommonStatusEnum;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;

import cn.iocoder.yudao.module.fruit.dal.mysql.price.PieceworkPriceMapper;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.framework.common.util.collection.CollectionUtils.convertList;
import static cn.iocoder.yudao.framework.common.util.collection.CollectionUtils.diffList;
import static cn.iocoder.yudao.module.fruit.enums.ErrorCodeConstants.*;

/**
 * 计件默认单价 Service 实现类
 *
 * @author backend-dev
 */
@Service
@Validated
public class PieceworkPriceServiceImpl implements PieceworkPriceService {

    @Resource
    private PieceworkPriceMapper pieceworkPriceMapper;
    @Resource
    private cn.iocoder.yudao.module.fruit.dal.mysql.type.FruitTypeMapper fruitTypeMapper;
    @Resource
    private cn.iocoder.yudao.module.fruit.dal.mysql.process.ProcessTypeMapper processTypeMapper;

    @Override
    public Long createPieceworkPrice(PieceworkPriceSaveReqVO createReqVO) {
        // 校验品种与工序存在、组合唯一
        validateFruitTypeExists(createReqVO.getFruitTypeId());
        validateProcessTypeExists(createReqVO.getProcessTypeId());
        validatePieceworkPriceUnique(null, createReqVO.getFruitTypeId(), createReqVO.getProcessTypeId());
        // 插入
        PieceworkPriceDO pieceworkPrice = BeanUtils.toBean(createReqVO, PieceworkPriceDO.class);
        try {
            pieceworkPriceMapper.insert(pieceworkPrice);
        } catch (DuplicateKeyException e) { // [D13-C′] 并发兜底
            throw exception(PIECEWORK_PRICE_DUPLICATE);
        }

        // 返回
        return pieceworkPrice.getId();
    }

    @Override
    public void updatePieceworkPrice(PieceworkPriceSaveReqVO updateReqVO) {
        // 校验存在
        validatePieceworkPriceExists(updateReqVO.getId());
        // 校验品种与工序存在、组合唯一
        validateFruitTypeExists(updateReqVO.getFruitTypeId());
        validateProcessTypeExists(updateReqVO.getProcessTypeId());
        validatePieceworkPriceUnique(updateReqVO.getId(), updateReqVO.getFruitTypeId(), updateReqVO.getProcessTypeId());
        // 更新
        PieceworkPriceDO updateObj = BeanUtils.toBean(updateReqVO, PieceworkPriceDO.class);
        try {
            pieceworkPriceMapper.updateById(updateObj);
        } catch (DuplicateKeyException e) { // [D13-C′] 并发兜底
            throw exception(PIECEWORK_PRICE_DUPLICATE);
        }
    }

    @Override
    public void deletePieceworkPrice(Long id) {
        // 校验存在
        validatePieceworkPriceExists(id);
        // 删除
        pieceworkPriceMapper.deleteById(id);
    }

    @Override
        public void deletePieceworkPriceList(List<Long> ids) {
        // 删除
        pieceworkPriceMapper.deleteByIds(ids);
        }



    private void validateFruitTypeExists(Long fruitTypeId) {
        if (fruitTypeMapper.selectById(fruitTypeId) == null) {
            throw exception(TYPE_NOT_EXISTS);
        }
    }

    private void validateProcessTypeExists(Long processTypeId) {
        if (processTypeMapper.selectById(processTypeId) == null) {
            throw exception(PROCESS_TYPE_NOT_EXISTS);
        }
    }

    private void validatePieceworkPriceUnique(Long id, Long fruitTypeId, Long processTypeId) {
        PieceworkPriceDO price = pieceworkPriceMapper.selectByFruitTypeIdAndProcessTypeIdIncludeDeleted(fruitTypeId, processTypeId);
        if (price == null) {
            return;
        }
        if (id == null || !id.equals(price.getId())) {
            throw exception(PIECEWORK_PRICE_DUPLICATE);
        }
    }

    private void validatePieceworkPriceExists(Long id) {
        if (pieceworkPriceMapper.selectById(id) == null) {
            throw exception(PIECEWORK_PRICE_NOT_EXISTS);
        }
    }

    @Override
    public PieceworkPriceDO getPieceworkPrice(Long id) {
        return pieceworkPriceMapper.selectById(id);
    }

    @Override
    public PageResult<PieceworkPriceDO> getPieceworkPricePage(PieceworkPricePageReqVO pageReqVO) {
        return pieceworkPriceMapper.selectPage(pageReqVO);
    }


    @Override
    public List<PieceworkPriceDO> getPieceworkPriceList(Long fruitTypeId, Long processTypeId) {
        return pieceworkPriceMapper.selectList(new LambdaQueryWrapperX<PieceworkPriceDO>()
                .eqIfPresent(PieceworkPriceDO::getFruitTypeId, fruitTypeId)
                .eqIfPresent(PieceworkPriceDO::getProcessTypeId, processTypeId)
                .eq(PieceworkPriceDO::getStatus, CommonStatusEnum.ENABLE.getStatus()));
    }

}
