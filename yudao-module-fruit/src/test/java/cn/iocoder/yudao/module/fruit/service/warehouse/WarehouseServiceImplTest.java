package cn.iocoder.yudao.module.fruit.service.warehouse;

import cn.iocoder.yudao.framework.test.core.ut.BaseDbUnitTest;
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

import static cn.iocoder.yudao.framework.test.core.util.RandomUtils.randomLongId;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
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

    private WarehouseDO buildWarehouse(String type) {
        WarehouseDO warehouse = new WarehouseDO();
        warehouse.setId(randomLongId());
        warehouse.setName("测试仓库");
        warehouse.setType(type);
        warehouse.setSort(1);
        return warehouse;
    }

}
