package cn.iocoder.yudao.module.fruit.controller.admin.receipt.vo;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Schema(description = "管理后台 - 原料验收单 Response VO")
@Data
public class RawMaterialReceiptRespVO {

    @Schema(description = "编号", example = "29009")
    private Long id;

    @Schema(description = "验收单号", example = "RC202612001")
    private String receiptNo;

    @Schema(description = "供应商编号", example = "1024")
    private Long supplierId;

    @Schema(description = "供应商名称（打印展示）")
    private String supplierName;

    @Schema(description = "生产批次编号", example = "3072")
    private Long productionBatchId;

    @Schema(description = "入库仓库编号", example = "2048")
    private Long warehouseId;

    @Schema(description = "入库库位编号（0=无库位哨兵）", example = "0")
    private Long locationId;

    @Schema(description = "验收日期")
    private LocalDate receiptDate;

    @Schema(description = "状态（DRAFT/CONFIRMED/CANCELLED）", example = "DRAFT")
    private String status;

    @Schema(description = "到货总重", example = "1000.000")
    @JsonSerialize(using = ToStringSerializer.class)
    private BigDecimal totalSupplierWeight;

    @Schema(description = "扣减总重", example = "50.000")
    @JsonSerialize(using = ToStringSerializer.class)
    private BigDecimal totalDeductionWeight;

    @Schema(description = "入库总重", example = "950.000")
    @JsonSerialize(using = ToStringSerializer.class)
    private BigDecimal totalAcceptedWeight;

    @Schema(description = "结算总额", example = "2850.00")
    @JsonSerialize(using = ToStringSerializer.class)
    private BigDecimal totalAmount;

    @Schema(description = "备注", example = "随便")
    private String remark;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "明细列表")
    private List<RawMaterialReceiptItemRespVO> items;

}
