package cn.iocoder.yudao.module.fruit.service.warehouse;

import cn.iocoder.yudao.framework.common.exception.ServiceException;
import cn.iocoder.yudao.framework.test.core.ut.BaseDbUnitTest;
import cn.iocoder.yudao.module.fruit.controller.admin.warehouse.vo.WarehouseSaveReqVO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.warehouse.WarehouseDO;
import cn.iocoder.yudao.module.fruit.dal.mysql.warehouse.WarehouseMapper;
import cn.iocoder.yudao.module.fruit.service.coderule.CodeRuleService;
import cn.iocoder.yudao.module.system.api.dict.DictDataApi;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;

import javax.annotation.Resource;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static cn.iocoder.yudao.framework.test.core.util.AssertUtils.assertServiceException;
import static cn.iocoder.yudao.framework.test.core.util.AssertUtils.assertServiceExceptionCode;
import static cn.iocoder.yudao.framework.test.core.util.RandomUtils.randomLongId;
import static cn.iocoder.yudao.module.system.enums.ErrorCodeConstants.DICT_DATA_NOT_ENABLE;
import static cn.iocoder.yudao.module.system.enums.ErrorCodeConstants.DICT_DATA_NOT_EXISTS;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;

/**
 * {@link WarehouseServiceImpl} 的单元测试类
 *
 * @author backend-dev
 */
@Import(WarehouseServiceImpl.class)
public class WarehouseServiceImplTest extends BaseDbUnitTest {

    @Resource
    private WarehouseServiceImpl warehouseService;

    @MockBean
    private WarehouseMapper warehouseMapper;
    @MockBean
    private CodeRuleService codeRuleService;
    @MockBean
    private DictDataApi dictDataApi;

    @Test
    public void testGetWarehouseList_typeBlank() {
        // 场景：type 为空，返回全部仓库
        WarehouseDO warehouse1 = buildWarehouse("RAW");
        WarehouseDO warehouse2 = buildWarehouse("PRODUCT");
        when(warehouseMapper.selectList()).thenReturn(Arrays.asList(warehouse1, warehouse2));

        List<WarehouseDO> result = warehouseService.getWarehouseList(null);

        assertEquals(2, result.size());
    }

    @Test
    public void testGetWarehouseList_typeRaw() {
        // 场景：type=RAW，返回 RAW 类型的仓库（simple-list 类型过滤路径）
        WarehouseDO warehouse1 = buildWarehouse("RAW");
        WarehouseDO warehouse2 = buildWarehouse("PRODUCT");
        // mock selectList(wrapper) 返回 RAW 类型的仓库
        when(warehouseMapper.selectList(any())).thenReturn(Collections.singletonList(warehouse1));

        List<WarehouseDO> result = warehouseService.getWarehouseList("RAW");

        assertEquals(1, result.size());
        assertEquals("RAW", result.get(0).getType());
    }

    @Test
    public void testCreateWarehouse_typeValid() {
        // 场景：合法类型 RAW，字典校验通过，创建流程正常执行
        WarehouseSaveReqVO reqVO = buildSaveReqVO("RAW");
        // mock 编码不冲突
        when(warehouseMapper.selectByCodeIncludeDeleted(any())).thenReturn(null);

        warehouseService.createWarehouse(reqVO);
        // 不抛异常即通过（validateWarehouseTypeValid 走字典，mock 默认不抛）
    }

    @Test
    public void testCreateWarehouse_typeInvalid() {
        // 场景：非法类型 FROZEN，字典校验拒绝，抛 DICT_DATA_NOT_EXISTS（1002007001）
        WarehouseSaveReqVO reqVO = buildSaveReqVO("FROZEN");
        // mock 字典校验抛出 DICT_DATA_NOT_EXISTS
        doThrow(new ServiceException(DICT_DATA_NOT_EXISTS))
                .when(dictDataApi).validateDictDataList(eq("FRUIT_WAREHOUSE_TYPE"), any());

        assertServiceException(() -> warehouseService.createWarehouse(reqVO), DICT_DATA_NOT_EXISTS);
    }

    @Test
    public void testCreateWarehouse_typeDisabled() {
        // 场景：字典数据被禁用，抛 DICT_DATA_NOT_ENABLE（1002007002）
        WarehouseSaveReqVO reqVO = buildSaveReqVO("RAW");
        // mock 字典校验抛出 DICT_DATA_NOT_ENABLE
        doThrow(new ServiceException(DICT_DATA_NOT_ENABLE))
                .when(dictDataApi).validateDictDataList(eq("FRUIT_WAREHOUSE_TYPE"), any());

        // 该错误码消息含占位符，用 assertServiceExceptionCode 只校验错误码
        assertServiceExceptionCode(() -> warehouseService.createWarehouse(reqVO), DICT_DATA_NOT_ENABLE);
    }

    private WarehouseDO buildWarehouse(String type) {
        WarehouseDO warehouse = new WarehouseDO();
        warehouse.setId(randomLongId());
        warehouse.setName("测试仓库");
        warehouse.setType(type);
        warehouse.setSort(1);
        return warehouse;
    }

    private WarehouseSaveReqVO buildSaveReqVO(String type) {
        WarehouseSaveReqVO reqVO = new WarehouseSaveReqVO();
        reqVO.setCode("TEST-WH-001");
        reqVO.setName("测试仓库");
        reqVO.setType(type);
        reqVO.setSort(1);
        reqVO.setStatus(0);
        return reqVO;
    }

}
