package cn.iocoder.yudao.module.fruit.util;

import cn.hutool.core.collection.CollUtil;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

import cn.iocoder.yudao.module.fruit.dal.dataobject.employee.EmployeeDO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.process.ProcessTypeDO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.type.FruitTypeDO;
import cn.iocoder.yudao.module.fruit.dal.mysql.employee.EmployeeMapper;
import cn.iocoder.yudao.module.fruit.dal.mysql.process.ProcessTypeMapper;
import cn.iocoder.yudao.module.fruit.dal.mysql.type.FruitTypeMapper;

/**
 * 基础资料名称装配工具：按编号批量装配员工/品种/工序名称，0 哨兵跳过，避免无效查询
 *
 * @author backend-dev
 */
@Component
public class BasicDataNameAssembler {

    @Resource
    private EmployeeMapper employeeMapper;
    @Resource
    private FruitTypeMapper fruitTypeMapper;
    @Resource
    private ProcessTypeMapper processTypeMapper;

    public Map<Long, String> getEmployeeNameMap(Set<Long> ids) {
        return nameMap(ids, employeeMapper::selectByIds, EmployeeDO::getId, EmployeeDO::getName);
    }

    public Map<Long, String> getFruitTypeNameMap(Set<Long> ids) {
        return nameMap(ids, fruitTypeMapper::selectByIds, FruitTypeDO::getId, FruitTypeDO::getName);
    }

    public Map<Long, String> getProcessTypeNameMap(Set<Long> ids) {
        return nameMap(ids, processTypeMapper::selectByIds, ProcessTypeDO::getId, ProcessTypeDO::getName);
    }

    private <T> Map<Long, String> nameMap(Set<Long> ids, Function<Set<Long>, List<T>> loader,
                                          Function<T, Long> idGetter, Function<T, String> nameGetter) {
        if (CollUtil.isEmpty(ids)) {
            return Collections.emptyMap();
        }
        Set<Long> valid = ids.stream().filter(id -> id != null && id != 0L).collect(Collectors.toSet());
        if (valid.isEmpty()) {
            return Collections.emptyMap();
        }
        return loader.apply(valid).stream()
                .collect(Collectors.toMap(idGetter, nameGetter, (a, b) -> a));
    }

}
