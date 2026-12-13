package cn.iocoder.yudao.module.fruit.service.location;

import cn.hutool.core.collection.CollUtil;
import org.springframework.stereotype.Service;
import org.springframework.dao.DuplicateKeyException;
import javax.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import cn.iocoder.yudao.module.fruit.controller.admin.location.vo.*;
import cn.iocoder.yudao.module.fruit.dal.dataobject.location.WarehouseLocationDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;

import cn.iocoder.yudao.module.fruit.dal.mysql.location.WarehouseLocationMapper;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.framework.common.util.collection.CollectionUtils.convertList;
import static cn.iocoder.yudao.framework.common.util.collection.CollectionUtils.diffList;
import static cn.iocoder.yudao.module.fruit.enums.ErrorCodeConstants.*;

/**
 * 库位/冰库分区 Service 实现类
 *
 * @author backend-dev
 */
@Service
@Validated
public class WarehouseLocationServiceImpl implements WarehouseLocationService {

    @Resource
    private WarehouseLocationMapper warehouseLocationMapper;
    @Resource
    private cn.iocoder.yudao.module.fruit.service.coderule.CodeRuleService codeRuleService;
    @Resource
    private cn.iocoder.yudao.module.fruit.dal.mysql.warehouse.WarehouseMapper warehouseMapper;

    @Override
    public Long createWarehouseLocation(WarehouseLocationSaveReqVO createReqVO) {
        // 校验仓库存在
        validateWarehouseExists(createReqVO.getWarehouseId());
        // 校验编码唯一（同仓库内）
                // 编码为空时按编码规则自动生成（方案 §6.1）
        if (cn.hutool.core.util.StrUtil.isBlank(createReqVO.getCode())) {
            createReqVO.setCode(codeRuleService.createCodeUnique(cn.iocoder.yudao.module.fruit.enums.coderule.CodeRuleBizTypeEnum.WAREHOUSE_LOCATION.getBizType(),
                    code -> validateWarehouseLocationCodeUnique(null, createReqVO.getWarehouseId(), code)));
        }
        // 校验编码唯一
        validateWarehouseLocationCodeUnique(null, createReqVO.getWarehouseId(), createReqVO.getCode());
        // 插入
        WarehouseLocationDO warehouseLocation = BeanUtils.toBean(createReqVO, WarehouseLocationDO.class);
        try {
            warehouseLocationMapper.insert(warehouseLocation);
        } catch (DuplicateKeyException e) { // [D13-C′] 并发兜底
            throw exception(WAREHOUSE_LOCATION_CODE_DUPLICATE);
        }

        // 返回
        return warehouseLocation.getId();
    }

    @Override
    public void updateWarehouseLocation(WarehouseLocationSaveReqVO updateReqVO) {
        // 校验存在
        validateWarehouseLocationExists(updateReqVO.getId());
        // 校验仓库存在
        validateWarehouseExists(updateReqVO.getWarehouseId());
        // 校验编码唯一（同仓库内）
        validateWarehouseLocationCodeUnique(updateReqVO.getId(), updateReqVO.getWarehouseId(), updateReqVO.getCode());
        // 更新
        WarehouseLocationDO updateObj = BeanUtils.toBean(updateReqVO, WarehouseLocationDO.class);
        try {
            warehouseLocationMapper.updateById(updateObj);
        } catch (DuplicateKeyException e) { // [D13-C′] 并发兜底
            throw exception(WAREHOUSE_LOCATION_CODE_DUPLICATE);
        }
    }

    @Override
    public void deleteWarehouseLocation(Long id) {
        // 校验存在
        validateWarehouseLocationExists(id);
        // 删除
        warehouseLocationMapper.deleteById(id);
    }

    @Override
        public void deleteWarehouseLocationList(List<Long> ids) {
        // 删除
        warehouseLocationMapper.deleteByIds(ids);
        }




    private void validateWarehouseExists(Long warehouseId) {
        if (warehouseMapper.selectById(warehouseId) == null) {
            throw exception(WAREHOUSE_NOT_EXISTS);
        }
    }

    private void validateWarehouseLocationCodeUnique(Long id, Long warehouseId, String code) {
        WarehouseLocationDO warehouseLocation = warehouseLocationMapper.selectByWarehouseIdAndCodeIncludeDeleted(warehouseId, code);
        if (warehouseLocation == null) {
            return;
        }
        if (id == null || !id.equals(warehouseLocation.getId())) {
            throw exception(WAREHOUSE_LOCATION_CODE_DUPLICATE);
        }
    }

    private void validateWarehouseLocationExists(Long id) {
        if (warehouseLocationMapper.selectById(id) == null) {
            throw exception(WAREHOUSE_LOCATION_NOT_EXISTS);
        }
    }

    @Override
    public WarehouseLocationDO getWarehouseLocation(Long id) {
        return warehouseLocationMapper.selectById(id);
    }

    @Override
    public PageResult<WarehouseLocationDO> getWarehouseLocationPage(WarehouseLocationPageReqVO pageReqVO) {
        return warehouseLocationMapper.selectPage(pageReqVO);
    }

    @Override
    public List<WarehouseLocationDO> getWarehouseLocationList(String warehouseType) {
        if (cn.hutool.core.util.StrUtil.isBlank(warehouseType)) {
            return warehouseLocationMapper.selectList();
        }
        return warehouseLocationMapper.selectListByWarehouseType(warehouseType);
    }

}
