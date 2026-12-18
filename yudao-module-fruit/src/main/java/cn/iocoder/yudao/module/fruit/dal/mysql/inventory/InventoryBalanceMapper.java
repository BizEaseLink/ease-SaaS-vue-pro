package cn.iocoder.yudao.module.fruit.dal.mysql.inventory;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.framework.tenant.core.context.TenantContextHolder;
import cn.iocoder.yudao.module.fruit.controller.admin.inventory.vo.InventoryBalancePageReqVO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.inventory.InventoryBalanceDO;
import cn.hutool.core.util.StrUtil;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.math.BigDecimal;
import java.util.List;

/**
 * 库存四维余额 Mapper
 *
 * @author backend-dev
 */
@Mapper
public interface InventoryBalanceMapper extends BaseMapperX<InventoryBalanceDO> {

    default PageResult<InventoryBalanceDO> selectPage(InventoryBalancePageReqVO reqVO) {
        LambdaQueryWrapperX<InventoryBalanceDO> wrapper = new LambdaQueryWrapperX<InventoryBalanceDO>()
                .eqIfPresent(InventoryBalanceDO::getProductId, reqVO.getProductId())
                .eqIfPresent(InventoryBalanceDO::getBatchId, reqVO.getBatchId())
                .eqIfPresent(InventoryBalanceDO::getWarehouseId, reqVO.getWarehouseId())
                .eqIfPresent(InventoryBalanceDO::getLocationId, reqVO.getLocationId())
                .orderByDesc(InventoryBalanceDO::getId);
        // 仓库类型过滤：余额表无 type 列，子查询 fruit_warehouse（显式带 tenant_id 防跨租户）
        if (StrUtil.isNotBlank(reqVO.getWarehouseType())) {
            Long tenantId = TenantContextHolder.getRequiredTenantId();
            wrapper.apply("warehouse_id IN (SELECT id FROM fruit_warehouse WHERE type = {0} AND deleted = 0 AND tenant_id = {1})",
                    reqVO.getWarehouseType(), tenantId);
        }
        // 产品分类过滤：余额表无 category 列，子查询 fruit_product（显式带 tenant_id 防跨租户）
        if (StrUtil.isNotBlank(reqVO.getProductCategory())) {
            Long tenantId = TenantContextHolder.getRequiredTenantId();
            wrapper.apply("product_id IN (SELECT id FROM fruit_product WHERE category = {0} AND deleted = 0 AND tenant_id = {1})",
                    reqVO.getProductCategory(), tenantId);
        }
        return selectPage(reqVO, wrapper);
    }

    /**
     * 增量 upsert：首建 INSERT，已存在则 quantity 累加；uk_balance 兜底并发首建唯一
     */
    @Insert("INSERT INTO fruit_inventory_balance (product_id, batch_id, warehouse_id, location_id, quantity, "
            + "tenant_id, creator, updater) VALUES (#{b.productId}, #{b.batchId}, #{b.warehouseId}, #{b.locationId}, #{b.quantity}, "
            + "#{b.tenantId}, #{b.creator}, #{b.updater}) "
            + "ON DUPLICATE KEY UPDATE quantity = quantity + VALUES(quantity), updater = #{b.updater}, update_time = NOW()")
    int upsertAdd(@Param("b") InventoryBalanceDO balance);

    /**
     * 绝对值 upsert（余额重建用）：quantity 直接覆盖为 Σ流水 值
     */
    @Insert("INSERT INTO fruit_inventory_balance (product_id, batch_id, warehouse_id, location_id, quantity, "
            + "tenant_id, creator, updater) VALUES (#{b.productId}, #{b.batchId}, #{b.warehouseId}, #{b.locationId}, #{b.quantity}, "
            + "#{b.tenantId}, #{b.creator}, #{b.updater}) "
            + "ON DUPLICATE KEY UPDATE quantity = VALUES(quantity), updater = #{b.updater}, update_time = NOW()")
    int upsertSet(@Param("b") InventoryBalanceDO balance);

    /**
     * 按四维查询余额行（不加锁，读最新值）
     */
    @Select("SELECT * FROM fruit_inventory_balance WHERE tenant_id = #{tenantId} AND product_id = #{productId} "
            + "AND batch_id = #{batchId} AND warehouse_id = #{warehouseId} AND location_id = #{locationId} AND deleted = 0")
    InventoryBalanceDO selectByDims(@Param("tenantId") Long tenantId, @Param("productId") Long productId,
            @Param("batchId") Long batchId, @Param("warehouseId") Long warehouseId, @Param("locationId") Long locationId);

    /**
     * 余额行行锁查询（扣减前置，防并发超卖，INV-6）
     */
    @Select("SELECT * FROM fruit_inventory_balance WHERE tenant_id = #{tenantId} AND product_id = #{productId} "
            + "AND batch_id = #{batchId} AND warehouse_id = #{warehouseId} AND location_id = #{locationId} AND deleted = 0 FOR UPDATE")
    InventoryBalanceDO selectByDimsForUpdate(@Param("tenantId") Long tenantId, @Param("productId") Long productId,
            @Param("batchId") Long batchId, @Param("warehouseId") Long warehouseId, @Param("locationId") Long locationId);

    /**
     * 条件扣减：quantity >= 扣减量才扣，影响行数 0 即库存不足（INV-6，行锁已持）
     */
    @Update("UPDATE fruit_inventory_balance SET quantity = quantity - #{qty}, updater = #{updater}, update_time = NOW() "
            + "WHERE id = #{id} AND quantity >= #{qty} AND deleted = 0")
    int conditionalDecrease(@Param("id") Long id, @Param("qty") BigDecimal qty, @Param("updater") String updater);

    /**
     * 余额行物理删除（余额是派生缓存，删除后 uk_balance 可复用，inventory-ledger §3）
     */
    @Delete("DELETE FROM fruit_inventory_balance WHERE id = #{id} AND tenant_id = #{tenantId}")
    int physicalDelete(@Param("id") Long id, @Param("tenantId") Long tenantId);

    @Delete("DELETE FROM fruit_inventory_balance WHERE tenant_id = #{tenantId}")
    int physicalDeleteAll(@Param("tenantId") Long tenantId);

    /**
     * 流水聚合（余额重建）：四维 GROUP BY 求和
     */
    @Select("SELECT product_id, batch_id, warehouse_id, location_id, SUM(quantity) AS quantity "
            + "FROM fruit_inventory_transaction WHERE tenant_id = #{tenantId} AND deleted = 0 "
            + "GROUP BY product_id, batch_id, warehouse_id, location_id")
    List<InventoryBalanceDO> selectBalanceFromTransactions(@Param("tenantId") Long tenantId);

    /**
     * 查询某产品在指定仓库/库位下所有可用（quantity>0）的余额行，用于 FIFO 候选批次（D25）
     */
    default List<InventoryBalanceDO> selectPositiveBalanceByProduct(Long productId, Long warehouseId, Long locationId) {
        return selectList(new LambdaQueryWrapperX<InventoryBalanceDO>()
                .eqIfPresent(InventoryBalanceDO::getWarehouseId, warehouseId)
                .eqIfPresent(InventoryBalanceDO::getLocationId, locationId)
                .eq(InventoryBalanceDO::getProductId, productId)
                .gt(InventoryBalanceDO::getQuantity, BigDecimal.ZERO));
    }

    /** 看板：各 SKU 库存合计（按 product_id 聚合，D36 库存维度） */
    @Select("SELECT product_id AS productId, CAST(SUM(quantity) AS DECIMAL(12,3)) AS quantity "
            + "FROM fruit_inventory_balance WHERE deleted = 0 GROUP BY product_id")
    List<InventoryBalanceDO> sumStockGroupByProduct();

}
