package cn.iocoder.yudao.module.fruit.controller.admin.inventory.vo.check;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import java.math.BigDecimal;

@Schema(description = "管理后台 - 库存盘点明细 Response VO")
@Data
public class InventoryCheckItemRespVO {

    @Schema(description = "编号", example = "29009")
    private Long id;

    @Schema(description = "盘点单头编号", example = "29009")
    private Long checkId;

    @Schema(description = "产品快照编号", example = "2048")
    private Long productId;

    @Schema(description = "批次编号", example = "3072")
    private Long batchId;

    @Schema(description = "库位编号", example = "0")
    private Long locationId;

    @Schema(description = "系统账面数量（盘点时快照）", example = "100.000")
    @JsonSerialize(using = ToStringSerializer.class)
    private BigDecimal systemQuantity;

    @Schema(description = "实盘数量", example = "98.000")
    @JsonSerialize(using = ToStringSerializer.class)
    private BigDecimal actualQuantity;

    @Schema(description = "差异 = 实盘 − 账面", example = "-2.000")
    @JsonSerialize(using = ToStringSerializer.class)
    private BigDecimal diffQuantity;

    @Schema(description = "差异原因", example = "损耗")
    private String remark;

}
