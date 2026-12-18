package cn.iocoder.yudao.module.fruit.controller.admin.dashboard.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 看板库存 SKU VO（成品产量与库存，D36 库存维度）
 *
 * @author backend-dev
 */
@Schema(description = "管理后台 - 看板库存 SKU VO")
@Data
public class InventorySkuVO {

    @Schema(description = "产品编号", example = "4096")
    private Long productId;

    @Schema(description = "产品名称", example = "成品果脯")
    private String productName;

    @Schema(description = "累计产量（kg，已确认入库）", example = "1000.000")
    private BigDecimal outputWeight;

    @Schema(description = "当前库存（kg）", example = "600.000")
    private BigDecimal stockWeight;

}
