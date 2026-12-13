package cn.iocoder.yudao.module.fruit.service.warehouse;

import cn.hutool.core.collection.CollUtil;
import org.springframework.stereotype.Service;
import org.springframework.dao.DuplicateKeyException;
import javax.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import cn.iocoder.yudao.module.fruit.controller.admin.warehouse.vo.*;
import cn.iocoder.yudao.module.fruit.dal.dataobject.warehouse.WarehouseDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;

import cn.iocoder.yudao.module.fruit.dal.mysql.warehouse.WarehouseMapper;
import cn.iocoder.yudao.module.system.api.dict.DictDataApi;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.framework.common.util.collection.CollectionUtils.convertList;
import static cn.iocoder.yudao.framework.common.util.collection.CollectionUtils.diffList;
import static cn.iocoder.yudao.module.fruit.enums.ErrorCodeConstants.*;

/**
 * 仓库 Service 实现类
 *
 * @author backend-dev
 */
@Service
@Validated
public class WarehouseServiceImpl implements WarehouseService {

    @Resource
    private WarehouseMapper warehouseMapper;
    @Resource
    private cn.iocoder.yudao.module.fruit.service.coderule.CodeRuleService codeRuleService;
    @Resource
    private DictDataApi dictDataApi;

    @Override
    public Long createWarehouse(WarehouseSaveReqVO createReqVO) {
        // 校验类型合法
        validateWarehouseTypeValid(createReqVO.getType());
        // 校验编码唯一
                // 编码为空时按编码规则自动生成（方案 §6.1）
        if (cn.hutool.core.util.StrUtil.isBlank(createReqVO.getCode())) {
            createReqVO.setCode(codeRuleService.createCodeUnique(cn.iocoder.yudao.module.fruit.enums.coderule.CodeRuleBizTypeEnum.WAREHOUSE.getBizType(),
                    code -> validateWarehouseCodeUnique(null, code)));
        }
        // 校验编码唯一
        validateWarehouseCodeUnique(null, createReqVO.getCode());
        // 插入
        WarehouseDO warehouse = BeanUtils.toBean(createReqVO, WarehouseDO.class);
        try {
            warehouseMapper.insert(warehouse);
        } catch (DuplicateKeyException e) { // [D13-C′] 并发兜底
            throw exception(WAREHOUSE_CODE_DUPLICATE);
        }

        // 返回
        return warehouse.getId();
    }

    @Override
    public void updateWarehouse(WarehouseSaveReqVO updateReqVO) {
        // 校验存在
        validateWarehouseExists(updateReqVO.getId());
        // 校验类型合法
        validateWarehouseTypeValid(updateReqVO.getType());
        // 校验编码唯一
        validateWarehouseCodeUnique(updateReqVO.getId(), updateReqVO.getCode());
        // 更新
        WarehouseDO updateObj = BeanUtils.toBean(updateReqVO, WarehouseDO.class);
        try {
            warehouseMapper.updateById(updateObj);
        } catch (DuplicateKeyException e) { // [D13-C′] 并发兜底
            throw exception(WAREHOUSE_CODE_DUPLICATE);
        }
    }

    @Override
    public void deleteWarehouse(Long id) {
        // 校验存在
        validateWarehouseExists(id);
        // 删除
        warehouseMapper.deleteById(id);
    }

    @Override
        public void deleteWarehouseList(List<Long> ids) {
        // 删除
        warehouseMapper.deleteByIds(ids);
        }



    private void validateWarehouseCodeUnique(Long id, String code) {
        WarehouseDO warehouse = warehouseMapper.selectByCodeIncludeDeleted(code);
        if (warehouse == null) {
            return;
        }
        if (id == null || !id.equals(warehouse.getId())) {
            throw exception(WAREHOUSE_CODE_DUPLICATE);
        }
    }

    private void validateWarehouseExists(Long id) {
        if (warehouseMapper.selectById(id) == null) {
            throw exception(WAREHOUSE_NOT_EXISTS);
        }
    }

    @Override
    public WarehouseDO getWarehouse(Long id) {
        return warehouseMapper.selectById(id);
    }

    @Override
    public PageResult<WarehouseDO> getWarehousePage(WarehousePageReqVO pageReqVO) {
        return warehouseMapper.selectPage(pageReqVO);
    }

    @Override
    public List<WarehouseDO> getWarehouseList(String type) {
        if (cn.hutool.core.util.StrUtil.isBlank(type)) {
            return warehouseMapper.selectList();
        }
        return warehouseMapper.selectList(new cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX<WarehouseDO>()
                .eq(WarehouseDO::getType, type)
                .orderByAsc(WarehouseDO::getSort)
                .orderByDesc(WarehouseDO::getId));
    }

    private void validateWarehouseTypeValid(String type) {
        dictDataApi.validateDictDataList("FRUIT_WAREHOUSE_TYPE", Collections.singletonList(type));
    }

}
