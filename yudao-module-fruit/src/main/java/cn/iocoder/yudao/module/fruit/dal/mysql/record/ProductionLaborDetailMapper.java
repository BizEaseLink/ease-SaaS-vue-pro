package cn.iocoder.yudao.module.fruit.dal.mysql.record;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.fruit.controller.admin.record.vo.ProductionLaborDetailPageReqVO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.record.ProductionLaborDetailDO;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.math.BigDecimal;
import java.util.List;

/**
 * 生产计件明细 Mapper
 *
 * @author backend-dev
 */
@Mapper
public interface ProductionLaborDetailMapper extends BaseMapperX<ProductionLaborDetailDO> {

    default PageResult<ProductionLaborDetailDO> selectPage(ProductionLaborDetailPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<ProductionLaborDetailDO>()
                .eqIfPresent(ProductionLaborDetailDO::getProductionRecordId, reqVO.getProductionRecordId())
                .eqIfPresent(ProductionLaborDetailDO::getEmployeeId, reqVO.getEmployeeId())
                .eqIfPresent(ProductionLaborDetailDO::getProcessTypeId, reqVO.getProcessTypeId())
                .eqIfPresent(ProductionLaborDetailDO::getSettlementStatus, reqVO.getSettlementStatus())
                .orderByDesc(ProductionLaborDetailDO::getId));
    }

    /**
     * 批量按 id 更新结算状态（条件：当前状态等于 expectedStatus，防并发重复结算 D22）
     * confirm: UNSETTLED → SETTLED；cancel: SETTLED → UNSETTLED
     *
     * @return 影响行数
     */
    default int updateSettlementStatusBatch(@Param("ids") List<Long> ids,
                                            @Param("expectedStatus") String expectedStatus,
                                            @Param("newStatus") String newStatus) {
        return update(null, new LambdaUpdateWrapper<ProductionLaborDetailDO>()
                .set(ProductionLaborDetailDO::getSettlementStatus, newStatus)
                .in(ProductionLaborDetailDO::getId, ids)
                .eq(ProductionLaborDetailDO::getSettlementStatus, expectedStatus));
    }

    /**
     * 汇总查询：JOIN production_record 取品种与生产日期，按员工/品种/工序/日期分组汇总
     * 租户拦截器自动追加 tenant_id，逻辑删除自动过滤
     *
     * @param employeeId         员工编号（可选）
     * @param processTypeId      工序编号（可选）
     * @param settlementStatus   结算状态（可选）
     * @return 汇总行列表
     */
    @Select("SELECT d.employee_id AS employeeId, r.fruit_type_id AS fruitTypeId, "
            + "d.process_type_id AS processTypeId, r.production_date AS productionDate, "
            + "SUM(d.quantity) AS quantity, CAST(SUM(d.quantity * d.unit_price) AS DECIMAL(14,2)) AS amount "
            + "FROM fruit_production_labor_detail d "
            + "JOIN fruit_production_record r ON d.production_record_id = r.id AND r.deleted = 0 "
            + "WHERE d.deleted = 0 "
            + "<if test='employeeId != null'> AND d.employee_id = #{employeeId} </if>"
            + "<if test='processTypeId != null'> AND d.process_type_id = #{processTypeId} </if>"
            + "<if test='settlementStatus != null and settlementStatus != \"\"'> AND d.settlement_status = #{settlementStatus} </if>"
            + "GROUP BY d.employee_id, r.fruit_type_id, d.process_type_id, r.production_date "
            + "ORDER BY r.production_date DESC, d.employee_id ASC")
    List<ProductionLaborDetailSummaryRow> selectSummary(@Param("employeeId") Long employeeId,
                                                        @Param("processTypeId") Long processTypeId,
                                                        @Param("settlementStatus") String settlementStatus);

    /**
     * 预览查询：JOIN production_record，按区间带出 UNSETTLED 计件明细（不锁定）
     *
     * @param periodStart  结算区间起
     * @param periodEnd    结算区间止
     * @param employeeIds  员工编号列表（可选，空=全部）
     * @return 预览行列表
     */
    @Select("<script>"
            + "SELECT d.id AS productionLaborDetailId, d.production_record_id AS productionRecordId, "
            + "d.employee_id AS employeeId, r.fruit_type_id AS fruitTypeId, "
            + "d.process_type_id AS processTypeId, r.production_date AS productionDate, "
            + "d.quantity AS quantity, d.unit_price AS unitPrice, d.remark AS remark "
            + "FROM fruit_production_labor_detail d "
            + "JOIN fruit_production_record r ON d.production_record_id = r.id AND r.deleted = 0 "
            + "WHERE d.deleted = 0 AND d.settlement_status = 'UNSETTLED' "
            + "AND r.production_date BETWEEN #{periodStart} AND #{periodEnd} "
            + "<if test='employeeIds != null and employeeIds.size() > 0'>"
            + "AND d.employee_id IN <foreach item='eid' collection='employeeIds' open='(' separator=',' close=')'>#{eid}</foreach> "
            + "</if>"
            + "ORDER BY r.production_date, d.employee_id, d.id"
            + "</script>")
    List<ProductionLaborDetailPreviewRow> selectPreviewList(@Param("periodStart") java.time.LocalDate periodStart,
                                                            @Param("periodEnd") java.time.LocalDate periodEnd,
                                                            @Param("employeeIds") List<Long> employeeIds);

    /**
     * 预览查询结果行（内部投影）
     */
    class ProductionLaborDetailPreviewRow {
        private Long productionLaborDetailId;
        private Long productionRecordId;
        private Long employeeId;
        private Long fruitTypeId;
        private Long processTypeId;
        private java.time.LocalDate productionDate;
        private BigDecimal quantity;
        private BigDecimal unitPrice;
        private String remark;

        public Long getProductionLaborDetailId() { return productionLaborDetailId; }
        public void setProductionLaborDetailId(Long v) { this.productionLaborDetailId = v; }
        public Long getProductionRecordId() { return productionRecordId; }
        public void setProductionRecordId(Long v) { this.productionRecordId = v; }
        public Long getEmployeeId() { return employeeId; }
        public void setEmployeeId(Long v) { this.employeeId = v; }
        public Long getFruitTypeId() { return fruitTypeId; }
        public void setFruitTypeId(Long v) { this.fruitTypeId = v; }
        public Long getProcessTypeId() { return processTypeId; }
        public void setProcessTypeId(Long v) { this.processTypeId = v; }
        public java.time.LocalDate getProductionDate() { return productionDate; }
        public void setProductionDate(java.time.LocalDate v) { this.productionDate = v; }
        public BigDecimal getQuantity() { return quantity; }
        public void setQuantity(BigDecimal v) { this.quantity = v; }
        public BigDecimal getUnitPrice() { return unitPrice; }
        public void setUnitPrice(BigDecimal v) { this.unitPrice = v; }
        public String getRemark() { return remark; }
        public void setRemark(String v) { this.remark = v; }
    }

    /**
     * 汇总批次已结算（SETTLED）计件工资：JOIN production_record 取批次，Σ quantity × unit_price
     * 租户拦截器自动追加 tenant_id
     */
    @Select("SELECT CAST(SUM(d.quantity * d.unit_price) AS DECIMAL(14,2)) "
            + "FROM fruit_production_labor_detail d "
            + "JOIN fruit_production_record r ON d.production_record_id = r.id AND r.deleted = 0 "
            + "WHERE d.deleted = 0 AND d.settlement_status = 'SETTLED' AND r.production_batch_id = #{batchId}")
    BigDecimal sumSettledAmountByBatchId(@Param("batchId") Long batchId);

    /**
     * 查询批次下已结算（SETTLED）计件明细列表（追溯来源，INV-3）
     */
    @Select("SELECT d.* FROM fruit_production_labor_detail d "
            + "JOIN fruit_production_record r ON d.production_record_id = r.id AND r.deleted = 0 "
            + "WHERE d.deleted = 0 AND d.settlement_status = 'SETTLED' AND r.production_batch_id = #{batchId} "
            + "ORDER BY d.id ASC")
    List<ProductionLaborDetailDO> selectSettledListByBatchId(@Param("batchId") Long batchId);

    /**
     * 汇总查询结果行（内部投影）
     */
    class ProductionLaborDetailSummaryRow {
        private Long employeeId;
        private Long fruitTypeId;
        private Long processTypeId;
        private java.time.LocalDate productionDate;
        private BigDecimal quantity;
        private BigDecimal amount;

        public Long getEmployeeId() { return employeeId; }
        public void setEmployeeId(Long v) { this.employeeId = v; }
        public Long getFruitTypeId() { return fruitTypeId; }
        public void setFruitTypeId(Long v) { this.fruitTypeId = v; }
        public Long getProcessTypeId() { return processTypeId; }
        public void setProcessTypeId(Long v) { this.processTypeId = v; }
        public java.time.LocalDate getProductionDate() { return productionDate; }
        public void setProductionDate(java.time.LocalDate v) { this.productionDate = v; }
        public BigDecimal getQuantity() { return quantity; }
        public void setQuantity(BigDecimal v) { this.quantity = v; }
        public BigDecimal getAmount() { return amount; }
        public void setAmount(BigDecimal v) { this.amount = v; }
    }

}
