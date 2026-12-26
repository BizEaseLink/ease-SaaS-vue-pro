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

import cn.iocoder.yudao.module.fruit.dal.dataobject.customer.CustomerDO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.employee.EmployeeDO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.process.ProcessTypeDO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.product.ProductDO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.supplier.SupplierDO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.type.FruitTypeDO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.warehouse.WarehouseDO;
import cn.iocoder.yudao.module.fruit.dal.mysql.customer.CustomerMapper;
import cn.iocoder.yudao.module.fruit.dal.mysql.employee.EmployeeMapper;
import cn.iocoder.yudao.module.fruit.dal.mysql.process.ProcessTypeMapper;
import cn.iocoder.yudao.module.fruit.dal.mysql.product.ProductMapper;
import cn.iocoder.yudao.module.fruit.dal.mysql.supplier.SupplierMapper;
import cn.iocoder.yudao.module.fruit.dal.mysql.type.FruitTypeMapper;
import cn.iocoder.yudao.module.fruit.dal.mysql.warehouse.WarehouseMapper;

/**
 * 基础资料名称装配工具：按编号批量装配供应商/客户/员工/品种/工序/产品/仓库名称，0 哨兵跳过，避免无效查询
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
    @Resource
    private SupplierMapper supplierMapper;
    @Resource
    private CustomerMapper customerMapper;
    @Resource
    private ProductMapper productMapper;
    @Resource
    private WarehouseMapper warehouseMapper;

    public Map<Long, String> getSupplierNameMap(Set<Long> ids) {
        return nameMap(ids, supplierMapper::selectByIds, SupplierDO::getId, SupplierDO::getName);
    }

    public Map<Long, String> getCustomerNameMap(Set<Long> ids) {
        return nameMap(ids, customerMapper::selectByIds, CustomerDO::getId, CustomerDO::getName);
    }

    public Map<Long, String> getProductNameMap(Set<Long> ids) {
        return nameMap(ids, productMapper::selectByIds, ProductDO::getId, ProductDO::getName);
    }

    public Map<Long, String> getWarehouseNameMap(Set<Long> ids) {
        return nameMap(ids, warehouseMapper::selectByIds, WarehouseDO::getId, WarehouseDO::getName);
    }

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
