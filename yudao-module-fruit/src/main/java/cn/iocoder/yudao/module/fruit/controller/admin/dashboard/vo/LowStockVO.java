package cn.iocoder.yudao.module.fruit.controller.admin.dashboard.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 管理后台 - 低库存预警项 VO
 *
 * @author backend-dev
 */
@Schema(description = "管理后台 - 低库存预警项 VO")
@Data
public class LowStockVO {

    @Schema(description = "产品编号", example = "4096")
    private Long productId;

    @Schema(description = "产品名称", example = "成品果脯")
    private String productName;

    @Schema(description = "当前库存（kg）", example = "600.000")
    private BigDecimal stockWeight;

    @Schema(description = "安全库存阈值（kg）", example = "1000.000")
    private BigDecimal safeStock;

    @Schema(description = "缺口量（kg）= 安全库存 − 当前库存", example = "400.000")
    private BigDecimal shortage;

}
