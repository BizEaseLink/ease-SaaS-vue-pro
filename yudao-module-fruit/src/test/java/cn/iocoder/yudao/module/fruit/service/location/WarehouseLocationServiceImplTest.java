package cn.iocoder.yudao.module.fruit.service.location;

import cn.iocoder.yudao.framework.test.core.ut.BaseDbUnitTest;
import cn.iocoder.yudao.module.fruit.dal.dataobject.location.WarehouseLocationDO;
import cn.iocoder.yudao.module.fruit.dal.mysql.location.WarehouseLocationMapper;
import cn.iocoder.yudao.module.fruit.dal.mysql.warehouse.WarehouseMapper;
import cn.iocoder.yudao.module.fruit.service.coderule.CodeRuleService;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;

import javax.annotation.Resource;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static cn.iocoder.yudao.framework.test.core.util.RandomUtils.randomLongId;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

/**
 * {@link WarehouseLocationServiceImpl} 的单元测试类
 *
 * @author backend-dev
 */
@Import(WarehouseLocationServiceImpl.class)
public class WarehouseLocationServiceImplTest extends BaseDbUnitTest {

    @Resource
    private WarehouseLocationServiceImpl warehouseLocationService;

    @MockBean
    private WarehouseLocationMapper warehouseLocationMapper;
    @MockBean
    private CodeRuleService codeRuleService;
    @MockBean
    private WarehouseMapper warehouseMapper;

    @Test
    public void testGetWarehouseLocationList_warehouseTypeBlank() {
        // 场景：warehouseType 为空，返回全部库位
        WarehouseLocationDO location1 = buildLocation();
        WarehouseLocationDO location2 = buildLocation();
        when(warehouseLocationMapper.selectList()).thenReturn(Arrays.asList(location1, location2));

        List<WarehouseLocationDO> result = warehouseLocationService.getWarehouseLocationList(null);

        assertEquals(2, result.size());
    }

    @Test
    public void testGetWarehouseLocationList_warehouseTypeRaw() {
        // 场景：warehouseType=RAW，返回原料库的库位（simple-list warehouseType 过滤路径）
        WarehouseLocationDO location1 = buildLocation();
        // mock selectListByWarehouseType 返回 RAW 类型仓库的库位
        when(warehouseLocationMapper.selectListByWarehouseType(eq("RAW"))).thenReturn(Collections.singletonList(location1));

        List<WarehouseLocationDO> result = warehouseLocationService.getWarehouseLocationList("RAW");

        assertEquals(1, result.size());
    }

    private WarehouseLocationDO buildLocation() {
        WarehouseLocationDO location = new WarehouseLocationDO();
        location.setId(randomLongId());
        location.setWarehouseId(randomLongId());
        location.setName("测试库位");
        return location;
    }

}
